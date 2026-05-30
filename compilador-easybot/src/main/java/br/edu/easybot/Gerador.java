//Pega as peças validadas e monta o produto final o arquivo mcode
package br.edu.easybot;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Gerador {

    // Em vez de escrever direto, guardamos tudo em uma lista na memória
    private List<String> comandos = new ArrayList<>();

    // começa a gravar
    public Gerador() {
        // Por enquanto não faz nada, só prepara a lista
    }

    // A gente só guarda a instrução na lista, não escreve nada no disco ainda
    public void escrever(String opcode) {
        comandos.add(opcode);
    }

    // Escreve instrução + 1 argumento (ex: ALLOC x)
    public void escrever(String opcode, String arg1) {
        comandos.add(opcode + " " + arg1);
    }

    // Escreve instrução + 2 argumentos (ex: STORE x 10)
    public void escrever(String opcode, String arg1, String arg2) {
        comandos.add(opcode + " " + arg1 + " " + arg2);
    }

    // Escreve instrução + 3 argumentos (ex: MOV x y vel)
    public void escrever(String opcode, String arg1, String arg2, String arg3) {
        comandos.add(opcode + " " + arg1 + " " + arg2 + " " + arg3);
    }

    // Esse método a gente chama SÓ quando tem certeza que o código está OK
    public void salvarNoArquivo() {
        try {
            // Tenta criar o arquivo; se algo der errado, avisa
            PrintWriter writer = new PrintWriter(new FileWriter("saida.mcode"));
            for (String linha : comandos) {
                writer.println(linha);
            }
            writer.close();
            System.out.println("Arquivo 'saida.mcode' gerado com sucesso!");
        } catch (IOException ErroArquivo) {
            System.err.println("Erro ao gravar arquivo: " + ErroArquivo.getMessage());
        }
    }
}