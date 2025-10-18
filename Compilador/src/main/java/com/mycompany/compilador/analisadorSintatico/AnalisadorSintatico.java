package com.mycompany.compilador.analisadorSintatico;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mycompany.compilador.analisadorLexico.Similaridade.calcularJaccard;

public class AnalisadorSintatico {

    public static final Map<String, String[]> gramaticas = new HashMap<>();

    static {
        gramaticas.put("SERVIÇO", new String[]{"oferecem", "oferece", "realizam", "realiza", "fornecem", "fornece", "executam", "executa"});
        gramaticas.put("VERBO_TER", new String[]{"tem", "têm", "tens", "temos", "há", "existe", "existem", "possui"});
        gramaticas.put("RESTRIÇÃO", new String[]{"iniciante", "iniciantes", "adulto", "adultos", "criança", "crianças", "profissional", "profissionais"});
        gramaticas.put("RECOMENDAÇÃO", new String[]{"recomenda", "recomendam", "indica", "indicam"});
        gramaticas.put("AULAS", new String[]{"aulas", "aula", "cursos", "curso", "treinamento", "treinamentos"});
        gramaticas.put("INSTRUMENTOS", new String[]{"violões", "violão", "guitarras", "guitarra", "pianos", "piano", "teclados", "teclado", "violinos", "violino", "baterias", "bateria", "saxofones", "saxofone", "flautas", "flauta", "clarinetes", "clarinete", "trompetes", "trompete", "violoncelos", "violoncelo"});
        gramaticas.put("instrumento", new String[]{"instrumento", "instrumentos", "violões", "violão", "guitarras", "guitarra", "pianos", "piano", "teclados", "teclado", "violinos", "violino", "baterias", "bateria", "saxofones", "saxofone", "flautas", "flauta", "clarinetes", "clarinete", "trompetes", "trompete", "violoncelos", "violoncelo"});
        gramaticas.put("CONDIÇÃO", new String[]{"usados", "usado", "usadas", "usada"});
        gramaticas.put("ESTOQUE", new String[]{"estoque", "depósito", "inventário"});
        gramaticas.put("COMPRAM", new String[]{"compram", "compra"});
        gramaticas.put("CONSERTO", new String[]{"conserto", "consertos", "consertam", "reparo", "manutenção"});
    }

    public static final String[][] estruturas = {
            {"SERVIÇO", "AULAS", "INSTRUMENTOS"},
            {"RECOMENDAÇÃO", "RESTRIÇÃO"},
            {"VERBO_TER", "INSTRUMENTOS", "ESTOQUE"},
            {"VERBO_TER", "INSTRUMENTOS"},
            {"INSTRUMENTOS", "ESTOQUE"},
            {"CONSERTO", "INSTRUMENTOS", "CONDIÇÃO"},
            {"COMPRAM", "instrumento", "CONDIÇÃO"},};

    public static boolean perguntaValida(List<String> pergunta, List<String> tabela) {
        tabela.clear();

        for (String[] estrutura : estruturas) {
            List<String> tabelaTemporaria = new ArrayList<>();
            boolean estruturaCompleta = true;

            // Verifica se todas as categorias da estrutura estão presentes na pergunta
            for (String categoria : estrutura) {
                boolean categoriaEncontradaNaFrase = false;
                for (String palavra : pergunta) {
                    if (valido(palavra, categoria)) {
                        categoriaEncontradaNaFrase = true;
                        tabelaTemporaria.add(palavra.toLowerCase() + " -> " + categoria);
                        break;
                    }
                }
                if (!categoriaEncontradaNaFrase) {
                    estruturaCompleta = false;
                    break;
                }
            }

            if (estruturaCompleta) {
                tabela.addAll(tabelaTemporaria);
                return true; // Encontrou uma estrutura válida e completa
            }
        }

        return false; // Nenhuma estrutura correspondeu à pergunta
    }

    public static boolean valido(String termo, String categoria) {
        String[] termos = gramaticas.get(categoria);
        if (termos != null) {
            for (String valido : termos) {
                if (valido.equalsIgnoreCase(termo)) {
                    return true;
                }
            }
        } else if (categoria.equalsIgnoreCase(termo)) {
            return true;
        }
        return false;
    }

    public static void verificaPergunta(List<String> pergunta, List<String> tabela) {
        // Remove pontuações finais
        pergunta.replaceAll(s -> s.replaceAll("[!?]", ""));
        if (perguntaValida(pergunta, tabela)) {
            // Verifica e limpa a tabela de símbolos, mantendo apenas as associações válidas
            List<String> tabelaFiltrada = new ArrayList<>();
            for (String item : tabela) {
                if (item.contains(" -> ")) {
                    tabelaFiltrada.add(item);
                }
            }
            tabela.clear();
            tabela.addAll(tabelaFiltrada);

        } else {
            System.out.println("Não entendi.");
            tabela.clear(); // Limpa a tabela se a pergunta não for válida
        }
    }


}