package com.lecheff.dao;

import com.lecheff.models.Cliente;
import com.lecheff.models.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO extends BaseDAO {

    // usado para buscar o nome e o telefone do cliente de cada pedido
    private ClienteDAO clienteDAO = new ClienteDAO();

    // CADASTRAR (o status começa como "Pendente" pelo banco)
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

    // LISTAR OS PEDIDOS DE UM CLIENTE (área do cliente)
    public List<Pedido> listarPedidosDoCliente(String email){
        try (Connection conn = getConnection()) {

            String selectPedidos = "SELECT * FROM Pedido WHERE cliente_email = ? ORDER BY data_hora";
            try (PreparedStatement stmt = conn.prepareStatement(selectPedidos)) {
                stmt.setString(1, email);
                return lerPedidos(stmt.executeQuery());
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        return new ArrayList<>();
    }

    public boolean existePedidoNoDia(String dataHora){
        try (Connection conn = getConnection()) {

            // DATE() pega só o dia, ignorando a hora
            String selectDia = "SELECT COUNT(*) FROM Pedido WHERE DATE(data_hora) = DATE(?)";
            try (PreparedStatement stmt = conn.prepareStatement(selectDia)) {
                stmt.setString(1, dataHora);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        return false;
    }

    // LISTAR PELO STATUS (área do cheff: "Pendente" e "Realizado")
    public List<Pedido> listarPedidosPorStatus(String status){
        try (Connection conn = getConnection()) {

            String selectPedidos = "SELECT * FROM Pedido WHERE status = ? ORDER BY data_hora";
            try (PreparedStatement stmt = conn.prepareStatement(selectPedidos)) {
                stmt.setString(1, status);
                return lerPedidos(stmt.executeQuery());
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        return new ArrayList<>();
    }

    // LISTAR OS PRÓXIMOS (área do cheff: confirmados, de hoje em diante, do mais perto para o mais longe)
    public List<Pedido> listarProximosPedidos(){
        try (Connection conn = getConnection()) {

            String selectPedidos = "SELECT * FROM Pedido WHERE status = 'Confirmado' AND data_hora >= CURDATE() ORDER BY data_hora";
            try (PreparedStatement stmt = conn.prepareStatement(selectPedidos)) {
                return lerPedidos(stmt.executeQuery());
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
        return new ArrayList<>();
    }

    // Lê cada linha do resultado, monta o Pedido e completa com os pratos e os dados do cliente
    private List<Pedido> lerPedidos(ResultSet rs) throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();

        while (rs.next()) {
            Pedido pedido = new Pedido(rs.getInt("id"), rs.getString("cliente_email"),
                    rs.getString("endereco"), rs.getInt("qnt_pessoas"), rs.getString("data_hora"),
                    rs.getString("observacoes"), rs.getString("status"), rs.getString("imagem_cozinha"));

            pedido.setPratos(buscarPratosDoPedido(pedido.getId()));

            Cliente cliente = clienteDAO.buscarCliente(pedido.getClienteEmail());
            pedido.setNomeCliente(cliente.getNome());
            pedido.setTelefoneCliente(cliente.getTelefone());

            pedidos.add(pedido);
        }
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