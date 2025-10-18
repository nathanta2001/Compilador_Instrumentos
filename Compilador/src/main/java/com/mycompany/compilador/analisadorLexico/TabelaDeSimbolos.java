package com.mycompany.compilador.analisadorLexico;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TabelaDeSimbolos {
    
    /*
        4) Todas as palavras presentes no texto do seu usuário que não sejam palavras-chaves e stopwords 
        devem ser incluídos em uma estrutura de dados do tipo lista: uma Tabela de Símbolos. 
        Implemente sua Tabela de Símbolos preliminar.
        */
    
    // retira pontos e virgulas deixando apenas palavras 
    public List<String> retiraPontos(List<String> tabela) {
        List<String> t = new ArrayList<>();

        Pattern pattern = Pattern.compile(" .|[\\p{L}\\d-]+");
        for (String table : tabela) {
            Matcher matcher = pattern.matcher(table);
            while (matcher.find()) {
                String palavraOuPontuacao = matcher.group();
                // Processar palavraOuPontuacao
                t.add(palavraOuPontuacao);
            }
        }
        tabela.clear();
        tabela.addAll(t);
        return tabela;
    }
}
