package solarpoo.ui;

import solarpoo.dao.PedidoDAO;
import solarpoo.model.Pedido;
import solarpoo.util.Sessao;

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

public class TelaPedido {

    private final PedidoDAO dao = new PedidoDAO();
    private TableView<Pedido> tabela;
    private ObservableList<Pedido> dados;
    private final boolean isAdmin;

    public TelaPedido(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label(isAdmin ? "Gestão de Pedidos" : "Os Meus Pedidos");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Pedido, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idPedido"));

        TableColumn<Pedido, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));

        TableColumn<Pedido, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        TableColumn<Pedido, Double> colTotal = new TableColumn<>("Total (€)");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tabela.getColumns().addAll(colId, colData, colEstado, colTotal);

        if (isAdmin) {
            TableColumn<Pedido, String> colCliente = new TableColumn<>("Cliente");
            colCliente.setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));
            tabela.getColumns().add(colCliente);
        }

        carregarDados();
        tabela.setItems(dados);

        root.getChildren().addAll(titulo, tabela);

        HBox botoes = new HBox(10);
        Button btnAtualizar = new Button("Atualizar Lista");
        btnAtualizar.setOnAction(e -> carregarDados());
        botoes.getChildren().add(btnAtualizar);

        if (isAdmin) {
            Button btnEstado = new Button("Atualizar Estado");
            Button btnEliminar = new Button("Eliminar");

            btnEstado.setOnAction(e -> {
                Pedido sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) atualizarEstado(sel);
                else alerta("Seleciona um pedido.");
            });
            btnEliminar.setOnAction(e -> {
                Pedido sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    dao.eliminar(sel.getIdPedido());
                    carregarDados();
                } else alerta("Seleciona um pedido.");
            });

            botoes.getChildren().addAll(btnEstado, btnEliminar);
        }

        root.getChildren().add(botoes);
        return root;
    }

    private void carregarDados() {
        ArrayList<Pedido> lista;
        if (isAdmin) {
            lista = dao.listarTodos();
        } else {
            lista = dao.listarPorCliente(Sessao.getIdUtilizador());
        }
        if (dados == null) {
            dados = FXCollections.observableArrayList(lista);
        } else {
            dados.setAll(lista);
        }
    }

    private void atualizarEstado(Pedido pedido) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Atualizar estado do pedido #" + pedido.getIdPedido());

        ComboBox<String> cbEstado = new ComboBox<>();
        cbEstado.getItems().addAll("Pendente", "Em Processamento", "Concluído", "Cancelado");
        cbEstado.setValue(pedido.getEstado());

        VBox content = new VBox(10, new Label("Novo estado:"), cbEstado);
        content.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> bt == ButtonType.OK ? cbEstado.getValue() : null);

        dialog.showAndWait().ifPresent(estado -> {
            dao.atualizarEstado(pedido.getIdPedido(), estado);
            carregarDados();
        });
    }

    private void alerta(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}