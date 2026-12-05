package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.commercial.model.BonLivraison;
import com.commercial.model.LigneBL;
import com.commercial.model.LigneCommande;
import com.commercial.model.Produit;

/**
 * Acces JDBC aux tables BON_LIVRAISON et LIGNE_BL.
 */
public class BonLivraisonDAO {

    private static final String SELECT_BASE =
            "SELECT bl.id_bl, bl.numero, bl.date_bl, bl.statut, bl.id_commande, "
            + "c.numero AS commande_numero, cl.raison_sociale, "
            + "CASE WHEN EXISTS (SELECT 1 FROM LIGNE_BL lb2 "
            + "     JOIN LIGNE_FACTURE lf ON lf.id_ligne_bl = lb2.id_ligne_bl "
            + "     WHERE lb2.id_bl = bl.id_bl) THEN 1 ELSE 0 END AS facture "
            + "FROM BON_LIVRAISON bl "
            + "JOIN COMMANDE c ON c.id_commande = bl.id_commande "
            + "JOIN CLIENT cl ON cl.id_client = c.id_client ";

    public List<BonLivraison> findAll() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY bl.date_bl DESC, bl.id_bl DESC";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<BonLivraison> bons = new ArrayList<>();
            while (rs.next()) {
                bons.add(mapper(rs));
            }
            return bons;
        }
    }

    public List<BonLivraison> findByCommande(int idCommande) throws SQLException {
        String sql = SELECT_BASE + " WHERE bl.id_commande = ? ORDER BY bl.date_bl, bl.id_bl";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                List<BonLivraison> bons = new ArrayList<>();
                while (rs.next()) {
                    bons.add(mapper(rs));
                }
                return bons;
            }
        }
    }

    public BonLivraison findById(int idBl) throws SQLException {
        String sql = SELECT_BASE + " WHERE bl.id_bl = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                BonLivraison bon = mapper(rs);
                bon.setLignes(findLignes(connexion, idBl));
                return bon;
            }
        }
    }

    public List<LigneBL> findLignes(Connection connexion, int idBl) throws SQLException {
        String sql = "SELECT lb.id_ligne_bl, lb.id_bl, lb.id_ligne_commande, lb.quantite_livree, "
                + "lc.id_produit, lc.quantite AS quantite_commandee, lc.prix_unitaire_ht, lc.taux_tva, "
                + "p.reference, p.designation, "
                + "ISNULL((SELECT SUM(lf.quantite_facturee) FROM LIGNE_FACTURE lf "
                + "        WHERE lf.id_ligne_bl = lb.id_ligne_bl), 0) AS quantite_facturee "
                + "FROM LIGNE_BL lb "
                + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "WHERE lb.id_bl = ? ORDER BY lb.id_ligne_bl";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                List<LigneBL> lignes = new ArrayList<>();
                while (rs.next()) {
                    LigneBL ligne = new LigneBL();
                    ligne.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    ligne.setIdBl(rs.getInt("id_bl"));
                    ligne.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                    ligne.setQuantiteLivree(rs.getInt("quantite_livree"));
                    ligne.setQuantiteFacturee(rs.getInt("quantite_facturee"));

                    Produit produit = new Produit();
                    produit.setIdProduit(rs.getInt("id_produit"));
                    produit.setReference(rs.getString("reference"));
                    produit.setDesignation(rs.getString("designation"));

                    LigneCommande ligneCommande = new LigneCommande();
                    ligneCommande.setIdLigne(rs.getInt("id_ligne_commande"));
                    ligneCommande.setIdProduit(rs.getInt("id_produit"));
                    ligneCommande.setQuantite(rs.getInt("quantite_commandee"));
                    ligneCommande.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    ligneCommande.setTauxTva(rs.getBigDecimal("taux_tva"));
                    ligneCommande.setProduit(produit);

                    ligne.setLigneCommande(ligneCommande);
                    lignes.add(ligne);
                }
                return lignes;
            }
        }
    }

    public int insert(Connection connexion, BonLivraison bon) throws SQLException {
        String sql = "INSERT INTO BON_LIVRAISON (numero, date_bl, statut, id_commande) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, bon.getNumero());
            ps.setDate(2, bon.getDateBl());
            ps.setString(3, bon.getStatut());
            ps.setInt(4, bon.getIdCommande());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    bon.setIdBl(cles.getInt(1));
                }
            }
            return bon.getIdBl();
        }
    }

    public void insertLigne(Connection connexion, LigneBL ligne) throws SQLException {
        String sql = "INSERT INTO LIGNE_BL (id_bl, id_ligne_commande, quantite_livree) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, ligne.getIdBl());
            ps.setInt(2, ligne.getIdLigneCommande());
            ps.setInt(3, ligne.getQuantiteLivree());
            ps.executeUpdate();
        }
    }

    public int compterParCommande(Connection connexion, int idCommande) throws SQLException {
        String sql = "SELECT COUNT(*) FROM BON_LIVRAISON WHERE id_commande = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private BonLivraison mapper(ResultSet rs) throws SQLException {
        BonLivraison bon = new BonLivraison();
        bon.setIdBl(rs.getInt("id_bl"));
        bon.setNumero(rs.getString("numero"));
        bon.setDateBl(rs.getDate("date_bl"));
        bon.setStatut(rs.getString("statut"));
        bon.setIdCommande(rs.getInt("id_commande"));
        bon.setCommandeNumero(rs.getString("commande_numero"));
        bon.setClientNom(rs.getString("raison_sociale"));
        bon.setFacture(rs.getBoolean("facture"));
        return bon;
    }
}
