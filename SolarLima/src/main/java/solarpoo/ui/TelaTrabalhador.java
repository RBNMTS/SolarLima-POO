package solarpoo.ui;

import solarpoo.dao.TrabalhadorDAO;
import solarpoo.model.Trabalhador;
import solarpoo.model.TecnicoMontagem;
import solarpoo.model.TecnicoManutencao;
import solarpoo.model.TecnicoSimulacao;
import solarpoo.exception.DadosInvalidosException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class TelaTrabalhador {

    private final TrabalhadorDAO dao = new TrabalhadorDAO();
    private TableView<Trabalhador> tabela;
    private ObservableList<Trabalhador> dados;

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label("Gestão de Trabalhadores");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Trabalhador, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idTrabalhador"));

        TableColumn<Trabalhador, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nomeTrabalhador"));

        TableColumn<Trabalhador, String> colFuncao = new TableColumn<>("Função");
        colFuncao.setCellValueFactory(linha -> new javafx.beans.property.SimpleStringProperty(
                linha.getValue().getFuncao()
        ));

        TableColumn<Trabalhador, String> colNumero = new TableColumn<>("Número");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));

        tabela.getColumns().addAll(colId, colNome, colFuncao, colNumero);

        dados = FXCollections.observableArrayList(dao.listarTodos());
        tabela.setItems(dados);

        HBox botoes = new HBox(10);
        Button btnAdicionar = new Button("Adicionar");
        Button btnEditar = new Button("Editar");
        Button btnEliminar = new Button("Eliminar");

        btnAdicionar.setOnAction(e -> abrirFormulario(null));
        btnEditar.setOnAction(e -> {
            Trabalhador sel = tabela.getSelectionModel().getSelectedItem();
            if (sel != null) abrirFormulario(sel);
            else alerta("Seleciona um trabalhador.");
        });
        btnEliminar.setOnAction(e -> {
            Trabalhador sel = tabela.getSelectionModel().getSelectedItem();
            if (sel != null) {
                dao.eliminar(sel.getIdTrabalhador());
                dados.setAll(dao.listarTodos());
            } else alerta("Seleciona um trabalhador.");
        });

        botoes.getChildren().addAll(btnAdicionar, btnEditar, btnEliminar);
        root.getChildren().addAll(titulo, tabela, botoes);
        return root;
    }

    private void abrirFormulario(Trabalhador trabalhador) {
        Dialog<Trabalhador> dialog = new Dialog<>();
        dialog.setTitle(trabalhador == null ? "Adicionar Trabalhador" : "Editar Trabalhador");

        TextField tfNome = new TextField(trabalhador != null ? trabalhador.getNomeTrabalhador() : "");
        ComboBox<String> cbFuncao = new ComboBox<>();
        cbFuncao.getItems().addAll("Técnico de montagem", "Técnico de manutenção", "Técnico de simulação");
        cbFuncao.setValue(trabalhador != null ? trabalhador.getFuncao() : "Técnico de montagem");
        TextField tfNumero = new TextField(trabalhador != null ? trabalhador.getNumero() : "");

        VBox content = new VBox(10,
                new Label("Nome:"), tfNome,
                new Label("Função:"), cbFuncao,
                new Label("Número:"), tfNumero);
        content.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                String id = trabalhador != null ? trabalhador.getIdTrabalhador() : dao.proximoId();
                String nome = tfNome.getText();
                String numero = tfNumero.getText();
                String funcao = cbFuncao.getValue();

                if (funcao.equals("Técnico de montagem")) {
                    return new TecnicoMontagem(id, nome, numero);
                } else if (funcao.equals("Técnico de manutenção")) {
                    return new TecnicoManutencao(id, nome, numero);
                } else {
                    return new TecnicoSimulacao(id, nome, numero);
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(t -> {
            try {
                if (trabalhador == null) {
                    dao.inserir(t);
                } else {
                    dao.atualizar(t);
                }
                dados.setAll(dao.listarTodos());
            } catch (DadosInvalidosException ex) {
                alerta(ex.getMessage());
            }
        });
    }

    private void alerta(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
