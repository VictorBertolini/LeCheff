package com.lecheff.servlets;

import com.lecheff.dao.PratoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/gerenciar_pratos")
public class GerenciarPratosServlet extends HttpServlet {

    private PratoDAO pratoDAO = new PratoDAO();

    // GERENCIAR PRATOS: busca todos os pratos e manda para a JSP
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("pratos", pratoDAO.listarPratos());
        req.getRequestDispatcher("gerenciar_pratos.jsp").forward(req, resp);
    }
}