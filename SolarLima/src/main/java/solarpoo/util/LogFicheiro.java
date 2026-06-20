package solarpoo.util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;


public class LogFicheiro {

    private static final String CAMINHO = "dados/log_atividade.txt";


    public static void escreverLog(String mensagem) {
        try {
            FileWriter fw = new FileWriter(CAMINHO, true);
            String linha = LocalDateTime.now() + " | " + mensagem;
            fw.write(linha + System.lineSeparator());
            fw.close();
        } catch (IOException e) {
            System.out.println("Erro ao escrever no ficheiro de log: " + e.getMessage());
        }
    }

    public static ArrayList<String> lerLog() {
        ArrayList<String> linhas = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(CAMINHO));
            String linha = br.readLine();
            while (linha != null) {
                linhas.add(linha);
                linha = br.readLine();
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Ainda não existe ficheiro de log (" + e.getMessage() + ")");
        }
        return linhas;
    }
}
