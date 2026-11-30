package com.lecheff.models;

public class Pedido {

    private int id;
    private String nomeCliente;       // preenchido pelo PedidoDAO
    private String telefoneCliente;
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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getTelefoneCliente() {
        return telefoneCliente;
    }

    public void setTelefoneCliente(String telefoneCliente) {
        this.telefoneCliente = telefoneCliente;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public void setClienteEmail(String clienteEmail) {
        this.clienteEmail = clienteEmail;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public int getQntPessoas() {
        return qntPessoas;
    }

    public void setQntPessoas(int qntPessoas) {
        this.qntPessoas = qntPessoas;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImagemCozinha() {
        return imagemCozinha;
    }

    public void setImagemCozinha(String imagemCozinha) {
        this.imagemCozinha = imagemCozinha;
    }

    public String getPratos() {
        return pratos;
    }

    public void setPratos(String pratos) {
        this.pratos = pratos;
    }
}