package com.lecheff.beans;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.StringTokenizer;
import java.util.UUID;

public class UploadBeanSeguro {

    private static final long MB = 1024L * 1024L;

    private String subpasta;                              // "pratos" ou "cozinhas"
    private int size = 5;                                 // tamanho máximo em MB
    private String extensoesPermitidas = "png, jpg, jpeg";
    private String erro = null;
    private String nomeSalvo = null;                      // nome que vai para o banco

    public void setSubpasta(String subpasta) { this.subpasta = subpasta; }
    public String getErro() { return erro; }
    public String getNomeSalvo() { return nomeSalvo; }

    // Pasta "uploads/<subpasta>" na RAIZ DO PROJETO (a mesma que vai para o git).
    // O Tomcat roda a partir de out/artifacts/LeCheff_war_exploded,
    // então subimos 3 pastas para chegar na raiz do projeto.
    public static File getPasta(ServletContext context, String subpasta) {
        File raiz = new File(context.getRealPath("/")).getParentFile().getParentFile().getParentFile();
        File pasta = new File(raiz, "uploads" + File.separator + subpasta);
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
        System.out.println("Pasta de uploads: " + pasta.getAbsolutePath());
        return pasta;
    }

    // Salva a imagem enviada no campo "imagem" do formulário
    public boolean doFilePost(HttpServletRequest request, ServletContext context) {
        erro = null;
        nomeSalvo = null;

        try {
            Part part = request.getPart("imagem");

            if (part == null || part.getSubmittedFileName() == null || part.getSubmittedFileName().isEmpty()) {
                erro = "Selecione uma imagem.";
                return false;
            }

            String nomeOriginal = Paths.get(part.getSubmittedFileName()).getFileName().toString();

            if (part.getSize() > (size * MB)) {
                erro = "Imagem muito grande: " + nomeOriginal + " (Máx: " + size + "MB)";
                return false;
            }

            if (!isPermission(nomeOriginal)) {
                erro = "Extensão não permitida: " + nomeOriginal + ". Permitidos: " + extensoesPermitidas;
                return false;
            }

            // nome aleatório + extensão original (ex.: "a1b2c3d4.png"): sem espaços nem acentos
            String extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf("."));
            String nome = UUID.randomUUID().toString().substring(0, 8) + extensao;
            File destino = new File(getPasta(context, subpasta), nome);

            try (InputStream input = part.getInputStream()) {
                Files.copy(input, destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            nomeSalvo = nome;
            return true;

        } catch (Exception e) {
            erro = "Uma exceção ocorreu: " + e.getMessage();
            e.printStackTrace();
            return false;
        }
    }

    public boolean isPermission(String fileName) {
        String lowerCaseName = fileName.toLowerCase();
        StringTokenizer st = new StringTokenizer(extensoesPermitidas, ",");
        while (st.hasMoreTokens()) {
            String ext = st.nextToken().trim().toLowerCase();
            if (lowerCaseName.endsWith("." + ext)) {
                return true;
            }
        }
        return false;
    }
}