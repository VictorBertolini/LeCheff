package com.lecheff.servlets;

import com.lecheff.beans.UploadBeanSeguro;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

// Entrega uma imagem salva em uploads/: arquivos?pasta=pratos&arquivo=a1b2c3d4_risoto.png
// Serve para mostrar (<img src="...">) e para baixar (<a href="...">)
@WebServlet("/arquivos")
public class ArquivoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pasta = req.getParameter("pasta");
        String nomeArquivo = req.getParameter("arquivo");

        if (!"pratos".equals(pasta) && !"cozinhas".equals(pasta)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Pasta inválida.");
            return;
        }

        if (nomeArquivo == null || nomeArquivo.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Arquivo não informado.");
            return;
        }

        // pega só o nome, para ninguém acessar arquivos fora da pasta (ex.: "../../senha.txt")
        String arquivoSeguro = Paths.get(nomeArquivo).getFileName().toString();
        File file = new File(UploadBeanSeguro.getPasta(getServletContext(), pasta), arquivoSeguro);

        if (!file.exists() || !file.isFile()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Arquivo não encontrado.");
            return;
        }

        String mimeType = getServletContext().getMimeType(file.getName());
        if (mimeType == null) {
            mimeType = "application/octet-stream";
        }

        resp.setContentType(mimeType);
        resp.setContentLengthLong(file.length());
        // "attachment" faz o clique no link baixar o arquivo
        // (dentro de um <img> o navegador ignora isso e mostra a imagem normalmente)
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + arquivoSeguro + "\"");

        Files.copy(file.toPath(), resp.getOutputStream());
    }
}