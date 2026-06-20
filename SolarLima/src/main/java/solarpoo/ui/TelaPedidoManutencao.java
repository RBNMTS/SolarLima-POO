package solarpoo.ui;

import solarpoo.dao.PedidoManutencaoDAO;
import solarpoo.model.PedidoManutencao;
import solarpoo.exception.DadosInvalidosException;
import solarpoo.util.Sessao;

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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;

public class TelaPedidoManutencao {

    private final PedidoManutencaoDAO dao = new PedidoManutencaoDAO();
    private TableView<PedidoManutencao> tabela;
    private ObservableList<PedidoManutencao> dados;
    private final boolean isAdmin;

    public TelaPedidoManutencao(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label(isAdmin ? "Pedidos de Manutenção" : "Os Meus Pedidos de Manutenção");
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

        tabela.getColumns().addAll(colId, colData, colTipo, colPrioridade, colDescricao, colEstado);

        if (isAdmin) {
            TableColumn<PedidoManutencao, String> colCliente = new TableColumn<>("Cliente");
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

        if (!isAdmin) {
            Button btnPedir = new Button("Pedir Manutenção");
            btnPedir.setOnAction(e -> abrirFormularioCliente());
            botoes.getChildren().add(btnPedir);
        }

        if (isAdmin) {
            Button btnConcluir = new Button("Marcar Concluído");
            btnConcluir.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
            Button btnEliminar = new Button("Eliminar");

            btnConcluir.setOnAction(e -> {
                PedidoManutencao sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    if ("Concluído".equals(sel.getEstado())) {
                        alerta("Este pedido já foi concluído.");
                    } else {
                        dao.atualizarEstado(sel.getIdPedidoManutencao(), "Concluído");
                        carregarDados();
                        new Alert(Alert.AlertType.INFORMATION, "Pedido de manutenção marcado como concluído.").showAndWait();
                    }
                } else alerta("Seleciona um pedido de manutenção.");
            });
            btnEliminar.setOnAction(e -> {
                PedidoManutencao sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    dao.eliminar(sel.getIdPedidoManutencao());
                    carregarDados();
                } else alerta("Seleciona um pedido.");
            });

            botoes.getChildren().addAll(btnConcluir, btnEliminar);
        }

        root.getChildren().add(botoes);
        return root;
    }

    private void carregarDados() {
        ArrayList<PedidoManutencao> lista;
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

    private void abrirFormularioCliente() {
        Dialog<PedidoManutencao> dialog = new Dialog<>();
        dialog.setTitle("Pedir Manutenção");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        DatePicker dpData = new DatePicker(LocalDate.now().plusDays(7));
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Preventiva", "Corretiva", "Limpeza");
        cbTipo.setValue("Preventiva");
        ComboBox<String> cbPrioridade = new ComboBox<>();
        cbPrioridade.getItems().addAll("Baixa", "Média", "Alta", "Urgente");
        cbPrioridade.setValue("Média");
        TextArea taDescricao = new TextArea();
        taDescricao.setPrefRowCount(3);
        taDescricao.setPromptText("Descreva o motivo ou detalhes da manutenção...");

        content.getChildren().addAll(
                new Label("Data pretendida:"), dpData,
                new Label("Tipo de manutenção:"), cbTipo,
                new Label("Prioridade:"), cbPrioridade,
                new Label("Descrição:"), taDescricao
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                return new PedidoManutencao(
                    dao.proximoId(),
                    dpData.getValue(),
                    cbTipo.getValue(),
                    cbPrioridade.getValue(),
                    taDescricao.getText(),
                    "Pendente",
                    Sessao.getIdUtilizador()
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(p -> {
            try {
                dao.inserir(p);
                carregarDados();
                new Alert(Alert.AlertType.INFORMATION, "Pedido de manutenção criado com sucesso!").showAndWait();
            } catch (DadosInvalidosException ex) {
                alerta(ex.getMessage());
            }
        });
    }

    private void alerta(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
