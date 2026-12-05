package com.commercial.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.commercial.dao.CommandeDAO;
import com.commercial.dao.DashboardDAO;
import com.commercial.dao.FactureDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Tableau de bord : indicateurs et derniers documents.
 */
@WebServlet("/app/dashboard")
public class DashboardServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final FactureDAO factureDAO = new FactureDAO();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        try {
            requete.setAttribute("stats", dashboardDAO.charger());
            requete.setAttribute("dernieresCommandes", commandeDAO.findDernieres(6));
            requete.setAttribute("facturesImpayees", factureDAO.findImpayees(6));
            afficher(requete, reponse, "dashboard.jsp");
        } catch (SQLException e) {
            log("Erreur tableau de bord", e);
            pageErreur(requete, reponse, "Impossible de charger les indicateurs : " + e.getMessage());
        }
    }
}
