<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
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

    <h1 id="lecheff__h1">Consulta de Prato</h1>

    <%-- prato que o PratoServlet encontrou (null se não existe) --%>
    <% Prato prato = (Prato) request.getAttribute("prato"); %>

    <% if (prato == null) { %>
        <p class="lecheff__vazio">Prato não encontrado.</p>
    <% } else { %>
        <section class="lecheff__cards">
            <fieldset class="lecheff__fieldset">
                <legend>Prato Nº <%= prato.getId() %></legend>
                <a href="arquivos?pasta=pratos&arquivo=<%= prato.getImagem() %>">
                    <img src="arquivos?pasta=pratos&arquivo=<%= prato.getImagem() %>" class="lecheff__card-img">
                </a>
                <p><b>Nome:</b> <%= prato.getNome() %></p>
                <p><b>Descrição:</b> <%= prato.getDescricao() %></p>
                <p><b>Categoria:</b> <%= prato.getCategoria() %></p>
            </fieldset>
        </section>
    <% } %>

    <section class="lecheff__section">
        <a href="gerenciar_pratos" class="lecheff__button">Voltar para os Pratos</a>
    </section>

    <jsp:include page="/components/footer.jsp" />

</body>
</html>