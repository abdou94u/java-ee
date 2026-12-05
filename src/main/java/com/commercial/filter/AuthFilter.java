package com.commercial.filter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.commercial.model.Roles;
import com.commercial.model.Utilisateur;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Controle d'acces : impose une session connectee et verifie les droits
 * du profil sur chaque module de l'application.
 */
@WebFilter(urlPatterns = "/app/*")
public class AuthFilter implements Filter {

    private static final Map<String, Set<String>> DROITS = new LinkedHashMap<>();

    static {
        DROITS.put("/app/dashboard", Set.of(Roles.ADMIN, Roles.COMMERCIAL,
                Roles.MAGASINIER, Roles.COMPTABLE));
        DROITS.put("/app/utilisateurs", Set.of(Roles.ADMIN));
        DROITS.put("/app/clients", Set.of(Roles.ADMIN, Roles.COMMERCIAL));
        DROITS.put("/app/produits", Set.of(Roles.ADMIN, Roles.COMMERCIAL, Roles.MAGASINIER));
        DROITS.put("/app/commandes", Set.of(Roles.ADMIN, Roles.COMMERCIAL, Roles.MAGASINIER));
        DROITS.put("/app/livraisons", Set.of(Roles.ADMIN, Roles.MAGASINIER));
        // Le commercial peut consulter les factures d'un client depuis sa fiche (lecture seule).
        DROITS.put("/app/factures", Set.of(Roles.ADMIN, Roles.COMPTABLE, Roles.COMMERCIAL));
        DROITS.put("/app/reglements", Set.of(Roles.ADMIN, Roles.COMPTABLE));
    }

    @Override
    public void doFilter(ServletRequest demande, ServletResponse reponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest requete = (HttpServletRequest) demande;
        HttpServletResponse reponseHttp = (HttpServletResponse) reponse;

        HttpSession session = requete.getSession(false);
        Utilisateur utilisateur = session == null ? null : (Utilisateur) session.getAttribute("utilisateur");

        if (utilisateur == null) {
            reponseHttp.sendRedirect(requete.getContextPath() + "/login?expire=1");
            return;
        }

        String chemin = requete.getServletPath();
        boolean moduleConnu = false;

        for (Map.Entry<String, Set<String>> droit : DROITS.entrySet()) {
            if (chemin.equals(droit.getKey()) || chemin.startsWith(droit.getKey() + "/")) {
                moduleConnu = true;
                if (!droit.getValue().contains(utilisateur.getRole())) {
                    refuser(requete, reponseHttp, "Votre profil ("
                            + Roles.libelle(utilisateur.getRole())
                            + ") ne permet pas d'accéder à ce module.");
                    return;
                }
                break;
            }
        }

        // Politique par defaut : tout chemin /app/* non declare est refuse.
        if (!moduleConnu) {
            refuser(requete, reponseHttp, "Ce module n'existe pas ou n'est pas accessible.");
            return;
        }

        reponseHttp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        chain.doFilter(demande, reponse);
    }

    private void refuser(HttpServletRequest requete, HttpServletResponse reponse, String message)
            throws ServletException, IOException {
        requete.setAttribute("accesRefuse", message);
        reponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
        requete.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(requete, reponse);
    }
}
