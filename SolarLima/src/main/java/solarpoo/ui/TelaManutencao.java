package solarpoo.ui;

import solarpoo.dao.PedidoManutencaoDAO;
import solarpoo.model.PedidoManutencao;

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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;

public class TelaManutencao {

    private final PedidoManutencaoDAO dao = new PedidoManutencaoDAO();
    private TableView<PedidoManutencao> tabela;
    private ObservableList<PedidoManutencao> dados;
    private final boolean isAdmin;

    public TelaManutencao(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label("Gestão de Manutenções");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<PedidoManutencao, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idPedidoManutencao"));

        TableColumn<PedidoManutencao, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataPedido"));

        TableColumn<PedidoManutencao, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoManutencao"));

        TableColumn<PedidoManutencao, String> colPrioridade = new TableColumn<>("Prioridade");
        colPrioridade.setCellValueFactory(new PropertyValueFactory<>("prioridade"));

        TableColumn<PedidoManutencao, String> colDescricao = new TableColumn<>("Descrição");
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        TableColumn<PedidoManutencao, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        TableColumn<PedidoManutencao, String> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));

        tabela.getColumns().addAll(colId, colData, colTipo, colPrioridade, colDescricao, colEstado, colCliente);

        carregarDados();
        tabela.setItems(dados);

        root.getChildren().addAll(titulo, tabela);

        HBox botoes = new HBox(10);
        Button btnAtualizar = new Button("Atualizar Lista");
        btnAtualizar.setOnAction(e -> carregarDados());

        Button btnConcluir = new Button("Marcar Concluído");
        btnConcluir.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button btnEliminar = new Button("Eliminar");

        btnConcluir.setOnAction(e -> {
            PedidoManutencao sel = tabela.getSelectionModel().getSelectedItem();
            if (sel != null) {
                if ("Concluído".equals(sel.getEstado())) {
                    alerta("Esta manutenção já foi concluída.");
                } else {
                    dao.atualizarEstado(sel.getIdPedidoManutencao(), "Concluído");
                    carregarDados();
                    new Alert(Alert.AlertType.INFORMATION, "Manutenção marcada como concluída.").showAndWait();
                }
            } else alerta("Seleciona uma manutenção.");
        });
        btnEliminar.setOnAction(e -> {
            PedidoManutencao sel = tabela.getSelectionModel().getSelectedItem();
            if (sel != null) {
                dao.eliminar(sel.getIdPedidoManutencao());
                carregarDados();
            } else alerta("Seleciona uma manutenção.");
        });

        botoes.getChildren().addAll(btnAtualizar, btnConcluir, btnEliminar);
        root.getChildren().add(botoes);
        return root;
    }

    private void carregarDados() {
        ArrayList<PedidoManutencao> lista = dao.listarTodos();
        if (dados == null) {
            dados = FXCollections.observableArrayList(lista);
        } else {
            dados.setAll(lista);
        }
    }

    private void alerta(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
