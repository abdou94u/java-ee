package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.commercial.model.Client;
import com.commercial.model.Commande;
import com.commercial.model.LigneCommande;
import com.commercial.model.Produit;
import com.commercial.model.Statuts;
import com.commercial.model.Utilisateur;

/**
 * Acces JDBC aux tables COMMANDE et LIGNE_COMMANDE.
 */
public class CommandeDAO {

    private static final String SELECT_BASE =
            "SELECT c.id_commande, c.numero, c.date_commande, c.statut, c.id_client, c.id_utilisateur, "
            + "c.montant_ht, c.montant_tva, c.montant_ttc, "
            + "cl.raison_sociale, cl.adresse, cl.telephone, cl.email AS client_email, "
            + "cl.identifiant_fiscal, cl.actif AS client_actif, "
            + "u.nom AS util_nom, u.prenom AS util_prenom, u.role AS util_role "
            + "FROM COMMANDE c "
            + "JOIN CLIENT cl ON cl.id_client = c.id_client "
            + "JOIN UTILISATEUR u ON u.id_utilisateur = c.id_utilisateur "
            + "WHERE 1 = 1 ";

    public List<Commande> findAll(String texte, Integer idClient, String statut,
                                  java.sql.Date dateMin, java.sql.Date dateMax) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        List<Object> parametres = new ArrayList<>();

        if (texte != null) {
            sql.append(" AND (c.numero LIKE ? OR cl.raison_sociale LIKE ?) ");
            String motif = "%" + texte + "%";
            parametres.add(motif);
            parametres.add(motif);
        }
        if (idClient != null && idClient > 0) {
            sql.append(" AND c.id_client = ? ");
            parametres.add(idClient);
        }
        if (statut != null) {
            sql.append(" AND c.statut = ? ");
            parametres.add(statut);
        }
        if (dateMin != null) {
            sql.append(" AND c.date_commande >= ? ");
            parametres.add(dateMin);
        }
        if (dateMax != null) {
            sql.append(" AND c.date_commande <= ? ");
            parametres.add(dateMax);
        }
        sql.append(" ORDER BY c.date_commande DESC, c.id_commande DESC ");

        return rechercher(sql.toString(), parametres);
    }

    public List<Commande> findDernieres(int limite) throws SQLException {
        String sql = "SELECT TOP (?) " + SELECT_BASE.substring("SELECT ".length())
                + " ORDER BY c.date_commande DESC, c.id_commande DESC ";
        List<Object> parametres = new ArrayList<>();
        parametres.add(limite);
        return rechercher(sql, parametres);
    }

    public List<Commande> findByClient(int idClient) throws SQLException {
        return findAll(null, idClient, null, null, null);
    }

    public List<Commande> findALivrer() throws SQLException {
        String sql = SELECT_BASE + " AND c.statut IN (?, ?) ORDER BY c.date_commande, c.id_commande ";
        List<Object> parametres = new ArrayList<>();
        parametres.add(Statuts.VALIDEE);
        parametres.add(Statuts.PARTIELLEMENT_LIVREE);
        return rechercher(sql, parametres);
    }

    private List<Commande> rechercher(String sql, List<Object> parametres) throws SQLException {
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            for (int i = 0; i < parametres.size(); i++) {
                ps.setObject(i + 1, parametres.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Commande> commandes = new ArrayList<>();
                while (rs.next()) {
                    commandes.add(mapper(rs));
                }
                return commandes;
            }
        }
    }

    public Commande findById(int idCommande) throws SQLException {
        try (Connection connexion = DB.getConnection()) {
            return findById(connexion, idCommande);
        }
    }

    public Commande findById(Connection connexion, int idCommande) throws SQLException {
        String sql = SELECT_BASE + " AND c.id_commande = ? ";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Commande commande = mapper(rs);
                commande.setLignes(findLignes(connexion, idCommande));
                return commande;
            }
        }
    }

    public List<LigneCommande> findLignes(int idCommande) throws SQLException {
        try (Connection connexion = DB.getConnection()) {
            return findLignes(connexion, idCommande);
        }
    }

    public List<LigneCommande> findLignes(Connection connexion, int idCommande) throws SQLException {
        String sql = "SELECT lc.id_ligne, lc.id_commande, lc.id_produit, lc.quantite, "
                + "lc.prix_unitaire_ht, lc.taux_tva, p.reference, p.designation, "
                + "p.prix_ht, p.taux_tva AS produit_taux_tva, p.quantite_stock, p.actif AS produit_actif, "
                + "ISNULL((SELECT SUM(lb.quantite_livree) FROM LIGNE_BL lb "
                + "        WHERE lb.id_ligne_commande = lc.id_ligne), 0) AS quantite_livree "
                + "FROM LIGNE_COMMANDE lc "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "WHERE lc.id_commande = ? ORDER BY lc.id_ligne";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                List<LigneCommande> lignes = new ArrayList<>();
                while (rs.next()) {
                    LigneCommande ligne = new LigneCommande();
                    ligne.setIdLigne(rs.getInt("id_ligne"));
                    ligne.setIdCommande(rs.getInt("id_commande"));
                    ligne.setIdProduit(rs.getInt("id_produit"));
                    ligne.setQuantite(rs.getInt("quantite"));
                    ligne.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    ligne.setTauxTva(rs.getBigDecimal("taux_tva"));
                    ligne.setQuantiteLivree(rs.getInt("quantite_livree"));

                    Produit produit = new Produit();
                    produit.setIdProduit(rs.getInt("id_produit"));
                    produit.setReference(rs.getString("reference"));
                    produit.setDesignation(rs.getString("designation"));
                    produit.setPrixHt(rs.getBigDecimal("prix_ht"));
                    produit.setTauxTva(rs.getBigDecimal("produit_taux_tva"));
                    produit.setQuantiteStock(rs.getInt("quantite_stock"));
                    produit.setActif(rs.getBoolean("produit_actif"));
                    ligne.setProduit(produit);

                    lignes.add(ligne);
                }
                return lignes;
            }
        }
    }

    public int insert(Connection connexion, Commande commande) throws SQLException {
        String sql = "INSERT INTO COMMANDE (numero, date_commande, statut, id_client, id_utilisateur, "
                + "montant_ht, montant_tva, montant_ttc) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, commande.getNumero());
            ps.setDate(2, commande.getDateCommande());
            ps.setString(3, commande.getStatut());
            ps.setInt(4, commande.getIdClient());
            ps.setInt(5, commande.getIdUtilisateur());
            ps.setBigDecimal(6, commande.getMontantHt());
            ps.setBigDecimal(7, commande.getMontantTva());
            ps.setBigDecimal(8, commande.getMontantTtc());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    commande.setIdCommande(cles.getInt(1));
                }
            }
            return commande.getIdCommande();
        }
    }

    public void insertLigne(Connection connexion, LigneCommande ligne) throws SQLException {
        String sql = "INSERT INTO LIGNE_COMMANDE (id_commande, id_produit, quantite, prix_unitaire_ht, taux_tva) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ligne.getIdCommande());
            ps.setInt(2, ligne.getIdProduit());
            ps.setInt(3, ligne.getQuantite());
            ps.setBigDecimal(4, ligne.getPrixUnitaireHt());
            ps.setBigDecimal(5, ligne.getTauxTva());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    ligne.setIdLigne(cles.getInt(1));
                }
            }
        }
    }

    public void supprimerLigne(Connection connexion, int idLigne, int idCommande) throws SQLException {
        String sql = "DELETE FROM LIGNE_COMMANDE WHERE id_ligne = ? AND id_commande = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idLigne);
            ps.setInt(2, idCommande);
            ps.executeUpdate();
        }
    }

    public void updateTotaux(Connection connexion, Commande commande) throws SQLException {
        String sql = "UPDATE COMMANDE SET montant_ht = ?, montant_tva = ?, montant_ttc = ? WHERE id_commande = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setBigDecimal(1, commande.getMontantHt());
            ps.setBigDecimal(2, commande.getMontantTva());
            ps.setBigDecimal(3, commande.getMontantTtc());
            ps.setInt(4, commande.getIdCommande());
            ps.executeUpdate();
        }
    }

    public void updateStatut(Connection connexion, int idCommande, String statut) throws SQLException {
        String sql = "UPDATE COMMANDE SET statut = ? WHERE id_commande = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, idCommande);
            ps.executeUpdate();
        }
    }

    /**
     * Verrouille la ligne de commande pour la duree de la transaction.
     */
    public String verrouillerStatut(Connection connexion, int idCommande) throws SQLException {
        String sql = "SELECT statut FROM COMMANDE WITH (UPDLOCK, ROWLOCK) WHERE id_commande = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("statut") : null;
            }
        }
    }

    public Commande findPourLivraison(Connection connexion, int idCommande) throws SQLException {
        return findById(connexion, idCommande);
    }

    private Commande mapper(ResultSet rs) throws SQLException {
        Commande commande = new Commande();
        commande.setIdCommande(rs.getInt("id_commande"));
        commande.setNumero(rs.getString("numero"));
        commande.setDateCommande(rs.getDate("date_commande"));
        commande.setStatut(rs.getString("statut"));
        commande.setIdClient(rs.getInt("id_client"));
        commande.setIdUtilisateur(rs.getInt("id_utilisateur"));
        commande.setMontantHt(rs.getBigDecimal("montant_ht"));
        commande.setMontantTva(rs.getBigDecimal("montant_tva"));
        commande.setMontantTtc(rs.getBigDecimal("montant_ttc"));

        Client client = new Client();
        client.setIdClient(rs.getInt("id_client"));
        client.setRaisonSociale(rs.getString("raison_sociale"));
        client.setAdresse(rs.getString("adresse"));
        client.setTelephone(rs.getString("telephone"));
        client.setEmail(rs.getString("client_email"));
        client.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        client.setActif(rs.getBoolean("client_actif"));
        commande.setClient(client);

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(rs.getInt("id_utilisateur"));
        utilisateur.setNom(rs.getString("util_nom"));
        utilisateur.setPrenom(rs.getString("util_prenom"));
        utilisateur.setRole(rs.getString("util_role"));
        commande.setUtilisateur(utilisateur);

        return commande;
    }
}
