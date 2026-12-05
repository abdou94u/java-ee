package com.commercial.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.commercial.dao.UtilisateurDAO;
import com.commercial.model.Roles;
import com.commercial.model.Utilisateur;
import com.commercial.util.Params;
import com.commercial.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Administration des comptes utilisateurs (reservee au profil ADMIN).
 */
@WebServlet("/app/utilisateurs")
public class UtilisateurServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("form".equals(action)) {
                int id = Params.entier(requete.getParameter("id"), 0);
                Utilisateur u = id > 0 ? utilisateurDAO.findById(id) : new Utilisateur();
                requete.setAttribute("compte", u == null ? new Utilisateur() : u);
                afficher(requete, reponse, "utilisateurs/form.jsp");
            } else {
                requete.setAttribute("comptes", utilisateurDAO.findAll());
                afficher(requete, reponse, "utilisateurs/list.jsp");
            }
        } catch (SQLException e) {
            log("Erreur gestion utilisateurs", e);
            pageErreur(requete, reponse, "Erreur lors du chargement des comptes : " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("activer".equals(action) || "desactiver".equals(action)) {
                basculer(requete, "activer".equals(action));
                rediriger(requete, reponse, "/app/utilisateurs");
                return;
            }
            enregistrer(requete, reponse);
        } catch (SQLException e) {
            log("Erreur enregistrement utilisateur", e);
            erreur(requete, "Erreur base de données : " + e.getMessage());
            rediriger(requete, reponse, "/app/utilisateurs");
        }
    }

    private void enregistrer(HttpServletRequest requete, HttpServletResponse reponse)
            throws SQLException, ServletException, IOException {
        int id = Params.entier(requete.getParameter("id"), 0);
        Utilisateur compte = id > 0 ? utilisateurDAO.findById(id) : new Utilisateur();
        if (compte == null) {
            compte = new Utilisateur();
        }
        compte.setNom(Params.texte(requete.getParameter("nom")));
        compte.setPrenom(Params.texte(requete.getParameter("prenom")));
        String email = Params.texte(requete.getParameter("email"));
        compte.setEmail(email == null ? null : email.toLowerCase());
        compte.setRole(Params.texte(requete.getParameter("role")));
        compte.setActif(requete.getParameter("actif") != null);

        String motDePasse = requete.getParameter("motDePasse");
        String message = valider(compte, id, motDePasse, requete);
        if (message != null) {
            requete.setAttribute("erreur", message);
            requete.setAttribute("compte", compte);
            afficher(requete, reponse, "utilisateurs/form.jsp");
            return;
        }

        if (id > 0) {
            utilisateurDAO.update(compte);
            if (motDePasse != null && !motDePasse.isBlank()) {
                utilisateurDAO.updateMotDePasse(id, PasswordUtil.hasher(motDePasse));
            }
            succes(requete, "Compte mis à jour.");
        } else {
            compte.setMotDePasse(PasswordUtil.hasher(motDePasse));
            utilisateurDAO.insert(compte);
            succes(requete, "Compte créé.");
        }
        rediriger(requete, reponse, "/app/utilisateurs");
    }

    private String valider(Utilisateur compte, int id, String motDePasse, HttpServletRequest requete)
            throws SQLException {
        if (compte.getNom() == null || compte.getNom().isBlank()
                || compte.getPrenom() == null || compte.getPrenom().isBlank()) {
            return "Le nom et le prénom sont obligatoires.";
        }
        if (compte.getEmail() == null
                || !compte.getEmail().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$")) {
            return "Une adresse e-mail valide est obligatoire.";
        }
        if (!Roles.valide(compte.getRole())) {
            return "Le rôle sélectionné est invalide.";
        }
        if (id == 0 && (motDePasse == null || motDePasse.trim().length() < 8)) {
            return "Le mot de passe doit contenir au moins 8 caractères.";
        }
        if (motDePasse != null && !motDePasse.isBlank() && motDePasse.trim().length() < 8) {
            return "Le mot de passe doit contenir au moins 8 caractères.";
        }
        if (utilisateurDAO.emailExiste(compte.getEmail(), id)) {
            return "Cette adresse e-mail est déjà utilisée par un autre compte.";
        }
        Utilisateur connecte = utilisateur(requete);
        if (id > 0 && connecte != null && connecte.getIdUtilisateur() == id) {
            if (!compte.isActif()) {
                return "Vous ne pouvez pas désactiver votre propre compte.";
            }
            if (!compte.getRole().equals(connecte.getRole())) {
                return "Vous ne pouvez pas modifier votre propre rôle.";
            }
        }
        return null;
    }

    private void basculer(HttpServletRequest requete, boolean actif) throws SQLException {
        int id = Params.entier(requete.getParameter("id"), 0);
        if (!actif && utilisateur(requete) != null && utilisateur(requete).getIdUtilisateur() == id) {
            erreur(requete, "Vous ne pouvez pas désactiver votre propre compte.");
            return;
        }
        utilisateurDAO.setActif(id, actif);
        succes(requete, actif ? "Compte réactivé." : "Compte désactivé.");
    }
}
