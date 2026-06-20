package solarpoo.model;

import java.io.Serializable;

public class Cliente implements Serializable {

    private String idCliente;
    private String nomeCliente;
    private String nif;
    private String morada;
    private String contacto;
    private String email;
    private String idSimulacao;

    public Cliente(String idCliente, String nomeCliente, String nif, String morada, String contacto, String email, String idSimulacao) {
        this.idCliente = idCliente;
        this.nomeCliente = nomeCliente;
        this.nif = nif;
        this.morada = morada;
        this.contacto = contacto;
        this.email = email;
        this.idSimulacao = idSimulacao;
    }

    public String getIdCliente() {
        return idCliente; }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente; }

    public String getNomeCliente() {
        return nomeCliente; }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente; }

    public String getNif() {
        return nif; }

    public void setNif(String nif) {
        this.nif = nif; }

    public String getMorada() {
        return morada; }

    public void setMorada(String morada) {
        this.morada = morada; }

    public String getContacto() {
        return contacto; }

    public void setContacto(String contacto) {
        this.contacto = contacto; }

    public String getEmail() {
        return email; }

    public void setEmail(String email) {
        this.email = email; }

    public String getIdSimulacao() {
        return idSimulacao; }

    public void setIdSimulacao(String idSimulacao) {
        this.idSimulacao = idSimulacao; }

    @Override
    public String toString() {
        return nomeCliente;
    }
}
