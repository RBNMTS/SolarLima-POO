package solarpoo.model;

public class TecnicoMontagem extends Trabalhador {

    public TecnicoMontagem(String idTrabalhador, String nomeTrabalhador, String numero) {
        super(idTrabalhador, nomeTrabalhador, numero);
    }

    @Override
    public String getFuncao() {
        return "Técnico de montagem";
    }
}
