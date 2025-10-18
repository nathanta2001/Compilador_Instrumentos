package com.mycompany.compilador.tradutor;

import com.mycompany.compilador.analisadorSintatico.AnalisadorSintatico;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Tradutor {

    private final ArquivoInvertido arquivoInvertido;
    private final String caminhoArquivoInvertido;

    public Tradutor(String caminhoArquivoInvertido) throws IOException {
        this.caminhoArquivoInvertido = caminhoArquivoInvertido;
        arquivoInvertido = new ArquivoInvertido();
        arquivoInvertido.carregarArquivo(caminhoArquivoInvertido);
    }

    public void traduzirPergunta(String pergunta) throws IOException {
        List<String> tokens = Arrays.asList(pergunta.split("\\s+"));
        List<String> tabela = new ArrayList<>();

        // Valida a pergunta e atualiza o índice invertido
        if (AnalisadorSintatico.perguntaValida(tokens, tabela)) {

            // Salva o arquivo invertido atualizado
            arquivoInvertido.salvarArquivo(caminhoArquivoInvertido);
        } else {
            System.out.println("Pergunta inválida.");
        }
    }
}
