package com.commercial.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Point unique de creation des connexions JDBC vers Microsoft SQL Server.
 * Les parametres sont lus dans le fichier db.properties du classpath et peuvent
 * etre surcharges par les variables d'environnement DB_URL, DB_USER, DB_PASSWORD.
 */
public final class DB {

    private static final String URL;
    private static final String UTILISATEUR;
    private static final String MOT_DE_PASSE;

    static {
        Properties properties = new Properties();
        try (InputStream in = DB.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Impossible de lire db.properties : " + e.getMessage());
        }

        String driver = valeur(properties, "db.driver", "DB_DRIVER",
                "com.microsoft.sqlserver.jdbc.SQLServerDriver");
        URL = valeur(properties, "db.url", "DB_URL",
                "jdbc:sqlserver://localhost:1433;databaseName=VenteDB;encrypt=true;trustServerCertificate=true");
        UTILISATEUR = valeur(properties, "db.user", "DB_USER", "sa");
        MOT_DE_PASSE = valeur(properties, "db.password", "DB_PASSWORD", "");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Pilote JDBC introuvable : " + driver);
        }
    }

    private DB() {
    }

    private static String valeur(Properties properties, String cle, String variableEnv, String defaut) {
        String surcharge = System.getenv(variableEnv);
        if (surcharge != null && !surcharge.isBlank()) {
            return surcharge;
        }
        String valeur = properties.getProperty(cle);
        return (valeur == null || valeur.isBlank()) ? defaut : valeur;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }

    /**
     * Ferme une connexion sans masquer l'exception eventuelle.
     */
    public static void fermer(Connection connexion) {
        if (connexion != null) {
            try {
                connexion.close();
            } catch (SQLException ignore) {
                // rien a faire
            }
        }
    }
}
