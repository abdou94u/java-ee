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
 * Assistant de premiere installation.
 *
 * Le formulaire n'est accessible que tant qu'aucun compte n'existe dans la base.
 * Il cree le premier compte ADMIN avec un mot de passe hache (PBKDF2). Une fois
 * un compte present, l'assistant est definitivement ferme et redirige vers la
 * page de connexion : il ne peut donc pas servir de porte d'entree permanente.
 */
@WebServlet("/setup")
public class SetupServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_BASE =
            "La base de données n'est pas accessible. Vérifiez db.properties puis exécutez sql/schema.sql.";

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        try {
            if (utilisateurDAO.compter() > 0) {
                rediriger(requete, reponse, "/login");
                return;
            }
            afficher(requete, reponse, "setup.jsp");
        } catch (SQLException e) {
            log("Verification de l'installation impossible", e);
            requete.setAttribute("erreur", MESSAGE_BASE);
            afficher(requete, reponse, "setup.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String nom = Params.texte(requete.getParameter("nom"));
        String prenom = Params.texte(requete.getParameter("prenom"));
        String email = Params.texte(requete.getParameter("email"));
        String motDePasse = requete.getParameter("motDePasse");
        String confirmation = requete.getParameter("confirmation");

        requete.setAttribute("nom", nom);
        requete.setAttribute("prenom", prenom);
        requete.setAttribute("email", email);

        try {
            if (utilisateurDAO.compter() > 0) {
                rediriger(requete, reponse, "/login");
                return;
            }

            String message = valider(nom, prenom, email, motDePasse, confirmation);
            if (message != null) {
                requete.setAttribute("erreur", message);
                afficher(requete, reponse, "setup.jsp");
                return;
            }

            Utilisateur admin = new Utilisateur();
            admin.setNom(nom);
            admin.setPrenom(prenom);
            admin.setEmail(email.toLowerCase());
            admin.setRole(Roles.ADMIN);
            admin.setActif(true);
            admin.setMotDePasse(PasswordUtil.hasher(motDePasse));
            utilisateurDAO.insert(admin);

            rediriger(requete, reponse, "/login?installation=1");
        } catch (SQLException e) {
            log("Creation du compte administrateur impossible", e);
            requete.setAttribute("erreur",
                    "Impossible de créer le compte administrateur. Vérifiez la connexion à la base de données.");
            afficher(requete, reponse, "setup.jsp");
        }
    }

    private String valider(String nom, String prenom, String email,
                           String motDePasse, String confirmation) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            return "Le nom et le prénom sont obligatoires.";
        }
        if (nom.length() > 60 || prenom.length() > 60) {
            return "Le nom et le prénom ne peuvent pas dépasser 60 caractères.";
        }
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$")
                || email.length() > 150) {
            return "Une adresse e-mail valide est obligatoire.";
        }
        if (motDePasse == null || motDePasse.length() < 8) {
            return "Le mot de passe doit contenir au moins 8 caractères.";
        }
        if (!motDePasse.equals(confirmation)) {
            return "Les deux mots de passe ne correspondent pas.";
        }
        return null;
    }
}
