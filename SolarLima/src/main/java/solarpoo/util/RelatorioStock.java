package solarpoo.util;

import solarpoo.model.Produto;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class RelatorioStock implements Serializable {

    private static final String CAMINHO = "dados/relatorio_stock.dat";

    private LocalDate dataRelatorio;
    private ArrayList<Produto> produtos;

    public RelatorioStock(ArrayList<Produto> produtos) {
        this.dataRelatorio = LocalDate.now();
        this.produtos = produtos;
    }

    public LocalDate getDataRelatorio() {
        return dataRelatorio;
    }

    public ArrayList<Produto> getProdutos() {
        return produtos;
    }

    public int getTotalProdutos() {
        return produtos.size();
    }

    public static void guardar(RelatorioStock relatorio) {
        try {
            FileOutputStream fos = new FileOutputStream(CAMINHO);
            ObjectOutputStream out = new ObjectOutputStream(fos);
            out.writeObject(relatorio);
            out.close();
            fos.close();
            LogFicheiro.escreverLog("Relatório de stock guardado (serializado) com " + relatorio.getTotalProdutos() + " produtos");
        } catch (IOException e) {
            System.out.println("Erro ao guardar relatório: " + e.getMessage());
        }
    }

    public static RelatorioStock carregar() {
        try {
            FileInputStream fis = new FileInputStream(CAMINHO);
            ObjectInputStream in = new ObjectInputStream(fis);
            RelatorioStock relatorio = (RelatorioStock) in.readObject();
            in.close();
            fis.close();
            return relatorio;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ainda não existe nenhum relatório guardado.");
            return null;
        }
    }
}
