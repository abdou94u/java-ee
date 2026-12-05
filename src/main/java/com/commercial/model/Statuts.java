package com.commercial.model;

/**
 * Constantes et libelles des statuts des documents commerciaux.
 */
public final class Statuts {

    // Commande
    public static final String BROUILLON = "BROUILLON";
    public static final String VALIDEE = "VALIDEE";
    public static final String PARTIELLEMENT_LIVREE = "PARTIELLEMENT_LIVREE";
    public static final String LIVREE = "LIVREE";
    public static final String ANNULEE = "ANNULEE";

    // Bon de livraison
    public static final String BL_EMIS = "EMIS";

    // Facture
    public static final String NON_REGLEE = "NON_REGLEE";
    public static final String PARTIELLEMENT_REGLEE = "PARTIELLEMENT_REGLEE";
    public static final String REGLEE = "REGLEE";

    private Statuts() {
    }

    public static String libelleCommande(String statut) {
        if (BROUILLON.equals(statut)) return "Brouillon";
        if (VALIDEE.equals(statut)) return "Validee";
        if (PARTIELLEMENT_LIVREE.equals(statut)) return "Partiellement livree";
        if (LIVREE.equals(statut)) return "Livree";
        if (ANNULEE.equals(statut)) return "Annulee";
        return statut == null ? "" : statut;
    }

    public static String cssCommande(String statut) {
        if (BROUILLON.equals(statut)) return "badge badge-gris";
        if (VALIDEE.equals(statut)) return "badge badge-bleu";
        if (PARTIELLEMENT_LIVREE.equals(statut)) return "badge badge-orange";
        if (LIVREE.equals(statut)) return "badge badge-vert";
        if (ANNULEE.equals(statut)) return "badge badge-rouge";
        return "badge";
    }

    public static String libelleFacture(String statut) {
        if (NON_REGLEE.equals(statut)) return "Non reglee";
        if (PARTIELLEMENT_REGLEE.equals(statut)) return "Partiellement reglee";
        if (REGLEE.equals(statut)) return "Reglee";
        return statut == null ? "" : statut;
    }

    public static String cssFacture(String statut) {
        if (NON_REGLEE.equals(statut)) return "badge badge-rouge";
        if (PARTIELLEMENT_REGLEE.equals(statut)) return "badge badge-orange";
        if (REGLEE.equals(statut)) return "badge badge-vert";
        return "badge";
    }

    public static String libelleBl(String statut) {
        if (BL_EMIS.equals(statut)) return "Emis";
        return statut == null ? "" : statut;
    }
}
