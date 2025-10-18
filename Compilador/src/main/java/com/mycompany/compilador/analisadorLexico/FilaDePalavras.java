package com.mycompany.compilador.analisadorLexico;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FilaDePalavras {

    /*
        5) Todas as palavras no texto [EXCETO STOPWORDS] também devem ser armazenadas em uma fila para que 
        a próxima fase avalie qual regra gramatical será invocada.
     */
    
    //trata pontos e virgulas como uma palavra individual
    public List<String> manterPontos(List<String> filaDePalavra) {
        List<String> r = new ArrayList<>();

        Pattern pattern = Pattern.compile("[ ,!?:;()-@]+|\\p{L}+\\w*(?=[\\p{L}+\\w*()^~-]*|$)");
        for (String fila : filaDePalavra) {
            Matcher matcher = pattern.matcher(fila);
            while (matcher.find()) {
                String palavraOuPontuacao = matcher.group();
                // Processar palavraOuPontuacao
                r.add(palavraOuPontuacao);
            }
        }
        filaDePalavra.clear();
        filaDePalavra.addAll(r);
        return filaDePalavra;
    }
}
