<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lecheff.models.Prato" %>

<%-- Só o cheff logado pode ver esta página --%>
<% if (!"cheff".equals(session.getAttribute("tipo"))) {
       response.sendRedirect("login.jsp");
       return;
   } %>

<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="css/style.css">
    <title>Le Cheff</title>
</head>
<body>

    <jsp:include page="/components/header.jsp" />

    <h1 id="lecheff__h1">Gerenciar Pratos</h1>

    <%-- lista que o GerenciarPratosServlet mandou (se abriram a JSP direto, fica vazia) --%>
    <% List<Prato> pratos = (List<Prato>) request.getAttribute("pratos");
       if (pratos == null) pratos = new java.util.ArrayList<>(); %>

    <section class="lecheff__section">
        <a href="area_cheff" class="lecheff__button">Voltar para os Pedidos</a>
    </section>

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
    <% if (pratos.isEmpty()) { %>
        <p class="lecheff__vazio">Nenhum prato cadastrado.</p>
    <% } %>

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