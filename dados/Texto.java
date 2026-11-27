package dados;

import java.util.ArrayList;
import java.util.List;

/** Monta e separa linhas de campos separados por "|", protegendo "|", quebras de linha e "\". */
final class Texto {
    private static final char SEPARADOR = '|';

    private Texto() {
    }

    static String juntar(Object... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(escapar(String.valueOf(campos[i])));
        }
        return sb.toString();
    }

    static String[] dividir(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (c == '\\' && i + 1 < linha.length()) {
                char proximo = linha.charAt(++i);
                atual.append(proximo == 'p' ? '|' : proximo == 'n' ? '\n' : proximo);
            } else if (c == SEPARADOR) {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.add(atual.toString());
        return campos.toArray(new String[0]);
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("|", "\\p").replace("\r", "").replace("\n", "\\n");
    }
}
