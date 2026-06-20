package solarpoo.ui;

import solarpoo.dao.ClienteDAO;
import solarpoo.model.Cliente;
import solarpoo.exception.DadosInvalidosException;
import solarpoo.util.Sessao;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class TelaPerfil {

    private final ClienteDAO dao = new ClienteDAO();

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label titulo = new Label("O Meu Perfil");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Cliente c = dao.buscarPorId(Sessao.getIdUtilizador());
        if (c == null) {
            root.getChildren().addAll(titulo, new Label("Não foi possível carregar os dados."));
            return root;
        }

        VBox content = new VBox(8);
        content.setPadding(new Insets(20));

        TextField tfNome = new TextField(c.getNomeCliente());
        TextField tfEmail = new TextField(c.getEmail());
        TextField tfContacto = new TextField(c.getContacto());
        TextField tfMorada = new TextField(c.getMorada());
        TextField tfNif = new TextField(c.getNif());
        tfNif.setEditable(false);

        content.getChildren().addAll(
                new Label("Nome:"), tfNome,
                new Label("NIF:"), tfNif,
                new Label("Email:"), tfEmail,
                new Label("Contacto:"), tfContacto,
                new Label("Morada:"), tfMorada
        );

        Button btnGuardar = new Button("Guardar Alterações");
        Label lblMsg = new Label("");

        btnGuardar.setOnAction(e -> {
            c.setNomeCliente(tfNome.getText());
            c.setEmail(tfEmail.getText());
            c.setContacto(tfContacto.getText());
            c.setMorada(tfMorada.getText());
            try {
                dao.atualizar(c);
                lblMsg.setText("Dados atualizados com sucesso!");
                lblMsg.setTextFill(Color.GREEN);
            } catch (DadosInvalidosException ex) {
                lblMsg.setText(ex.getMessage());
                lblMsg.setTextFill(Color.RED);
            }
        });

        root.getChildren().addAll(titulo, content, btnGuardar, lblMsg);
        return root;
    }
}