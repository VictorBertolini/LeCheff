package com.lecheff.servlets;

import com.lecheff.beans.UploadBeanSeguro;
import com.lecheff.dao.PedidoDAO;
import com.lecheff.models.Pedido;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/pedidos")
@MultipartConfig   // permite receber a foto da cozinha
public class PedidoServlet extends HttpServlet {

    private PedidoDAO pedidoDAO;

    // CICLO DE VIDA 1 - init(): roda uma única vez, quando o Tomcat cria o servlet
    @Override
    public void init() throws ServletException {
        super.init();
        pedidoDAO = new PedidoDAO();
        System.out.println("PedidoServlet: init() - servlet iniciado");
    }

    // CICLO DE VIDA 2 - service(): roda a cada requisição e encaminha para doGet, doPost, doPut ou doDelete
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        System.out.println("PedidoServlet: service() - requisição " + req.getMethod());
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    // CADASTRAR
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mensagem;

        // o pedido é de quem está logado
        String email = (String) req.getSession().getAttribute("email");

        // 1º - salva a foto da cozinha
        UploadBeanSeguro upl = new UploadBeanSeguro();
        upl.setSubpasta("cozinhas");

        if (email == null) {
            mensagem = "Faça login novamente.";
        } else if (!upl.doFilePost(req, getServletContext())) {
            mensagem = upl.getErro();
        } else {
            // 2º - grava o pedido
            // o campo de data manda "2026-12-20T19:30"; o banco espera "2026-12-20 19:30"
            String dataHora = req.getParameter("dataHora").replace("T", " ");

            Pedido pedido = new Pedido(0, email, req.getParameter("endereco"),
                    Integer.parseInt(req.getParameter("qntPessoas")), dataHora,
                    req.getParameter("observacoes"), "Pendente", upl.getNomeSalvo());

            if (pedidoDAO.inserirPedido(pedido)) {
                // 3º - liga cada prato marcado ao pedido que acabou de ser criado
                int pedidoId = pedidoDAO.buscarUltimoId();
                String[] pratosMarcados = req.getParameterValues("pratos");

                if (pratosMarcados != null) {
                    for (String pratoId : pratosMarcados) {
                        pedidoDAO.adicionarPratoAoPedido(pedidoId, Integer.parseInt(pratoId));
                    }
                }
                mensagem = "Pedido Realizado! Nº " + pedidoId;
            } else {
                mensagem = "Erro ao realizar o pedido.";
            }
        }

        enviarPagina(resp, "Cadastro de Pedido", "  <h1>" + mensagem + "</h1>\n");
    }

    // CONSULTAR UM
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        Pedido pedido = pedidoDAO.buscarPedido(id);

        String corpo;
        if (pedido != null) {
            String linkCozinha = "arquivos?pasta=cozinhas&arquivo=" + pedido.getImagemCozinha();
            corpo = "  <h1>Pedido encontrado</h1>\n" +
                    "  <p>Nº: " + pedido.getId() + "</p>\n" +
                    "  <p>Data e hora: " + pedido.getDataHora() + "</p>\n" +
                    "  <p>Pessoas: " + pedido.getQntPessoas() + "</p>\n" +
                    "  <p>Endereço: " + pedido.getEndereco() + "</p>\n" +
                    "  <p>Pratos: " + pedido.getPratos() + "</p>\n" +
                    "  <p>Observações: " + pedido.getObservacoes() + "</p>\n" +
                    "  <p>Status: " + pedido.getStatus() + "</p>\n" +
                    "  <a href=\"" + linkCozinha + "\"><img src=\"" + linkCozinha + "\" width=\"200\"></a>\n";
        } else {
            corpo = "  <h1>Pedido não encontrado.</h1>\n";
        }

        enviarPagina(resp, "Consulta de Pedido", corpo);
    }

    // ALTERAR
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String dataHora = req.getParameter("dataHora").replace("T", " ");

        Pedido pedido = new Pedido(Integer.parseInt(req.getParameter("id")), null, req.getParameter("endereco"),
                Integer.parseInt(req.getParameter("qntPessoas")), dataHora,
                req.getParameter("observacoes"), null, null);

        String mensagem;
        if (pedidoDAO.atualizarPedido(pedido)) mensagem = "Pedido Alterado!";
        else mensagem = "Pedido não encontrado.";

        enviarPagina(resp, "Alteração de Pedido", "  <h1>" + mensagem + "</h1>\n");
    }

    // REMOVER
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("id"));

        String mensagem;
        if (pedidoDAO.removerPedido(id)) mensagem = "Pedido Removido!";
        else mensagem = "Pedido não encontrado.";

        enviarPagina(resp, "Remoção de Pedido", "  <h1>" + mensagem + "</h1>\n");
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
                "  <a href=\"area_cliente\">Voltar</a>\n" +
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
        pedidoDAO = null;
        System.out.println("PedidoServlet: destroy() - servlet finalizado");
        super.destroy();
    }
}