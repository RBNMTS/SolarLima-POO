package solarpoo.ui;

import solarpoo.dao.ClienteDAO;
import solarpoo.model.Cliente;
import solarpoo.exception.DadosInvalidosException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class TelaCliente {

    private final ClienteDAO dao = new ClienteDAO();
    private TableView<Cliente> tabela;
    private ObservableList<Cliente> dados;

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label("Gestão de Clientes");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Cliente, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idCliente"));

        TableColumn<Cliente, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));

        TableColumn<Cliente, String> colNif = new TableColumn<>("NIF");
        colNif.setCellValueFactory(new PropertyValueFactory<>("nif"));

        TableColumn<Cliente, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Cliente, String> colContacto = new TableColumn<>("Contacto");
        colContacto.setCellValueFactory(new PropertyValueFactory<>("contacto"));

        tabela.getColumns().addAll(colId, colNome, colNif, colEmail, colContacto);

        dados = FXCollections.observableArrayList(dao.listarTodos());
        tabela.setItems(dados);

        HBox botoes = new HBox(10);
        Button btnAdicionar = new Button("Adicionar");
        Button btnEditar = new Button("Editar");
        Button btnEliminar = new Button("Eliminar");

        btnAdicionar.setOnAction(e -> abrirFormulario(null));
        btnEditar.setOnAction(e -> {
            Cliente sel = tabela.getSelectionModel().getSelectedItem();
            if (sel != null) abrirFormulario(sel);
            else alerta("Seleciona um cliente.");
        });
        btnEliminar.setOnAction(e -> {
            Cliente sel = tabela.getSelectionModel().getSelectedItem();
            if (sel != null) {
                dao.eliminar(sel.getIdCliente());
                dados.setAll(dao.listarTodos());
            } else alerta("Seleciona um cliente.");
        });

        botoes.getChildren().addAll(btnAdicionar, btnEditar, btnEliminar);
        root.getChildren().addAll(titulo, tabela, botoes);
        return root;
    }

    private void abrirFormulario(Cliente cliente) {
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle(cliente == null ? "Adicionar Cliente" : "Editar Cliente");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        TextField tfNome = new TextField(cliente != null ? cliente.getNomeCliente() : "");
        TextField tfNif = new TextField(cliente != null ? cliente.getNif() : "");
        TextField tfEmail = new TextField(cliente != null ? cliente.getEmail() : "");
        TextField tfContacto = new TextField(cliente != null ? cliente.getContacto() : "");
        TextField tfMorada = new TextField(cliente != null ? cliente.getMorada() : "");

        content.getChildren().addAll(
            new Label("Nome:"), tfNome,
            new Label("NIF:"), tfNif,
            new Label("Email:"), tfEmail,
            new Label("Contacto:"), tfContacto,
            new Label("Morada:"), tfMorada
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                Cliente c;
                if (cliente != null) {
                    c = cliente;
                } else {
                    c = new Cliente(dao.proximoId(), "", "", "", "", "", "1");
                }
                c.setNomeCliente(tfNome.getText());
                c.setNif(tfNif.getText());
                c.setEmail(tfEmail.getText());
                c.setContacto(tfContacto.getText());
                c.setMorada(tfMorada.getText());
                return c;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            try {
                if (cliente == null) {
                    dao.inserir(c);
                } else {
                    dao.atualizar(c);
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
