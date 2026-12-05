package com.commercial.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.commercial.model.Statistiques;

/**
 * Requetes d'agregation du tableau de bord.
 */
public class DashboardDAO {

    public Statistiques charger() throws SQLException {
        Statistiques statistiques = new Statistiques();
        try (Connection connexion = DB.getConnection()) {
            statistiques.setNombreCommandes(entier(connexion,
                    "SELECT COUNT(*) FROM COMMANDE"));
            statistiques.setNombreCommandesALivrer(entier(connexion,
                    "SELECT COUNT(*) FROM COMMANDE WHERE statut IN ('VALIDEE', 'PARTIELLEMENT_LIVREE')"));
            statistiques.setMontantVentes(decimal(connexion,
                    "SELECT ISNULL(SUM(montant_ttc), 0) FROM FACTURE"));
            statistiques.setNombreFacturesImpayees(entier(connexion,
                    "SELECT COUNT(*) FROM FACTURE WHERE statut <> 'REGLEE'"));
            statistiques.setMontantImpaye(decimal(connexion,
                    "SELECT ISNULL(SUM(f.montant_ttc - ISNULL(x.regle, 0)), 0) "
                    + "FROM FACTURE f "
                    + "OUTER APPLY (SELECT SUM(r.montant) AS regle FROM REGLEMENT r "
                    + "             WHERE r.id_facture = f.id_facture) x "
                    + "WHERE f.statut <> 'REGLEE'"));
            statistiques.setNombreReglements(entier(connexion,
                    "SELECT COUNT(*) FROM REGLEMENT"));
            statistiques.setMontantReglements(decimal(connexion,
                    "SELECT ISNULL(SUM(montant), 0) FROM REGLEMENT"));
            statistiques.setNombreProduitsStockFaible(entier(connexion,
                    "SELECT COUNT(*) FROM PRODUIT WHERE actif = 1 AND quantite_stock <= 5"));
            statistiques.setNombreClientsActifs(entier(connexion,
                    "SELECT COUNT(*) FROM CLIENT WHERE actif = 1"));
        }
        return statistiques;
    }

    private int entier(Connection connexion, String sql) throws SQLException {
        try (PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private BigDecimal decimal(Connection connexion, String sql) throws SQLException {
        try (PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }
}
