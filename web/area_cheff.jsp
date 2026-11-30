<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lecheff.models.Pedido" %>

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

    <h1 id="lecheff__h1">Ambiente do Cheff</h1>

    <%-- listas que o AreaCheffServlet mandou (se abriram a JSP direto, ficam vazias) --%>
    <% List<Pedido> proximos = (List<Pedido>) request.getAttribute("proximos");
       if (proximos == null) proximos = new java.util.ArrayList<>();
       List<Pedido> pendentes = (List<Pedido>) request.getAttribute("pendentes");
       if (pendentes == null) pendentes = new java.util.ArrayList<>();
       List<Pedido> realizados = (List<Pedido>) request.getAttribute("realizados");
       if (realizados == null) realizados = new java.util.ArrayList<>(); %>

    <section class="lecheff__section">
        <a href="gerenciar_pratos" class="lecheff__button">Gerenciar Pratos</a>
    </section>

    <section id="lecheff__form-section">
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

    <h2 class="lecheff__h2">Próximos Pedidos</h2>
    <section class="lecheff__cards">
        <% for (Pedido pedido : proximos) {
               request.setAttribute("pedido", pedido); %>
            <jsp:include page="/components/cartao_pedido.jsp" />
        <% } %>
    </section>
    <% if (proximos.isEmpty()) { %>
        <p class="lecheff__vazio">Nenhum pedido confirmado para os próximos dias.</p>
    <% } %>

    <h2 class="lecheff__h2">Pendentes</h2>
    <section class="lecheff__cards">
        <% for (Pedido pedido : pendentes) {
               request.setAttribute("pedido", pedido); %>
            <jsp:include page="/components/cartao_pedido.jsp" />
        <% } %>
    </section>
    <% if (pendentes.isEmpty()) { %>
        <p class="lecheff__vazio">Nenhum pedido aguardando confirmação.</p>
    <% } %>

    <h2 class="lecheff__h2">Realizados</h2>
    <section class="lecheff__cards">
        <% for (Pedido pedido : realizados) {
               request.setAttribute("pedido", pedido); %>
            <jsp:include page="/components/cartao_pedido.jsp" />
        <% } %>
    </section>
    <% if (realizados.isEmpty()) { %>
        <p class="lecheff__vazio">Nenhum pedido realizado ainda.</p>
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