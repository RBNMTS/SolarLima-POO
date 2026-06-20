package solarpoo.ui;

import solarpoo.dao.TrabalhadorDAO;
import solarpoo.dao.ClienteDAO;
import solarpoo.model.Trabalhador;
import solarpoo.model.Cliente;
import solarpoo.util.Sessao;
import solarpoo.util.LogFicheiro;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("SolarLima");
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        mostrarLogin();
        stage.show();
    }

    public void mostrarLogin() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        Label titulo = new Label("SolarLima");
        titulo.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        Label sub = new Label("Trabalho de Programação Orientada por Objetos");
        sub.setStyle("-fx-text-fill: gray;");

        ToggleGroup grupo = new ToggleGroup();
        RadioButton rbAdmin = new RadioButton("Administrador");
        RadioButton rbCliente = new RadioButton("Cliente");
        rbAdmin.setToggleGroup(grupo);
        rbCliente.setToggleGroup(grupo);
        rbAdmin.setSelected(true);
        HBox toggle = new HBox(15, rbAdmin, rbCliente);
        toggle.setAlignment(Pos.CENTER);

        TextField tfUser = new TextField();
        tfUser.setPromptText("Nome (admin) ou Email (cliente)");
        tfUser.setMaxWidth(280);

        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Número (admin) ou NIF (cliente)");
        pfPass.setMaxWidth(280);

        Label lblErro = new Label("");
        lblErro.setTextFill(Color.RED);

        Button btnEntrar = new Button("Entrar");

        btnEntrar.setOnAction(e -> {
            String user = tfUser.getText().trim();
            String pass = pfPass.getText().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                lblErro.setText("Preencha todos os campos.");
                return;
            }

            if (rbAdmin.isSelected()) {
                TrabalhadorDAO dao = new TrabalhadorDAO();
                Trabalhador t = dao.login(user, pass);
                if (t != null) {
                    Sessao.login("admin", t.getIdTrabalhador(), t.getNomeTrabalhador());
                    LogFicheiro.escreverLog("Login efetuado (admin): " + t.getNomeTrabalhador());
                    mostrarPainelAdmin();
                } else {
                    lblErro.setText("Credenciais inválidas.");
                }
            } else {
                ClienteDAO dao = new ClienteDAO();
                Cliente c = dao.login(user, pass);
                if (c != null) {
                    Sessao.login("cliente", c.getIdCliente(), c.getNomeCliente());
                    LogFicheiro.escreverLog("Login efetuado (cliente): " + c.getNomeCliente());
                    mostrarPainelCliente();
                } else {
                    lblErro.setText("Credenciais inválidas.");
                }
            }
        });

        root.getChildren().addAll(titulo, sub, toggle, tfUser, pfPass, btnEntrar, lblErro);
        stage.setScene(new Scene(root, 850, 600));
    }

    public void mostrarPainelAdmin() {
        PainelAdmin painel = new PainelAdmin(this);
        stage.setScene(new Scene(painel.getView(), 1050, 680));
    }

    public void mostrarPainelCliente() {
        PainelCliente painel = new PainelCliente(this);
        stage.setScene(new Scene(painel.getView(), 1050, 680));
    }

    public static void main(String[] args) {
        launch(args);
    }
}