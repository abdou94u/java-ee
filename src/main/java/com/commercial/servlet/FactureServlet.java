package com.commercial.servlet;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.commercial.dao.ClientDAO;
import com.commercial.dao.FactureDAO;
import com.commercial.dao.ReglementDAO;
import com.commercial.model.Facture;
import com.commercial.service.BusinessException;
import com.commercial.service.FacturationService;
import com.commercial.util.Params;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Facturation a partir des quantites livrees.
 */
@WebServlet("/app/factures")
public class FactureServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final FactureDAO factureDAO = new FactureDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ReglementDAO reglementDAO = new ReglementDAO();
    private final FacturationService facturationService = new FacturationService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("form".equals(action)) {
                if (!aLeRole(requete, "ADMIN", "COMPTABLE")) {
                    pageErreur(requete, reponse,
                            "La création d'une facture est réservée aux profils administrateur et comptable.");
                    return;
                }
                requete.setAttribute("bonsFacturables", factureDAO.findBonsFacturables());
                requete.setAttribute("dateAujourdhui", Params.aujourdHui());
                afficher(requete, reponse, "factures/form.jsp");
            } else if ("detail".equals(action)) {
                int id = Params.entier(requete.getParameter("id"), 0);
                Facture facture = factureDAO.findById(id);
                if (facture == null) {
                    pageErreur(requete, reponse, "Facture introuvable.");
                    return;
                }
                requete.setAttribute("facture", facture);
                requete.setAttribute("reglements", reglementDAO.findByFacture(id));
                afficher(requete, reponse, "factures/detail.jsp");
            } else {
                String texte = Params.texte(requete.getParameter("texte"));
                String statut = Params.texte(requete.getParameter("statut"));
                Integer idClient = Params.entierOuNull(requete.getParameter("clientId"));
                requete.setAttribute("factures", factureDAO.findAll(texte, statut, idClient));
                requete.setAttribute("clients", clientDAO.findAll(null, false));
                afficher(requete, reponse, "factures/list.jsp");
            }
        } catch (SQLException e) {
            log("Erreur gestion factures", e);
            pageErreur(requete, reponse, "Erreur lors du chargement des factures : " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (!aLeRole(requete, "ADMIN", "COMPTABLE")) {
            erreur(requete, "Action réservée aux profils administrateur et comptable.");
            rediriger(requete, reponse, "/app/factures");
            return;
        }
        try {
            String[] valeurs = requete.getParameterValues("blId");
            List<Integer> idsBl = new ArrayList<>();
            if (valeurs != null) {
                for (String valeur : valeurs) {
                    Integer id = Params.entierOuNull(valeur);
                    if (id != null) {
                        idsBl.add(id);
                    }
                }
            }
            Date date = Params.date(requete.getParameter("dateFacture"));
            int idFacture = facturationService.creerFacture(idsBl, date);
            succes(requete, "Facture créée à partir des quantités livrées.");
            rediriger(requete, reponse, "/app/factures?action=detail&id=" + idFacture);
        } catch (BusinessException e) {
            erreur(requete, e.getMessage());
            rediriger(requete, reponse, "/app/factures?action=form");
        } catch (SQLException e) {
            log("Erreur creation facture", e);
            erreur(requete, "Erreur base de données : " + e.getMessage());
            rediriger(requete, reponse, "/app/factures?action=form");
        }
    }
}
