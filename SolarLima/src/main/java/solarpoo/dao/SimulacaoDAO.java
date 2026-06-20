package solarpoo.dao;

import solarpoo.model.Simulacao;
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

public class SimulacaoDAO {

    public ArrayList<Simulacao> listarTodos() {
        ArrayList<Simulacao> lista = new ArrayList<>();
        String sql = "SELECT s.*, t.nome_trabalhador FROM simulacao s LEFT JOIN trabalhador t ON s.id_trabalhador = t.id_trabalhador ORDER BY s.id_simulacao";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar simulações: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Simulacao> listarPorTrabalhador(String idTrabalhador) {
        ArrayList<Simulacao> lista = new ArrayList<>();
        String sql = "SELECT s.*, t.nome_trabalhador FROM simulacao s LEFT JOIN trabalhador t ON s.id_trabalhador = t.id_trabalhador WHERE s.id_trabalhador=? ORDER BY s.data_simulacao DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idTrabalhador));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar simulações do trabalhador: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Simulacao> listarPorCliente(String idCliente) {
        ArrayList<Simulacao> lista = new ArrayList<>();
        String sql = "SELECT s.*, t.nome_trabalhador FROM simulacao s LEFT JOIN trabalhador t ON s.id_trabalhador = t.id_trabalhador WHERE s.id_cliente=? ORDER BY s.data_simulacao DESC";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idCliente));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar simulações do cliente: " + e.getMessage());
        }
        return lista;
    }

    public void inserir(Simulacao s) throws DadosInvalidosException {
        // Validar quantidade apenas se for criada pelo admin (quando tem tipo_ps definido)
        if (s.getTipoPs() != null && !s.getTipoPs().trim().isEmpty() && s.getQuantidade() <= 0) {
            throw new DadosInvalidosException("A quantidade de painéis tem de ser maior que zero.");
        }
        String sql = "INSERT INTO simulacao (id_simulacao, data_simulacao, observacoes, apontamentos, tipo_ps, quantidade, preco_total, id_trabalhador, id_cliente) VALUES (?,?,?,?,?,?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(s.getIdSimulacao()));
            ps.setDate(2, Date.valueOf(s.getDataSimulacao()));
            ps.setString(3, s.getObservacoes());
            ps.setString(4, s.getApontamentos());
            ps.setString(5, s.getTipoPs());
            ps.setInt(6, s.getQuantidade());
            ps.setDouble(7, s.getPrecoTotal());
            if (s.getIdTrabalhador() != null && !s.getIdTrabalhador().trim().isEmpty()) {
                ps.setInt(8, Integer.parseInt(s.getIdTrabalhador()));
            } else {
                ps.setNull(8, java.sql.Types.INTEGER);
            }
            if (s.getIdCliente() != null && !s.getIdCliente().trim().isEmpty()) {
                ps.setInt(9, Integer.parseInt(s.getIdCliente()));
            } else {
                ps.setNull(9, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
            LogFicheiro.escreverLog("Simulação criada, id=" + s.getIdSimulacao());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir simulação: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM simulacao WHERE id_simulacao=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Simulação eliminada, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar simulação: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_simulacao), 0) + 1 FROM simulacao";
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

    private Simulacao mapear(ResultSet rs) throws SQLException {
        Simulacao s = new Simulacao(
            String.valueOf(rs.getInt("id_simulacao")),
            rs.getDate("data_simulacao").toLocalDate(),
            rs.getString("observacoes"),
            rs.getString("apontamentos"),
            rs.getString("tipo_ps"),
            rs.getInt("quantidade"),
            rs.getDouble("preco_total"),
            String.valueOf(rs.getInt("id_trabalhador"))
        );
        try {
            int idCli = rs.getInt("id_cliente");
            if (!rs.wasNull()) {
                s.setIdCliente(String.valueOf(idCli));
            }
        } catch (SQLException ignorada) {}
        try {
            s.setNomeTrabalhador(rs.getString("nome_trabalhador"));
        } catch (SQLException ignorada) {}
        return s;
    }
}
