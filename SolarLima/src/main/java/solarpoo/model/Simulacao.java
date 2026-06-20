package solarpoo.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Simulacao implements Serializable {

    private String idSimulacao;
    private LocalDate dataSimulacao;
    private String observacoes;
    private String apontamentos;
    private String tipoPs;
    private int quantidade;
    private double precoTotal;
    private String idTrabalhador;
    private String idCliente;
    private String nomeTrabalhador; // join

    public Simulacao(String idSimulacao, LocalDate dataSimulacao, String observacoes, String apontamentos, String tipoPs, int quantidade, double precoTotal, String idTrabalhador) {
        this.idSimulacao = idSimulacao;
        this.dataSimulacao = dataSimulacao;
        this.observacoes = observacoes;
        this.apontamentos = apontamentos;
        this.tipoPs = tipoPs;
        this.quantidade = quantidade;
        this.precoTotal = precoTotal;
        this.idTrabalhador = idTrabalhador;
    }

    public Simulacao(String idSimulacao, LocalDate dataSimulacao, String observacoes, String apontamentos, String tipoPs, int quantidade, double precoTotal, String idTrabalhador, String idCliente) {
        this(idSimulacao, dataSimulacao, observacoes, apontamentos, tipoPs, quantidade, precoTotal, idTrabalhador);
        this.idCliente = idCliente;
    }

    public String getIdSimulacao() {
        return idSimulacao; }

    public void setIdSimulacao(String idSimulacao) {
        this.idSimulacao = idSimulacao; }

    public LocalDate getDataSimulacao() {
        return dataSimulacao; }

    public void setDataSimulacao(LocalDate dataSimulacao) {
        this.dataSimulacao = dataSimulacao; }

    public String getObservacoes() {
        return observacoes; }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes; }

    public String getApontamentos() {
        return apontamentos; }

    public void setApontamentos(String apontamentos) {
        this.apontamentos = apontamentos; }

    public String getTipoPs() {
        return tipoPs; }

    public void setTipoPs(String tipoPs) {
        this.tipoPs = tipoPs; }

    public int getQuantidade() {
        return quantidade; }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade; }

    public double getPrecoTotal() {
        return precoTotal; }

    public void setPrecoTotal(double precoTotal) {
        this.precoTotal = precoTotal; }

    public String getIdTrabalhador() {
        return idTrabalhador; }

    public void setIdTrabalhador(String idTrabalhador) {
        this.idTrabalhador = idTrabalhador; }

    public String getIdCliente() {
        return idCliente; }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente; }

    public String getNomeTrabalhador() {
        return nomeTrabalhador; }

    public void setNomeTrabalhador(String nomeTrabalhador) {
        this.nomeTrabalhador = nomeTrabalhador; }
}
