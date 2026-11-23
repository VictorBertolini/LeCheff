<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.io.File" %>
<%@ page import="java.net.URLEncoder" %>

<%
    String contextoAtual = request.getParameter("contexto");
    if (contextoAtual == null || contextoAtual.isEmpty()) {
        contextoAtual = "cliente";
    }
%>

<section class="lecheff__lista-arquivos-section">
    <div class="lecheff__lista-arquivos">
        <h3>Arquivos disponíveis para download (Contexto: <%= contextoAtual.toUpperCase() %>)</h3>
        <ul>
            <%
                String pathUploads = application.getRealPath("uploads" + File.separator + contextoAtual);
                File pasta = (pathUploads != null) ? new File(pathUploads) : null;
                File[] arquivos = (pasta != null && pasta.exists()) ? pasta.listFiles() : null;

                if (arquivos == null || arquivos.length == 0) {
            %>
                <li>Nenhum arquivo enviado neste contexto ainda.</li>
            <%
                } else {
                    for (File arq : arquivos) {
                        if (arq.isFile()) {
            %>
                <li>
                    <span><%= arq.getName() %></span> -
                    <a href="<%= request.getContextPath() %>/arquivos?contexto=<%= contextoAtual %>&arquivo=<%= URLEncoder.encode(arq.getName(), "UTF-8") %>">
                        Baixar PDF/Arquivo
                    </a>
                </li>
            <%
                        }
                    }
                }
            %>
        </ul>
    </div>
</section>
