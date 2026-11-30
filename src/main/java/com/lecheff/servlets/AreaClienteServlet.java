package com.lecheff.servlets;

import com.lecheff.dao.PedidoDAO;
import com.lecheff.dao.PratoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/area_cliente")
public class AreaClienteServlet extends HttpServlet {

    private PedidoDAO pedidoDAO = new PedidoDAO();
    private PratoDAO pratoDAO = new PratoDAO();

    // ÁREA DO CLIENTE: busca os pedidos dele e os pratos (para escolher) e manda para a JSP
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // email de quem está logado (guardado na sessão no login/cadastro)
        String email = (String) req.getSession().getAttribute("email");

        req.setAttribute("pedidos", pedidoDAO.listarPedidosDoCliente(email));
        req.setAttribute("pratos", pratoDAO.listarPratos());
        req.getRequestDispatcher("area_cliente.jsp").forward(req, resp);
    }

    // O login e o cadastro chegam aqui por POST (o forward mantém o método), então faz o mesmo que o doGet
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}