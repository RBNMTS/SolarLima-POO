package solarpoo.ui;

import solarpoo.util.Sessao;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PainelCliente {

    private final Main app;
    private BorderPane root;

    public PainelCliente(Main app) {
        this.app = app;
    }

    public BorderPane getView() {
        root = new BorderPane();

        VBox menu = new VBox(8);
        menu.setPadding(new Insets(20, 10, 20, 10));
        menu.setStyle("-fx-background-color: #222831;");
        menu.setPrefWidth(200);

        Label titulo = new Label("SolarLima");
        titulo.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label ola = new Label("Olá, " + Sessao.getNome());
        ola.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 12px;");

        Button btnCatalogo = botaoMenu("Catálogo");
        Button btnPedidos = botaoMenu("Os Meus Pedidos");
        Button btnSimulacoes = botaoMenu("Simulações");
        Button btnManutencoes = botaoMenu("Manutenções");
        Button btnPerfil = botaoMenu("O Meu Perfil");

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);

        Button btnSair = botaoMenu("Sair");

        menu.getChildren().addAll(titulo, ola, btnCatalogo, btnPedidos, btnSimulacoes, btnManutencoes, btnPerfil, espaco, btnSair);

        btnCatalogo.setOnAction(e -> {
            TelaProduto telaProduto = new TelaProduto(false);
            telaProduto.setOnPedidoCriado(() -> root.setCenter(new TelaPedido(false).getView()));
            root.setCenter(telaProduto.getView());
        });
        btnPedidos.setOnAction(e -> root.setCenter(new TelaPedido(false).getView()));
        btnSimulacoes.setOnAction(e -> root.setCenter(new TelaPedidoSimulacao(false).getView()));
        btnManutencoes.setOnAction(e -> root.setCenter(new TelaPedidoManutencao(false).getView()));
        btnPerfil.setOnAction(e -> root.setCenter(new TelaPerfil().getView()));
        btnSair.setOnAction(e -> {
            Sessao.logout();
            app.mostrarLogin();
        });

        root.setLeft(menu);
        TelaProduto telaProdutoInicial = new TelaProduto(false);
        telaProdutoInicial.setOnPedidoCriado(() -> root.setCenter(new TelaPedido(false).getView()));
        root.setCenter(telaProdutoInicial.getView());

        return root;
    }

    private Button botaoMenu(String texto) {
        Button b = new Button(texto);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-background-color: #393e46; -fx-text-fill: white; -fx-alignment: CENTER-LEFT;");
        return b;
    }
}
