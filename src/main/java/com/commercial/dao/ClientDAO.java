package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.commercial.model.Client;

/**
 * Acces JDBC a la table CLIENT.
 */
public class ClientDAO {

    private static final String SELECT_BASE =
            "SELECT cl.id_client, cl.raison_sociale, cl.adresse, cl.telephone, cl.email, "
            + "cl.identifiant_fiscal, cl.actif, "
            + "(SELECT COUNT(*) FROM COMMANDE c WHERE c.id_client = cl.id_client) AS nb_commandes, "
            + "(SELECT COUNT(*) FROM FACTURE f WHERE f.id_client = cl.id_client) AS nb_factures "
            + "FROM CLIENT cl WHERE 1 = 1 ";

    public List<Client> findAll(String texte, boolean actifsSeulement) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        List<Object> parametres = new ArrayList<>();

        if (actifsSeulement) {
            sql.append(" AND cl.actif = 1 ");
        }
        if (texte != null) {
            sql.append(" AND (cl.raison_sociale LIKE ? OR cl.email LIKE ? "
                    + "OR cl.telephone LIKE ? OR cl.identifiant_fiscal LIKE ?) ");
            String motif = "%" + texte + "%";
            parametres.add(motif);
            parametres.add(motif);
            parametres.add(motif);
            parametres.add(motif);
        }
        sql.append(" ORDER BY cl.raison_sociale ");

        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql.toString())) {
            remplir(ps, parametres);
            try (ResultSet rs = ps.executeQuery()) {
                List<Client> clients = new ArrayList<>();
                while (rs.next()) {
                    clients.add(mapper(rs));
                }
                return clients;
            }
        }
    }

    public Client findById(int idClient) throws SQLException {
        try (Connection connexion = DB.getConnection()) {
            return findById(connexion, idClient);
        }
    }

    public Client findById(Connection connexion, int idClient) throws SQLException {
        String sql = SELECT_BASE + " AND cl.id_client = ? ";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public List<Client> findActifs() throws SQLException {
        return findAll(null, true);
    }

    public int insert(Client client) throws SQLException {
        String sql = "INSERT INTO CLIENT (raison_sociale, adresse, telephone, email, identifiant_fiscal, actif) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getRaisonSociale());
            ps.setString(2, client.getAdresse());
            ps.setString(3, client.getTelephone());
            ps.setString(4, client.getEmail());
            ps.setString(5, client.getIdentifiantFiscal());
            ps.setBoolean(6, client.isActif());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    client.setIdClient(cles.getInt(1));
                }
            }
            return client.getIdClient();
        }
    }

    public void update(Client client) throws SQLException {
        String sql = "UPDATE CLIENT SET raison_sociale = ?, adresse = ?, telephone = ?, email = ?, "
                + "identifiant_fiscal = ?, actif = ? WHERE id_client = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, client.getRaisonSociale());
            ps.setString(2, client.getAdresse());
            ps.setString(3, client.getTelephone());
            ps.setString(4, client.getEmail());
            ps.setString(5, client.getIdentifiantFiscal());
            ps.setBoolean(6, client.isActif());
            ps.setInt(7, client.getIdClient());
            ps.executeUpdate();
        }
    }

    public void setActif(int idClient, boolean actif) throws SQLException {
        String sql = "UPDATE CLIENT SET actif = ? WHERE id_client = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, idClient);
            ps.executeUpdate();
        }
    }

    public int compterDocuments(int idClient) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM COMMANDE WHERE id_client = ?) + "
                + "(SELECT COUNT(*) FROM FACTURE WHERE id_client = ?) AS total";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            ps.setInt(2, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }

    public boolean supprimer(int idClient) throws SQLException {
        if (compterDocuments(idClient) > 0) {
            return false;
        }
        String sql = "DELETE FROM CLIENT WHERE id_client = ?";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            return ps.executeUpdate() == 1;
        }
    }

    private Client mapper(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setIdClient(rs.getInt("id_client"));
        client.setRaisonSociale(rs.getString("raison_sociale"));
        client.setAdresse(rs.getString("adresse"));
        client.setTelephone(rs.getString("telephone"));
        client.setEmail(rs.getString("email"));
        client.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        client.setActif(rs.getBoolean("actif"));
        client.setNombreCommandes(rs.getInt("nb_commandes"));
        client.setNombreFactures(rs.getInt("nb_factures"));
        return client;
    }

    private void remplir(PreparedStatement ps, List<Object> parametres) throws SQLException {
        for (int i = 0; i < parametres.size(); i++) {
            ps.setObject(i + 1, parametres.get(i));
        }
    }
}
