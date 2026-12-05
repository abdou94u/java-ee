package com.commercial.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.commercial.dao.FactureDAO;
import com.commercial.dao.ReglementDAO;
import com.commercial.model.Facture;
import com.commercial.model.Statuts;
import com.commercial.service.BusinessException;
import com.commercial.service.ReglementService;
import com.commercial.util.Params;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Enregistrement des reglements.
 */
@WebServlet("/app/reglements")
public class ReglementServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final ReglementDAO reglementDAO = new ReglementDAO();
    private final FactureDAO factureDAO = new FactureDAO();
    private final ReglementService reglementService = new ReglementService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("form".equals(action)) {
                List<Facture> factures = new ArrayList<>();
                for (Facture facture : factureDAO.findAll(null, null, null)) {
                    if (!Statuts.REGLEE.equals(facture.getStatut())) {
                        factures.add(facture);
                    }
                }
                int idFacture = Params.entier(requete.getParameter("factureId"), 0);
                if (idFacture > 0) {
                    requete.setAttribute("factureChoisie", factureDAO.findById(idFacture));
                }
                requete.setAttribute("factures", factures);
                requete.setAttribute("dateAujourdhui", Params.aujourdHui());
                afficher(requete, reponse, "reglements/form.jsp");
            } else {
                requete.setAttribute("reglements", reglementDAO.findAll());
                afficher(requete, reponse, "reglements/list.jsp");
            }
        } catch (SQLException e) {
            log("Erreur gestion reglements", e);
            pageErreur(requete, reponse, "Erreur lors du chargement des règlements : " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        int idFacture = Params.entier(requete.getParameter("factureId"), 0);
        try {
            reglementService.enregistrer(
                    idFacture,
                    Params.date(requete.getParameter("dateReglement")),
                    Params.decimal(requete.getParameter("montant")),
                    Params.texte(requete.getParameter("modeReglement")),
                    Params.texte(requete.getParameter("reference")));
            succes(requete, "Règlement enregistré.");
            rediriger(requete, reponse, "/app/factures?action=detail&id=" + idFacture);
        } catch (BusinessException e) {
            erreur(requete, e.getMessage());
            rediriger(requete, reponse, "/app/reglements?action=form&factureId=" + idFacture);
        } catch (SQLException e) {
            log("Erreur enregistrement reglement", e);
            erreur(requete, "Erreur base de données : " + e.getMessage());
            rediriger(requete, reponse, "/app/reglements?action=form&factureId=" + idFacture);
        }
    }
}
