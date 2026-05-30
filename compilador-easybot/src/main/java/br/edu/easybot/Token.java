//guarda os dados (o tipo e o valor) para que as outras partes possam entender.
package br.edu.easybot; 

public class Token { 

   
    public final String tipoToken; //  "NUMERO", "PALAVRA" representa a categoria gramatical o tipo do token
    public final String conteudo;  // O texto que foi lido, o conteúdo textual encontrado
    public final int linha;        // Em qual linha do arquivo o texto está
    public final int coluna;       // Em qual coluna (posição) o texto está

    // colocar valores dentro do token quando criamos ele
    public Token(String tipoToken, String conteudo, int linha, int coluna) {
        this.tipoToken = tipoToken; 
        this.conteudo = conteudo;
        this.linha = linha;
        this.coluna = coluna;
    }

    // omo o Token vai aparecer 
    public String toString() {
        return "Token{" + tipoToken + "='" + conteudo + "', linha=" + linha + ", col=" + coluna + "}";
    }
}