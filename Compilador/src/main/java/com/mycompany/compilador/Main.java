package com.mycompany.compilador;

import static com.mycompany.compilador.analisadorSintatico.AnalisadorSintatico.verificaPergunta;

import com.mycompany.compilador.analisadorLexico.*;
import com.mycompany.compilador.tfIdf.InvertedIndex;
import com.mycompany.compilador.tfIdf.mostrarResposta;
import com.mycompany.compilador.tradutor.ArquivoInvertido;
import com.mycompany.compilador.tradutor.Index;
import com.mycompany.compilador.tradutor.Tradutor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class Main {

    public static void main(String[] args) throws IOException {

        Scanner scn = new Scanner(System.in);
        Alfabeto alfa = new Alfabeto();
        Stopwords stp = new Stopwords();
        TabelaDeSimbolos tab = new TabelaDeSimbolos();
        FilaDePalavras fila = new FilaDePalavras();
        List<String> stopwords = new ArrayList<>();
        List<String> tabela = new ArrayList<>();
        LinkedList<String> filaDePalavras = new LinkedList<>();
        HashSet<String> alfabeto = new HashSet<>();
        String[] palavras = null;
        String texto = " ";
        String caminhoArquivoInvertido = "src/com/mycompany/compilador/arquivo_invertido.txt";
        String diretorioRespostas = "src/com/mycompany/compilador/respostas";
        Tradutor tradutor = null;
        ArquivoInvertido arquivoInvertido = new ArquivoInvertido();
        InvertedIndex arqInvertido = new InvertedIndex();
        mostrarResposta responder = new mostrarResposta(arqInvertido, tabela);

        try {
            Index.indexarRespostas(arquivoInvertido, diretorioRespostas, caminhoArquivoInvertido);
        } catch (IOException e) {
            System.out.println("Erro ao indexar respostas iniciais.");
            e.printStackTrace();
            return;
        }

        Path respostasPath = Paths.get(diretorioRespostas);
        if (Files.notExists(respostasPath)) {
            Files.createDirectories(respostasPath);
        }
        //arquivoInvertido.salvarArquivo(caminhoArquivoInvertido);

        System.out.print("Digite sua pergunta: ");
        texto = scn.nextLine();


        palavras = alfa.formataTexto(texto);
        alfa.preencheAlfabeto(alfabeto);
        alfa.caracteresEspeciais(alfabeto);
        stp.stopWords(stopwords);

        alfa.estaNoAlfabeto(palavras, alfabeto, tabela);
        tab.retiraPontos(tabela);
        stp.isStopword(stopwords, tabela);
        tabela = Similaridade.checkSimilarity(tabela);


        alfa.estaNoAlfabeto(palavras, alfabeto, filaDePalavras);
        fila.manterPontos(filaDePalavras);
        stp.isStopword(stopwords, filaDePalavras);

        try {
            // Traduz a pergunta
            tradutor = new Tradutor(caminhoArquivoInvertido);
            tradutor.traduzirPergunta(texto);
        } catch (IOException e) {
            e.printStackTrace();
        }
        arqInvertido.carregarArquivo(caminhoArquivoInvertido);
        // Mostrar a resposta-padrão
        String resposta = responder.obterRespostaPadrao();
        System.out.println("ChatBot: " + resposta);
    }
}

