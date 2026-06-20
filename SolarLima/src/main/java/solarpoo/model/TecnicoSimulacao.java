package solarpoo.model;

public class TecnicoSimulacao extends Trabalhador {

    public TecnicoSimulacao(String idTrabalhador, String nomeTrabalhador, String numero) {
        super(idTrabalhador, nomeTrabalhador, numero);
    }

    @Override
    public String getFuncao() {
        return "Técnico de simulação";
    }
}
