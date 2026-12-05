package com.commercial.servlet;

import java.io.IOException;

import com.commercial.model.Roles;
import com.commercial.model.Utilisateur;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Fonctions communes aux Servlets de l'application.
 */
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected Utilisateur utilisateur(HttpServletRequest requete) {
        HttpSession session = requete.getSession(false);
        return session == null ? null : (Utilisateur) session.getAttribute("utilisateur");
    }

    protected void afficher(HttpServletRequest requete, HttpServletResponse reponse, String vue)
            throws ServletException, IOException {
        requete.getRequestDispatcher("/WEB-INF/views/" + vue).forward(requete, reponse);
    }

    protected void succes(HttpServletRequest requete, String message) {
        requete.getSession().setAttribute("succes", message);
    }

    protected void erreur(HttpServletRequest requete, String message) {
        requete.getSession().setAttribute("erreur", message);
    }

    protected void rediriger(HttpServletRequest requete, HttpServletResponse reponse, String chemin)
            throws IOException {
        reponse.sendRedirect(requete.getContextPath() + chemin);
    }

    protected boolean estAdmin(HttpServletRequest requete) {
        Utilisateur u = utilisateur(requete);
        return u != null && Roles.ADMIN.equals(u.getRole());
    }

    protected boolean estCommercial(HttpServletRequest requete) {
        Utilisateur u = utilisateur(requete);
        return u != null && (Roles.ADMIN.equals(u.getRole()) || Roles.COMMERCIAL.equals(u.getRole()));
    }

    /**
     * Verifie qu'un utilisateur possede l'un des roles attendus.
     */
    protected boolean aLeRole(HttpServletRequest requete, String... roles) {
        Utilisateur u = utilisateur(requete);
        if (u == null) {
            return false;
        }
        for (String role : roles) {
            if (role.equals(u.getRole())) {
                return true;
            }
        }
        return false;
    }

    protected void pageErreur(HttpServletRequest requete, HttpServletResponse reponse, String message)
            throws ServletException, IOException {
        requete.setAttribute("messageErreur", message);
        afficher(requete, reponse, "error/erreur.jsp");
    }
}
