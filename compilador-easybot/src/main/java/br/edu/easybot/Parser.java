// O Parser/ Analisador Sintático funciona como um "fiscal de gramática" 
package br.edu.easybot;

import java.util.List;

public class Parser {

    // guarda todos os tokens que o Scanner enviou
    private final List<Token> tokens;
    // Aqui marcamos qual token estamos trabalhando
    private int posicaoToken = 0;
    // O Parser agora conhece a Tabela de Símbolos para "lembrar" das variáveis declaradas
    private final TabelaSimbolos tabelaSimbolos = new TabelaSimbolos();
    // O Parser agora conhece o Gerador
    private final Gerador gerador;

    public Parser(List<Token> tokens, Gerador gerador) {
        this.tokens = tokens;
        this.gerador = gerador;
    }

    // Verifica se ainda temos tokens para ler
    private Token pegarTokenAtual() {
        if (posicaoToken < tokens.size()) {
            return tokens.get(posicaoToken); // token atual
        }
        return null; // Se acabou, retorna vazio
    }

    // O "fiscal": compara se o token atual é o esperado. Se for, avança.
    private void consumir(String tipoEsperado) {
        Token token = pegarTokenAtual();
        if (token != null && token.tipoToken.equals(tipoEsperado)) {
            System.out.println(token.tipoToken + " ('" + token.conteudo + "' encontrado.)");
            posicaoToken++; 
        } else {
            throw new RuntimeException("Erro, token esperado " + tipoEsperado + ", mas encontrei " + token);
        }
    }

    public void analisar() {
        consumir("PROGRAMA");
        consumir("ID");
        consumir("INICIO");
        declaracoes();
        instrucoes();
        consumir("FIM");
        System.out.println("Sucesso, gramática correta.");
    }

    // --- NOVA ESTRUTURA PARA AS CONTAS MATEMÁTICAS ---
    
    // Expressão trata somas e subtrações
    private void expressao() {
        termo();
        while (pegarTokenAtual() != null && (pegarTokenAtual().tipoToken.equals("SOMA") || pegarTokenAtual().tipoToken.equals("SUB"))) {
            String op = pegarTokenAtual().tipoToken;
            consumir(op);
            termo();
        }
    }

    // Termo trata multiplicações e divisões (prioridade maior)
    private void termo() {
        fator();
        while (pegarTokenAtual() != null && (pegarTokenAtual().tipoToken.equals("MULT") || pegarTokenAtual().tipoToken.equals("DIV"))) {
            String op = pegarTokenAtual().tipoToken;
            consumir(op);
            fator();
        }
    }

    // Fator trata números, variáveis ou o que estiver entre parênteses
    private void fator() {
        Token t = pegarTokenAtual();
        if (t.tipoToken.equals("NUM_VALOR") || t.tipoToken.equals("ID")) {
            consumir(t.tipoToken);
        } else if (t.tipoToken.equals("PARENT_ESQUERDA")) {
            consumir("PARENT_ESQUERDA");
            expressao(); // Volta lá pro começo para resolver o que está dentro
            consumir("PARENT_DIREITA");
        } else {
            throw new RuntimeException("Erro: Esperado número ou variável, mas achei " + t.conteudo);
        }
    }

    // --- MÉTODOS DE CONTROLE (SE, ENQUANTO, MOVER) ---

    private void mover() {
        consumir("MOVER");
        consumir("PARENT_ESQUERDA");
        String x = tokens.get(posicaoToken).conteudo;
        consumir("NUM_VALOR");
        consumir("VIRGULA");
        String y = tokens.get(posicaoToken).conteudo;
        consumir("NUM_VALOR");
        consumir("PARENT_DIREITA");
        consumir("VEL");
        String vel = tokens.get(posicaoToken).conteudo;
        consumir("NUM_VALOR");
        consumir("PONTO_VIRGULA");
        gerador.escrever("MOV", x, y, vel);
        System.out.println("Comando de movimento aceito!");
    }

    private void seBloco() {
        consumir("SE");
        consumir("PARENT_ESQUERDA");
        consumir("ID");
        // Ajuste: usamos os nomes que definimos no Scanner
        Token op = pegarTokenAtual();
        if(op.tipoToken.equals("MAIOR_QUE") || op.tipoToken.equals("MENOR_QUE") || op.tipoToken.equals("IGUAL") || op.tipoToken.equals("DIFERENTE")) {
            consumir(op.tipoToken);
        }
        consumir("NUM_VALOR");
        consumir("PARENT_DIREITA");
        consumir("ENTAO");
        gerador.escrever("JMP_IF_FALSE");
        instrucoes();
        if (pegarTokenAtual() != null && pegarTokenAtual().tipoToken.equals("SENAO")) {
            consumir("SENAO");
            gerador.escrever("JMP");
            instrucoes();
        }
        consumir("FIM_SE");
        gerador.escrever("END_IF");
        System.out.println("Bloco SE validado com sucesso!");
    }

    private void enquantoBloco() {
        consumir("ENQUANTO");
        consumir("PARENT_ESQUERDA");
        consumir("ID");
        Token op = pegarTokenAtual();
        if(op.tipoToken.equals("MAIOR_QUE") || op.tipoToken.equals("MENOR_QUE") || op.tipoToken.equals("IGUAL") || op.tipoToken.equals("DIFERENTE")) {
            consumir(op.tipoToken);
        }
        consumir("NUM_VALOR");
        consumir("PARENT_DIREITA");
        consumir("FACA");
        gerador.escrever("LOOP_START");
        instrucoes();
        consumir("FIM_ENQUANTO");
        gerador.escrever("LOOP_END");
        System.out.println("Bloco ENQUANTO validado com sucesso!");
    }

    private void declaracoes() {
        while (pegarTokenAtual() != null && pegarTokenAtual().tipoToken.equals("VAR")) {
            consumir("VAR");
            String nomeVar = pegarTokenAtual().conteudo;
            consumir("ID");
            consumir("DOIS_PONTOS");
            String tipoVar = pegarTokenAtual().tipoToken;
            consumir(tipoVar);
            consumir("PONTO_VIRGULA");
            tabelaSimbolos.adicionar(nomeVar, tipoVar);
            gerador.escrever("ALLOC", nomeVar, tipoVar);
            System.out.println("Variável '" + nomeVar + "' do tipo '" + tipoVar + "' registrada.");
        }
    }

    private void instrucoes() {
        while (pegarTokenAtual() != null && !isFimDeBloco(pegarTokenAtual().tipoToken)) {
            Token token = pegarTokenAtual();
            
            if (token.tipoToken.equals("ID")) {
                String nomeVar = token.conteudo;
                if (!tabelaSimbolos.existe(nomeVar)) {
                    throw new RuntimeException("Erro Semântico: Variável '" + nomeVar + "' não foi declarada.");
                }
                
                consumir("ID");
                consumir("ATRIBUICAO");
                
                // AGORA CHAMAMOS A REGRA DE EXPRESSÃO MATEMÁTICA
                expressao();
                
                consumir("PONTO_VIRGULA");
                gerador.escrever("STORE", nomeVar, "RESULTADO_DA_CONTA");
                System.out.println("Atribuição com expressão aceita para '" + nomeVar + "'.");

            } else if (token.tipoToken.equals("MOVER")) {
                mover();
            } else if (token.tipoToken.equals("SE")) {
                seBloco();
            } else if (token.tipoToken.equals("ENQUANTO")) {
                enquantoBloco();
            } else {
                throw new RuntimeException("Comando inesperado: " + token.tipoToken);
            }
        }
    }

    private boolean isFimDeBloco(String tipo) {
        return tipo.equals("FIM") || tipo.equals("FIM_SE") ||
               tipo.equals("FIM_ENQUANTO") || tipo.equals("SENAO");
    }
}