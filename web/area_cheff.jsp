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

    <h1 id="lecheff__h1">Ambiente do Cheff</h1>

    <%-- listas que o AreaCheffServlet mandou (se abriram a JSP direto, ficam vazias) --%>
    <% List<Prato> pratos = (List<Prato>) request.getAttribute("pratos");
       if (pratos == null) pratos = new java.util.ArrayList<>();
       List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");
       if (pedidos == null) pedidos = new java.util.ArrayList<>(); %>

    <section id="lecheff__form-section">

        <fieldset class="lecheff__fieldset">
            <legend>Cadastrar Prato</legend>
            <form class="lecheff__form" action="pratos" method="post" enctype="multipart/form-data">
                <label for="nomePrato">Nome:</label>
                <input type="text" name="nomePrato" id="nomePrato" placeholder="Informe o nome" required>

                <label for="descricaoPrato">Descrição:</label>
                <input type="text" name="descricaoPrato" id="descricaoPrato" placeholder="Descreva o prato" required>

                <label for="categoriaPrato">Categoria:</label>
                <select name="categoriaPrato" id="categoriaPrato">
                    <option value="entrada">Entrada</option>
                    <option value="principal">Prato Principal</option>
                    <option value="sobremesa">Sobremesa</option>
                </select>

                <label for="imagem">Imagem (PNG ou JPG):</label>
                <input type="file" name="imagem" id="imagem" accept=".png, .jpg, .jpeg" required>

                <button type="submit">Cadastrar</button>
            </form>
        </fieldset>

        <fieldset class="lecheff__fieldset">
            <legend>Consultar Prato</legend>
            <form class="lecheff__form" action="pratos" method="get">
                <label for="consultaId">Id:</label>
                <input type="number" name="id" id="consultaId" placeholder="Informe o id" required>

                <button type="submit">Consultar</button>
            </form>
        </fieldset>

        <fieldset class="lecheff__fieldset">
            <legend>Alterar Prato</legend>
            <form class="lecheff__form" action="pratos" onsubmit="enviar('PUT', this); return false;">
                <label for="alteraId">Id:</label>
                <input type="number" name="id" id="alteraId" placeholder="Informe o id" required>

                <label for="alteraNomePrato">Nome:</label>
                <input type="text" name="nomePrato" id="alteraNomePrato" placeholder="Informe o nome" required>

                <label for="alteraDescricaoPrato">Descrição:</label>
                <input type="text" name="descricaoPrato" id="alteraDescricaoPrato" placeholder="Descreva o prato" required>

                <label for="alteraCategoriaPrato">Categoria:</label>
                <select name="categoriaPrato" id="alteraCategoriaPrato">
                    <option value="entrada">Entrada</option>
                    <option value="principal">Prato Principal</option>
                    <option value="sobremesa">Sobremesa</option>
                </select>

                <button type="submit">Alterar</button>
            </form>
        </fieldset>

        <fieldset class="lecheff__fieldset">
            <legend>Remover Prato</legend>
            <form class="lecheff__form" action="pratos" onsubmit="enviar('DELETE', this); return false;">
                <label for="removeId">Id:</label>
                <input type="number" name="id" id="removeId" placeholder="Informe o id" required>

                <button type="submit">Remover</button>
            </form>

            <form class="lecheff__form" action="pratos" onsubmit="if (confirm('Remover TODOS os pratos?')) enviar('DELETE', this); return false;">
                <input type="hidden" name="acao" value="todos">
                <button type="submit">Remover Todos os Pratos</button>
            </form>
        </fieldset>

        <fieldset class="lecheff__fieldset">
            <legend>Alterar Status do Pedido</legend>
            <form class="lecheff__form" action="pedidos" onsubmit="enviar('PUT', this); return false;">
                <label for="statusId">Nº do pedido:</label>
                <input type="number" name="id" id="statusId" placeholder="Informe o número" required>

                <label for="novoStatus">Novo status:</label>
                <select name="status" id="novoStatus">
                    <option value="Pendente">Pendente</option>
                    <option value="Confirmado">Confirmado</option>
                    <option value="Realizado">Realizado</option>
                </select>

                <button type="submit">Alterar Status</button>
            </form>
        </fieldset>

    </section>

    <h2 class="lecheff__h2">Todos os Pratos</h2>

    <section class="lecheff__cards">
        <% for (Prato prato : pratos) { %>
        <fieldset class="lecheff__fieldset">
            <legend>Prato Nº <%= prato.getId() %></legend>
            <a href="arquivos?pasta=pratos&arquivo=<%= prato.getImagem() %>">
                <img src="arquivos?pasta=pratos&arquivo=<%= prato.getImagem() %>" class="lecheff__card-img">
            </a>
            <p><b>Nome:</b> <%= prato.getNome() %></p>
            <p><b>Descrição:</b> <%= prato.getDescricao() %></p>
            <p><b>Categoria:</b> <%= prato.getCategoria() %></p>
        </fieldset>
        <% } %>
    </section>

    <h2 class="lecheff__h2">Pedidos dos Clientes</h2>
    <section class="lecheff__cards">
        <% for (Pedido pedido : pedidos) { %>
        <fieldset class="lecheff__fieldset">
            <legend>Pedido Nº <%= pedido.getId() %></legend>
            <a href="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>">
                <img src="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>" class="lecheff__card-img">
            </a>
            <p><b>Cliente:</b> <%= pedido.getClienteEmail() %></p>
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