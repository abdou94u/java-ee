package com.commercial.servlet;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import com.commercial.dao.BonLivraisonDAO;
import com.commercial.dao.ClientDAO;
import com.commercial.dao.CommandeDAO;
import com.commercial.dao.FactureDAO;
import com.commercial.dao.ProduitDAO;
import com.commercial.model.Commande;
import com.commercial.service.BusinessException;
import com.commercial.service.CommandeService;
import com.commercial.util.Params;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Gestion des commandes : creation, lignes, validation, annulation, detail.
 */
@WebServlet("/app/commandes")
public class CommandeServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ProduitDAO produitDAO = new ProduitDAO();
    private final BonLivraisonDAO bonLivraisonDAO = new BonLivraisonDAO();
    private final FactureDAO factureDAO = new FactureDAO();
    private final CommandeService commandeService = new CommandeService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("form".equals(action)) {
                if (!estCommercial(requete)) {
                    pageErreur(requete, reponse,
                            "La création d'une commande est réservée aux profils administrateur et commercial.");
                    return;
                }
                preparerFormulaire(requete);
                afficher(requete, reponse, "commandes/form.jsp");
            } else if ("detail".equals(action)) {
                afficherDetail(requete, reponse);
            } else {
                String texte = Params.texte(requete.getParameter("texte"));
                Integer idClient = Params.entierOuNull(requete.getParameter("clientId"));
                String statut = Params.texte(requete.getParameter("statut"));
                Date dateMin = Params.date(requete.getParameter("dateMin"));
                Date dateMax = Params.date(requete.getParameter("dateMax"));

                requete.setAttribute("commandes",
                        commandeDAO.findAll(texte, idClient, statut, dateMin, dateMax));
                requete.setAttribute("clients", clientDAO.findAll(null, false));
                afficher(requete, reponse, "commandes/list.jsp");
            }
        } catch (SQLException e) {
            log("Erreur gestion commandes", e);
            pageErreur(requete, reponse, "Erreur lors du chargement des commandes : " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (!estCommercial(requete)) {
            erreur(requete, "Action réservée aux profils administrateur et commercial.");
            rediriger(requete, reponse, "/app/commandes");
            return;
        }

        String action = requete.getParameter("action") == null ? "" : requete.getParameter("action");
        try {
            switch (action) {
                case "create": {
                    int idClient = Params.entier(requete.getParameter("clientId"), 0);
                    Date date = Params.date(requete.getParameter("dateCommande"));
                    int idCommande = commandeService.creerBrouillon(
                            idClient, date, utilisateur(requete).getIdUtilisateur());
                    succes(requete, "Commande créée au statut brouillon. Ajoutez maintenant ses lignes.");
                    rediriger(requete, reponse, "/app/commandes?action=detail&id=" + idCommande);
                    return;
                }
                case "ajouterLigne": {
                    int idCommande = Params.entier(requete.getParameter("idCommande"), 0);
                    int idProduit = Params.entier(requete.getParameter("produitId"), 0);
                    int quantite = Params.entier(requete.getParameter("quantite"), 0);
                    var prix = Params.decimal(requete.getParameter("prix"));
                    commandeService.ajouterLigne(idCommande, idProduit, quantite, prix);
                    succes(requete, "Ligne ajoutée à la commande.");
                    rediriger(requete, reponse, "/app/commandes?action=detail&id=" + idCommande);
                    return;
                }
                case "supprimerLigne": {
                    int idCommande = Params.entier(requete.getParameter("idCommande"), 0);
                    int idLigne = Params.entier(requete.getParameter("idLigne"), 0);
                    commandeService.supprimerLigne(idCommande, idLigne);
                    succes(requete, "Ligne supprimée.");
                    rediriger(requete, reponse, "/app/commandes?action=detail&id=" + idCommande);
                    return;
                }
                case "valider": {
                    int idCommande = Params.entier(requete.getParameter("id"), 0);
                    commandeService.valider(idCommande);
                    succes(requete, "Commande validée : elle peut maintenant être livrée.");
                    rediriger(requete, reponse, "/app/commandes?action=detail&id=" + idCommande);
                    return;
                }
                case "annuler": {
                    int idCommande = Params.entier(requete.getParameter("id"), 0);
                    commandeService.annuler(idCommande);
                    succes(requete, "Commande annulée.");
                    rediriger(requete, reponse, "/app/commandes?action=detail&id=" + idCommande);
                    return;
                }
                default:
                    rediriger(requete, reponse, "/app/commandes");
            }
        } catch (BusinessException e) {
            erreur(requete, e.getMessage());
            String id = requete.getParameter("id") != null
                    ? requete.getParameter("id") : requete.getParameter("idCommande");
            if ("create".equals(action)) {
                try {
                    preparerFormulaire(requete);
                } catch (SQLException ex) {
                    log("Erreur chargement formulaire commande", ex);
                }
                afficher(requete, reponse, "commandes/form.jsp");
            } else if (id != null) {
                rediriger(requete, reponse, "/app/commandes?action=detail&id=" + id);
            } else {
                rediriger(requete, reponse, "/app/commandes");
            }
        } catch (SQLException e) {
            log("Erreur operation commande", e);
            erreur(requete, "Erreur base de données : " + e.getMessage());
            rediriger(requete, reponse, "/app/commandes");
        }
    }

    private void preparerFormulaire(HttpServletRequest requete) throws SQLException {
        requete.setAttribute("clients", clientDAO.findActifs());
        requete.setAttribute("produits", produitDAO.findActifs());
        requete.setAttribute("dateAujourdhui", Params.aujourdHui());
    }

    private void afficherDetail(HttpServletRequest requete, HttpServletResponse reponse)
            throws SQLException, ServletException, IOException {
        int id = Params.entier(requete.getParameter("id"), 0);
        Commande commande = commandeDAO.findById(id);
        if (commande == null) {
            pageErreur(requete, reponse, "Commande introuvable.");
            return;
        }
        List<com.commercial.model.BonLivraison> bons = bonLivraisonDAO.findByCommande(id);
        requete.setAttribute("commande", commande);
        requete.setAttribute("bons", bons);
        requete.setAttribute("factures", factureDAO.findByCommande(id));
        requete.setAttribute("produits", produitDAO.findActifs());
        afficher(requete, reponse, "commandes/detail.jsp");
    }
}
