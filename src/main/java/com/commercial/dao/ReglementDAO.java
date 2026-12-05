package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.commercial.model.Reglement;

/**
 * Acces JDBC a la table REGLEMENT.
 */
public class ReglementDAO {

    public List<Reglement> findAll() throws SQLException {
        String sql = "SELECT r.id_reglement, r.date_reglement, r.montant, r.mode_reglement, r.reference, "
                + "r.id_facture, f.numero AS facture_numero, cl.raison_sociale "
                + "FROM REGLEMENT r "
                + "JOIN FACTURE f ON f.id_facture = r.id_facture "
                + "JOIN CLIENT cl ON cl.id_client = f.id_client "
                + "ORDER BY r.date_reglement DESC, r.id_reglement DESC";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Reglement> reglements = new ArrayList<>();
            while (rs.next()) {
                reglements.add(mapper(rs));
            }
            return reglements;
        }
    }

    public List<Reglement> findByFacture(int idFacture) throws SQLException {
        String sql = "SELECT r.id_reglement, r.date_reglement, r.montant, r.mode_reglement, r.reference, "
                + "r.id_facture, f.numero AS facture_numero, cl.raison_sociale "
                + "FROM REGLEMENT r "
                + "JOIN FACTURE f ON f.id_facture = r.id_facture "
                + "JOIN CLIENT cl ON cl.id_client = f.id_client "
                + "WHERE r.id_facture = ? ORDER BY r.date_reglement, r.id_reglement";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                List<Reglement> reglements = new ArrayList<>();
                while (rs.next()) {
                    reglements.add(mapper(rs));
                }
                return reglements;
            }
        }
    }

    public java.math.BigDecimal totalRegle(Connection connexion, int idFacture) throws SQLException {
        String sql = "SELECT ISNULL(SUM(montant), 0) FROM REGLEMENT WHERE id_facture = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : java.math.BigDecimal.ZERO;
            }
        }
    }

    public int insert(Connection connexion, Reglement reglement) throws SQLException {
        String sql = "INSERT INTO REGLEMENT (date_reglement, montant, mode_reglement, reference, id_facture) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, reglement.getDateReglement());
            ps.setBigDecimal(2, reglement.getMontant());
            ps.setString(3, reglement.getModeReglement());
            if (reglement.getReference() == null || reglement.getReference().isBlank()) {
                ps.setNull(4, Types.NVARCHAR);
            } else {
                ps.setString(4, reglement.getReference());
            }
            ps.setInt(5, reglement.getIdFacture());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    reglement.setIdReglement(cles.getInt(1));
                }
            }
            return reglement.getIdReglement();
        }
    }

    private Reglement mapper(ResultSet rs) throws SQLException {
        Reglement reglement = new Reglement();
        reglement.setIdReglement(rs.getInt("id_reglement"));
        reglement.setDateReglement(rs.getDate("date_reglement"));
        reglement.setMontant(rs.getBigDecimal("montant"));
        reglement.setModeReglement(rs.getString("mode_reglement"));
        reglement.setReference(rs.getString("reference"));
        reglement.setIdFacture(rs.getInt("id_facture"));
        reglement.setFactureNumero(rs.getString("facture_numero"));
        reglement.setClientNom(rs.getString("raison_sociale"));
        return reglement;
    }
}
