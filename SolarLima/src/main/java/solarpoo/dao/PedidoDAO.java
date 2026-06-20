package solarpoo.dao;

import solarpoo.model.Pedido;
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

public class PedidoDAO {

    public ArrayList<Pedido> listarTodos() {
        ArrayList<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nome_cliente FROM pedido p LEFT JOIN cliente c ON p.id_cliente = c.id_cliente ORDER BY p.id_pedido::INTEGER";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Pedido> listarPorCliente(String idCliente) {
        ArrayList<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nome_cliente FROM pedido p LEFT JOIN cliente c ON p.id_cliente = c.id_cliente WHERE p.id_cliente=? ORDER BY p.data DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idCliente));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos do cliente: " + e.getMessage());
        }
        return lista;
    }

    public void inserir(Pedido p) throws DadosInvalidosException {
        if (p.getTotal() < 0) {
            throw new DadosInvalidosException("O total do pedido não pode ser negativo.");
        }
        String sql = "INSERT INTO pedido (id_pedido, data, estado, total, id_cliente, id_simulacao) VALUES (?,?,?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(p.getIdPedido()));
            ps.setDate(2, Date.valueOf(p.getData()));
            ps.setString(3, p.getEstado());
            ps.setDouble(4, p.getTotal());
            ps.setInt(5, Integer.parseInt(p.getIdCliente()));
            if (p.getIdSimulacao() != null && !p.getIdSimulacao().trim().isEmpty() && !p.getIdSimulacao().equals("0")) {
                ps.setInt(6, Integer.parseInt(p.getIdSimulacao()));
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido criado, id=" + p.getIdPedido());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir pedido: " + e.getMessage());
        }
    }

    public void atualizarEstado(String idPedido, String novoEstado) {
        String sql = "UPDATE pedido SET estado=? WHERE id_pedido=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, novoEstado);
            ps.setInt(2, Integer.parseInt(idPedido));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Estado do pedido " + idPedido + " alterado para " + novoEstado);
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar estado do pedido: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM pedido WHERE id_pedido=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Pedido eliminado, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar pedido: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_pedido), 0) + 1 FROM pedido";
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

    private Pedido mapear(ResultSet rs) throws SQLException {
        String idSimulacao = null;
        int simId = rs.getInt("id_simulacao");
        if (!rs.wasNull()) {
            idSimulacao = String.valueOf(simId);
        }
        Pedido p = new Pedido(
            String.valueOf(rs.getInt("id_pedido")),
            rs.getDate("data").toLocalDate(),
            rs.getString("estado"),
            rs.getDouble("total"),
            String.valueOf(rs.getInt("id_cliente")),
            idSimulacao
        );
        try {
            p.setNomeCliente(rs.getString("nome_cliente"));
        } catch (SQLException ignorada) {
        }
        return p;
    }
}
