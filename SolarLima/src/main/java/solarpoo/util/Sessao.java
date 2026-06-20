package solarpoo.util;

public class Sessao {

    private static String perfil;
    private static String idUtilizador;
    private static String nome;

    public static void login(String perfil, String id, String nome) {
        Sessao.perfil = perfil;
        Sessao.idUtilizador = id;
        Sessao.nome = nome;
    }

    public static void logout() {
        perfil = null;
        idUtilizador = null;
        nome = null;
    }

    public static boolean isAdmin() {
        return perfil != null && perfil.equals("admin");
    }

    public static boolean isCliente() {
        return perfil != null && perfil.equals("cliente");
    }

    public static String getIdUtilizador() {
        return idUtilizador;
    }

    public static String getNome() {
        return nome;
    }
}
