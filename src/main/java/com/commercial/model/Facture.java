package com.commercial.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class Facture implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idFacture;
    private String numero;
    private Date dateFacture;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private String statut = Statuts.NON_REGLEE;
    private int idClient;
    private BigDecimal montantRegle = BigDecimal.ZERO;

    private Client client;
    private List<LigneFacture> lignes = new ArrayList<>();
    private List<Reglement> reglements = new ArrayList<>();

    public Facture() {
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Date getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(Date dateFacture) {
        this.dateFacture = dateFacture;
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

    public BigDecimal getMontantRegle() {
        return montantRegle;
    }

    public void setMontantRegle(BigDecimal montantRegle) {
        this.montantRegle = montantRegle;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<LigneFacture> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneFacture> lignes) {
        this.lignes = lignes;
    }

    public List<Reglement> getReglements() {
        return reglements;
    }

    public void setReglements(List<Reglement> reglements) {
        this.reglements = reglements;
    }

    public String getStatutLibelle() {
        return Statuts.libelleFacture(statut);
    }

    public String getStatutCss() {
        return Statuts.cssFacture(statut);
    }

    public BigDecimal getResteAPayer() {
        BigDecimal reste = montantTtc.subtract(montantRegle);
        return reste.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isSoldee() {
        return Statuts.REGLEE.equals(statut);
    }

    public void recalculerTotaux() {
        BigDecimal ht = BigDecimal.ZERO;
        BigDecimal tva = BigDecimal.ZERO;
        for (LigneFacture ligne : lignes) {
            ht = ht.add(ligne.getMontantHt());
            tva = tva.add(ligne.getMontantTva());
        }
        this.montantHt = ht.setScale(2, RoundingMode.HALF_UP);
        this.montantTva = tva.setScale(2, RoundingMode.HALF_UP);
        this.montantTtc = this.montantHt.add(this.montantTva);
    }
}
