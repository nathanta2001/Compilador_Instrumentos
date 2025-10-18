package com.mycompany.compilador.analisadorLexico;

import java.util.HashSet;
import java.util.List;

public class Alfabeto {

    //divide o texto em palavras e deixa tudo minusculo
    public String[] formataTexto(String t) {
        String r = " ";
        t = t.toLowerCase();
        String[] p = t.split(r);
        return p;
    }

    /*
        1)Verificação léxica, com avaliação do alfabeto usado. Basicamente aceite letras de A-Z, a-z, 0-9, 
        caracteres de pontuação e caracteres especiais presentes no teclado brasileiro. 
        Ignore caracteres especiais [OUTROS], visíveis ou invisíveis já na fase léxica, SEM mensagem de erro.
     */
    public HashSet preencheAlfabeto(HashSet<String> a) {
        for (char i = 'A'; i <= 'Z'; i++) {
            a.add(String.valueOf(i));
        }
        for (char i = 'a'; i <= 'z'; i++) {
            a.add(String.valueOf(i));
        }
        for (char i = '0'; i <= '9'; i++) {
            a.add(String.valueOf(i));
        }
        return a;
    }

    //adiciona caracteres especiais br, pontuação e stopwords
    public HashSet caracteresEspeciais(HashSet<String> a) {
        char[] especiais = {'ç', 'á', 'é', 'í', 'ó', 'ú', 'ã', 'õ', 'ê', 'î', 'ô', 'û', 'à', 'è', 'ì', 'ò', 'ù', ',', '.', '!', '?', ':', ';', '(', ')', '-', '"', '\'', '/', '´', '`', '~', '^', '[', ']', '{', '}', '@', '#', '$', '%', '&', '*', '_', '=', '+', '|', '\\'};
        for (char i : especiais) {
            a.add(String.valueOf(i));
        }
        return a;
    }

    //verifica se os caracteres do texto digitado estão no alfabeto, caso não esteja a palavra não é adicionada
    public void estaNoAlfabeto(String[] palavras, HashSet<String> alfabeto, List<String> lista) {
        for (String palavra : palavras) {
            boolean nPertence = false;
            for (char i : palavra.toCharArray()) {
                if (!alfabeto.contains(String.valueOf(i))) {
                    nPertence = true;
                    break;
                }
            }
            if (!nPertence) {
                lista.add(palavra);
            }
        }
    }

}
