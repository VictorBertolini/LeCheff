<%@ page pageEncoding="UTF-8" %>
<%@ page import="com.lecheff.models.Pedido" %>

<%-- Cartão de um pedido. Quem inclui este componente coloca o pedido em request.setAttribute("pedido", ...) --%>
<% Pedido pedido = (Pedido) request.getAttribute("pedido"); %>

<fieldset class="lecheff__fieldset">
    <legend>Pedido Nº <%= pedido.getId() %></legend>
    <a href="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>">
        <img src="arquivos?pasta=cozinhas&arquivo=<%= pedido.getImagemCozinha() %>" class="lecheff__card-img">
    </a>
    <p><b>Cliente:</b> <%= pedido.getNomeCliente() %></p>
    <p><b>Telefone:</b> <%= pedido.getTelefoneCliente() %></p>
    <p><b>Data e hora:</b> <%= pedido.getDataHora() %></p>
    <p><b>Pessoas:</b> <%= pedido.getQntPessoas() %></p>
    <p><b>Endereço:</b> <%= pedido.getEndereco() %></p>
    <p><b>Pratos:</b> <%= pedido.getPratos() %></p>
    <p><b>Observações:</b> <%= pedido.getObservacoes() %></p>
    <p><b>Status:</b> <span class="lecheff__status-<%= pedido.getStatus() %>"><%= pedido.getStatus() %></span></p>
</fieldset>