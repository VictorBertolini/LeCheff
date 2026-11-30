package com.lecheff.servlets;

import com.lecheff.dao.PedidoDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

// Usado pelo cheff para mudar o status de um pedido
@WebServlet("/status")
public class StatusServlet extends HttpServlet {

    private PedidoDAO pedidoDAO = new PedidoDAO();

    // ALTERAR STATUS
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        String status = req.getParameter("status");

        String mensagem;
        if (pedidoDAO.atualizarStatus(id, status)) mensagem = "Status Alterado!";
        else mensagem = "Pedido não encontrado.";

        String html =
                "<html>\n" +
                        "<head>\n" +
                        "  <meta charset=\"UTF-8\">\n" +
                        "  <title>Alteração de Status</title>\n" +
                        "</head>\n" +
                        "<body>\n" +
                        "  <h1>" + mensagem + "</h1>\n" +
                        "  <a href=\"area_cheff\">Voltar</a>\n" +
                        "</body>\n" +
                        "</html>";

        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.print(html);
        out.close();
    }
}