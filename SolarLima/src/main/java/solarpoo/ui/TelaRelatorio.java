package solarpoo.ui;

import solarpoo.dao.ProdutoDAO;
import solarpoo.util.RelatorioStock;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TelaRelatorio {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label titulo = new Label("Relatório de Stock");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label explicacao = new Label(

        );
        explicacao.setWrapText(true);

        Label lblInfo = new Label("");

        Button btnGerar = new Button("Gerar e Guardar Relatório");
        Button btnCarregar = new Button("Carregar Último Relatório");

        btnGerar.setOnAction(e -> {
            RelatorioStock relatorio = new RelatorioStock(produtoDAO.listarTodos());
            RelatorioStock.guardar(relatorio);
            lblInfo.setText("Relatório guardado com " + relatorio.getTotalProdutos() + " produtos, em " + relatorio.getDataRelatorio());
        });

        btnCarregar.setOnAction(e -> {
            RelatorioStock relatorio = RelatorioStock.carregar();
            if (relatorio != null) {
                lblInfo.setText("Relatório de " + relatorio.getDataRelatorio() + " - Total de produtos: " + relatorio.getTotalProdutos());
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Ainda não existe nenhum relatório guardado. Gera um primeiro.").showAndWait();
            }
        });

        HBox botoes = new HBox(10, btnGerar, btnCarregar);

        root.getChildren().addAll(titulo, explicacao, botoes, lblInfo);
        return root;
    }
}
