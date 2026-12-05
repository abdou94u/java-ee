package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Produit implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idProduit;
    private String reference = "";
    private String designation = "";
    private BigDecimal prixHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = new BigDecimal("20.00");
    private int quantiteStock;
    private boolean actif = true;

    public Produit() {
    }

    public int getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(int idProduit) {
        this.idProduit = idProduit;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference == null ? "" : reference;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation == null ? "" : designation;
    }

    public BigDecimal getPrixHt() {
        return prixHt;
    }

    public void setPrixHt(BigDecimal prixHt) {
        this.prixHt = prixHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public boolean isStockFaible() {
        return quantiteStock <= 5;
    }
}
