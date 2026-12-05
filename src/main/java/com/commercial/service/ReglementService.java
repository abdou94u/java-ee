package com.commercial.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

import com.commercial.dao.DB;
import com.commercial.dao.FactureDAO;
import com.commercial.dao.ReglementDAO;
import com.commercial.model.Facture;
import com.commercial.model.Reglement;
import com.commercial.model.Statuts;

/**
 * Enregistrement des reglements et mise a jour du statut des factures.
 */
public class ReglementService {

    private final FactureDAO factureDAO = new FactureDAO();
    private final ReglementDAO reglementDAO = new ReglementDAO();

    public void enregistrer(int idFacture, Date date, BigDecimal montant, String mode, String reference)
            throws SQLException, BusinessException {
        if (date == null) {
            throw new BusinessException("La date du règlement est obligatoire.");
        }
        if (montant == null || montant.signum() <= 0) {
            throw new BusinessException("Le montant du règlement doit être strictement positif.");
        }
        if (mode == null || mode.isBlank()) {
            throw new BusinessException("Le mode de règlement est obligatoire.");
        }
        if (!Reglement.ESPECES.equals(mode) && !Reglement.VIREMENT.equals(mode)
                && !Reglement.CHEQUE.equals(mode) && !Reglement.AUTRE.equals(mode)) {
            throw new BusinessException("Le mode de règlement sélectionné est invalide.");
        }

        BigDecimal valeur = montant.setScale(2, RoundingMode.HALF_UP);

        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                Facture facture = factureDAO.verrouiller(connexion, idFacture);
                if (facture == null) {
                    throw new BusinessException("Facture introuvable.");
                }
                if (Statuts.REGLEE.equals(facture.getStatut())) {
                    throw new BusinessException("Cette facture est déjà entièrement réglée.");
                }

                BigDecimal dejaRegle = reglementDAO.totalRegle(connexion, idFacture);
                BigDecimal reste = facture.getMontantTtc().subtract(dejaRegle);
                if (valeur.compareTo(reste) > 0) {
                    throw new BusinessException("Le règlement dépasse le reste à payer ("
                            + reste.setScale(2, RoundingMode.HALF_UP).toPlainString() + ").");
                }

                Reglement reglement = new Reglement();
                reglement.setDateReglement(date);
                reglement.setMontant(valeur);
                reglement.setModeReglement(mode);
                reglement.setReference(reference);
                reglement.setIdFacture(idFacture);
                reglementDAO.insert(connexion, reglement);

                BigDecimal total = dejaRegle.add(valeur);
                String statut = total.compareTo(facture.getMontantTtc()) >= 0
                        ? Statuts.REGLEE : Statuts.PARTIELLEMENT_REGLEE;
                factureDAO.updateStatut(connexion, idFacture, statut);

                connexion.commit();
            } catch (SQLException | BusinessException | RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }
}
