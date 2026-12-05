package com.commercial.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.commercial.dao.ClientDAO;
import com.commercial.dao.CommandeDAO;
import com.commercial.dao.FactureDAO;
import com.commercial.model.Client;
import com.commercial.model.Commande;
import com.commercial.model.Facture;
import com.commercial.util.Params;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Gestion des clients : liste, recherche, fiche, creation, modification,
 * desactivation et suppression controlee.
 */
@WebServlet("/app/clients")
public class ClientServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final ClientDAO clientDAO = new ClientDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final FactureDAO factureDAO = new FactureDAO();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action");
        try {
            if ("form".equals(action)) {
                preparerFormulaire(requete);
                afficher(requete, reponse, "clients/form.jsp");
            } else if ("detail".equals(action)) {
                afficherDetail(requete, reponse);
            } else {
                String texte = Params.texte(requete.getParameter("texte"));
                requete.setAttribute("clients", clientDAO.findAll(texte, false));
                afficher(requete, reponse, "clients/list.jsp");
            }
        } catch (SQLException e) {
            log("Erreur gestion clients", e);
            pageErreur(requete, reponse, "Erreur lors du chargement des clients : " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String action = requete.getParameter("action") == null ? "save" : requete.getParameter("action");
        try {
            switch (action) {
                case "supprimer":
                    supprimer(requete);
                    break;
                case "activer":
                case "desactiver":
                    basculerActif(requete, "activer".equals(action));
                    break;
                default:
                    enregistrer(requete, reponse);
                    return;
            }
            rediriger(requete, reponse, "/app/clients");
        } catch (SQLException e) {
            log("Erreur enregistrement client", e);
            erreur(requete, "Erreur base de données : " + e.getMessage());
            rediriger(requete, reponse, "/app/clients");
        }
    }

    private void preparerFormulaire(HttpServletRequest requete) throws SQLException {
        int id = Params.entier(requete.getParameter("id"), 0);
        Client client = id > 0 ? clientDAO.findById(id) : new Client();
        if (client == null) {
            client = new Client();
        }
        requete.setAttribute("client", client);
    }

    private void afficherDetail(HttpServletRequest requete, HttpServletResponse reponse)
            throws SQLException, ServletException, IOException {
        int id = Params.entier(requete.getParameter("id"), 0);
        Client client = clientDAO.findById(id);
        if (client == null) {
            pageErreur(requete, reponse, "Client introuvable.");
            return;
        }
        List<Commande> commandes = commandeDAO.findByClient(id);
        List<Facture> factures = factureDAO.findByClient(id);

        BigDecimal totalCommande = BigDecimal.ZERO;
        for (Commande commande : commandes) {
            totalCommande = totalCommande.add(commande.getMontantTtc());
        }
        BigDecimal totalFacture = BigDecimal.ZERO;
        BigDecimal resteAPayer = BigDecimal.ZERO;
        for (Facture facture : factures) {
            totalFacture = totalFacture.add(facture.getMontantTtc());
            resteAPayer = resteAPayer.add(facture.getResteAPayer());
        }

        requete.setAttribute("client", client);
        requete.setAttribute("commandes", commandes);
        requete.setAttribute("factures", factures);
        requete.setAttribute("totalCommande", totalCommande);
        requete.setAttribute("totalFacture", totalFacture);
        requete.setAttribute("resteAPayer", resteAPayer);
        afficher(requete, reponse, "clients/detail.jsp");
    }

    private void enregistrer(HttpServletRequest requete, HttpServletResponse reponse)
            throws SQLException, ServletException, IOException {
        int id = Params.entier(requete.getParameter("id"), 0);
        Client client = id > 0 ? clientDAO.findById(id) : new Client();
        if (client == null) {
            client = new Client();
        }
        client.setRaisonSociale(Params.texte(requete.getParameter("raisonSociale")));
        client.setAdresse(Params.texte(requete.getParameter("adresse")));
        client.setTelephone(Params.texte(requete.getParameter("telephone")));
        client.setEmail(Params.texte(requete.getParameter("email")));
        client.setIdentifiantFiscal(Params.texte(requete.getParameter("identifiantFiscal")));
        client.setActif(requete.getParameter("actif") != null);

        String message = valider(client);
        if (message != null) {
            requete.setAttribute("erreur", message);
            requete.setAttribute("client", client);
            afficher(requete, reponse, "clients/form.jsp");
            return;
        }

        if (id > 0) {
            clientDAO.update(client);
            succes(requete, "Client « " + client.getRaisonSociale() + " » mis à jour.");
        } else {
            clientDAO.insert(client);
            succes(requete, "Client « " + client.getRaisonSociale() + " » créé.");
        }
        rediriger(requete, reponse, "/app/clients");
    }

    private String valider(Client client) {
        if (client.getRaisonSociale() == null || client.getRaisonSociale().isBlank()) {
            return "La raison sociale (ou le nom) est obligatoire.";
        }
        if (client.getRaisonSociale().length() > 150) {
            return "La raison sociale ne peut pas dépasser 150 caractères.";
        }
        if (client.getEmail() != null
                && !client.getEmail().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$")) {
            return "L'adresse e-mail n'est pas valide.";
        }
        return null;
    }

    private void basculerActif(HttpServletRequest requete, boolean actif) throws SQLException {
        int id = Params.entier(requete.getParameter("id"), 0);
        clientDAO.setActif(id, actif);
        succes(requete, actif ? "Client réactivé." : "Client désactivé.");
    }

    private void supprimer(HttpServletRequest requete) throws SQLException {
        int id = Params.entier(requete.getParameter("id"), 0);
        if (clientDAO.supprimer(id)) {
            succes(requete, "Client supprimé.");
        } else {
            clientDAO.setActif(id, false);
            erreur(requete, "Ce client possède un historique commercial : il a été désactivé au lieu d'être supprimé.");
        }
    }
}
