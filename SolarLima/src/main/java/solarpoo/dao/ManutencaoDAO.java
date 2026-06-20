package solarpoo.dao;

import solarpoo.model.Manutencao;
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

public class ManutencaoDAO {

    public ArrayList<Manutencao> listarTodos() {
        ArrayList<Manutencao> lista = new ArrayList<>();
        String sql = "SELECT m.*, c.nome_cliente FROM manutencao m LEFT JOIN cliente c ON m.id_cliente = c.id_cliente ORDER BY m.data_manutencao DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar manutenções: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Manutencao> listarPorCliente(String idCliente) {
        ArrayList<Manutencao> lista = new ArrayList<>();
        String sql = "SELECT m.*, c.nome_cliente FROM manutencao m LEFT JOIN cliente c ON m.id_cliente = c.id_cliente WHERE m.id_cliente=? ORDER BY m.data_manutencao DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idCliente));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar manutenções do cliente: " + e.getMessage());
        }
        return lista;
    }

    public void inserir(Manutencao m) throws DadosInvalidosException {
        if (m.getDataManutencao() == null) {
            throw new DadosInvalidosException("A data da manutenção é obrigatória.");
        }
        if (m.getTipoManutencao() == null || m.getTipoManutencao().trim().isEmpty()) {
            throw new DadosInvalidosException("O tipo de manutenção é obrigatório.");
        }
        if (m.getPrioridade() == null || m.getPrioridade().trim().isEmpty()) {
            throw new DadosInvalidosException("A prioridade é obrigatória.");
        }
        String sql = "INSERT INTO manutencao (id_manutencao, data_manutencao, tipo_manutencao, descricao, prioridade, estado, id_cliente) VALUES (?,?,?,?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(m.getIdManutencao()));
            ps.setDate(2, Date.valueOf(m.getDataManutencao()));
            ps.setString(3, m.getTipoManutencao());
            ps.setString(4, m.getDescricao());
            ps.setString(5, m.getPrioridade());
            ps.setString(6, m.getEstado());
            ps.setInt(7, Integer.parseInt(m.getIdCliente()));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Manutenção agendada, id=" + m.getIdManutencao());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir manutenção: " + e.getMessage());
        }
    }

    public void atualizarEstado(String idManutencao, String novoEstado) {
        String sql = "UPDATE manutencao SET estado=? WHERE id_manutencao=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, novoEstado);
            ps.setInt(2, Integer.parseInt(idManutencao));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Estado da manutenção " + idManutencao + " alterado para " + novoEstado);
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar estado da manutenção: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM manutencao WHERE id_manutencao=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Manutenção eliminada, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar manutenção: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_manutencao), 0) + 1 FROM manutencao";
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

    private Manutencao mapear(ResultSet rs) throws SQLException {
        Manutencao m = new Manutencao(
            String.valueOf(rs.getInt("id_manutencao")),
            rs.getDate("data_manutencao").toLocalDate(),
            rs.getString("tipo_manutencao"),
            rs.getString("descricao"),
            rs.getString("prioridade"),
            rs.getString("estado"),
            String.valueOf(rs.getInt("id_cliente"))
        );
        try {
            m.setNomeCliente(rs.getString("nome_cliente"));
        } catch (SQLException ignorada) {}
        return m;
    }
}
