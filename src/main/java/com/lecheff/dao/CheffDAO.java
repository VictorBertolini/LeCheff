package com.lecheff.dao;

import com.lecheff.models.Cheff;

import java.sql.*;

public class CheffDAO extends BaseDAO {

    public boolean inserirCheff(Cheff cheff){
        try (Connection conn = getConnection()) {

            // CADASTRAR
            System.out.println("--- INSERINDO CHEFF ---");

            String insertCheff = "INSERT INTO Cheff (email, senha) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertCheff)) {
                stmt.setString(1, cheff.getEmail());
                stmt.setString(2, cheff.getSenha());
                stmt.execute();
            }
            return true;

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

    public boolean atualizarCheff(Cheff cheff){
        try (Connection conn = getConnection()) {

            // ALTERAR (o email é a chave, então só a senha muda)
            System.out.println("--- ALTERANDO CHEFF ---");

            String updateCheff = "UPDATE Cheff SET senha = ? WHERE email = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateCheff)) {
                stmt.setString(1, cheff.getSenha());
                stmt.setString(2, cheff.getEmail());
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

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

    public boolean removerCheff(String email){
        try (Connection conn = getConnection()) {

            // REMOVER
            System.out.println("--- REMOVENDO CHEFF ---");

            String deleteCheff = "DELETE FROM Cheff WHERE email = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteCheff)) {
                stmt.setString(1, email);
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }
}