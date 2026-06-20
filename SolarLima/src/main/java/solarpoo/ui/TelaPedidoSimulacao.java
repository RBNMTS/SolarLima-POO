package solarpoo.ui;

import solarpoo.dao.PedidoSimulacaoDAO;
import solarpoo.dao.SimulacaoDAO;
import solarpoo.dao.TrabalhadorDAO;
import solarpoo.model.PedidoSimulacao;
import solarpoo.model.Simulacao;
import solarpoo.model.Trabalhador;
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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;

public class TelaPedidoSimulacao {

    private final PedidoSimulacaoDAO dao = new PedidoSimulacaoDAO();
    private final SimulacaoDAO simulacaoDAO = new SimulacaoDAO();
    private final TrabalhadorDAO trabalhadorDAO = new TrabalhadorDAO();
    private TableView<PedidoSimulacao> tabela;
    private ObservableList<PedidoSimulacao> dados;
    private final boolean isAdmin;

    public TelaPedidoSimulacao(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label(isAdmin ? "Pedidos de Simulação" : "Os Meus Pedidos de Simulação");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<PedidoSimulacao, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idPedidoSimulacao"));

        TableColumn<PedidoSimulacao, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataPedido"));

        TableColumn<PedidoSimulacao, String> colLocal = new TableColumn<>("Localização");
        colLocal.setCellValueFactory(new PropertyValueFactory<>("localizacao"));

        TableColumn<PedidoSimulacao, String> colObs = new TableColumn<>("Observações");
        colObs.setCellValueFactory(new PropertyValueFactory<>("observacoes"));

        TableColumn<PedidoSimulacao, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tabela.getColumns().addAll(colId, colData, colLocal, colObs, colEstado);

        if (isAdmin) {
            TableColumn<PedidoSimulacao, String> colCliente = new TableColumn<>("Cliente");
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
            Button btnPedir = new Button("Pedir Simulação");
            btnPedir.setOnAction(e -> abrirFormularioCliente());
            botoes.getChildren().add(btnPedir);
        }

        if (isAdmin) {
            Button btnConcluir = new Button("Concluir (Registar Simulação)");
            btnConcluir.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
            Button btnEliminar = new Button("Eliminar");

            btnConcluir.setOnAction(e -> {
                PedidoSimulacao sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    if ("Concluído".equals(sel.getEstado())) {
                        alerta("Este pedido já foi concluído.");
                    } else {
                        concluirPedido(sel);
                    }
                } else alerta("Seleciona um pedido de simulação.");
            });
            btnEliminar.setOnAction(e -> {
                PedidoSimulacao sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    dao.eliminar(sel.getIdPedidoSimulacao());
                    carregarDados();
                } else alerta("Seleciona um pedido.");
            });

            botoes.getChildren().addAll(btnConcluir, btnEliminar);
        }

        root.getChildren().add(botoes);
        return root;
    }

    private void carregarDados() {
        ArrayList<PedidoSimulacao> lista;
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

    // Cliente pede simulação
    private void abrirFormularioCliente() {
        Dialog<PedidoSimulacao> dialog = new Dialog<>();
        dialog.setTitle("Pedir Simulação");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        DatePicker dpData = new DatePicker(LocalDate.now());
        TextField tfLocalizacao = new TextField();
        tfLocalizacao.setPromptText("Morada / localização da instalação");
        TextArea taObs = new TextArea();
        taObs.setPrefRowCount(3);
        taObs.setPromptText("Observações adicionais...");

        content.getChildren().addAll(
                new Label("Data pretendida:"), dpData,
                new Label("Localização:"), tfLocalizacao,
                new Label("Observações:"), taObs
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                if (tfLocalizacao.getText() == null || tfLocalizacao.getText().trim().isEmpty()) {
                    alerta("A localização é obrigatória.");
                    return null;
                }
                return new PedidoSimulacao(
                    dao.proximoId(),
                    dpData.getValue(),
                    tfLocalizacao.getText(),
                    taObs.getText(),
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
                new Alert(Alert.AlertType.INFORMATION, "Pedido de simulação criado com sucesso!\nSerá contactado por um técnico.").showAndWait();
            } catch (DadosInvalidosException ex) {
                alerta(ex.getMessage());
            }
        });
    }

    private void concluirPedido(PedidoSimulacao pedido) {
        Dialog<Simulacao> dialog = new Dialog<>();
        dialog.setTitle("Registar Simulação - Pedido #" + pedido.getIdPedidoSimulacao());

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        Label lblInfo = new Label("Cliente: " + pedido.getNomeCliente() + " | Localização: " + pedido.getLocalizacao());
        lblInfo.setStyle("-fx-font-weight: bold;");

        if (pedido.getObservacoes() != null && !pedido.getObservacoes().trim().isEmpty()) {
            Label lblObs = new Label("Observações do cliente: " + pedido.getObservacoes());
            lblObs.setStyle("-fx-font-style: italic;");
            content.getChildren().add(lblObs);
        }

        DatePicker dpData = new DatePicker(LocalDate.now());
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Monocristalino", "Policristalino", "Fotovoltaico");
        cbTipo.setValue("Monocristalino");
        TextField tfQtd = new TextField();
        tfQtd.setPromptText("Número de painéis");
        TextField tfPreco = new TextField();
        tfPreco.setPromptText("Preço total");
        TextArea taObs = new TextArea();
        taObs.setPrefRowCount(2);
        taObs.setPromptText("Observações do técnico...");

        ComboBox<Trabalhador> cbTrabalhador = new ComboBox<>();
        cbTrabalhador.getItems().addAll(trabalhadorDAO.listarTodos());

        content.getChildren().addAll(
                lblInfo,
                new Label("Data da simulação:"), dpData,
                new Label("Tipo de painel solar:"), cbTipo,
                new Label("Quantidade de painéis:"), tfQtd,
                new Label("Preço Total (€):"), tfPreco,
                new Label("Observações:"), taObs,
                new Label("Técnico responsável:"), cbTrabalhador
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int qtd = Integer.parseInt(tfQtd.getText());
                    double preco = Double.parseDouble(tfPreco.getText().replace(",", "."));
                    String idTec = cbTrabalhador.getValue() != null ? cbTrabalhador.getValue().getIdTrabalhador() : "";
                    return new Simulacao(simulacaoDAO.proximoId(), dpData.getValue(), taObs.getText(),
                            pedido.getLocalizacao(), cbTipo.getValue(), qtd, preco, idTec, pedido.getIdCliente());
                } catch (NumberFormatException ex) {
                    alerta("Valores numéricos inválidos.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(s -> {
            try {
                simulacaoDAO.inserir(s);
                dao.atualizarEstado(pedido.getIdPedidoSimulacao(), "Concluído");
                carregarDados();
                new Alert(Alert.AlertType.INFORMATION, "Simulação registada e pedido concluído!").showAndWait();
            } catch (DadosInvalidosException ex) {
                alerta(ex.getMessage());
            }
        });
    }

    private void alerta(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
