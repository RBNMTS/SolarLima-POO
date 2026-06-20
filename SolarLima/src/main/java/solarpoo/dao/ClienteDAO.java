package solarpoo.dao;

import solarpoo.model.Cliente;
import solarpoo.exception.DadosInvalidosException;
import solarpoo.util.LigacaoBD;
import solarpoo.util.LogFicheiro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ClienteDAO {

    public ArrayList<Cliente> listarTodos() {
        ArrayList<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY id_cliente";
        try {
            Connection con = LigacaoBD.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar clientes: " + e.getMessage());
        }
        return lista;
    }

    public Cliente buscarPorId(String id) {
        String sql = "SELECT * FROM cliente WHERE id_cliente=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.out.println("Erro ao buscar cliente: " + e.getMessage());
        }
        return null;
    }

    public Cliente login(String email, String nif) {
        String sql = "SELECT * FROM cliente WHERE email=? AND nif=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, nif);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.out.println("Erro no login: " + e.getMessage());
        }
        return null;
    }

    public void inserir(Cliente c) throws DadosInvalidosException {
        validar(c);
        String sql = "INSERT INTO cliente (id_cliente, nome_cliente, nif, morada, contacto, email, id_simulacao) VALUES (?,?,?,?,?,?,?)";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(c.getIdCliente()));
            ps.setString(2, c.getNomeCliente());
            ps.setString(3, c.getNif());
            ps.setString(4, c.getMorada());
            ps.setString(5, c.getContacto());
            ps.setString(6, c.getEmail());
            if (c.getIdSimulacao() != null && !c.getIdSimulacao().trim().isEmpty()) {
                ps.setInt(7, Integer.parseInt(c.getIdSimulacao()));
            } else {
                ps.setNull(7, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
            LogFicheiro.escreverLog("Cliente registado: " + c.getNomeCliente());
        } catch (SQLException e) {
            System.out.println("Erro ao inserir cliente: " + e.getMessage());
        }
    }

    public void atualizar(Cliente c) throws DadosInvalidosException {
        validar(c);
        String sql = "UPDATE cliente SET nome_cliente=?, nif=?, morada=?, contacto=?, email=? WHERE id_cliente=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, c.getNomeCliente());
            ps.setString(2, c.getNif());
            ps.setString(3, c.getMorada());
            ps.setString(4, c.getContacto());
            ps.setString(5, c.getEmail());
            ps.setInt(6, Integer.parseInt(c.getIdCliente()));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Cliente atualizado: " + c.getNomeCliente());
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar cliente: " + e.getMessage());
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM cliente WHERE id_cliente=?";
        try {
            Connection con = LigacaoBD.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            LogFicheiro.escreverLog("Cliente eliminado, id=" + id);
        } catch (SQLException e) {
            System.out.println("Erro ao eliminar cliente: " + e.getMessage());
        }
    }

    public String proximoId() {
        String sql = "SELECT COALESCE(MAX(id_cliente), 0) + 1 FROM cliente";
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

    private void validar(Cliente c) throws DadosInvalidosException {
        if (c.getNomeCliente() == null || c.getNomeCliente().trim().isEmpty()) {
            throw new DadosInvalidosException("O nome do cliente é obrigatório.");
        }
        if (c.getNif() == null || c.getNif().trim().length() != 9) {
            throw new DadosInvalidosException("O NIF deve ter 9 dígitos.");
        }
        if (c.getEmail() == null || !c.getEmail().contains("@")) {
            throw new DadosInvalidosException("O email introduzido não é válido.");
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                String.valueOf(rs.getInt("id_cliente")),
                rs.getString("nome_cliente"),
                rs.getString("nif"),
                rs.getString("morada"),
                rs.getString("contacto"),
                rs.getString("email"),
                rs.getString("id_simulacao")
        );
    }
}