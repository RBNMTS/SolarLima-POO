package solarpoo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class LigacaoBD {

    private static final String URL = "jdbc:postgresql://localhost:5432/SolarLima";
    private static final String USER = "postgres";
    private static final String PASSWORD = "ruben123";

    private static Connection ligacao;

    public static Connection getConnection() throws SQLException {
        if (ligacao == null || ligacao.isClosed()) {
            ligacao = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return ligacao;
    }

    public static void fechar() {
        try {
            if (ligacao != null && !ligacao.isClosed()) {
                ligacao.close();
            }
        } catch (SQLException e) {
            System.out.println("Erro ao fechar a ligação: " + e.getMessage());
        }
    }
}
