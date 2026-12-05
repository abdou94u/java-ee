package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class BonLivraison implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idBl;
    private String numero;
    private Date dateBl;
    private String statut = Statuts.BL_EMIS;
    private int idCommande;
    private Commande commande;
    private List<LigneBL> lignes = new ArrayList<>();

    // Champs de consultation
    private String commandeNumero;
    private String clientNom;
    private int resteAFacturer;
    private boolean facture;

    public BonLivraison() {
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Date getDateBl() {
        return dateBl;
    }

    public void setDateBl(Date dateBl) {
        this.dateBl = dateBl;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public Commande getCommande() {
        return commande;
    }

    public void setCommande(Commande commande) {
        this.commande = commande;
    }

    public List<LigneBL> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneBL> lignes) {
        this.lignes = lignes;
    }

    public String getCommandeNumero() {
        return commandeNumero;
    }

    public void setCommandeNumero(String commandeNumero) {
        this.commandeNumero = commandeNumero;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public int getResteAFacturer() {
        return resteAFacturer;
    }

    public void setResteAFacturer(int resteAFacturer) {
        this.resteAFacturer = resteAFacturer;
    }

    public boolean isFacture() {
        return facture;
    }

    public void setFacture(boolean facture) {
        this.facture = facture;
    }

    public String getStatutLibelle() {
        return Statuts.libelleBl(statut);
    }

    public int getTotalQuantite() {
        int total = 0;
        for (LigneBL ligne : lignes) {
            total += ligne.getQuantiteLivree();
        }
        return total;
    }

    public BigDecimal getTotalHt() {
        BigDecimal total = BigDecimal.ZERO;
        for (LigneBL ligne : lignes) {
            total = total.add(ligne.getMontantHt());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalTva() {
        BigDecimal total = BigDecimal.ZERO;
        for (LigneBL ligne : lignes) {
            total = total.add(ligne.getMontantTva());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalTtc() {
        return getTotalHt().add(getTotalTva());
    }
}
