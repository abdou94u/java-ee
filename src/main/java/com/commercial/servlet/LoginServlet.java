package com.commercial.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.commercial.dao.UtilisateurDAO;
import com.commercial.model.Utilisateur;
import com.commercial.service.AuthService;
import com.commercial.service.BusinessException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Authentification (doGet : formulaire, doPost : verification des identifiants).
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthService();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (utilisateur(requete) != null) {
            rediriger(requete, reponse, "/app/dashboard");
            return;
        }
        try {
            // Base vide : on guide vers l'assistant de premiere installation.
            if (utilisateurDAO.compter() == 0) {
                rediriger(requete, reponse, "/setup");
                return;
            }
        } catch (SQLException e) {
            log("Verification de l'installation impossible", e);
            requete.setAttribute("erreur",
                    "Impossible de contacter la base de données. Vérifiez la configuration JDBC.");
        }
        afficher(requete, reponse, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String email = requete.getParameter("email");
        String motDePasse = requete.getParameter("motDePasse");
        requete.setAttribute("email", email);

        try {
            Utilisateur utilisateur = authService.connecter(email, motDePasse);

            HttpSession ancienne = requete.getSession(false);
            if (ancienne != null) {
                ancienne.invalidate();
            }
            HttpSession session = requete.getSession(true);
            session.setAttribute("utilisateur", utilisateur);
            session.setMaxInactiveInterval(30 * 60);

            rediriger(requete, reponse, "/app/dashboard");
        } catch (BusinessException e) {
            requete.setAttribute("erreur", e.getMessage());
            afficher(requete, reponse, "login.jsp");
        } catch (SQLException e) {
            log("Erreur d'authentification", e);
            requete.setAttribute("erreur",
                    "Impossible de contacter la base de données. Vérifiez la configuration JDBC.");
            afficher(requete, reponse, "login.jsp");
        }
    }
}
