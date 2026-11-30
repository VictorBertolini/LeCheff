package com.lecheff.models;

public class Pedido {

    private int id;
    private String clienteEmail;
    private String endereco;
    private int qntPessoas;
    private String dataHora;
    private String observacoes;
    private String status;
    private String imagemCozinha;   // nome do arquivo em uploads/cozinhas
    private String pratos;          // nomes dos pratos do pedido, preenchido pelo PedidoDAO

    public Pedido(int id, String clienteEmail, String endereco, int qntPessoas,
                  String dataHora, String observacoes, String status, String imagemCozinha) {
        this.id = id;
        this.clienteEmail = clienteEmail;
        this.endereco = endereco;
        this.qntPessoas = qntPessoas;
        this.dataHora = dataHora;
        this.observacoes = observacoes;
        this.status = status;
        this.imagemCozinha = imagemCozinha;
    }

    public int getId() { return id; }
    public String getClienteEmail() { return clienteEmail; }
    public String getEndereco() { return endereco; }
    public int getQntPessoas() { return qntPessoas; }
    public String getDataHora() { return dataHora; }
    public String getObservacoes() { return observacoes; }
    public String getStatus() { return status; }
    public String getImagemCozinha() { return imagemCozinha; }

    public String getPratos() { return pratos; }
    public void setPratos(String pratos) { this.pratos = pratos; }
}