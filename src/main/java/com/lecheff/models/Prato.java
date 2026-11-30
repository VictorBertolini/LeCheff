package com.lecheff.models;

public class Prato {

    private int id;
    private String nome;
    private String descricao;
    private String categoria;
    private String imagem;

    public Prato(String nome, String descricao, String categoria, String imagem) {
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.imagem = imagem;
    }

    // Construtor com id (usado em consulta, listagem e alteração)
    public Prato(int id, String nome, String descricao, String categoria, String imagem) {
        this(nome, descricao, categoria, imagem);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }
}