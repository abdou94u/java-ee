package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.commercial.model.Produit;

/**
 * Acces JDBC a la table PRODUIT (stock inclus).
 */
public class ProduitDAO {

    private static final String SELECT_BASE =
            "SELECT id_produit, reference, designation, prix_ht, taux_tva, quantite_stock, actif "
            + "FROM PRODUIT WHERE 1 = 1 ";

    public List<Produit> findAll(String texte, boolean actifsSeulement) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        List<Object> parametres = new ArrayList<>();

        if (actifsSeulement) {
            sql.append(" AND actif = 1 ");
        }
        if (texte != null) {
            sql.append(" AND (reference LIKE ? OR designation LIKE ?) ");
            String motif = "%" + texte + "%";
            parametres.add(motif);
            parametres.add(motif);
        }
        sql.append(" ORDER BY designation ");

        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametres.size(); i++) {
                ps.setObject(i + 1, parametres.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Produit> produits = new ArrayList<>();
                while (rs.next()) {
                    produits.add(mapper(rs));
                }
                return produits;
            }
        }
    }

    public List<Produit> findActifs() throws SQLException {
        return findAll(null, true);
    }

    public Produit findById(int idProduit) throws SQLException {
        try (Connection connexion = DB.getConnection()) {
            return findById(connexion, idProduit);
        }
    }

    public Produit findById(Connection connexion, int idProduit) throws SQLException {
        String sql = SELECT_BASE + " AND id_produit = ? ";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idProduit);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public int insert(Produit produit) throws SQLException {
        String sql = "INSERT INTO PRODUIT (reference, designation, prix_ht, taux_tva, quantite_stock, actif) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produit.getReference());
            ps.setString(2, produit.getDesignation());
            ps.setBigDecimal(3, produit.getPrixHt());
            ps.setBigDecimal(4, produit.getTauxTva());
            ps.setInt(5, produit.getQuantiteStock());
            ps.setBoolean(6, produit.isActif());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    produit.setIdProduit(cles.getInt(1));
                }
            }
            return produit.getIdProduit();
        }
    }

    public void update(Produit produit) throws SQLException {
        String sql = "UPDATE PRODUIT SET reference = ?, designation = ?, prix_ht = ?, taux_tva = ?, "
                + "quantite_stock = ?, actif = ? WHERE id_produit = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, produit.getReference());
            ps.setString(2, produit.getDesignation());
            ps.setBigDecimal(3, produit.getPrixHt());
            ps.setBigDecimal(4, produit.getTauxTva());
            ps.setInt(5, produit.getQuantiteStock());
            ps.setBoolean(6, produit.isActif());
            ps.setInt(7, produit.getIdProduit());
            ps.executeUpdate();
        }
    }

    public void setActif(int idProduit, boolean actif) throws SQLException {
        String sql = "UPDATE PRODUIT SET actif = ? WHERE id_produit = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, idProduit);
            ps.executeUpdate();
        }
    }

    /**
     * Decremente le stock de facon atomique.
     *
     * @return true si le stock etait suffisant, false sinon.
     */
    public boolean decrementerStock(Connection connexion, int idProduit, int quantite) throws SQLException {
        String sql = "UPDATE PRODUIT SET quantite_stock = quantite_stock - ? "
                + "WHERE id_produit = ? AND quantite_stock >= ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setInt(2, idProduit);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean referenceExiste(String reference, int saufId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM PRODUIT WHERE reference = ? AND id_produit <> ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, reference);
            ps.setInt(2, saufId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Produit mapper(ResultSet rs) throws SQLException {
        Produit produit = new Produit();
        produit.setIdProduit(rs.getInt("id_produit"));
        produit.setReference(rs.getString("reference"));
        produit.setDesignation(rs.getString("designation"));
        produit.setPrixHt(rs.getBigDecimal("prix_ht"));
        produit.setTauxTva(rs.getBigDecimal("taux_tva"));
        produit.setQuantiteStock(rs.getInt("quantite_stock"));
        produit.setActif(rs.getBoolean("actif"));
        return produit;
    }
}
