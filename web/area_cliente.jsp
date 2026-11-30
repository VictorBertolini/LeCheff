<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lecheff.models.Prato" %>
<%@ page import="com.lecheff.models.Pedido" %>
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
    <% List<Prato> pratos = (List<Prato>) request.getAttribute("pratos");

       if (pratos == null)
           pratos = new java.util.ArrayList<>();

       List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");

       if (pedidos == null)
            pedidos = new java.util.ArrayList<>(); %>

    <section id="lecheff__form-section">
        <fieldset class="lecheff__fieldset">
            <legend>Fazer Pedido</legend>
            <form class="lecheff__form" action="pedidos" method="post" enctype="multipart/form-data">
                <label for="dataHora">Data e hora do evento:</label>
                <input type="datetime-local" name="dataHora" id="dataHora" required>

                <label for="qntPessoas">Quantidade de pessoas:</label>
                <input type="number" name="qntPessoas" id="qntPessoas" min="1" placeholder="Informe a quantidade" required>

                <label for="endereco">Endereço:</label>
                <input type="text" name="endereco" id="endereco" placeholder="Rua, número - bairro, cidade" required>

                <label for="observacoes">Observações:</label>
                <input type="text" name="observacoes" id="observacoes" placeholder="Opcional">

                <label for="imagem">Foto da cozinha (PNG ou JPG):</label>
                <input type="file" name="imagem" id="imagem" accept=".png, .jpg, .jpeg" required>

                <label>Pratos:</label>
                <% for (Prato prato : pratos) { %>
                    <label>
                        <input type="checkbox" name="pratos" value="<%= prato.getId() %>">
                        <%= prato.getNome() %> (<%= prato.getCategoria() %>)
                    </label>
                <% } %>

                <button type="submit">Fazer Pedido</button>
            </form>
        </fieldset>
    </section>

    <h2 class="lecheff__h2">Seus Pedidos</h2>
    <section class="lecheff__cards">
        <% for (Pedido pedido : pedidos) { %>
        <fieldset class="lecheff__fieldset">
            <legend>Pedido Nº <%= pedido.getId() %></legend>
            <a href="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>">
                <img src="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>" class="lecheff__card-img">
            </a>
            <p><b>Data e hora:</b> <%= pedido.getDataHora() %></p>
            <p><b>Pessoas:</b> <%= pedido.getQntPessoas() %></p>
            <p><b>Endereço:</b> <%= pedido.getEndereco() %></p>
            <p><b>Pratos:</b> <%= pedido.getPratos() %></p>
            <p><b>Observações:</b> <%= pedido.getObservacoes() %></p>
            <p><b>Status:</b> <%= pedido.getStatus() %></p>
        </fieldset>
        <% } %>
    </section>

    <jsp:include page="/components/footer.jsp" />

</body>
</html>