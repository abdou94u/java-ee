package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class LigneBL implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLigneBl;
    private int idBl;
    private int idLigneCommande;
    private LigneCommande ligneCommande;
    private int quantiteLivree;
    private int quantiteFacturee;

    public LigneBL() {
    }

    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int idLigneBl) {
        this.idLigneBl = idLigneBl;
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public int getIdLigneCommande() {
        return idLigneCommande;
    }

    public void setIdLigneCommande(int idLigneCommande) {
        this.idLigneCommande = idLigneCommande;
    }

    public LigneCommande getLigneCommande() {
        return ligneCommande;
    }

    public void setLigneCommande(LigneCommande ligneCommande) {
        this.ligneCommande = ligneCommande;
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int quantiteLivree) {
        this.quantiteLivree = quantiteLivree;
    }

    public int getQuantiteFacturee() {
        return quantiteFacturee;
    }

    public void setQuantiteFacturee(int quantiteFacturee) {
        this.quantiteFacturee = quantiteFacturee;
    }

    public int getResteAFacturer() {
        return Math.max(quantiteLivree - quantiteFacturee, 0);
    }

    public String getReference() {
        return ligneCommande == null ? "" : ligneCommande.getReference();
    }

    public String getDesignation() {
        return ligneCommande == null ? "" : ligneCommande.getDesignation();
    }

    public BigDecimal getPrixUnitaireHt() {
        return ligneCommande == null ? BigDecimal.ZERO : ligneCommande.getPrixUnitaireHt();
    }

    public BigDecimal getTauxTva() {
        return ligneCommande == null ? BigDecimal.ZERO : ligneCommande.getTauxTva();
    }

    public BigDecimal getMontantHt() {
        return getPrixUnitaireHt().multiply(BigDecimal.valueOf(quantiteLivree))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(getTauxTva())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }
}
