package com.lecheff.servlets;

import com.lecheff.dao.CheffDAO;
import com.lecheff.models.Cheff;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/cheffs")
public class CheffServlet extends HttpServlet {

    private CheffDAO cheffDAO;

    // CICLO DE VIDA 1 - init(): roda uma única vez, quando o Tomcat cria o servlet
    @Override
    public void init() throws ServletException {
        super.init();
        cheffDAO = new CheffDAO();
        System.out.println("CheffServlet: init() - servlet iniciado");
    }

    // CICLO DE VIDA 2 - service(): roda a cada requisição e encaminha para doGet, doPost, doPut ou doDelete
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        System.out.println("CheffServlet: service() - requisição " + req.getMethod());
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    // CADASTRAR
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Cheff cheff = new Cheff(req.getParameter("email"), req.getParameter("senha"));

        String mensagem;
        if (cheffDAO.inserirCheff(cheff)) mensagem = "Cheff Cadastrado!";
        else mensagem = "Erro ao cadastrar o cheff.";

        enviarPagina(resp, "Cadastro de Cheff", "  <h1>" + mensagem + "</h1>\n");
    }

    // CONSULTAR
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Cheff cheff = cheffDAO.buscarCheff(req.getParameter("email"));

        String corpo;
        if (cheff != null) {
            corpo = "  <h1>Cheff encontrado</h1>\n" +
                    "  <p>Email: " + cheff.getEmail() + "</p>\n" +
                    "  <p>Senha: " + cheff.getSenha() + "</p>\n";
        } else {
            corpo = "  <h1>Cheff não encontrado.</h1>\n";
        }

        enviarPagina(resp, "Consulta de Cheff", corpo);
    }

    // ALTERAR
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Cheff cheff = new Cheff(req.getParameter("email"), req.getParameter("senha"));

        String mensagem;
        if (cheffDAO.atualizarCheff(cheff)) mensagem = "Cheff Alterado!";
        else mensagem = "Cheff não encontrado.";

        enviarPagina(resp, "Alteração de Cheff", "  <h1>" + mensagem + "</h1>\n");
    }

    // REMOVER
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mensagem;
        if (cheffDAO.removerCheff(req.getParameter("email"))) mensagem = "Cheff Removido!";
        else mensagem = "Cheff não encontrado.";

        enviarPagina(resp, "Remoção de Cheff", "  <h1>" + mensagem + "</h1>\n");
    }

    // Monta a página de resposta (igual nos 4 métodos, só muda título e corpo)
    private void enviarPagina(HttpServletResponse resp, String titulo, String corpo) throws IOException {
        String html =
                "<html>\n" +
                        "<head>\n" +
                        "  <meta charset=\"UTF-8\">\n" +
                        "  <title>" + titulo + "</title>\n" +
                        "</head>\n" +
                        "<body>\n" +
                        corpo +
                        "  <a href=\"index.jsp\">Voltar</a>\n" +
                        "</body>\n" +
                        "</html>";

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.print(html);
        out.close();
    }

    // CICLO DE VIDA 3 - destroy(): roda uma única vez, quando o Tomcat desliga ou recarrega a aplicação
    @Override
    public void destroy() {
        cheffDAO = null;
        System.out.println("CheffServlet: destroy() - servlet finalizado");
        super.destroy();
    }
}