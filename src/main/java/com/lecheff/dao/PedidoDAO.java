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

    // CADASTRAR (o status começa como "Pendente")
    public boolean inserirPedido(Pedido pedido){
        try (Connection conn = getConnection()) {
            System.out.println("--- INSERINDO PEDIDO ---");

            String insertPedido = "INSERT INTO Pedido (cliente_email, endereco, qnt_pessoas, data_hora, observacoes, imagem_cozinha) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertPedido)) {
                stmt.setString(1, pedido.getClienteEmail());
                stmt.setString(2, pedido.getEndereco());
                stmt.setInt(3, pedido.getQntPessoas());
                stmt.setString(4, pedido.getDataHora());
                stmt.setString(5, pedido.getObservacoes());
                stmt.setString(6, pedido.getImagemCozinha());
                stmt.execute();
            }
            return true;

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

    // Devolve o id do último pedido cadastrado (usado logo depois do inserirPedido para ligar os pratos)
    public int buscarUltimoId(){
        try (Connection conn = getConnection()) {

            String selectUltimo = "SELECT MAX(id) FROM Pedido";
            try (PreparedStatement stmt = conn.prepareStatement(selectUltimo)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        return 0;
    }

    // Liga um prato a um pedido (uma linha na tabela PedidoPrato)
    public boolean adicionarPratoAoPedido(int pedidoId, int pratoId){
        try (Connection conn = getConnection()) {

            String insertPedidoPrato = "INSERT INTO PedidoPrato (pedido_id, prato_id) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertPedidoPrato)) {
                stmt.setInt(1, pedidoId);
                stmt.setInt(2, pratoId);
                stmt.execute();
            }
            return true;

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

    // CONSULTAR UM
    public Pedido buscarPedido(int id){
        try (Connection conn = getConnection()) {
            System.out.println("--- CONSULTANDO PEDIDO ---");

            String selectPedido = "SELECT * FROM Pedido WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(selectPedido)) {
                stmt.setInt(1, id);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    Pedido pedido = new Pedido(rs.getInt("id"), rs.getString("cliente_email"),
                            rs.getString("endereco"), rs.getInt("qnt_pessoas"), rs.getString("data_hora"),
                            rs.getString("observacoes"), rs.getString("status"), rs.getString("imagem_cozinha"));

                    pedido.setPratos(buscarPratosDoPedido(pedido.getId()));
                    return pedido;
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        // não encontrou ou deu erro
        return null;
    }

    // LISTAR OS PEDIDOS DE UM CLIENTE (usado na área do cliente)
    public List<Pedido> listarPedidosDoCliente(String email){
        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conn = getConnection()) {
            System.out.println("--- LISTANDO PEDIDOS DO CLIENTE ---");

            String selectPedidos = "SELECT * FROM Pedido WHERE cliente_email = ? ORDER BY data_hora";
            try (PreparedStatement stmt = conn.prepareStatement(selectPedidos)) {
                stmt.setString(1, email);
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
        return pedidos;
    }

    // ALTERAR (endereço, pessoas, data e observações; foto e pratos não mudam)
    public boolean atualizarPedido(Pedido pedido){
        try (Connection conn = getConnection()) {
            System.out.println("--- ALTERANDO PEDIDO ---");

            String updatePedido = "UPDATE Pedido SET endereco = ?, qnt_pessoas = ?, data_hora = ?, observacoes = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updatePedido)) {
                stmt.setString(1, pedido.getEndereco());
                stmt.setInt(2, pedido.getQntPessoas());
                stmt.setString(3, pedido.getDataHora());
                stmt.setString(4, pedido.getObservacoes());
                stmt.setInt(5, pedido.getId());
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }

    // REMOVER (os pratos do pedido saem juntos pelo ON DELETE CASCADE)
    public boolean removerPedido(int id){
        try (Connection conn = getConnection()) {
            System.out.println("--- REMOVENDO PEDIDO ---");

            String deletePedido = "DELETE FROM Pedido WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deletePedido)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            mostrarErro(e);
            return false;
        }
    }
}