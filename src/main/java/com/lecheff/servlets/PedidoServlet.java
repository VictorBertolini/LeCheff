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

    // CICLO DE VIDA 2 - service(): roda a cada requisição e encaminha para doPost ou doPut
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        System.out.println("PedidoServlet: service() - requisição " + req.getMethod());
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    // CADASTRAR (feito pelo cliente)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String mensagem;

        // o pedido é de quem está logado
        String email = (String) req.getSession().getAttribute("email");

        // o campo de data manda "2026-12-20T19:30"; o banco espera "2026-12-20 19:30"
        String dataHora = req.getParameter("dataHora").replace("T", " ");

        UploadBeanSeguro upl = new UploadBeanSeguro();
        upl.setSubpasta("cozinhas");

        if (email == null) {
            mensagem = "Faça login novamente.";

        } else if (pedidoDAO.existePedidoNoDia(dataHora)) {
            mensagem = "Já existe um evento marcado neste dia. Escolha outra data.";

        } else if (!upl.doFilePost(req, getServletContext())) {
            mensagem = upl.getErro();

        } else {
            int qntPessoas = Integer.parseInt(req.getParameter("qntPessoas"));

            Pedido pedido = new Pedido(0, email, req.getParameter("endereco"), qntPessoas, dataHora,
                    req.getParameter("observacoes"), "Pendente", upl.getNomeSalvo());

            if (pedidoDAO.inserirPedido(pedido)) {
                // liga cada prato marcado ao pedido que acabou de ser criado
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

        enviarPagina(resp, "Cadastro de Pedido", mensagem, "area_cliente");
    }

    // ALTERAR (feito pelo cheff: só troca o status)
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        String status = req.getParameter("status");

        String mensagem;
        if (pedidoDAO.atualizarStatus(id, status)) mensagem = "Status Alterado!";
        else mensagem = "Pedido não encontrado.";

        enviarPagina(resp, "Alteração de Pedido", mensagem, "area_cheff");
    }

    // Monta a página de resposta (só mudam título, mensagem e para onde o "Voltar" leva)
    private void enviarPagina(HttpServletResponse resp, String titulo, String mensagem, String voltar) throws IOException {
        String html =
                "<html>\n" +
                        "<head>\n" +
                        "  <meta charset=\"UTF-8\">\n" +
                        "  <title>" + titulo + "</title>\n" +
                        "</head>\n" +
                        "<body>\n" +
                        "  <h1>" + mensagem + "</h1>\n" +
                        "  <a href=\"" + voltar + "\">Voltar</a>\n" +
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