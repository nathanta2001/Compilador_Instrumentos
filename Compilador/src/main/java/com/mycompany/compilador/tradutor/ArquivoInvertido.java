package com.mycompany.compilador.tradutor;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ArquivoInvertido {
    private final Map<String, Map<String, Integer>> index;

    public ArquivoInvertido() {
        this.index = new HashMap<>();
    }

    // Carrega o índice invertido do arquivo, caso exista
    public void carregarArquivo(String caminhoArquivo) throws IOException {
        File file = new File(caminhoArquivo);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" - ");
                if (parts.length < 2) continue;
                String word = parts[0];
                index.putIfAbsent(word, new HashMap<>());

                for (int i = 1; i < parts.length; i += 2) {
                    String docName = parts[i];
                    int count = Integer.parseInt(parts[i + 1]);
                    index.get(word).put(docName, count);
                }
            }
        }
    }

    // Salva o índice invertido no arquivo
    public void salvarArquivo(String caminhoArquivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(caminhoArquivo), StandardCharsets.UTF_8))) {
            for (Map.Entry<String, Map<String, Integer>> entry : index.entrySet()) {
                String word = entry.getKey();
                Map<String, Integer> docCounts = entry.getValue();
                writer.write(word);
                for (Map.Entry<String, Integer> docEntry : docCounts.entrySet()) {
                    writer.write(" - ");
                    writer.write(docEntry.getKey());
                    writer.write(" - ");
                    writer.write(String.valueOf(docEntry.getValue()));
                }
                writer.newLine();
            }
        }
    }

    // Adiciona um termo ao índice invertido com contagem condicional
    public void adicionarTermo(String palavra, String nomeDocumento, int contagem) {
        index.putIfAbsent(palavra, new HashMap<>());
        Map<String, Integer> docCounts = index.get(palavra);
        docCounts.put(nomeDocumento, docCounts.getOrDefault(nomeDocumento, 0) + contagem);
    }
}