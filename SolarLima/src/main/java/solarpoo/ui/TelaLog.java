package solarpoo.ui;

import solarpoo.util.LogFicheiro;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class TelaLog {

    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label("Log de Atividade (lido do ficheiro de texto)");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ListView<String> lista = new ListView<>();
        VBox.setVgrow(lista, Priority.ALWAYS);

        ArrayList<String> linhas = LogFicheiro.lerLog();
        lista.setItems(FXCollections.observableArrayList(linhas));

        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.setOnAction(e -> lista.setItems(FXCollections.observableArrayList(LogFicheiro.lerLog())));

        root.getChildren().addAll(titulo, lista, btnAtualizar);
        return root;
    }
}
