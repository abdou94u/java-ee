package com.commercial.model;

import java.io.Serializable;

/**
 * JavaBean servant a transporter les criteres de recherche entre les Servlets
 * et les JSP. Ses proprietes sont volontairement de type String afin de pouvoir
 * etre alimentees avec jsp:setProperty property="*".
 */
public class Recherche implements Serializable {

    private static final long serialVersionUID = 1L;

    private String texte = "";
    private String statut = "";
    private String clientId = "";
    private String dateMin = "";
    private String dateMax = "";
    private String mode = "";

    public Recherche() {
    }

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte == null ? "" : texte;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut == null ? "" : statut;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId == null ? "" : clientId;
    }

    public String getDateMin() {
        return dateMin;
    }

    public void setDateMin(String dateMin) {
        this.dateMin = dateMin == null ? "" : dateMin;
    }

    public String getDateMax() {
        return dateMax;
    }

    public void setDateMax(String dateMax) {
        this.dateMax = dateMax == null ? "" : dateMax;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode == null ? "" : mode;
    }
}
