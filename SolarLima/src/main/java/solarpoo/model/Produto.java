package solarpoo.model;

import solarpoo.exception.StockInsuficienteException;

import java.io.Serializable;

public class Produto implements Serializable {

    private String idProduto;
    private String nome;
    private String descricao;
    private double preco;
    private double potencia;
    private int quantidade;
    private String localizacao;

    public Produto(String idProduto, String nome, String descricao, double preco, double potencia, int quantidade, String localizacao) {
        this.idProduto = idProduto;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.potencia = potencia;
        this.quantidade = quantidade;
        this.localizacao = localizacao;
    }


    public void retirarStock(int qtd) throws StockInsuficienteException {
        if (qtd > quantidade) {
            throw new StockInsuficienteException(
                "Não há stock suficiente de " + nome + " (pedido: " + qtd + ", disponível: " + quantidade + ")",
                quantidade
            );
        }
        quantidade = quantidade - qtd;
    }

    public String getIdProduto() {
        return idProduto; }

    public void setIdProduto(String idProduto) {
        this.idProduto = idProduto; }

    public String getNome() {
        return nome; }

    public void setNome(String nome) {
        this.nome = nome; }

    public String getDescricao() {
        return descricao; }

    public void setDescricao(String descricao) {
        this.descricao = descricao; }

    public double getPreco() {
        return preco; }

    public void setPreco(double preco) {
        this.preco = preco; }

    public double getPotencia() {
        return potencia; }

    public void setPotencia(double potencia) {
        this.potencia = potencia; }

    public int getQuantidade() {
        return quantidade; }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade; }

    public String getLocalizacao() {
        return localizacao; }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao; }

    @Override
    public String toString() {
        return nome + " - " + preco + "€";
    }
}
