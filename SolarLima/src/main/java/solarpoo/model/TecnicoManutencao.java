package solarpoo.model;

public class TecnicoManutencao extends Trabalhador {

    public TecnicoManutencao(String idTrabalhador, String nomeTrabalhador, String numero) {
        super(idTrabalhador, nomeTrabalhador, numero);
    }

    @Override
    public String getFuncao() {
        return "Técnico de manutenção";
    }
}
