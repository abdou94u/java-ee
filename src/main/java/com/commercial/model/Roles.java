package com.commercial.model;

/**
 * Constantes des roles applicatifs.
 */
public final class Roles {

    public static final String ADMIN = "ADMIN";
    public static final String COMMERCIAL = "COMMERCIAL";
    public static final String MAGASINIER = "MAGASINIER";
    public static final String COMPTABLE = "COMPTABLE";

    private Roles() {
    }

    public static String libelle(String role) {
        if (ADMIN.equals(role)) return "Administrateur";
        if (COMMERCIAL.equals(role)) return "Commercial";
        if (MAGASINIER.equals(role)) return "Gestionnaire / magasinier";
        if (COMPTABLE.equals(role)) return "Comptable";
        return role == null ? "" : role;
    }

    public static boolean valide(String role) {
        return ADMIN.equals(role) || COMMERCIAL.equals(role)
                || MAGASINIER.equals(role) || COMPTABLE.equals(role);
    }
}
