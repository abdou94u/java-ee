package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.commercial.model.BonLivraison;
import com.commercial.model.Client;
import com.commercial.model.Facture;
import com.commercial.model.LigneFacture;

/**
 * Acces JDBC aux tables FACTURE et LIGNE_FACTURE.
 */
public class FactureDAO {

    private static final String SELECT_BASE =
            "SELECT f.id_facture, f.numero, f.date_facture, f.montant_ht, f.montant_tva, f.montant_ttc, "
            + "f.statut, f.id_client, cl.raison_sociale, "
            + "ISNULL((SELECT SUM(r.montant) FROM REGLEMENT r WHERE r.id_facture = f.id_facture), 0) AS montant_regle "
            + "FROM FACTURE f JOIN CLIENT cl ON cl.id_client = f.id_client WHERE 1 = 1 ";

    public List<Facture> findAll(String texte, String statut, Integer idClient) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        List<Object> parametres = new ArrayList<>();

        if (texte != null) {
            sql.append(" AND (f.numero LIKE ? OR cl.raison_sociale LIKE ?) ");
            String motif = "%" + texte + "%";
            parametres.add(motif);
            parametres.add(motif);
        }
        if (statut != null) {
            sql.append(" AND f.statut = ? ");
            parametres.add(statut);
        }
        if (idClient != null && idClient > 0) {
            sql.append(" AND f.id_client = ? ");
            parametres.add(idClient);
        }
        sql.append(" ORDER BY f.date_facture DESC, f.id_facture DESC ");

        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametres.size(); i++) {
                ps.setObject(i + 1, parametres.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Facture> factures = new ArrayList<>();
                while (rs.next()) {
                    factures.add(mapper(rs));
                }
                return factures;
            }
        }
    }

    public List<Facture> findByClient(int idClient) throws SQLException {
        return findAll(null, null, idClient);
    }

    public Facture findById(int idFacture) throws SQLException {
        String sql = SELECT_BASE + " AND f.id_facture = ? ";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Facture facture = mapper(rs);
                facture.setLignes(findLignes(connexion, idFacture));
                return facture;
            }
        }
    }

    public List<LigneFacture> findLignes(Connection connexion, int idFacture) throws SQLException {
        String sql = "SELECT lf.id_ligne_facture, lf.id_facture, lf.id_ligne_bl, lf.quantite_facturee, "
                + "lf.prix_unitaire_ht, lf.taux_tva, p.reference, p.designation, bl.numero AS bl_numero "
                + "FROM LIGNE_FACTURE lf "
                + "JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + "WHERE lf.id_facture = ? ORDER BY lf.id_ligne_facture";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                List<LigneFacture> lignes = new ArrayList<>();
                while (rs.next()) {
                    LigneFacture ligne = new LigneFacture();
                    ligne.setIdLigneFacture(rs.getInt("id_ligne_facture"));
                    ligne.setIdFacture(rs.getInt("id_facture"));
                    ligne.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    ligne.setQuantiteFacturee(rs.getInt("quantite_facturee"));
                    ligne.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    ligne.setTauxTva(rs.getBigDecimal("taux_tva"));
                    ligne.setReference(rs.getString("reference"));
                    ligne.setDesignation(rs.getString("designation"));
                    ligne.setBlNumero(rs.getString("bl_numero"));
                    lignes.add(ligne);
                }
                return lignes;
            }
        }
    }

    /**
     * Bons de livraison comportant encore des quantites non facturees.
     */
    public List<BonLivraison> findBonsFacturables() throws SQLException {
        String sql = "SELECT bl.id_bl, bl.numero, bl.date_bl, bl.statut, bl.id_commande, "
                + "c.numero AS commande_numero, cl.id_client, cl.raison_sociale, SUM(x.reste) AS reste "
                + "FROM BON_LIVRAISON bl "
                + "JOIN COMMANDE c ON c.id_commande = bl.id_commande "
                + "JOIN CLIENT cl ON cl.id_client = c.id_client "
                + "JOIN (SELECT lb.id_bl, lb.id_ligne_bl, "
                + "      lb.quantite_livree - ISNULL((SELECT SUM(lf.quantite_facturee) "
                + "          FROM LIGNE_FACTURE lf WHERE lf.id_ligne_bl = lb.id_ligne_bl), 0) AS reste "
                + "      FROM LIGNE_BL lb) x ON x.id_bl = bl.id_bl "
                + "WHERE bl.statut = 'EMIS' "
                + "GROUP BY bl.id_bl, bl.numero, bl.date_bl, bl.statut, bl.id_commande, "
                + "c.numero, cl.id_client, cl.raison_sociale "
                + "HAVING SUM(x.reste) > 0 "
                + "ORDER BY cl.raison_sociale, bl.date_bl, bl.id_bl";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<BonLivraison> bons = new ArrayList<>();
            while (rs.next()) {
                BonLivraison bon = new BonLivraison();
                bon.setIdBl(rs.getInt("id_bl"));
                bon.setNumero(rs.getString("numero"));
                bon.setDateBl(rs.getDate("date_bl"));
                bon.setStatut(rs.getString("statut"));
                bon.setIdCommande(rs.getInt("id_commande"));
                bon.setCommandeNumero(rs.getString("commande_numero"));
                bon.setClientNom(rs.getString("raison_sociale"));
                bon.setResteAFacturer(rs.getInt("reste"));
                bons.add(bon);
            }
            return bons;
        }
    }

    /**
     * Lignes d'un BL avec la quantite encore facturable.
     */
    public List<LigneFacture> findLignesFacturables(Connection connexion, int idBl) throws SQLException {
        String sql = "SELECT lb.id_ligne_bl, lb.quantite_livree, lc.prix_unitaire_ht, lc.taux_tva, "
                + "p.reference, p.designation, "
                + "ISNULL((SELECT SUM(lf.quantite_facturee) FROM LIGNE_FACTURE lf "
                + "        WHERE lf.id_ligne_bl = lb.id_ligne_bl), 0) AS deja_facturee "
                + "FROM LIGNE_BL lb "
                + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "WHERE lb.id_bl = ? ORDER BY lb.id_ligne_bl";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                List<LigneFacture> lignes = new ArrayList<>();
                while (rs.next()) {
                    int disponible = rs.getInt("quantite_livree") - rs.getInt("deja_facturee");
                    if (disponible <= 0) {
                        continue;
                    }
                    LigneFacture ligne = new LigneFacture();
                    ligne.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    ligne.setQuantiteFacturee(disponible);
                    ligne.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    ligne.setTauxTva(rs.getBigDecimal("taux_tva"));
                    ligne.setReference(rs.getString("reference"));
                    ligne.setDesignation(rs.getString("designation"));
                    lignes.add(ligne);
                }
                return lignes;
            }
        }
    }

    public int insert(Connection connexion, Facture facture) throws SQLException {
        String sql = "INSERT INTO FACTURE (numero, date_facture, montant_ht, montant_tva, montant_ttc, statut, id_client) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, facture.getNumero());
            ps.setDate(2, facture.getDateFacture());
            ps.setBigDecimal(3, facture.getMontantHt());
            ps.setBigDecimal(4, facture.getMontantTva());
            ps.setBigDecimal(5, facture.getMontantTtc());
            ps.setString(6, facture.getStatut());
            ps.setInt(7, facture.getIdClient());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    facture.setIdFacture(cles.getInt(1));
                }
            }
            return facture.getIdFacture();
        }
    }

    public void insertLigne(Connection connexion, LigneFacture ligne) throws SQLException {
        String sql = "INSERT INTO LIGNE_FACTURE (id_facture, id_ligne_bl, quantite_facturee, "
                + "prix_unitaire_ht, taux_tva) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, ligne.getIdFacture());
            ps.setInt(2, ligne.getIdLigneBl());
            ps.setInt(3, ligne.getQuantiteFacturee());
            ps.setBigDecimal(4, ligne.getPrixUnitaireHt());
            ps.setBigDecimal(5, ligne.getTauxTva());
            ps.executeUpdate();
        }
    }

    public void updateTotaux(Connection connexion, Facture facture) throws SQLException {
        String sql = "UPDATE FACTURE SET montant_ht = ?, montant_tva = ?, montant_ttc = ? WHERE id_facture = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setBigDecimal(1, facture.getMontantHt());
            ps.setBigDecimal(2, facture.getMontantTva());
            ps.setBigDecimal(3, facture.getMontantTtc());
            ps.setInt(4, facture.getIdFacture());
            ps.executeUpdate();
        }
    }

    public void updateStatut(Connection connexion, int idFacture, String statut) throws SQLException {
        String sql = "UPDATE FACTURE SET statut = ? WHERE id_facture = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, idFacture);
            ps.executeUpdate();
        }
    }

    /**
     * Verrouille la facture et retourne {montantTtc, montantRegle, statut}.
     */
    public Facture verrouiller(Connection connexion, int idFacture) throws SQLException {
        String sql = "SELECT f.id_facture, f.numero, f.date_facture, f.montant_ht, f.montant_tva, f.montant_ttc, "
                + "f.statut, f.id_client FROM FACTURE f WITH (UPDLOCK, ROWLOCK) WHERE f.id_facture = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Facture facture = new Facture();
                facture.setIdFacture(rs.getInt("id_facture"));
                facture.setNumero(rs.getString("numero"));
                facture.setDateFacture(rs.getDate("date_facture"));
                facture.setMontantHt(rs.getBigDecimal("montant_ht"));
                facture.setMontantTva(rs.getBigDecimal("montant_tva"));
                facture.setMontantTtc(rs.getBigDecimal("montant_ttc"));
                facture.setStatut(rs.getString("statut"));
                facture.setIdClient(rs.getInt("id_client"));
                return facture;
            }
        }
    }

    public Integer findClientDuBl(Connection connexion, int idBl) throws SQLException {
        String sql = "SELECT c.id_client FROM BON_LIVRAISON bl "
                + "JOIN COMMANDE c ON c.id_commande = bl.id_commande WHERE bl.id_bl = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id_client") : null;
            }
        }
    }

    public boolean factureePartiellement(Connection connexion, int idLigneBl) throws SQLException {
        String sql = "SELECT COUNT(*) FROM LIGNE_FACTURE WHERE id_ligne_bl = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idLigneBl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public List<Facture> findByCommande(int idCommande) throws SQLException {
        String sql = "SELECT DISTINCT f.id_facture, f.numero, f.date_facture, f.montant_ht, f.montant_tva, "
                + "f.montant_ttc, f.statut, f.id_client, cl.raison_sociale, "
                + "ISNULL((SELECT SUM(r.montant) FROM REGLEMENT r WHERE r.id_facture = f.id_facture), 0) AS montant_regle "
                + "FROM FACTURE f "
                + "JOIN CLIENT cl ON cl.id_client = f.id_client "
                + "JOIN LIGNE_FACTURE lf ON lf.id_facture = f.id_facture "
                + "JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                + "JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + "WHERE bl.id_commande = ? "
                + "ORDER BY f.date_facture, f.id_facture";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                List<Facture> factures = new ArrayList<>();
                while (rs.next()) {
                    factures.add(mapper(rs));
                }
                return factures;
            }
        }
    }

    public List<Facture> findImpayees(int limite) throws SQLException {
        String sql = "SELECT TOP (?) " + SELECT_BASE.substring("SELECT ".length())
                + " AND f.statut <> 'REGLEE' ORDER BY f.date_facture, f.id_facture";
        try (Connection connexion = DB.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                List<Facture> factures = new ArrayList<>();
                while (rs.next()) {
                    factures.add(mapper(rs));
                }
                return factures;
            }
        }
    }

    private Facture mapper(ResultSet rs) throws SQLException {
        Facture facture = new Facture();
        facture.setIdFacture(rs.getInt("id_facture"));
        facture.setNumero(rs.getString("numero"));
        facture.setDateFacture(rs.getDate("date_facture"));
        facture.setMontantHt(rs.getBigDecimal("montant_ht"));
        facture.setMontantTva(rs.getBigDecimal("montant_tva"));
        facture.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        facture.setStatut(rs.getString("statut"));
        facture.setIdClient(rs.getInt("id_client"));
        facture.setMontantRegle(rs.getBigDecimal("montant_regle"));

        Client client = new Client();
        client.setIdClient(rs.getInt("id_client"));
        client.setRaisonSociale(rs.getString("raison_sociale"));
        facture.setClient(client);
        return facture;
    }
}
