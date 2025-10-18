package com.mycompany.compilador.tfIdf;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class mostrarResposta {
    private final InvertedIndex arqInvertido;
    private final List<String> tabelaSimbolos;
    private final Random random;

    public mostrarResposta(InvertedIndex arqInvertido, List<String> tabelaSimbolos) {
        this.arqInvertido = arqInvertido;
        this.tabelaSimbolos = tabelaSimbolos;
        this.random = new Random();
    }

    public String obterRespostaPadrao() {
        Map<String, Double> pontuacoes = new HashMap<>();

        for (String documento : arqInvertido.getDocumentos()) {
            double pontuacao = calcularTFIDF(documento);
            pontuacoes.put(documento, pontuacao);
        }

        if (pontuacoes.isEmpty()) {
            return "Nenhuma resposta encontrada.";
        }

        // Encontra a maior pontuação
        double maiorPontuacao = Collections.max(pontuacoes.values());

        List<String> melhoresDocumentos = pontuacoes.entrySet().stream()
                .filter(entry -> entry.getValue() == maiorPontuacao)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // para algumas respostas o tf-idf da igual ai ele escolhe aleatorio qual ele vai mostrar
        String melhorDocumento = melhoresDocumentos.isEmpty() ? null : melhoresDocumentos.get(random.nextInt(melhoresDocumentos.size()));

        return melhorDocumento != null ? lerDocumento(melhorDocumento) : "Nenhuma resposta encontrada.";
    }


    private double calcularTFIDF(String documento) {
        double somaTFIDF = 0.0;

        for (String simbolo : tabelaSimbolos) {
            String palavra = simbolo.split(" -> ")[0]; // Ignorar a categoria da palavra( -> <CATEGORIA> )

            int tf = arqInvertido.getFrequencia(palavra, documento);
            int df = arqInvertido.getDocumentosComPalavra(palavra).size();
            int N = arqInvertido.getNumeroDocumentos();

            if (tf > 0 && df > 0) {
                double idf = (double) N / df;
                double tfidf = (double) tf / idf;
                somaTFIDF += tfidf;

                // Imprimir TF e IDF para cada palavra para qndo der erro e vc puder saber se o tf-idf esta sendo calculado
//                System.out.println("Palavra: " + palavra);
//                System.out.println("TF (Frequência no documento " + documento + "): " + tf);
//                System.out.println("IDF (Total de documentos / Documentos com a palavra): " + idf);
//                System.out.println("TF-IDF para o documento " + documento + ": " + tfidf);
//                System.out.println("---------------------------------------------");
            }
        }

        return somaTFIDF;
    }

    private String lerDocumento(String nomeDocumento) {
        StringBuilder conteudo = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader("src/com/mycompany/compilador/respostas/" + nomeDocumento))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                conteudo.append(linha).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "Erro ao ler o documento: " + nomeDocumento;
        }
        return conteudo.toString();
    }
}
