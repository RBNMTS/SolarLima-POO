package solarpoo.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Manutencao implements Serializable {

    private String idManutencao;
    private LocalDate dataManutencao;
    private String tipoManutencao;
    private String descricao;
    private String prioridade;
    private String estado;
    private String idCliente;
    private String nomeCliente;

    public Manutencao(String idManutencao, LocalDate dataManutencao, String tipoManutencao, String descricao, String prioridade, String estado, String idCliente) {
        this.idManutencao = idManutencao;
        this.dataManutencao = dataManutencao;
        this.tipoManutencao = tipoManutencao;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.estado = estado;
        this.idCliente = idCliente;
    }

    public String getIdManutencao() {
        return idManutencao; }

    public void setIdManutencao(String idManutencao) {
        this.idManutencao = idManutencao; }

    public LocalDate getDataManutencao() {
        return dataManutencao; }

    public void setDataManutencao(LocalDate dataManutencao) {
        this.dataManutencao = dataManutencao; }

    public String getTipoManutencao() {
        return tipoManutencao; }

    public void setTipoManutencao(String tipoManutencao) {
        this.tipoManutencao = tipoManutencao; }

    public String getDescricao() {
        return descricao; }

    public void setDescricao(String descricao) {
        this.descricao = descricao; }

    public String getPrioridade() {
        return prioridade; }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade; }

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
