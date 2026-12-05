package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Indicateurs affiches sur le tableau de bord.
 */
public class Statistiques implements Serializable {

    private static final long serialVersionUID = 1L;

    private int nombreCommandes;
    private int nombreCommandesALivrer;
    private BigDecimal montantVentes = BigDecimal.ZERO;
    private int nombreFacturesImpayees;
    private BigDecimal montantImpaye = BigDecimal.ZERO;
    private int nombreReglements;
    private BigDecimal montantReglements = BigDecimal.ZERO;
    private int nombreProduitsStockFaible;
    private int nombreClientsActifs;

    public Statistiques() {
    }

    public int getNombreCommandes() {
        return nombreCommandes;
    }

    public void setNombreCommandes(int nombreCommandes) {
        this.nombreCommandes = nombreCommandes;
    }

    public int getNombreCommandesALivrer() {
        return nombreCommandesALivrer;
    }

    public void setNombreCommandesALivrer(int nombreCommandesALivrer) {
        this.nombreCommandesALivrer = nombreCommandesALivrer;
    }

    public BigDecimal getMontantVentes() {
        return montantVentes;
    }

    public void setMontantVentes(BigDecimal montantVentes) {
        this.montantVentes = montantVentes;
    }

    public int getNombreFacturesImpayees() {
        return nombreFacturesImpayees;
    }

    public void setNombreFacturesImpayees(int nombreFacturesImpayees) {
        this.nombreFacturesImpayees = nombreFacturesImpayees;
    }

    public BigDecimal getMontantImpaye() {
        return montantImpaye;
    }

    public void setMontantImpaye(BigDecimal montantImpaye) {
        this.montantImpaye = montantImpaye;
    }

    public int getNombreReglements() {
        return nombreReglements;
    }

    public void setNombreReglements(int nombreReglements) {
        this.nombreReglements = nombreReglements;
    }

    public BigDecimal getMontantReglements() {
        return montantReglements;
    }

    public void setMontantReglements(BigDecimal montantReglements) {
        this.montantReglements = montantReglements;
    }

    public int getNombreProduitsStockFaible() {
        return nombreProduitsStockFaible;
    }

    public void setNombreProduitsStockFaible(int nombreProduitsStockFaible) {
        this.nombreProduitsStockFaible = nombreProduitsStockFaible;
    }

    public int getNombreClientsActifs() {
        return nombreClientsActifs;
    }

    public void setNombreClientsActifs(int nombreClientsActifs) {
        this.nombreClientsActifs = nombreClientsActifs;
    }
}
