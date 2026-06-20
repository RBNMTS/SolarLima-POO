package solarpoo.dao;

import solarpoo.model.PedidoManutencao;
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

public class PedidoManutencaoDAO {

    public ArrayList<PedidoManutencao> listarTodos() {
        ArrayList<PedidoManutencao> lista = new ArrayList<>();
        String sql = "SELECT pm.*, c.nome_cliente FROM pedido_manutencao pm LEFT JOIN cliente c ON pm.id_cliente = c.id_cliente ORDER BY pm.data_pedido DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos de manutenção: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<PedidoManutencao> listarPorCliente(String idCliente) {
        ArrayList<PedidoManutencao> lista = new ArrayList<>();
        String sql = "SELECT pm.*, c.nome_cliente FROM pedido_manutencao pm LEFT JOIN cliente c ON pm.id_cliente = c.id_cliente WHERE pm.id_cliente=? ORDER BY pm.data_pedido DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idCliente));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos de manutenção do cliente: " + e.getMessage());
        }
        return lista;
    }

    public void inserir(PedidoManutencao p) throws DadosInvalidosException {
        if (p.getTipoManutencao() == null || p.getTipoManutencao().trim().isEmpty()) {
            throw new DadosInvalidosException("O tipo de manutenção é obrigatório.");
        }
        if (p.getPrioridade() == null || p.getPrioridade().trim().isEmpty()) {
            throw new DadosInvalidosException("A prioridade é obrigatória.");
        }
        String sql = "INSERT INTO pedido_manutencao (id_pedido_manutencao, data_pedido, tipo_manutencao, prioridade, descricao, estado, id_cliente) VALUES (?,?,?,?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(p.getIdPedidoManutencao()));
            ps.setDate(2, Date.valueOf(p.getDataPedido()));
            ps.setString(3, p.getTipoManutencao());
            ps.setString(4, p.getPrioridade());
            ps.setString(5, p.getDescricao());
            ps.setString(6, p.getEstado());
            ps.setInt(7, Integer.parseInt(p.getIdCliente()));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido de manutenção criado, id=" + p.getIdPedidoManutencao());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir pedido de manutenção: " + e.getMessage());
        }
    }

    public void atualizarEstado(String id, String novoEstado) {
        String sql = "UPDATE pedido_manutencao SET estado=? WHERE id_pedido_manutencao=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, novoEstado);
            ps.setInt(2, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido de manutenção " + id + " alterado para " + novoEstado);
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar estado do pedido de manutenção: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM pedido_manutencao WHERE id_pedido_manutencao=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido de manutenção eliminado, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar pedido de manutenção: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_pedido_manutencao), 0) + 1 FROM pedido_manutencao";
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

    private PedidoManutencao mapear(ResultSet rs) throws SQLException {
        PedidoManutencao p = new PedidoManutencao(
            String.valueOf(rs.getInt("id_pedido_manutencao")),
            rs.getDate("data_pedido").toLocalDate(),
            rs.getString("tipo_manutencao"),
            rs.getString("prioridade"),
            rs.getString("descricao"),
            rs.getString("estado"),
            String.valueOf(rs.getInt("id_cliente"))
        );
        try {
            p.setNomeCliente(rs.getString("nome_cliente"));
        } catch (SQLException ignorada) {}
        return p;
    }
}
