<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lecheff.models.Pedido" %>
<%@ page import="com.lecheff.models.Prato" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="css/style.css">
    <title>Le Cheff</title>
</head>
<body>

    <jsp:include page="/components/header.jsp" />

    <h1 id="lecheff__h1">Ambiente do Cliente</h1>

    <%-- listas que o AreaClienteServlet mandou (se abriram a JSP direto, ficam vazias) --%>
    <% List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");
       if (pedidos == null) pedidos = new java.util.ArrayList<>();
       List<Prato> pratos = (List<Prato>) request.getAttribute("pratos");
       if (pratos == null) pratos = new java.util.ArrayList<>(); %>

    <h2>Fazer Pedido</h2>
    <form id="cadastroPedido" action="pedidos" method="post" enctype="multipart/form-data" style="background-color: darkgrey; border: 2px solid black">
        <label for="dataHora">Data e hora do evento:</label>
        <input type="datetime-local" name="dataHora" id="dataHora" required>
        <br>
        <label for="qntPessoas">Quantidade de pessoas:</label>
        <input type="number" name="qntPessoas" id="qntPessoas" min="1" placeholder="Informe a quantidade" required>
        <br>
        <label for="endereco">Endereço:</label>
        <input type="text" name="endereco" id="endereco" placeholder="Rua, número - bairro, cidade" required>
        <br>
        <label for="observacoes">Observações:</label>
        <input type="text" name="observacoes" id="observacoes" placeholder="Opcional">
        <br>
        <label for="imagem">Foto da cozinha (PNG ou JPG):</label>
        <input type="file" name="imagem" id="imagem" accept=".png, .jpg, .jpeg" required>
        <br>
        <p>Pratos:</p>
        <% for (Prato prato : pratos) { %>
            <label>
                <input type="checkbox" name="pratos" value="<%= prato.getId() %>">
                <%= prato.getNome() %> (<%= prato.getCategoria() %>)
            </label>
            <br>
        <% } %>
        <button type="submit">Fazer Pedido</button>
    </form>

    <h2>Consulta de Pedido</h2>
    <form id="consultaPedido" action="pedidos" method="get" style="background-color: darkgrey; border: 2px solid black">
        <label for="consultaId">Nº do pedido:</label>
        <input type="number" name="id" id="consultaId" placeholder="Informe o número" required>
        <br>
        <button type="submit">Consultar Pedido</button>
    </form>

    <h2>Altera Pedido</h2>
    <form id="alteraPedido" action="pedidos" onsubmit="enviar('PUT', this); return false;" style="background-color: darkgrey; border: 2px solid black">
        <label for="alteraId">Nº do pedido:</label>
        <input type="number" name="id" id="alteraId" placeholder="Informe o número" required>
        <br>
        <label for="alteraDataHora">Data e hora do evento:</label>
        <input type="datetime-local" name="dataHora" id="alteraDataHora" required>
        <br>
        <label for="alteraQntPessoas">Quantidade de pessoas:</label>
        <input type="number" name="qntPessoas" id="alteraQntPessoas" min="1" placeholder="Informe a quantidade" required>
        <br>
        <label for="alteraEndereco">Endereço:</label>
        <input type="text" name="endereco" id="alteraEndereco" placeholder="Rua, número - bairro, cidade" required>
        <br>
        <label for="alteraObservacoes">Observações:</label>
        <input type="text" name="observacoes" id="alteraObservacoes" placeholder="Opcional">
        <br>
        <button type="submit">Alterar Pedido</button>
    </form>

    <h2>Remove Pedido</h2>
    <form id="removePedido" action="pedidos" onsubmit="enviar('DELETE', this); return false;" style="background-color: darkgrey; border: 2px solid black">
        <label for="removeId">Nº do pedido:</label>
        <input type="number" name="id" id="removeId" placeholder="Informe o número" required>
        <br>
        <button type="submit">Remover Pedido</button>
    </form>

    <h2>Seus Pedidos</h2>
    <table class="lecheff__tabela">
        <tr>
            <th>Nº</th>
            <th>Data e hora</th>
            <th>Pessoas</th>
            <th>Endereço</th>
            <th>Pratos</th>
            <th>Observações</th>
            <th>Cozinha</th>
            <th>Status</th>
        </tr>

        <% for (Pedido pedido : pedidos) { %>
        <tr>
            <td><%= pedido.getId() %></td>
            <td><%= pedido.getDataHora() %></td>
            <td><%= pedido.getQntPessoas() %></td>
            <td><%= pedido.getEndereco() %></td>
            <td><%= pedido.getPratos() %></td>
            <td><%= pedido.getObservacoes() %></td>
            <td>
                <a href="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>">
                    <img src="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>" width="100">
                </a>
            </td>
            <td><%= pedido.getStatus() %></td>
        </tr>
        <% } %>
    </table>

    <jsp:include page="/components/footer.jsp" />

    <script>
        // Forms HTML só enviam GET e POST, então PUT e DELETE são enviados com fetch
        function enviar(metodo, form) {
            const params = new URLSearchParams(new FormData(form));
            fetch(form.action + '?' + params, {method: metodo})
                .then(resposta => resposta.text())
                .then(html => {
                    document.open();
                    document.write(html);
                    document.close();
                });
        }
    </script>
</body>
</html>