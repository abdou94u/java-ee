package com.commercial.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.commercial.dao.BonLivraisonDAO;
import com.commercial.dao.CommandeDAO;
import com.commercial.dao.DB;
import com.commercial.dao.NumeroDAO;
import com.commercial.dao.ProduitDAO;
import com.commercial.model.BonLivraison;
import com.commercial.model.Commande;
import com.commercial.model.LigneBL;
import com.commercial.model.LigneCommande;
import com.commercial.model.Statuts;

/**
 * Preparation des livraisons et mise a jour du stock.
 */
public class LivraisonService {

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final BonLivraisonDAO bonLivraisonDAO = new BonLivraisonDAO();
    private final ProduitDAO produitDAO = new ProduitDAO();
    private final NumeroDAO numeroDAO = new NumeroDAO();

    /**
     * Cree un bon de livraison (eventuellement partiel) a partir d'une commande validee.
     *
     * @param quantites identifiants de lignes de commande -> quantite livree
     */
    public int creerBonLivraison(int idCommande, Date date, Map<Integer, Integer> quantites)
            throws SQLException, BusinessException {
        if (date == null) {
            throw new BusinessException("La date du bon de livraison est obligatoire.");
        }
        if (quantites == null || quantites.isEmpty()) {
            throw new BusinessException("Aucune quantité à livrer n'a été saisie.");
        }

        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                String statut = commandeDAO.verrouillerStatut(connexion, idCommande);
                if (statut == null) {
                    throw new BusinessException("Commande introuvable.");
                }
                if (!Statuts.VALIDEE.equals(statut) && !Statuts.PARTIELLEMENT_LIVREE.equals(statut)) {
                    throw new BusinessException(
                            "Seule une commande validée ou partiellement livrée peut donner lieu à une livraison.");
                }

                Commande commande = commandeDAO.findById(connexion, idCommande);
                if (commande == null) {
                    throw new BusinessException("Commande introuvable.");
                }

                int quantiteTotale = 0;
                for (Map.Entry<Integer, Integer> entree : quantites.entrySet()) {
                    int quantite = entree.getValue() == null ? 0 : entree.getValue();
                    if (quantite < 0) {
                        throw new BusinessException("Une quantité livrée ne peut pas être négative.");
                    }
                    if (quantite == 0) {
                        continue;
                    }
                    LigneCommande ligne = trouverLigne(commande, entree.getKey());
                    if (ligne == null) {
                        throw new BusinessException("Une ligne de livraison ne correspond pas à la commande.");
                    }
                    if (quantite > ligne.getResteALivrer()) {
                        throw new BusinessException("Quantité supérieure au reste à livrer pour le produit "
                                + ligne.getDesignation() + " (reste : " + ligne.getResteALivrer() + ").");
                    }
                    if (ligne.getProduit() != null && quantite > ligne.getProduit().getQuantiteStock()) {
                        throw new BusinessException("Stock insuffisant pour le produit "
                                + ligne.getDesignation() + " (stock : "
                                + ligne.getProduit().getQuantiteStock() + ").");
                    }
                    quantiteTotale += quantite;
                }
                if (quantiteTotale == 0) {
                    throw new BusinessException("Le bon de livraison doit contenir au moins une quantité livrée.");
                }

                BonLivraison bon = new BonLivraison();
                bon.setDateBl(date);
                bon.setStatut(Statuts.BL_EMIS);
                bon.setIdCommande(idCommande);
                bon.setNumero(numeroDAO.suivant(connexion, "BL"));
                bonLivraisonDAO.insert(connexion, bon);

                for (Map.Entry<Integer, Integer> entree : quantites.entrySet()) {
                    int quantite = entree.getValue() == null ? 0 : entree.getValue();
                    if (quantite == 0) {
                        continue;
                    }
                    LigneCommande ligne = trouverLigne(commande, entree.getKey());
                    boolean stockOk = produitDAO.decrementerStock(connexion, ligne.getIdProduit(), quantite);
                    if (!stockOk) {
                        throw new BusinessException("Stock insuffisant pour le produit "
                                + ligne.getDesignation() + ".");
                    }
                    LigneBL ligneBl = new LigneBL();
                    ligneBl.setIdBl(bon.getIdBl());
                    ligneBl.setIdLigneCommande(ligne.getIdLigne());
                    ligneBl.setQuantiteLivree(quantite);
                    bonLivraisonDAO.insertLigne(connexion, ligneBl);
                }

                majStatutCommande(connexion, idCommande);
                connexion.commit();
                return bon.getIdBl();
            } catch (SQLException | BusinessException | RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }

    private LigneCommande trouverLigne(Commande commande, Integer idLigne) {
        if (idLigne == null) {
            return null;
        }
        for (LigneCommande ligne : commande.getLignes()) {
            if (ligne.getIdLigne() == idLigne) {
                return ligne;
            }
        }
        return null;
    }

    private void majStatutCommande(Connection connexion, int idCommande) throws SQLException {
        List<LigneCommande> lignes = commandeDAO.findLignes(connexion, idCommande);
        boolean entierementLivree = true;
        for (LigneCommande ligne : lignes) {
            if (ligne.getQuantiteLivree() < ligne.getQuantite()) {
                entierementLivree = false;
                break;
            }
        }
        commandeDAO.updateStatut(connexion, idCommande,
                entierementLivree ? Statuts.LIVREE : Statuts.PARTIELLEMENT_LIVREE);
    }
}
