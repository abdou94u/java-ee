package com.commercial.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.commercial.dao.DB;
import com.commercial.dao.FactureDAO;
import com.commercial.dao.NumeroDAO;
import com.commercial.model.Facture;
import com.commercial.model.LigneFacture;
import com.commercial.model.Statuts;

/**
 * Facturation des quantites effectivement livrees.
 * Une ligne de BL ne peut etre facturee qu'une seule fois : la contrainte
 * d'unicite LIGNE_FACTURE.id_ligne_bl garantit l'absence de double facturation.
 */
public class FacturationService {

    private final FactureDAO factureDAO = new FactureDAO();
    private final NumeroDAO numeroDAO = new NumeroDAO();

    public int creerFacture(List<Integer> idsBl, Date date)
            throws SQLException, BusinessException {
        if (date == null) {
            throw new BusinessException("La date de la facture est obligatoire.");
        }
        if (idsBl == null || idsBl.isEmpty()) {
            throw new BusinessException("Sélectionnez au moins un bon de livraison à facturer.");
        }

        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                Integer idClient = null;
                for (Integer idBl : idsBl) {
                    Integer clientDuBl = factureDAO.findClientDuBl(connexion, idBl);
                    if (clientDuBl == null) {
                        throw new BusinessException("Bon de livraison introuvable (n° " + idBl + ").");
                    }
                    if (idClient == null) {
                        idClient = clientDuBl;
                    } else if (!idClient.equals(clientDuBl)) {
                        throw new BusinessException(
                                "Tous les bons de livraison sélectionnés doivent appartenir au même client.");
                    }
                }

                Facture facture = new Facture();
                facture.setDateFacture(date);
                facture.setStatut(Statuts.NON_REGLEE);
                facture.setIdClient(idClient);
                facture.setNumero(numeroDAO.suivant(connexion, "FAC"));
                factureDAO.insert(connexion, facture);

                List<LigneFacture> lignes = new ArrayList<>();
                for (Integer idBl : idsBl) {
                    List<LigneFacture> candidates = factureDAO.findLignesFacturables(connexion, idBl);
                    if (candidates.isEmpty()) {
                        throw new BusinessException("Le bon de livraison n° " + idBl
                                + " ne contient plus de quantités à facturer.");
                    }
                    for (LigneFacture ligne : candidates) {
                        ligne.setIdFacture(facture.getIdFacture());
                        factureDAO.insertLigne(connexion, ligne);
                        lignes.add(ligne);
                    }
                }
                if (lignes.isEmpty()) {
                    throw new BusinessException("Aucune quantité livrée à facturer.");
                }

                facture.setLignes(lignes);
                facture.recalculerTotaux();
                factureDAO.updateTotaux(connexion, facture);

                connexion.commit();
                return facture.getIdFacture();
            } catch (BusinessException e) {
                connexion.rollback();
                throw e;
            } catch (SQLException e) {
                connexion.rollback();
                if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                    throw new BusinessException(
                            "Certaines quantités ont déjà été facturées : double facturation refusée.", e);
                }
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }
}
