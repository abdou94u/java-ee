package com.commercial.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import com.commercial.dao.BonLivraisonDAO;
import com.commercial.dao.CommandeDAO;
import com.commercial.model.BonLivraison;
import com.commercial.model.Commande;
import com.commercial.model.Statuts;
import com.commercial.service.BusinessException;
import com.commercial.service.LivraisonService;
import com.commercial.util.Params;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Bons de livraison : preparation, livraison partielle, consultation.
 */
@WebServlet("/app/livraisons")
public class LivraisonServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final BonLivraisonDAO bonLivraisonDAO = new BonLivraisonDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final LivraisonService livraisonService = new LivraisonService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("form".equals(action)) {
                preparerFormulaire(requete, reponse);
            } else if ("detail".equals(action)) {
                int id = Params.entier(requete.getParameter("id"), 0);
                BonLivraison bon = bonLivraisonDAO.findById(id);
                if (bon == null) {
                    pageErreur(requete, reponse, "Bon de livraison introuvable.");
                    return;
                }
                requete.setAttribute("bon", bon);
                afficher(requete, reponse, "livraisons/detail.jsp");
            } else {
                requete.setAttribute("bons", bonLivraisonDAO.findAll());
                requete.setAttribute("commandesALivrer", commandeDAO.findALivrer());
                afficher(requete, reponse, "livraisons/list.jsp");
            }
        } catch (SQLException e) {
            log("Erreur gestion livraisons", e);
            pageErreur(requete, reponse, "Erreur lors du chargement des livraisons : " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        int idCommande = Params.entier(requete.getParameter("commandeId"), 0);
        try {
            Map<Integer, Integer> quantites = new LinkedHashMap<>();
            for (String nom : requete.getParameterMap().keySet()) {
                if (nom.startsWith("qte_")) {
                    int idLigne = Params.entier(nom.substring(4), 0);
                    int quantite = Params.entier(requete.getParameter(nom), 0);
                    quantites.put(idLigne, quantite);
                }
            }
            int idBl = livraisonService.creerBonLivraison(
                    idCommande, Params.date(requete.getParameter("dateBl")), quantites);
            succes(requete, "Bon de livraison enregistré et stock mis à jour.");
            rediriger(requete, reponse, "/app/livraisons?action=detail&id=" + idBl);
        } catch (BusinessException e) {
            erreur(requete, e.getMessage());
            rediriger(requete, reponse, "/app/livraisons?action=form&commandeId=" + idCommande);
        } catch (SQLException e) {
            log("Erreur creation livraison", e);
            erreur(requete, "Erreur base de données : " + e.getMessage());
            rediriger(requete, reponse, "/app/livraisons?action=form&commandeId=" + idCommande);
        }
    }

    private void preparerFormulaire(HttpServletRequest requete, HttpServletResponse reponse)
            throws SQLException, ServletException, IOException {
        int idCommande = Params.entier(requete.getParameter("commandeId"), 0);
        requete.setAttribute("dateAujourdhui", Params.aujourdHui());

        if (idCommande <= 0) {
            requete.setAttribute("commandesALivrer", commandeDAO.findALivrer());
            afficher(requete, reponse, "livraisons/form.jsp");
            return;
        }

        Commande commande = commandeDAO.findById(idCommande);
        if (commande == null) {
            pageErreur(requete, reponse, "Commande introuvable.");
            return;
        }
        if (!Statuts.VALIDEE.equals(commande.getStatut())
                && !Statuts.PARTIELLEMENT_LIVREE.equals(commande.getStatut())) {
            erreur(requete, "Cette commande n'est pas en état d'être livrée (statut : "
                    + commande.getStatutLibelle() + ").");
            rediriger(requete, reponse, "/app/livraisons");
            return;
        }
        requete.setAttribute("commande", commande);
        afficher(requete, reponse, "livraisons/form.jsp");
    }
}
