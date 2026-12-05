package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

public class Reglement implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ESPECES = "ESPECES";
    public static final String VIREMENT = "VIREMENT";
    public static final String CHEQUE = "CHEQUE";
    public static final String AUTRE = "AUTRE";

    private int idReglement;
    private Date dateReglement;
    private BigDecimal montant = BigDecimal.ZERO;
    private String modeReglement;
    private String reference;
    private int idFacture;

    // Champs de consultation
    private String factureNumero;
    private String clientNom;

    public Reglement() {
    }

    public int getIdReglement() {
        return idReglement;
    }

    public void setIdReglement(int idReglement) {
        this.idReglement = idReglement;
    }

    public Date getDateReglement() {
        return dateReglement;
    }

    public void setDateReglement(Date dateReglement) {
        this.dateReglement = dateReglement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getModeReglement() {
        return modeReglement;
    }

    public void setModeReglement(String modeReglement) {
        this.modeReglement = modeReglement;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public String getFactureNumero() {
        return factureNumero;
    }

    public void setFactureNumero(String factureNumero) {
        this.factureNumero = factureNumero;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public String getModeLibelle() {
        if (ESPECES.equals(modeReglement)) return "Especes";
        if (VIREMENT.equals(modeReglement)) return "Virement";
        if (CHEQUE.equals(modeReglement)) return "Cheque";
        if (AUTRE.equals(modeReglement)) return "Autre";
        return modeReglement == null ? "" : modeReglement;
    }
}
