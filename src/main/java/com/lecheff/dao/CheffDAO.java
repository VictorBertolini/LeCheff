package com.lecheff.dao;

import com.lecheff.models.Cheff;

import java.sql.*;

public class CheffDAO extends BaseDAO {

    public Cheff buscarCheff(String email){
        try (Connection conn = getConnection()) {

            // CONSULTAR
            System.out.println("--- CONSULTANDO CHEFF ---");

            String selectCheff = "SELECT email, senha FROM Cheff WHERE email = ?";
            try (PreparedStatement stmt = conn.prepareStatement(selectCheff)) {
                stmt.setString(1, email);

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return new Cheff(rs.getString("email"), rs.getString("senha"));
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        // não encontrou ou deu erro
        return null;
    }
}