package com.lecheff.dao;

import com.lecheff.models.Prato;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PratoDAO extends BaseDAO {

    public boolean inserirPrato(Prato prato){
        try (Connection conn = getConnection()) {

            // CADASTRAR
            System.out.println("--- INSERINDO PRATO ---");

            String insertPrato = "INSERT INTO Prato (nome, descricao, categoria, imagem) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertPrato)) {
                stmt.setString(1, prato.getNome());
                stmt.setString(2, prato.getDescricao());
                stmt.setString(3, prato.getCategoria());
                stmt.setString(4, prato.getImagem());
                stmt.execute();
            }
            return true;

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

    // ALTERAR (a imagem não muda)
    public boolean atualizarPrato(Prato prato){
        try (Connection conn = getConnection()) {

            System.out.println("--- ALTERANDO PRATO ---");

            String updatePrato = "UPDATE Prato SET nome = ?, descricao = ?, categoria = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updatePrato)) {
                stmt.setString(1, prato.getNome());
                stmt.setString(2, prato.getDescricao());
                stmt.setString(3, prato.getCategoria());
                stmt.setInt(4, prato.getId());
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

    public Prato buscarPrato(int id){
        try (Connection conn = getConnection()) {

            // CONSULTAR UM
            System.out.println("--- CONSULTANDO PRATO ---");

            String selectPrato = "SELECT id, nome, descricao, categoria, imagem FROM Prato WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(selectPrato)) {
                stmt.setInt(1, id);

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return new Prato(rs.getInt("id"), rs.getString("nome"), rs.getString("descricao"),
                            rs.getString("categoria"), rs.getString("imagem"));
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        // não encontrou ou deu erro
        return null;
    }

    // CONSULTAR TODOS (usado na área do cheff e, depois, na tela de pedido)
    public List<Prato> listarPratos(){
        List<Prato> pratos = new ArrayList<>();

        try (Connection conn = getConnection()) {
            System.out.println("--- LISTANDO PRATOS ---");

            String selectPratos = "SELECT id, nome, descricao, categoria, imagem FROM Prato ORDER BY categoria, nome";
            try (PreparedStatement stmt = conn.prepareStatement(selectPratos)) {
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    pratos.add(new Prato(rs.getInt("id"), rs.getString("nome"), rs.getString("descricao"),
                            rs.getString("categoria"), rs.getString("imagem")));
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        // se der erro, volta a lista vazia
        return pratos;
    }

    // REMOVER UM (sai também dos pedidos pelo ON DELETE CASCADE)
    public boolean removerPrato(int id){
        try (Connection conn = getConnection()) {

            System.out.println("--- REMOVENDO PRATO ---");

            String deletePrato = "DELETE FROM Prato WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deletePrato)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

    // REMOVER TODOS
    public boolean removerTodosPratos(){
        try (Connection conn = getConnection()) {

            System.out.println("--- REMOVENDO TODOS OS PRATOS ---");

            String deletePratos = "DELETE FROM Prato";
            try (PreparedStatement stmt = conn.prepareStatement(deletePratos)) {
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }
}