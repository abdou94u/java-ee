package com.commercial.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

import com.commercial.dao.ProduitDAO;
import com.commercial.model.Produit;
import com.commercial.util.Params;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Gestion du catalogue produits et du stock.
 */
@WebServlet("/app/produits")
public class ProduitServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final ProduitDAO produitDAO = new ProduitDAO();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("form".equals(action)) {
                if (!estCommercial(requete)) {
                    pageErreur(requete, reponse,
                            "La création d'un produit est réservée aux profils administrateur et commercial.");
                    return;
                }
                int id = Params.entier(requete.getParameter("id"), 0);
                Produit produit = id > 0 ? produitDAO.findById(id) : new Produit();
                requete.setAttribute("produit", produit == null ? new Produit() : produit);
                afficher(requete, reponse, "produits/form.jsp");
            } else {
                String texte = Params.texte(requete.getParameter("texte"));
                requete.setAttribute("produits", produitDAO.findAll(texte, false));
                afficher(requete, reponse, "produits/list.jsp");
            }
        } catch (SQLException e) {
            log("Erreur gestion produits", e);
            pageErreur(requete, reponse, "Erreur lors du chargement des produits : " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (!estCommercial(requete)) {
            erreur(requete, "Action réservée aux profils administrateur et commercial.");
            rediriger(requete, reponse, "/app/produits");
            return;
        }

        String action = requete.getParameter("action");
        try {
            if ("activer".equals(action) || "desactiver".equals(action)) {
                int id = Params.entier(requete.getParameter("id"), 0);
                produitDAO.setActif(id, "activer".equals(action));
                succes(requete, "Statut du produit mis à jour.");
                rediriger(requete, reponse, "/app/produits");
                return;
            }
            enregistrer(requete, reponse);
        } catch (SQLException e) {
            log("Erreur enregistrement produit", e);
            erreur(requete, "Erreur base de données : " + e.getMessage());
            rediriger(requete, reponse, "/app/produits");
        }
    }

    private void enregistrer(HttpServletRequest requete, HttpServletResponse reponse)
            throws SQLException, ServletException, IOException {
        int id = Params.entier(requete.getParameter("id"), 0);
        Produit produit = id > 0 ? produitDAO.findById(id) : new Produit();
        if (produit == null) {
            produit = new Produit();
        }
        produit.setReference(Params.texte(requete.getParameter("reference")));
        produit.setDesignation(Params.texte(requete.getParameter("designation")));

        BigDecimal prix = Params.decimal(requete.getParameter("prixHt"));
        BigDecimal tva = Params.decimal(requete.getParameter("tauxTva"));
        int stock = Params.entier(requete.getParameter("quantiteStock"), -1);

        produit.setPrixHt(prix == null ? BigDecimal.ZERO : prix);
        produit.setTauxTva(tva == null ? BigDecimal.ZERO : tva);
        produit.setQuantiteStock(Math.max(stock, 0));
        produit.setActif(requete.getParameter("actif") != null);

        String message = valider(produit, prix, tva, stock, id);
        if (message != null) {
            requete.setAttribute("erreur", message);
            requete.setAttribute("produit", produit);
            afficher(requete, reponse, "produits/form.jsp");
            return;
        }

        if (id > 0) {
            produitDAO.update(produit);
            succes(requete, "Produit « " + produit.getDesignation() + " » mis à jour.");
        } else {
            produitDAO.insert(produit);
            succes(requete, "Produit « " + produit.getDesignation() + " » créé.");
        }
        rediriger(requete, reponse, "/app/produits");
    }

    private String valider(Produit produit, BigDecimal prix, BigDecimal tva, int stock, int id)
            throws SQLException {
        if (produit.getReference() == null || produit.getReference().isBlank()) {
            return "La référence du produit est obligatoire.";
        }
        if (produit.getDesignation() == null || produit.getDesignation().isBlank()) {
            return "La désignation du produit est obligatoire.";
        }
        if (prix == null || prix.signum() < 0) {
            return "Le prix unitaire HT doit être un nombre positif ou nul.";
        }
        if (tva == null || tva.signum() < 0 || tva.compareTo(BigDecimal.valueOf(100)) > 0) {
            return "Le taux de TVA doit être compris entre 0 et 100.";
        }
        if (stock < 0) {
            return "La quantité en stock ne peut pas être négative.";
        }
        if (produitDAO.referenceExiste(produit.getReference(), id)) {
            return "Cette référence produit est déjà utilisée.";
        }
        return null;
    }
}
