package com.lecheff.servlets;

import com.lecheff.dao.ClienteDAO;
import com.lecheff.models.Cliente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {

    private ClienteDAO clienteDAO;

    // CICLO DE VIDA 1 - init(): roda uma única vez, quando o Tomcat cria o servlet
    @Override
    public void init() throws ServletException {
        super.init();
        clienteDAO = new ClienteDAO();
        System.out.println("ClienteServlet: init() - servlet iniciado");
    }

    // CICLO DE VIDA 2 - service(): roda a cada requisição e encaminha para doGet, doPost, doPut ou doDelete
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        System.out.println("ClienteServlet: service() - requisição " + req.getMethod());
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    // CADASTRAR
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String nome = req.getParameter("nome");
        int idade = Integer.parseInt(req.getParameter("idade"));
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");
        String telefone = req.getParameter("telefone");

        Cliente cliente = new Cliente(nome, idade, email, senha, telefone);

        if (clienteDAO.buscarCliente(email) != null) {
            // email já cadastrado: avisa que deve fazer login
            req.getRequestDispatcher("erro/email_cadastrado.jsp").forward(req, resp);

        } else if (clienteDAO.inserirCliente(cliente)) {
            // cadastrou: já deixa logado e vai para a área do cliente
            req.getSession().setAttribute("email", email);
            req.getSession().setAttribute("tipo", "cliente");
            req.getRequestDispatcher("area_cliente").forward(req, resp);

        } else {
            // erro no banco
            req.getRequestDispatcher("erro/erro_cadastro.jsp").forward(req, resp);
        }
    }

    // Monta a página de resposta (igual nos 3 métodos, só muda título e corpo)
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
        clienteDAO = null;
        System.out.println("ClienteServlet: destroy() - servlet finalizado");
        super.destroy();
    }
}
