// "caderninho de memórias" do compilador ele guarda o nome e o tipo de cada variável para consultarmos depois.
package br.edu.easybot;

import java.util.HashMap;
import java.util.Map;

public class TabelaSimbolos {
    
    // Aqui criamos o "caderno" 
    // O nome da variável é a "chave" e o tipo dela (NUMERO ou LOGICO) é o "valor".
    private final Map<String, String> simbolos = new HashMap<>();

    // Esse método é como escrever uma linha nova no caderno.
    public void adicionar(String nome, String tipo) {
        simbolos.put(nome, tipo);
    }

    // conferir se uma variável já existe no caderno. uma variável que não foi declarada, o compilador vai saber por aqui.
    public boolean existe(String nome) {
        return simbolos.containsKey(nome);
    }

    // verifica no caderno qual tipo de variavel é NUMERO ou LOGICO antes de fazer contas.
    public String getTipo(String nome) {
        return simbolos.get(nome);
    }
}