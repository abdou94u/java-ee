package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.commercial.model.Utilisateur;

/**
 * Acces JDBC a la table UTILISATEUR.
 */
public class UtilisateurDAO {

    private static final String SELECT_BASE =
            "SELECT id_utilisateur, nom, prenom, email, mot_de_passe, role, actif FROM UTILISATEUR ";

    public Utilisateur findByEmail(String email) throws SQLException {
        String sql = SELECT_BASE + "WHERE email = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public Utilisateur findById(int idUtilisateur) throws SQLException {
        String sql = SELECT_BASE + "WHERE id_utilisateur = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public List<Utilisateur> findAll() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY nom, prenom";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Utilisateur> utilisateurs = new ArrayList<>();
            while (rs.next()) {
                utilisateurs.add(mapper(rs));
            }
            return utilisateurs;
        }
    }

    /**
     * Nombre total de comptes. Sert a detecter la toute premiere installation.
     */
    public int compter() throws SQLException {
        String sql = "SELECT COUNT(*) FROM UTILISATEUR";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int insert(Utilisateur utilisateur) throws SQLException {
        String sql = "INSERT INTO UTILISATEUR (nom, prenom, email, mot_de_passe, role, actif) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getPrenom());
            ps.setString(3, utilisateur.getEmail());
            ps.setString(4, utilisateur.getMotDePasse());
            ps.setString(5, utilisateur.getRole());
            ps.setBoolean(6, utilisateur.isActif());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    utilisateur.setIdUtilisateur(cles.getInt(1));
                }
            }
            return utilisateur.getIdUtilisateur();
        }
    }

    public void update(Utilisateur utilisateur) throws SQLException {
        String sql = "UPDATE UTILISATEUR SET nom = ?, prenom = ?, email = ?, role = ?, actif = ? "
                + "WHERE id_utilisateur = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getPrenom());
            ps.setString(3, utilisateur.getEmail());
            ps.setString(4, utilisateur.getRole());
            ps.setBoolean(5, utilisateur.isActif());
            ps.setInt(6, utilisateur.getIdUtilisateur());
            ps.executeUpdate();
        }
    }

    public void updateMotDePasse(int idUtilisateur, String hash) throws SQLException {
        String sql = "UPDATE UTILISATEUR SET mot_de_passe = ? WHERE id_utilisateur = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, idUtilisateur);
            ps.executeUpdate();
        }
    }

    public void setActif(int idUtilisateur, boolean actif) throws SQLException {
        String sql = "UPDATE UTILISATEUR SET actif = ? WHERE id_utilisateur = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, idUtilisateur);
            ps.executeUpdate();
        }
    }

    public boolean emailExiste(String email, int saufId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM UTILISATEUR WHERE email = ? AND id_utilisateur <> ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, saufId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(rs.getInt("id_utilisateur"));
        utilisateur.setNom(rs.getString("nom"));
        utilisateur.setPrenom(rs.getString("prenom"));
        utilisateur.setEmail(rs.getString("email"));
        utilisateur.setMotDePasse(rs.getString("mot_de_passe"));
        utilisateur.setRole(rs.getString("role"));
        utilisateur.setActif(rs.getBoolean("actif"));
        return utilisateur;
    }
}
