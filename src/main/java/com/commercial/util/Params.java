package com.commercial.util;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Conversions tolerantes des parametres de requete.
 */
public final class Params {

    private Params() {
    }

    public static String texte(String valeur) {
        if (valeur == null) {
            return null;
        }
        String resultat = valeur.trim();
        return resultat.isEmpty() ? null : resultat;
    }

    public static int entier(String valeur, int defaut) {
        try {
            return Integer.parseInt(valeur.trim());
        } catch (RuntimeException e) {
            return defaut;
        }
    }

    public static Integer entierOuNull(String valeur) {
        try {
            return Integer.valueOf(valeur.trim());
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static BigDecimal decimal(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(valeur.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Date date(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(valeur.trim()));
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return null;
        }
    }

    public static Date aujourdHui() {
        return Date.valueOf(LocalDate.now());
    }
}
