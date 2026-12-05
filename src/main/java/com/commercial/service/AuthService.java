package com.commercial.service;

import java.sql.SQLException;

import com.commercial.dao.UtilisateurDAO;
import com.commercial.model.Utilisateur;
import com.commercial.util.PasswordUtil;

/**
 * Authentification des utilisateurs.
 */
public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public Utilisateur connecter(String email, String motDePasse) throws SQLException, BusinessException {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            throw new BusinessException("L'adresse e-mail et le mot de passe sont obligatoires.");
        }
        Utilisateur utilisateur = utilisateurDAO.findByEmail(email.trim().toLowerCase());
        if (utilisateur == null || !PasswordUtil.verifier(motDePasse, utilisateur.getMotDePasse())) {
            throw new BusinessException("Adresse e-mail ou mot de passe incorrect.");
        }
        if (!utilisateur.isActif()) {
            throw new BusinessException("Ce compte a été désactivé. Contactez l'administrateur.");
        }
        return utilisateur;
    }
}
