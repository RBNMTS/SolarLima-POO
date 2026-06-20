package solarpoo.dao;

import solarpoo.model.Trabalhador;
import solarpoo.model.TecnicoMontagem;
import solarpoo.model.TecnicoManutencao;
import solarpoo.model.TecnicoSimulacao;
import solarpoo.exception.DadosInvalidosException;
import solarpoo.util.LigacaoBD;
import solarpoo.util.LogFicheiro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class TrabalhadorDAO {

    public ArrayList<Trabalhador> listarTodos() {
        ArrayList<Trabalhador> lista = new ArrayList<>();
        String sql = "SELECT * FROM trabalhador ORDER BY id_trabalhador";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(criarTrabalhador(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar trabalhadores: " + e.getMessage());
        }
        return lista;
    }

    public Trabalhador login(String nome, String numero) {
        String sql = "SELECT * FROM trabalhador WHERE nome_trabalhador = ? AND numero = ?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, nome);
            ps.setString(2, numero);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return criarTrabalhador(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erro no login: " + e.getMessage());
        }
        return null;
    }

    public void inserir(Trabalhador t) throws DadosInvalidosException {
        if (t.getNomeTrabalhador() == null || t.getNomeTrabalhador().trim().isEmpty()) {
            throw new DadosInvalidosException("O nome do trabalhador não pode estar vazio.");
        }
        String sql = "INSERT INTO trabalhador (id_trabalhador, nome_trabalhador, funcao, numero) VALUES (?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(t.getIdTrabalhador()));
            ps.setString(2, t.getNomeTrabalhador());
            ps.setString(3, t.getFuncao());
            ps.setString(4, t.getNumero());
            ps.executeUpdate();
            LogFicheiro.escreverLog("Trabalhador inserido: " + t.getNomeTrabalhador());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir trabalhador: " + e.getMessage());
        }
    }

    public void atualizar(Trabalhador t) {
        String sql = "UPDATE trabalhador SET nome_trabalhador=?, funcao=?, numero=? WHERE id_trabalhador=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, t.getNomeTrabalhador());
            ps.setString(2, t.getFuncao());
            ps.setString(3, t.getNumero());
            ps.setInt(4, Integer.parseInt(t.getIdTrabalhador()));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Trabalhador atualizado: " + t.getNomeTrabalhador());
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar trabalhador: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM trabalhador WHERE id_trabalhador=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Trabalhador eliminado, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar trabalhador: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_trabalhador), 0) + 1 FROM trabalhador";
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


    private Trabalhador criarTrabalhador(ResultSet rs) throws SQLException {
        String id = String.valueOf(rs.getInt("id_trabalhador"));
        String nome = rs.getString("nome_trabalhador");
        String funcao = rs.getString("funcao");
        String numero = rs.getString("numero");

        if (funcao.equals("Técnico de montagem")) {
            return new TecnicoMontagem(id, nome, numero);
        } else if (funcao.equals("Técnico de manutenção")) {
            return new TecnicoManutencao(id, nome, numero);
        } else {
            return new TecnicoSimulacao(id, nome, numero);
        }
    }
}
