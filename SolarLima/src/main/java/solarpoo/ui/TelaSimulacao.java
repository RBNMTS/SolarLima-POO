package solarpoo.ui;

import solarpoo.dao.SimulacaoDAO;
import solarpoo.dao.TrabalhadorDAO;
import solarpoo.model.Simulacao;
import solarpoo.model.Trabalhador;
import solarpoo.exception.DadosInvalidosException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;

public class TelaSimulacao {

    private final SimulacaoDAO dao = new SimulacaoDAO();
    private final TrabalhadorDAO trabalhadorDAO = new TrabalhadorDAO();
    private TableView<Simulacao> tabela;
    private ObservableList<Simulacao> dados;
    private final boolean isAdmin;

    public TelaSimulacao(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label("Gestão de Simulações");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Simulacao, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idSimulacao"));

        TableColumn<Simulacao, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataSimulacao"));

        TableColumn<Simulacao, String> colTipo = new TableColumn<>("Tipo PS");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoPs"));

        TableColumn<Simulacao, Integer> colQtd = new TableColumn<>("Qtd Painéis");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));

        TableColumn<Simulacao, Double> colPreco = new TableColumn<>("Preço Total (€)");
        colPreco.setCellValueFactory(new PropertyValueFactory<>("precoTotal"));

        TableColumn<Simulacao, String> colTecnico = new TableColumn<>("Técnico");
        colTecnico.setCellValueFactory(new PropertyValueFactory<>("nomeTrabalhador"));

        TableColumn<Simulacao, String> colObs = new TableColumn<>("Observações");
        colObs.setCellValueFactory(new PropertyValueFactory<>("observacoes"));

        TableColumn<Simulacao, String> colLocal = new TableColumn<>("Localização");
        colLocal.setCellValueFactory(new PropertyValueFactory<>("apontamentos"));

        tabela.getColumns().addAll(colId, colData, colTipo, colQtd, colPreco, colTecnico, colObs, colLocal);

        carregarDados();
        tabela.setItems(dados);

        root.getChildren().addAll(titulo, tabela);

        HBox botoes = new HBox(10);
        Button btnAtualizar = new Button("Atualizar Lista");
        btnAtualizar.setOnAction(e -> carregarDados());
        botoes.getChildren().add(btnAtualizar);

        Button btnAdicionar = new Button("Nova Simulação");
        Button btnEliminar = new Button("Eliminar");

        btnAdicionar.setOnAction(e -> abrirFormularioAdmin());
        btnEliminar.setOnAction(e -> {
            Simulacao sel = tabela.getSelectionModel().getSelectedItem();
            if (sel != null) {
                dao.eliminar(sel.getIdSimulacao());
                carregarDados();
            } else alerta("Seleciona uma simulação.");
        });

        botoes.getChildren().addAll(btnAdicionar, btnEliminar);

        root.getChildren().add(botoes);
        return root;
    }

    private void carregarDados() {
        ArrayList<Simulacao> lista = dao.listarTodos();
        if (dados == null) {
            dados = FXCollections.observableArrayList(lista);
        } else {
            dados.setAll(lista);
        }
    }

    // Formulário para o admin criar simulação manualmente
    private void abrirFormularioAdmin() {
        Dialog<Simulacao> dialog = new Dialog<>();
        dialog.setTitle("Nova Simulação");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        DatePicker dpData = new DatePicker(LocalDate.now());
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Monocristalino", "Policristalino", "Fotovoltaico");
        cbTipo.setValue("Monocristalino");
        TextField tfQtd = new TextField();
        tfQtd.setPromptText("Quantidade de painéis");
        TextField tfPreco = new TextField();
        tfPreco.setPromptText("Preço total");
        TextArea taObs = new TextArea();
        taObs.setPrefRowCount(2);
        taObs.setPromptText("Observações...");
        TextField tfLocalizacao = new TextField();
        tfLocalizacao.setPromptText("Localização");

        ComboBox<Trabalhador> cbTrabalhador = new ComboBox<>();
        cbTrabalhador.getItems().addAll(trabalhadorDAO.listarTodos());

        content.getChildren().addAll(
                new Label("Data:"), dpData,
                new Label("Tipo PS:"), cbTipo,
                new Label("Qtd Painéis:"), tfQtd,
                new Label("Preço Total (€):"), tfPreco,
                new Label("Localização:"), tfLocalizacao,
                new Label("Observações:"), taObs,
                new Label("Técnico:"), cbTrabalhador
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int qtd = Integer.parseInt(tfQtd.getText());
                    double preco = Double.parseDouble(tfPreco.getText().replace(",", "."));
                    String idTec = cbTrabalhador.getValue() != null ? cbTrabalhador.getValue().getIdTrabalhador() : "";
                    return new Simulacao(dao.proximoId(), dpData.getValue(), taObs.getText(),
                            tfLocalizacao.getText(), cbTipo.getValue(), qtd, preco, idTec);
                } catch (NumberFormatException ex) {
                    alerta("Valores inválidos.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(s -> {
            try {
                dao.inserir(s);
                carregarDados();
            } catch (DadosInvalidosException ex) {
                alerta(ex.getMessage());
            }
        });
    }

    private void alerta(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
