package com.mycompany.compilador.tradutor;

import com.mycompany.compilador.analisadorLexico.Stopwords;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Index {

    public static final Map<String, List<String>> categorias;

    static {
        categorias = new HashMap<>();
        //categorias.put("SERVIÇO", Arrays.asList("oferecem", "oferece", "realizam", "realiza", "fornecem", "fornece", "executam", "executa"));
        categorias.put("AULAS", Arrays.asList("aula", "curso", "treinamento"));
        categorias.put("INSTRUMENTOS", Arrays.asList("violão", "guitarra", "piano", "teclado", "violino", "bateria", "saxofone", "flauta", "clarinete", "trompete", "violoncelo"));
        //categorias.put("RECOMENDAÇÃO", Arrays.asList("Recomendamos", "Sugerimos", "recomenda", "recomendam", "indica", "indicam"));
        //categorias.put("ESTOQUE", Arrays.asList("estoque", "depósito", "inventário"));
        //categorias.put("CONSERTO", Arrays.asList("conserto", "reparo", "manutenção"));
        //categorias.put("CONDIÇÃO", Arrays.asList("usados", "usadas", "usado", "usada"));
        //categorias.put("COMPRAM", Arrays.asList("compramos", "adquirimos", "compram", "compra", "comprar"));
        //categorias.put("RESTRIÇÃO", Arrays.asList("iniciante", "adulto", "criança", "profissional"));
    }

    public static void indexarRespostas(ArquivoInvertido arquivo, String pastaRespostas, String pathArquivoInvertido) throws IOException {
        // Carrega o arquivo invertido
        arquivo.carregarArquivo(pathArquivoInvertido);
        String[] respostas = {
                "teste, teste doc1?.",
                "Sim. Nós oferecemos <AULAS> de <INSTRUMENTOS>.",
                "Sim. Nós realizamos <AULAS> de <INSTRUMENTOS>.",
                "Sim. Nós fornecemos <AULAS> de <INSTRUMENTOS>.",
                "Sim. Nós executamos <AULAS> de <INSTRUMENTOS>.",
                "Não. Nós não oferecemos <AULAS> de <INSTRUMENTOS>.",
                "Não. Nós não realizamos <AULAS> de <INSTRUMENTOS>.",
                "Não. Nós não fornecemos <AULAS> de <INSTRUMENTOS>.",
                "Não. Nós não executamos <AULAS> de <INSTRUMENTOS>.",
                "Não. No momento não estamos oferecendo <AULAS> de <INSTRUMENTOS>.",
                "Não. No momento não estamos realizando <AULAS> de <INSTRUMENTOS>.",
                "Não. No momento não estamos fornecendo <AULAS> de <INSTRUMENTOS>.",
                "Não. No momento não estamos executando <AULAS> de <INSTRUMENTOS>.",
                "Para adultos recomendo começarem pelo violão ou teclado.",
                "Para adultos recomendo começarem pela bateria.",
                "Para adulto recomendo começar pelo violão ou teclado.",
                "Para adulto recomendo começar pela bateria.",
                "Para crianças recomendo começarem pelo violão.",
                "Para crianças recomendo começarem pela bateria.",
                "Para uma criança recomendo começar pelo violão.",
                "Para uma criança recomendo começar pela bateria.",
                "Para um iniciante recomendo começar pelo violão ou pela bateria.",
                "Para iniciantes recomendo começarem pelo violão ou pela bateria.",
                "Bem um profissional já possui uma noção melhor de instrumentos logo recomendo algum tipo de instrumento que ele nunca usou.",
                "Bem profissionais já possuem uma noção melhor de instrumentos logo recomendo algum tipo de instrumento que ele nunca usou.",
                "Sim! Temos <INSTRUMENTOS> no estoque.",
                "Sim! Temos <INSTRUMENTOS> no depósito.",
                "Sim! Temos <INSTRUMENTOS> no inventário.",
                "Não! <INSTRUMENTOS> está em falta no estoque, que tal escolher outro? Temos vários outros instrumentos disponíveis.",
                "Não! <INSTRUMENTOS> está em falta no depósito, que tal escolher outro? Temos vários outros instrumentos disponíveis.",
                "Não! <INSTRUMENTOS> está em falta no inventário, que tal escolher outro? Temos vários outros instrumentos disponíveis.",
                "Não temos agora! Esse(a) <INSTRUMENTOS> só chega semana que vem.",
                "Sim! Nós consertamos <INSTRUMENTOS> usado ou de segunda mão.",
                "Sim! Nós fazemos reparo de  <INSTRUMENTOS> usado ou de segunda mão.",
                "Não! Nós não consertamos <INSTRUMENTOS> usado ou de segunda mão.",
                "Bem! Nós só consertamos <INSTRUMENTOS> usado ou de segunda mão após uma avaliação de um dos nossos especialistas.",
                "Não. Nós não compramos nenhum tipo de instrumento seja ele usado ou não.",
        };

        File pasta = new File(pastaRespostas);

        if (pasta.exists() && pasta.isDirectory()) {
            for (File f : pasta.listFiles()) {
                f.delete();
            }
        }

        if (!pasta.exists() || !pasta.isDirectory()) {
            if (!pasta.mkdirs()) {
                throw new IOException("Falha ao criar o doc: " + pastaRespostas);
            }
        }

        int docCounter = 1;
        for (String respostaTemplate : respostas) {
            List<String> combinacoes = gerarCombinacoes(respostaTemplate);
            for (String resposta : combinacoes) {
                String nomeDocumento = "doc" + (docCounter++) + ".txt";
                File arquivoResposta = new File(pasta, nomeDocumento);

                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(arquivoResposta), StandardCharsets.UTF_8))) {
                    writer.write(resposta);
                    writer.newLine();
                    // Indexar as palavras no arquivo invertido
                    indexarPalavras(arquivo, resposta, nomeDocumento);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        // Salvar o arquivo invertido atualizado
        arquivo.salvarArquivo(pathArquivoInvertido);
    }

//    private static boolean conteudoIgual(File arquivo, String novoConteudo) {
//        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
//            StringBuilder conteudoExistente = new StringBuilder();
//            String linha;
//            while ((linha = reader.readLine()) != null) {
//                conteudoExistente.append(linha).append(System.lineSeparator());
//            }
//            return conteudoExistente.toString().trim().equals(novoConteudo.trim());
//        } catch (IOException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }

    private static List<String> gerarCombinacoes(String template) {
        List<String> resultados = new ArrayList<>();
        gerarCombinacoesRecursivo(template, resultados);
        return resultados;
    }

    private static void gerarCombinacoesRecursivo(String template, List<String> resultados) {
        int start = template.indexOf('<');
        if (start == -1) {
            resultados.add(template);
            return;
        }
        int end = template.indexOf('>', start);
        if (end == -1) {
            resultados.add(template);
            return;
        }

        String tag = template.substring(start + 1, end);
        List<String> substitutos = categorias.get(tag);
        if (substitutos == null) {
            gerarCombinacoesRecursivo(template.substring(0, start) + tag + template.substring(end + 1), resultados);
        } else {
            for (String substituto : substitutos) {
                gerarCombinacoesRecursivo(template.substring(0, start) + substituto + template.substring(end + 1), resultados);
            }
        }
    }

    private static void indexarPalavras(ArquivoInvertido arquivo, String resposta, String nomeDocumento) {
        Stopwords stp = new Stopwords();
        List<String> stopwords = stp.stopWords(new ArrayList<>());

        Map<String, Integer> contagemPorDocumento = new HashMap<>();

        String[] palavras = resposta.split("\\s+");
        for (String palavra : palavras) {
            palavra = palavra.replaceAll("[^a-zA-ZáàâãäåçéèêëíìîïóòôõöúùûüýÿÁÀÂÃÄÅÇÉÈÊËÍÌÎÏÓÒÔÕÖÚÙÛÜÝ]", "").toLowerCase();

            if (!palavra.isEmpty() && !stopwords.contains(palavra)) {
                contagemPorDocumento.put(palavra, contagemPorDocumento.getOrDefault(palavra, 0) + 1);
            }
        }

        for (Map.Entry<String, Integer> entry : contagemPorDocumento.entrySet()) {
            String palavra = entry.getKey();
            int contagem = entry.getValue();
            arquivo.adicionarTermo(palavra, nomeDocumento, contagem);
        }
    }
}