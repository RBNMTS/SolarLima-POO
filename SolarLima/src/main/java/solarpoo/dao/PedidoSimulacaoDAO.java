package solarpoo.dao;

import solarpoo.model.PedidoSimulacao;
import solarpoo.exception.DadosInvalidosException;
import solarpoo.util.LigacaoBD;
import solarpoo.util.LogFicheiro;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class PedidoSimulacaoDAO {

    public ArrayList<PedidoSimulacao> listarTodos() {
        ArrayList<PedidoSimulacao> lista = new ArrayList<>();
        String sql = "SELECT ps.*, c.nome_cliente FROM pedido_simulacao ps LEFT JOIN cliente c ON ps.id_cliente = c.id_cliente ORDER BY ps.data_pedido DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos de simulação: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<PedidoSimulacao> listarPorCliente(String idCliente) {
        ArrayList<PedidoSimulacao> lista = new ArrayList<>();
        String sql = "SELECT ps.*, c.nome_cliente FROM pedido_simulacao ps LEFT JOIN cliente c ON ps.id_cliente = c.id_cliente WHERE ps.id_cliente=? ORDER BY ps.data_pedido DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idCliente));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos de simulação do cliente: " + e.getMessage());
        }
        return lista;
    }

    public void inserir(PedidoSimulacao p) throws DadosInvalidosException {
        if (p.getLocalizacao() == null || p.getLocalizacao().trim().isEmpty()) {
            throw new DadosInvalidosException("A localização é obrigatória.");
        }
        String sql = "INSERT INTO pedido_simulacao (id_pedido_simulacao, data_pedido, localizacao, observacoes, estado, id_cliente) VALUES (?,?,?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(p.getIdPedidoSimulacao()));
            ps.setDate(2, Date.valueOf(p.getDataPedido()));
            ps.setString(3, p.getLocalizacao());
            ps.setString(4, p.getObservacoes());
            ps.setString(5, p.getEstado());
            ps.setInt(6, Integer.parseInt(p.getIdCliente()));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido de simulação criado, id=" + p.getIdPedidoSimulacao());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir pedido de simulação: " + e.getMessage());
        }
    }

    public void atualizarEstado(String id, String novoEstado) {
        String sql = "UPDATE pedido_simulacao SET estado=? WHERE id_pedido_simulacao=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, novoEstado);
            ps.setInt(2, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido de simulação " + id + " alterado para " + novoEstado);
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar estado do pedido de simulação: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM pedido_simulacao WHERE id_pedido_simulacao=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido de simulação eliminado, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar pedido de simulação: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_pedido_simulacao), 0) + 1 FROM pedido_simulacao";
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

    private PedidoSimulacao mapear(ResultSet rs) throws SQLException {
        PedidoSimulacao p = new PedidoSimulacao(
            String.valueOf(rs.getInt("id_pedido_simulacao")),
            rs.getDate("data_pedido").toLocalDate(),
            rs.getString("localizacao"),
            rs.getString("observacoes"),
            rs.getString("estado"),
            String.valueOf(rs.getInt("id_cliente"))
        );
        try {
            p.setNomeCliente(rs.getString("nome_cliente"));
        } catch (SQLException ignorada) {}
        return p;
    }
}
