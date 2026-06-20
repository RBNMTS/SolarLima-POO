package solarpoo.ui;

import solarpoo.util.Sessao;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PainelAdmin {

    private final Main app;
    private BorderPane root;

    public PainelAdmin(Main app) {
        this.app = app;
    }

    public BorderPane getView() {
        root = new BorderPane();

        VBox menu = new VBox(8);
        menu.setPadding(new Insets(20, 10, 20, 10));
        menu.setStyle("-fx-background-color: #222831;");
        menu.setPrefWidth(220);

        Label titulo = new Label("SolarLima");
        titulo.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label ola = new Label("Olá, " + Sessao.getNome());
        ola.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 12px;");

        Button btnProdutos = botaoMenu("Produtos");
        Button btnClientes = botaoMenu("Clientes");
        Button btnPedidos = botaoMenu("Pedidos (Compras)");
        Button btnPedidosSimulacao = botaoMenu("Pedidos Simulação");
        Button btnPedidosManutencao = botaoMenu("Pedidos Manutenção");
        Button btnSimulacoes = botaoMenu("Simulações");
        Button btnManutencoes = botaoMenu("Manutenções");
        Button btnTrabalhadores = botaoMenu("Trabalhadores");
        Button btnRelatorio = botaoMenu("Relatório (ficheiro)");
        Button btnLog = botaoMenu("Log de Atividade");

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);

        Button btnSair = botaoMenu("Sair");

        menu.getChildren().addAll(titulo, ola, btnProdutos, btnClientes, btnPedidos,
                btnPedidosSimulacao, btnPedidosManutencao, btnSimulacoes, btnManutencoes,
                btnTrabalhadores, btnRelatorio, btnLog, espaco, btnSair);

        btnProdutos.setOnAction(e -> root.setCenter(new TelaProduto(true).getView()));
        btnClientes.setOnAction(e -> root.setCenter(new TelaCliente().getView()));
        btnPedidos.setOnAction(e -> root.setCenter(new TelaPedido(true).getView()));
        btnPedidosSimulacao.setOnAction(e -> root.setCenter(new TelaPedidoSimulacao(true).getView()));
        btnPedidosManutencao.setOnAction(e -> root.setCenter(new TelaPedidoManutencao(true).getView()));
        btnSimulacoes.setOnAction(e -> root.setCenter(new TelaSimulacao(true).getView()));
        btnManutencoes.setOnAction(e -> root.setCenter(new TelaManutencao(true).getView()));
        btnTrabalhadores.setOnAction(e -> root.setCenter(new TelaTrabalhador().getView()));
        btnRelatorio.setOnAction(e -> root.setCenter(new TelaRelatorio().getView()));
        btnLog.setOnAction(e -> root.setCenter(new TelaLog().getView()));
        btnSair.setOnAction(e -> {
            Sessao.logout();
            app.mostrarLogin();
        });

        root.setLeft(menu);
        root.setCenter(new TelaProduto(true).getView());

        return root;
    }

    private Button botaoMenu(String texto) {
        Button b = new Button(texto);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-background-color: #393e46; -fx-text-fill: white; -fx-alignment: CENTER-LEFT;");
        return b;
    }
}
