package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class Commande implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idCommande;
    private String numero;
    private Date dateCommande;
    private String statut = Statuts.BROUILLON;
    private int idClient;
    private int idUtilisateur;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;

    private Client client;
    private Utilisateur utilisateur;
    private List<LigneCommande> lignes = new ArrayList<>();

    public Commande() {
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Date getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(Date dateCommande) {
        this.dateCommande = dateCommande;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public BigDecimal getMontantHt() {
        return montantHt;
    }

    public void setMontantHt(BigDecimal montantHt) {
        this.montantHt = montantHt;
    }

    public BigDecimal getMontantTva() {
        return montantTva;
    }

    public void setMontantTva(BigDecimal montantTva) {
        this.montantTva = montantTva;
    }

    public BigDecimal getMontantTtc() {
        return montantTtc;
    }

    public void setMontantTtc(BigDecimal montantTtc) {
        this.montantTtc = montantTtc;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommande> lignes) {
        this.lignes = lignes;
    }

    public String getStatutLibelle() {
        return Statuts.libelleCommande(statut);
    }

    public String getStatutCss() {
        return Statuts.cssCommande(statut);
    }

    public boolean isModifiable() {
        return Statuts.BROUILLON.equals(statut);
    }

    /** Recalcule HT, TVA et TTC a partir des lignes (arrondi commercial a 2 decimales). */
    public void recalculerTotaux() {
        BigDecimal ht = BigDecimal.ZERO;
        BigDecimal tva = BigDecimal.ZERO;
        for (LigneCommande ligne : lignes) {
            ht = ht.add(ligne.getMontantHt());
            tva = tva.add(ligne.getMontantTva());
        }
        this.montantHt = ht.setScale(2, RoundingMode.HALF_UP);
        this.montantTva = tva.setScale(2, RoundingMode.HALF_UP);
        this.montantTtc = this.montantHt.add(this.montantTva);
    }

    public int getNombreLignes() {
        return lignes == null ? 0 : lignes.size();
    }
}
