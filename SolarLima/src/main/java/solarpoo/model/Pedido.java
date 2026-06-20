package solarpoo.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Pedido implements Serializable {

    private String idPedido;
    private LocalDate data;
    private String estado;
    private double total;
    private String idCliente;
    private String idSimulacao;
    private String nomeCliente;

    public Pedido(String idPedido, LocalDate data, String estado, double total, String idCliente, String idSimulacao) {
        this.idPedido = idPedido;
        this.data = data;
        this.estado = estado;
        this.total = total;
        this.idCliente = idCliente;
        this.idSimulacao = idSimulacao;
    }

    public String getIdPedido() {
        return idPedido; }

    public void setIdPedido(String idPedido) {
        this.idPedido = idPedido; }

    public LocalDate getData() {
        return data; }

    public void setData(LocalDate data) {
        this.data = data; }

    public String getEstado() {
        return estado; }

    public void setEstado(String estado) {
        this.estado = estado; }

    public double getTotal() {
        return total; }

    public void setTotal(double total) {
        this.total = total; }

    public String getIdCliente() {
        return idCliente; }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente; }

    public String getIdSimulacao() {
        return idSimulacao; }

    public void setIdSimulacao(String idSimulacao) {
        this.idSimulacao = idSimulacao; }

    public String getNomeCliente() {
        return nomeCliente; }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente; }
}
