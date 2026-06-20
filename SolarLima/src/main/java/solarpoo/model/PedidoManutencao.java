package solarpoo.model;

import java.io.Serializable;
import java.time.LocalDate;

public class PedidoManutencao implements Serializable {

    private String idPedidoManutencao;
    private LocalDate dataPedido;
    private String tipoManutencao;
    private String prioridade;
    private String descricao;
    private String estado;
    private String idCliente;
    private String nomeCliente;

    public PedidoManutencao(String idPedidoManutencao, LocalDate dataPedido, String tipoManutencao, String prioridade, String descricao, String estado, String idCliente) {
        this.idPedidoManutencao = idPedidoManutencao;
        this.dataPedido = dataPedido;
        this.tipoManutencao = tipoManutencao;
        this.prioridade = prioridade;
        this.descricao = descricao;
        this.estado = estado;
        this.idCliente = idCliente;
    }

    public String getIdPedidoManutencao() {
        return idPedidoManutencao; }

    public void setIdPedidoManutencao(String idPedidoManutencao) {
        this.idPedidoManutencao = idPedidoManutencao; }

    public LocalDate getDataPedido() {
        return dataPedido; }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido; }

    public String getTipoManutencao() {
        return tipoManutencao; }

    public void setTipoManutencao(String tipoManutencao) {
        this.tipoManutencao = tipoManutencao; }

    public String getPrioridade() {
        return prioridade; }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade; }

    public String getDescricao() {
        return descricao; }

    public void setDescricao(String descricao) {
        this.descricao = descricao; }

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
