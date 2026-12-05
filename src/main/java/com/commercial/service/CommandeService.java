package com.commercial.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;

import com.commercial.dao.BonLivraisonDAO;
import com.commercial.dao.ClientDAO;
import com.commercial.dao.CommandeDAO;
import com.commercial.dao.DB;
import com.commercial.dao.NumeroDAO;
import com.commercial.dao.ProduitDAO;
import com.commercial.model.Client;
import com.commercial.model.Commande;
import com.commercial.model.LigneCommande;
import com.commercial.model.Produit;
import com.commercial.model.Statuts;

/**
 * Regles metier de la gestion des commandes.
 */
public class CommandeService {

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ProduitDAO produitDAO = new ProduitDAO();
    private final BonLivraisonDAO bonLivraisonDAO = new BonLivraisonDAO();
    private final NumeroDAO numeroDAO = new NumeroDAO();

    public int creerBrouillon(int idClient, Date date, int idUtilisateur)
            throws SQLException, BusinessException {
        if (date == null) {
            throw new BusinessException("La date de la commande est obligatoire.");
        }
        Client client = clientDAO.findById(idClient);
        if (client == null) {
            throw new BusinessException("Client introuvable.");
        }
        if (!client.isActif()) {
            throw new BusinessException("Ce client est désactivé : impossible de créer une commande.");
        }

        Commande commande = new Commande();
        commande.setDateCommande(date);
        commande.setStatut(Statuts.BROUILLON);
        commande.setIdClient(idClient);
        commande.setIdUtilisateur(idUtilisateur);

        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                commande.setNumero(numeroDAO.suivant(connexion, "CMD"));
                commandeDAO.insert(connexion, commande);
                connexion.commit();
                return commande.getIdCommande();
            } catch (SQLException | RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }

    public void ajouterLigne(int idCommande, int idProduit, int quantite, BigDecimal prixSaisi)
            throws SQLException, BusinessException {
        if (quantite <= 0) {
            throw new BusinessException("La quantité doit être strictement positive.");
        }
        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                String statut = commandeDAO.verrouillerStatut(connexion, idCommande);
                if (statut == null) {
                    throw new BusinessException("Commande introuvable.");
                }
                if (!Statuts.BROUILLON.equals(statut)) {
                    throw new BusinessException("Seule une commande au statut brouillon peut être modifiée.");
                }
                Produit produit = produitDAO.findById(connexion, idProduit);
                if (produit == null || !produit.isActif()) {
                    throw new BusinessException("Produit introuvable ou inactif.");
                }
                BigDecimal prix = prixSaisi != null ? prixSaisi : produit.getPrixHt();
                if (prix == null || prix.signum() < 0) {
                    throw new BusinessException("Le prix unitaire ne peut pas être négatif.");
                }

                LigneCommande ligne = new LigneCommande();
                ligne.setIdCommande(idCommande);
                ligne.setIdProduit(idProduit);
                ligne.setQuantite(quantite);
                ligne.setPrixUnitaireHt(prix);
                ligne.setTauxTva(produit.getTauxTva());
                commandeDAO.insertLigne(connexion, ligne);

                recalculerTotaux(connexion, idCommande);
                connexion.commit();
            } catch (SQLException | BusinessException | RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }

    public void supprimerLigne(int idCommande, int idLigne) throws SQLException, BusinessException {
        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                String statut = commandeDAO.verrouillerStatut(connexion, idCommande);
                if (!Statuts.BROUILLON.equals(statut)) {
                    throw new BusinessException("Seule une commande au statut brouillon peut être modifiée.");
                }
                commandeDAO.supprimerLigne(connexion, idLigne, idCommande);
                recalculerTotaux(connexion, idCommande);
                connexion.commit();
            } catch (SQLException | BusinessException | RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }

    public void valider(int idCommande) throws SQLException, BusinessException {
        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                String statut = commandeDAO.verrouillerStatut(connexion, idCommande);
                if (statut == null) {
                    throw new BusinessException("Commande introuvable.");
                }
                if (!Statuts.BROUILLON.equals(statut)) {
                    throw new BusinessException("Seule une commande au statut brouillon peut être validée.");
                }

                Commande commande = commandeDAO.findById(connexion, idCommande);
                List<LigneCommande> lignes = commande.getLignes();
                if (lignes.isEmpty()) {
                    throw new BusinessException("Impossible de valider une commande sans ligne.");
                }
                for (LigneCommande ligne : lignes) {
                    if (ligne.getQuantite() <= 0) {
                        throw new BusinessException("Chaque ligne doit avoir une quantité strictement positive.");
                    }
                }
                Client client = clientDAO.findById(connexion, commande.getIdClient());
                if (client == null || !client.isActif()) {
                    throw new BusinessException("Le client de cette commande est introuvable ou désactivé.");
                }

                commande.recalculerTotaux();
                commandeDAO.updateTotaux(connexion, commande);
                commandeDAO.updateStatut(connexion, idCommande, Statuts.VALIDEE);
                connexion.commit();
            } catch (SQLException | BusinessException | RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }

    public void annuler(int idCommande) throws SQLException, BusinessException {
        try (Connection connexion = DB.getConnection()) {
            connexion.setAutoCommit(false);
            try {
                String statut = commandeDAO.verrouillerStatut(connexion, idCommande);
                if (statut == null) {
                    throw new BusinessException("Commande introuvable.");
                }
                if (!Statuts.BROUILLON.equals(statut) && !Statuts.VALIDEE.equals(statut)) {
                    throw new BusinessException("Cette commande ne peut plus être annulée.");
                }
                if (bonLivraisonDAO.compterParCommande(connexion, idCommande) > 0) {
                    throw new BusinessException(
                            "Impossible d'annuler une commande ayant déjà fait l'objet d'une livraison.");
                }
                commandeDAO.updateStatut(connexion, idCommande, Statuts.ANNULEE);
                connexion.commit();
            } catch (SQLException | BusinessException | RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(true);
            }
        }
    }

    private void recalculerTotaux(Connection connexion, int idCommande) throws SQLException {
        Commande commande = commandeDAO.findById(connexion, idCommande);
        commande.recalculerTotaux();
        commandeDAO.updateTotaux(connexion, commande);
    }
}
