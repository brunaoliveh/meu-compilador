// Analisador Léxico, que é a peça que "traduz" o texto bruto em uma lista de símbolos que o computador consegue processar.
package br.edu.easybot;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Scanner {
    
    // Aqui guardamos todas as regras 
    private final List<Regra> listaDeRegras = new ArrayList<>();
    // Guardamos o código aqui para o scanner usar quando for chamado
    private String codigoParaAnalisar;

    public Scanner(String codigo) {
        this.codigoParaAnalisar = codigo;

        // Definimos aqui como cada "peça" deve ser escrita
        adicionarRegra("PROGRAMA", "\\bPROGRAMA\\b");
        adicionarRegra("INICIO", "\\bINICIO\\b");
        adicionarRegra("FIM", "\\bFIM\\b");
        adicionarRegra("VAR", "\\bVAR\\b");
        adicionarRegra("NUMERO", "\\bNUMERO\\b");
        adicionarRegra("LOGICO", "\\bLOGICO\\b");
        adicionarRegra("SE", "\\bSE\\b");
        adicionarRegra("ENTAO", "\\bENTAO\\b");
        adicionarRegra("SENAO", "\\bSENAO\\b");
        adicionarRegra("FIM_SE", "\\bFIM_SE\\b");
        adicionarRegra("ENQUANTO", "\\bENQUANTO\\b");
        adicionarRegra("FACA", "\\bFACA\\b");
        adicionarRegra("FIM_ENQUANTO", "\\bFIM_ENQUANTO\\b");
        adicionarRegra("MOVER", "\\bMOVER\\b");
        adicionarRegra("VEL", "\\bVEL\\b");
        
    
        adicionarRegra("MAIOR_QUE", ">");
        adicionarRegra("MENOR_QUE", "<");
        adicionarRegra("IGUAL", "==");
        adicionarRegra("DIFERENTE", "!=");
        adicionarRegra("SOMA", "\\+");
        adicionarRegra("SUB", "-");
        adicionarRegra("MULT", "\\*");
        adicionarRegra("DIV", "/");

        adicionarRegra("DOIS_PONTOS", ":");
        adicionarRegra("PONTO_VIRGULA", ";");
        adicionarRegra("ATRIBUICAO", "=");
        adicionarRegra("VIRGULA", ",");
        adicionarRegra("PARENT_ESQUERDA", "\\(");
        adicionarRegra("PARENT_DIREITA", "\\)");

        adicionarRegra("NUM_VALOR", "[0-9]+(\\.[0-9]+)?");
        adicionarRegra("ID", "[a-zA-Z][a-zA-Z0-9_]*");
        
        adicionarRegra("ESPACO", "[ \\t\\r\\n]+");
    }

    // Este método pega o nome e o padrão, cria uma Regra e guarda na lista
    private void adicionarRegra(String nome, String regex) {
        listaDeRegras.add(new Regra(nome, Pattern.compile(regex)));
    }

    // O método principal que varre o texto todo e transforma em tokens
    public List<Token> analisar() {
        List<Token> tokensEncontrados = new ArrayList<>();
        int linha = 1, coluna = 1;
        int posicaoAtual = 0;

        while (posicaoAtual < codigoParaAnalisar.length()) {
            boolean AchouPalaCadastrada = false;
            String CodigoNaoLido = codigoParaAnalisar.substring(posicaoAtual);

            for (Regra regra : listaDeRegras) {
                Matcher m = regra.padrao.matcher(CodigoNaoLido);
                if (m.lookingAt()) {
                    String TokenIdentificado = m.group();
                    
                    // Se não for espaço, criamos o Token para enviar ao Parser
                    if (!regra.nome.equals("ESPACO")) {
                        tokensEncontrados.add(new Token(regra.nome, TokenIdentificado, linha, coluna));
                    }
                    
                    // Conta linhas e colunas para saber onde estamos no arquivo
                    for (char c : TokenIdentificado.toCharArray()) {
                        if (c == '\n') { linha++; coluna = 1; }
                        else { coluna++; }
                    }
                    
                    posicaoAtual += TokenIdentificado.length();
                    AchouPalaCadastrada = true;
                    break;
                }
            }
            // Se o Scanner não achar nenhuma regra que combine, dá erro
            if (!AchouPalaCadastrada) {
                throw new RuntimeException("Erro léxico na linha " + linha + ", coluna " + coluna);
            }
        }
        return tokensEncontrados;
    }

    // Classe auxiliar para organizar o que é o nome da regra 
    private static class Regra {
        String nome; 
        Pattern padrao;
        
        Regra(String n, Pattern p) { 
            this.nome = n; 
            this.padrao = p; 
        }
    }
}