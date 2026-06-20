package solarpoo.model;

import java.io.Serializable;
import java.time.LocalDate;

public class PedidoSimulacao implements Serializable {

    private String idPedidoSimulacao;
    private LocalDate dataPedido;
    private String localizacao;
    private String observacoes;
    private String estado; // "Pendente", "Concluído"
    private String idCliente;
    private String nomeCliente; // join

    public PedidoSimulacao(String idPedidoSimulacao, LocalDate dataPedido, String localizacao, String observacoes, String estado, String idCliente) {
        this.idPedidoSimulacao = idPedidoSimulacao;
        this.dataPedido = dataPedido;
        this.localizacao = localizacao;
        this.observacoes = observacoes;
        this.estado = estado;
        this.idCliente = idCliente;
    }

    public String getIdPedidoSimulacao() {
        return idPedidoSimulacao; }

    public void setIdPedidoSimulacao(String idPedidoSimulacao) {
        this.idPedidoSimulacao = idPedidoSimulacao; }

    public LocalDate getDataPedido() {
        return dataPedido; }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao; }

    public String getObservacoes() {
        return observacoes; }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes; }

    public String getEstado() {
        return estado; }

    public void setEstado(String estado) {
        this.estado = estado; }

    public String getIdCliente() {
        return idCliente; }
    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente; }

    public String getNomeCliente() {
        return nomeCliente; }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente; }
}
