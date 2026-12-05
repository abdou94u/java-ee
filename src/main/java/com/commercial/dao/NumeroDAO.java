package com.commercial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Numerotation sequentielle des documents commerciaux.
 * La table COMPTEUR est mise a jour dans la transaction du document afin que
 * deux documents ne puissent pas recevoir le meme numero.
 */
public class NumeroDAO {

    public String suivant(Connection connexion, String prefixe) throws SQLException {
        int annee = LocalDate.now().getYear();
        String cle = prefixe + "-" + annee;

        String creation = "IF NOT EXISTS (SELECT 1 FROM COMPTEUR WHERE cle = ?) "
                + "INSERT INTO COMPTEUR (cle, valeur) VALUES (?, 0)";
        try (PreparedStatement ps = connexion.prepareStatement(creation)) {
            ps.setString(1, cle);
            ps.setString(2, cle);
            ps.executeUpdate();
        }

        String increment = "UPDATE COMPTEUR SET valeur = valeur + 1 OUTPUT INSERTED.valeur WHERE cle = ?";
        int valeur;
        try (PreparedStatement ps = connexion.prepareStatement(increment)) {
            ps.setString(1, cle);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Compteur introuvable pour " + cle);
                }
                valeur = rs.getInt(1);
            }
        }
        return prefixe + "-" + annee + "-" + String.format("%04d", valeur);
    }
}
