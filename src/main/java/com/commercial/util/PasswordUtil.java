package com.commercial.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hachage des mots de passe avec PBKDF2-HMAC-SHA256 et sel aleatoire.
 * Format stocke : pbkdf2$iterations$selBase64$empreinteBase64
 */
public final class PasswordUtil {

    private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120000;
    private static final int LONGUEUR_CLE = 256;
    private static final int TAILLE_SEL = 16;
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hasher(String motDePasse) {
        byte[] sel = new byte[TAILLE_SEL];
        ALEATOIRE.nextBytes(sel);
        byte[] empreinte = calculer(motDePasse, sel, ITERATIONS);
        Base64.Encoder encodeur = Base64.getEncoder();
        return "pbkdf2$" + ITERATIONS + "$" + encodeur.encodeToString(sel)
                + "$" + encodeur.encodeToString(empreinte);
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null) {
            return false;
        }
        String[] parties = stocke.split("\\$");
        if (parties.length != 4 || !"pbkdf2".equals(parties[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parties[1]);
            byte[] sel = Base64.getDecoder().decode(parties[2]);
            byte[] attendu = Base64.getDecoder().decode(parties[3]);
            byte[] calcule = calculer(motDePasse, sel, iterations);
            return MessageDigest.isEqual(attendu, calcule);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] calculer(String motDePasse, byte[] sel, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, iterations, LONGUEUR_CLE);
        try {
            return SecretKeyFactory.getInstance(ALGORITHME).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algorithme de hachage indisponible", e);
        } finally {
            spec.clearPassword();
        }
    }

    /**
     * Utilitaire de generation manuelle d'un hash (utile pour alimenter le script SQL).
     */
    public static void main(String[] args) {
        if (args.length == 1) {
            System.out.println(hasher(args[0]));
        } else {
            System.out.println("Usage : java com.commercial.util.PasswordUtil <motDePasse>");
        }
    }
}
