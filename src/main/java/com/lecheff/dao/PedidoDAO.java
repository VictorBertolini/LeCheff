package com.lecheff.dao;

import com.lecheff.models.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO extends BaseDAO {

    // LISTAR TODOS (usado na área do cheff)
    public List<Pedido> listarPedidos(){
        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conn = getConnection()) {
            System.out.println("--- LISTANDO PEDIDOS ---");

            String selectPedidos = "SELECT * FROM Pedido ORDER BY data_hora";
            try (PreparedStatement stmt = conn.prepareStatement(selectPedidos)) {
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Pedido pedido = new Pedido(rs.getInt("id"), rs.getString("cliente_email"),
                            rs.getString("endereco"), rs.getInt("qnt_pessoas"), rs.getString("data_hora"),
                            rs.getString("observacoes"), rs.getString("status"), rs.getString("imagem_cozinha"));

                    pedido.setPratos(buscarPratosDoPedido(pedido.getId()));
                    pedidos.add(pedido);
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        // se der erro, volta a lista vazia
        return pedidos;
    }

    // Devolve os nomes dos pratos de um pedido, separados por vírgula (ex.: "Risoto, Pudim")
    public String buscarPratosDoPedido(int pedidoId){
        String pratos = "";

        try (Connection conn = getConnection()) {

            // PedidoPrato só guarda o id do prato, então juntamos com Prato para pegar o nome
            String selectPratos = "SELECT Prato.nome FROM PedidoPrato " +
                    "JOIN Prato ON Prato.id = PedidoPrato.prato_id " +
                    "WHERE PedidoPrato.pedido_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(selectPratos)) {
                stmt.setInt(1, pedidoId);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    if (!pratos.isEmpty()) pratos += ", ";
                    pratos += rs.getString("nome");
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        return pratos;
    }

    // ALTERAR STATUS (usado pelo cheff)
    public boolean atualizarStatus(int id, String status){
        try (Connection conn = getConnection()) {
            System.out.println("--- ALTERANDO STATUS DO PEDIDO ---");

            String updateStatus = "UPDATE Pedido SET status = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateStatus)) {
                stmt.setString(1, status);
                stmt.setInt(2, id);
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }
}