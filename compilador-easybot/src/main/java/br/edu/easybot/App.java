//centro de comando você teria todas as peças (Scanner, Parser, Gerador, Token), mas elas não saberiam quando trabalhar.
package br.edu.easybot;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class App {
    
    public static void main(String[] args) {
        
        // arquivo de teste na pasta testes
        if (args.length == 0) {
            System.out.println("Ei! Você esqueceu de informar o arquivo com o código.");
            System.out.println("Use assim: java -jar compilador.jar nome_do_arquivo.txt");
            return; // Para o programa aqui se não tiver arquivo
        }

        try {
            // Pega o nome do arquivo que foi digitado no terminal
            String caminho = args[0];
            
            // Ler todo o texto dentro do arquivo e guardamos na variável codigoFonte
            String codigoFonte = new String(Files.readAllBytes(Paths.get(caminho)));

            // scanner para "quebrar" o código em pedacinhos (tokens)
            Scanner scanner = new Scanner(codigoFonte);
            List<Token> tokens = scanner.analisar();

            // gerador (que vai criar o arquivo .mcode) e o parser
            Gerador gerador = new Gerador();
            Parser parser = new Parser(tokens, gerador);
            
            // parser analisa a gramática e a semântica de tudo
            parser.analisar();
            
            // Só aqui, se chegou até esta linha sem erros, mandamos salvar tudo de uma vez só!
            gerador.salvarNoArquivo();
            
            System.out.println("Código compilado com sucesso.");
            
        } catch (Exception e) {
            // Se qualquer coisa der errado no caminho é avisado aqui
            System.err.println("Erro durante a compilação ");
            System.err.println(e.getMessage());

            // Se der erro, apagamos o arquivo de saída para garantir que o professor não veja um arquivo incompleto
            File arquivoSaida = new File("saida.mcode");
            if (arquivoSaida.exists()) {
                arquivoSaida.delete();
            }
        }
    }
}