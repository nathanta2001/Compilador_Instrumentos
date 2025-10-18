package com.mycompany.compilador.tfIdf;


import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class InvertedIndex {
    private Map<String, Map<String, Integer>> index = new HashMap<>(); // Estrutura do arquivo invertido

    // Adiciona uma palavra ao índice invertido
    public void adicionarTermo(String palavra, String documento, int contagem) {
        index.computeIfAbsent(palavra, k -> new HashMap<>()).put(documento, contagem);
    }

    public void carregarArquivo(String caminho) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(caminho))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] partes = linha.split(" - ");
                String palavra = partes[0];
                for (int i = 1; i < partes.length; i += 2) {
                    String documento = partes[i];
                    int contagem = Integer.parseInt(partes[i + 1]);
                    adicionarTermo(palavra, documento, contagem);
                }
            }
        }
    }


    // Obtém todos os documentos do índice
    public Set<String> getDocumentos() {
        return index.values().stream()
                .flatMap(map -> map.keySet().stream())
                .collect(Collectors.toSet());
    }

    // Retorna a frequência de uma palavra em um documento específico
    public int getFrequencia(String palavra, String documento) {
        return index.getOrDefault(palavra, new HashMap<>()).getOrDefault(documento, 0);
    }

    // Retorna todas as palavras do índice invertido
    public Set<String> getPalavras() {
        return index.keySet();
    }

    // Retorna a quantidade total de documentos
    public int getNumeroDocumentos() {
        return getDocumentos().size();
    }

    public Map<String, Integer> getDocumentosComPalavra(String palavra) {
        return index.getOrDefault(palavra, new HashMap<>());
    }

}
