package solarpoo.dao;

import solarpoo.model.Produto;
import solarpoo.exception.DadosInvalidosException;
import solarpoo.exception.StockInsuficienteException;
import solarpoo.util.LigacaoBD;
import solarpoo.util.LogFicheiro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ProdutoDAO {

    public ArrayList<Produto> listarTodos() {
        ArrayList<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produto ORDER BY id_produto";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar produtos: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Produto> pesquisarPorNome(String termo) {
        ArrayList<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produto WHERE LOWER(nome) LIKE LOWER(?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + termo + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro na pesquisa de produtos: " + e.getMessage());
        }
        return lista;
    }

    public void inserir(Produto p) throws DadosInvalidosException {
        validar(p);
        String sql = "INSERT INTO produto (id_produto, nome, descricao, preco, potencia, quantidade, localizacao) VALUES (?,?,?,?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(p.getIdProduto()));
            ps.setString(2, p.getNome());
            ps.setString(3, p.getDescricao());
            ps.setDouble(4, p.getPreco());
            ps.setDouble(5, p.getPotencia());
            ps.setInt(6, p.getQuantidade());
            ps.setString(7, p.getLocalizacao());
            ps.executeUpdate();
            LogFicheiro.escreverLog("Produto inserido: " + p.getNome());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir produto: " + e.getMessage());
        }
    }

    public void atualizar(Produto p) throws DadosInvalidosException {
        validar(p);
        String sql = "UPDATE produto SET nome=?, descricao=?, preco=?, potencia=?, quantidade=?, localizacao=? WHERE id_produto=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setDouble(3, p.getPreco());
            ps.setDouble(4, p.getPotencia());
            ps.setInt(5, p.getQuantidade());
            ps.setString(6, p.getLocalizacao());
            ps.setInt(7, Integer.parseInt(p.getIdProduto()));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Produto atualizado: " + p.getNome());
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar produto: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM produto WHERE id_produto=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Produto eliminado, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar produto: " + e.getMessage());
        }
    }


    public void venderProduto(Produto p, int qtd) throws StockInsuficienteException {
        p.retirarStock(qtd);

        String sql = "UPDATE produto SET quantidade=? WHERE id_produto=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, p.getQuantidade());
            ps.setInt(2, Integer.parseInt(p.getIdProduto()));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Venda registada: " + qtd + "x " + p.getNome());
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar stock: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_produto), 0) + 1 FROM produto";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) return rs.getString(1);
        } catch (SQLException e) {
            System.out.println("Erro ao calcular próximo id: " + e.getMessage());
        }
        return "1";
    }

    // valida os dados antes de meter na BD -- exemplo pratico das excecoes proprias
    private void validar(Produto p) throws DadosInvalidosException {
        if (p.getNome() == null || p.getNome().trim().isEmpty()) {
            throw new DadosInvalidosException("O nome do produto é obrigatório.");
        }
        if (p.getPreco() < 0) {
            throw new DadosInvalidosException("O preço não pode ser negativo.");
        }
        if (p.getQuantidade() < 0) {
            throw new DadosInvalidosException("A quantidade não pode ser negativa.");
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
                String.valueOf(rs.getInt("id_produto")),
                rs.getString("nome"),
                rs.getString("descricao"),
                Double.parseDouble(rs.getString("preco").replace(",", ".")),
                rs.getDouble("potencia"),
                rs.getInt("quantidade"),
                rs.getString("localizacao")
        );
    }
}