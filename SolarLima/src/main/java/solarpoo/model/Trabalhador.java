package solarpoo.model;

import java.io.Serializable;

public abstract class Trabalhador implements Serializable {

    protected String idTrabalhador;
    protected String nomeTrabalhador;
    protected String numero;

    public Trabalhador(String idTrabalhador, String nomeTrabalhador, String numero) {
        this.idTrabalhador = idTrabalhador;
        this.nomeTrabalhador = nomeTrabalhador;
        this.numero = numero;
    }

    public abstract String getFuncao();

    public String getDescricaoTrabalho() {
        return nomeTrabalhador + " - " + getFuncao();
    }

    public String getIdTrabalhador() {
        return idTrabalhador;
    }

    public void setIdTrabalhador(String idTrabalhador) {
        this.idTrabalhador = idTrabalhador;
    }

    public String getNomeTrabalhador() {
        return nomeTrabalhador;
    }

    public void setNomeTrabalhador(String nomeTrabalhador) {
        this.nomeTrabalhador = nomeTrabalhador;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    @Override
    public String toString() {
        return nomeTrabalhador + " (" + getFuncao() + ")";
    }
}
