package solarpoo.ui;

import solarpoo.dao.PedidoDAO;
import solarpoo.dao.ProdutoDAO;
import solarpoo.model.Pedido;
import solarpoo.model.Produto;
import solarpoo.exception.DadosInvalidosException;
import solarpoo.exception.StockInsuficienteException;
import solarpoo.util.Sessao;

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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TelaProduto {

    private final ProdutoDAO dao = new ProdutoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private TableView<Produto> tabela;
    private ObservableList<Produto> dados;
    private final boolean isAdmin;

    private final Map<Produto, Integer> carrinho = new HashMap<>();
    private Label lblCarrinho;

    private Runnable onPedidoCriado;

    public TelaProduto(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    public void setOnPedidoCriado(Runnable callback) {
        this.onPedidoCriado = callback;
    }

    @SuppressWarnings("unchecked")
    public VBox getView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label titulo = new Label(isAdmin ? "Gestão de Produtos" : "Catálogo de Produtos");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox pesquisa = new HBox(10);
        TextField tfPesquisa = new TextField();
        tfPesquisa.setPromptText("Pesquisar por nome...");
        Button btnPesquisar = new Button("Pesquisar");
        Button btnLimpar = new Button("Limpar");
        pesquisa.getChildren().addAll(tfPesquisa, btnPesquisar, btnLimpar);

        btnPesquisar.setOnAction(e -> dados.setAll(dao.pesquisarPorNome(tfPesquisa.getText())));
        btnLimpar.setOnAction(e -> {
            tfPesquisa.clear();
            dados.setAll(dao.listarTodos());
        });

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Produto, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idProduto"));

        TableColumn<Produto, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        TableColumn<Produto, Double> colPreco = new TableColumn<>("Preço (€)");
        colPreco.setCellValueFactory(new PropertyValueFactory<>("preco"));

        TableColumn<Produto, Double> colPotencia = new TableColumn<>("Potência (W)");
        colPotencia.setCellValueFactory(new PropertyValueFactory<>("potencia"));

        TableColumn<Produto, Integer> colQtd = new TableColumn<>("Stock");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));

        TableColumn<Produto, String> colLocal = new TableColumn<>("Localização");
        colLocal.setCellValueFactory(new PropertyValueFactory<>("localizacao"));

        tabela.getColumns().addAll(colId, colNome, colPreco, colPotencia, colQtd, colLocal);

        ArrayList<Produto> lista = dao.listarTodos();
        dados = FXCollections.observableArrayList(lista);
        tabela.setItems(dados);

        root.getChildren().addAll(titulo, pesquisa, tabela);

        if (isAdmin) {
            HBox botoes = new HBox(10);
            Button btnAdicionar = new Button("Adicionar");
            Button btnEditar = new Button("Editar");
            Button btnEliminar = new Button("Eliminar");
            Button btnVender = new Button("Registar Venda");

            btnAdicionar.setOnAction(e -> abrirFormulario(null));
            btnEditar.setOnAction(e -> {
                Produto sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) abrirFormulario(sel);
                else alerta("Seleciona um produto.");
            });
            btnEliminar.setOnAction(e -> {
                Produto sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    dao.eliminar(sel.getIdProduto());
                    dados.setAll(dao.listarTodos());
                } else alerta("Seleciona um produto.");
            });
            btnVender.setOnAction(e -> {
                Produto sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) registarVenda(sel);
                else alerta("Seleciona um produto.");
            });

            botoes.getChildren().addAll(btnAdicionar, btnEditar, btnEliminar, btnVender);
            root.getChildren().add(botoes);
        } else {
            lblCarrinho = new Label("Carrinho: vazio");
            lblCarrinho.setStyle("-fx-font-size: 13px; -fx-text-fill: #333;");

            HBox botoesCliente = new HBox(10);
            Button btnAdicionarCarrinho = new Button("Adicionar ao Carrinho");
            Button btnVerCarrinho = new Button("Ver Carrinho");
            Button btnFinalizarPedido = new Button("Finalizar Pedido");
            btnFinalizarPedido.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

            btnAdicionarCarrinho.setOnAction(e -> {
                Produto sel = tabela.getSelectionModel().getSelectedItem();
                if (sel != null) adicionarAoCarrinho(sel);
                else alerta("Seleciona um produto do catálogo.");
            });
            btnVerCarrinho.setOnAction(e -> verCarrinho());
            btnFinalizarPedido.setOnAction(e -> finalizarPedido());

            botoesCliente.getChildren().addAll(btnAdicionarCarrinho, btnVerCarrinho, btnFinalizarPedido);
            root.getChildren().addAll(lblCarrinho, botoesCliente);
        }

        return root;
    }

    private void adicionarAoCarrinho(Produto produto) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Adicionar ao Carrinho - " + produto.getNome());

        Label lblPreco = new Label("Preço unitário: " + produto.getPreco() + " €");
        Label lblStock = new Label("Stock disponível: " + produto.getQuantidade());

        TextField tfQtd = new TextField("1");
        tfQtd.setPromptText("Quantidade");

        VBox content = new VBox(10, lblPreco, lblStock, new Label("Quantidade:"), tfQtd);
        content.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int qtd = Integer.parseInt(tfQtd.getText());
                    if (qtd <= 0) {
                        alerta("A quantidade deve ser maior que zero.");
                        return null;
                    }
                    if (qtd > produto.getQuantidade()) {
                        alerta("Stock insuficiente! Disponível: " + produto.getQuantidade());
                        return null;
                    }
                    return qtd;
                } catch (NumberFormatException ex) {
                    alerta("Quantidade inválida.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(qtd -> {
            carrinho.merge(produto, qtd, Integer::sum);
            atualizarLabelCarrinho();
            new Alert(Alert.AlertType.INFORMATION, qtd + "x " + produto.getNome() + " adicionado ao carrinho!").showAndWait();
        });
    }

    // Mostra o conteúdo do carrinho
    private void verCarrinho() {
        if (carrinho.isEmpty()) {
            alerta("O carrinho está vazio.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        double totalGeral = 0;
        for (Map.Entry<Produto, Integer> entry : carrinho.entrySet()) {
            Produto p = entry.getKey();
            int qtd = entry.getValue();
            double subtotal = p.getPreco() * qtd;
            totalGeral += subtotal;
            sb.append(qtd).append("x ").append(p.getNome())
              .append(" - ").append(subtotal).append(" €\n");
        }
        sb.append("\nTotal: ").append(totalGeral).append(" €");

        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Carrinho de Compras");
        info.setHeaderText("Produtos no carrinho:");
        info.setContentText(sb.toString());
        info.showAndWait();
    }

    private void finalizarPedido() {
        if (carrinho.isEmpty()) {
            alerta("O carrinho está vazio. Adicione produtos antes de finalizar.");
            return;
        }

        double totalGeral = 0;
        StringBuilder resumo = new StringBuilder();
        for (Map.Entry<Produto, Integer> entry : carrinho.entrySet()) {
            Produto p = entry.getKey();
            int qtd = entry.getValue();
            double subtotal = p.getPreco() * qtd;
            totalGeral += subtotal;
            resumo.append(qtd).append("x ").append(p.getNome()).append(" (").append(subtotal).append(" €)\n");
        }
        resumo.append("\nTotal: ").append(totalGeral).append(" €\n\nConfirmar pedido?");

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION, resumo.toString(), ButtonType.YES, ButtonType.NO);
        confirmacao.setTitle("Confirmar Pedido");
        confirmacao.setHeaderText("Resumo do Pedido");

        double totalFinal = totalGeral;
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.YES) {
                try {
                    for (Map.Entry<Produto, Integer> entry : carrinho.entrySet()) {
                        dao.venderProduto(entry.getKey(), entry.getValue());
                    }

                    Pedido pedido = new Pedido(pedidoDAO.proximoId(), LocalDate.now(), "Pendente", totalFinal,
                            Sessao.getIdUtilizador(), "0");
                    pedidoDAO.inserir(pedido);

                    carrinho.clear();
                    atualizarLabelCarrinho();
                    dados.setAll(dao.listarTodos());

                    new Alert(Alert.AlertType.INFORMATION, "Pedido criado com sucesso!").showAndWait();

                    if (onPedidoCriado != null) {
                        onPedidoCriado.run();
                    }
                } catch (StockInsuficienteException ex) {
                    alerta(ex.getMessage());
                } catch (DadosInvalidosException ex) {
                    alerta(ex.getMessage());
                }
            }
        });
    }

    private void atualizarLabelCarrinho() {
        if (carrinho.isEmpty()) {
            lblCarrinho.setText("Carrinho: vazio");
        } else {
            int totalItens = carrinho.values().stream().mapToInt(Integer::intValue).sum();
            double totalPreco = carrinho.entrySet().stream()
                    .mapToDouble(e -> e.getKey().getPreco() * e.getValue()).sum();
            lblCarrinho.setText("Carrinho: " + totalItens + " item(s) - Total: " + String.format("%.2f", totalPreco) + " €");
        }
    }

    private void registarVenda(Produto produto) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Registar venda de " + produto.getNome());

        TextField tfQtd = new TextField();
        tfQtd.setPromptText("Quantidade a vender");

        VBox content = new VBox(10, new Label("Stock atual: " + produto.getQuantidade()), tfQtd);
        content.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    return Integer.parseInt(tfQtd.getText());
                } catch (NumberFormatException ex) {
                    alerta("Quantidade inválida.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(qtd -> {
            try {
                dao.venderProduto(produto, qtd);
                dados.setAll(dao.listarTodos());
                new Alert(Alert.AlertType.INFORMATION, "Venda registada com sucesso!").showAndWait();
            } catch (StockInsuficienteException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage() + "\nStock disponível: " + ex.getStockDisponivel()).showAndWait();
            }
        });
    }

    private void abrirFormulario(Produto produto) {
        Dialog<Produto> dialog = new Dialog<>();
        dialog.setTitle(produto == null ? "Adicionar Produto" : "Editar Produto");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        TextField tfNome = new TextField();
        TextArea taDescricao = new TextArea();
        taDescricao.setPrefRowCount(3);
        TextField tfPreco = new TextField();
        TextField tfPotencia = new TextField();
        TextField tfQuantidade = new TextField();
        TextField tfLocalizacao = new TextField();

        if (produto != null) {
            tfNome.setText(produto.getNome());
            taDescricao.setText(produto.getDescricao());
            tfPreco.setText(String.valueOf(produto.getPreco()));
            tfPotencia.setText(String.valueOf(produto.getPotencia()));
            tfQuantidade.setText(String.valueOf(produto.getQuantidade()));
            tfLocalizacao.setText(produto.getLocalizacao());
        }

        content.getChildren().addAll(
                new Label("Nome:"), tfNome,
                new Label("Descrição:"), taDescricao,
                new Label("Preço (€):"), tfPreco,
                new Label("Potência (W):"), tfPotencia,
                new Label("Quantidade:"), tfQuantidade,
                new Label("Localização:"), tfLocalizacao
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    Produto p;
                    if (produto != null) {
                        p = produto;
                    } else {
                        p = new Produto(dao.proximoId(), "", "", 0, 0, 0, "");
                    }
                    p.setNome(tfNome.getText());
                    p.setDescricao(taDescricao.getText());
                    p.setPreco(Double.parseDouble(tfPreco.getText().replace(",", ".")));
                    p.setPotencia(Double.parseDouble(tfPotencia.getText()));
                    p.setQuantidade(Integer.parseInt(tfQuantidade.getText()));
                    p.setLocalizacao(tfLocalizacao.getText());
                    return p;
                } catch (NumberFormatException ex) {
                    alerta("Valores numéricos inválidos.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(p -> {
            try {
                if (produto == null) {
                    dao.inserir(p);
                } else {
                    dao.atualizar(p);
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
