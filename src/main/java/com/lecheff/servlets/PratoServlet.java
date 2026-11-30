package com.lecheff.servlets;

import com.lecheff.beans.UploadBeanSeguro;
import com.lecheff.dao.PratoDAO;
import com.lecheff.models.Prato;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;

@WebServlet("/pratos")
@MultipartConfig   // permite receber a imagem do formulário de cadastro
public class PratoServlet extends HttpServlet {

    private PratoDAO pratoDAO;

    // CICLO DE VIDA 1 - init(): roda uma única vez, quando o Tomcat cria o servlet
    @Override
    public void init() throws ServletException {
        super.init();
        pratoDAO = new PratoDAO();
        System.out.println("PratoServlet: init() - servlet iniciado");
    }

    // CICLO DE VIDA 2 - service(): roda a cada requisição e encaminha para doGet, doPost, doPut ou doDelete
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        System.out.println("PratoServlet: service() - requisição " + req.getMethod());
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    // CADASTRAR (primeiro salva a imagem, depois grava o prato com o nome dela)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mensagem;

        UploadBeanSeguro upl = new UploadBeanSeguro();
        upl.setSubpasta("pratos");

        if (upl.doFilePost(req, getServletContext())) {
            Prato prato = new Prato(req.getParameter("nomePrato"), req.getParameter("descricaoPrato"),
                    req.getParameter("categoriaPrato"), upl.getNomeSalvo());

            if (pratoDAO.inserirPrato(prato)) mensagem = "Prato Cadastrado!";
            else mensagem = "Erro ao cadastrar o prato.";
        } else {
            mensagem = upl.getErro();
        }

        enviarPagina(resp, "Cadastro de Prato", "  <h1>" + mensagem + "</h1>\n");
    }

    // CONSULTAR UM
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String corpo;
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Prato prato = pratoDAO.buscarPrato(id);

            if (prato != null) {
                String linkImagem = "arquivos?pasta=pratos&arquivo=" + URLEncoder.encode(prato.getImagem(), "UTF-8");
                corpo = "  <h1>Prato encontrado</h1>\n" +
                        "  <p>Id: " + prato.getId() + "</p>\n" +
                        "  <p>Nome: " + prato.getNome() + "</p>\n" +
                        "  <p>Descrição: " + prato.getDescricao() + "</p>\n" +
                        "  <p>Categoria: " + prato.getCategoria() + "</p>\n" +
                        "  <a href=\"" + linkImagem + "\"><img src=\"" + linkImagem + "\" width=\"200\"></a>\n" +
                        "  <p>(clique na imagem para baixar)</p>\n";
            } else {
                corpo = "  <h1>Prato não encontrado.</h1>\n";
            }
        } catch (NumberFormatException e) {
            corpo = "  <h1>Id inválido.</h1>\n";
        }

        enviarPagina(resp, "Consulta de Prato", corpo);
    }

    // ALTERAR (a imagem não muda)
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mensagem;
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Prato prato = new Prato(id, req.getParameter("nomePrato"), req.getParameter("descricaoPrato"),
                    req.getParameter("categoriaPrato"), null);

            if (pratoDAO.atualizarPrato(prato)) mensagem = "Prato Alterado!";
            else mensagem = "Prato não encontrado.";

        } catch (NumberFormatException e) {
            mensagem = "Id inválido.";
        }

        enviarPagina(resp, "Alteração de Prato", "  <h1>" + mensagem + "</h1>\n");
    }

    // REMOVER UM ou TODOS (o formulário "remover todos" manda acao=todos)
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mensagem;

        if ("todos".equals(req.getParameter("acao"))) {
            if (pratoDAO.removerTodosPratos()) mensagem = "Todos os pratos foram removidos!";
            else mensagem = "Não havia pratos para remover.";
        } else {
            try {
                int id = Integer.parseInt(req.getParameter("id"));

                if (pratoDAO.removerPrato(id)) mensagem = "Prato Removido!";
                else mensagem = "Prato não encontrado.";

            } catch (NumberFormatException e) {
                mensagem = "Id inválido.";
            }
        }

        enviarPagina(resp, "Remoção de Prato", "  <h1>" + mensagem + "</h1>\n");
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
                        "  <a href=\"area_cheff\">Voltar</a>\n" +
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
        pratoDAO = null;
        System.out.println("PratoServlet: destroy() - servlet finalizado");
        super.destroy();
    }
}