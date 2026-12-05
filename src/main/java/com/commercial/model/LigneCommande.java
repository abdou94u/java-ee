package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class LigneCommande implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLigne;
    private int idCommande;
    private int idProduit;
    private Produit produit;
    private int quantite;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;
    private int quantiteLivree;

    public LigneCommande() {
    }

    public int getIdLigne() {
        return idLigne;
    }

    public void setIdLigne(int idLigne) {
        this.idLigne = idLigne;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public int getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(int idProduit) {
        this.idProduit = idProduit;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal getPrixUnitaireHt() {
        return prixUnitaireHt;
    }

    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) {
        this.prixUnitaireHt = prixUnitaireHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int quantiteLivree) {
        this.quantiteLivree = quantiteLivree;
    }

    public int getResteALivrer() {
        int reste = quantite - quantiteLivree;
        return Math.max(reste, 0);
    }

    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(BigDecimal.valueOf(quantite)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(tauxTva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }

    public String getReference() {
        return produit == null ? "" : produit.getReference();
    }

    public String getDesignation() {
        return produit == null ? "" : produit.getDesignation();
    }
}
