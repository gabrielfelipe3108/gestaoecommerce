package dados;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Gravação segura: escreve num arquivo temporário e só então troca pelo definitivo. */
final class Arquivos {
    private Arquivos() {
    }

    static void gravarLinhas(Path destino, List<String> linhas) throws IOException {
        Path temporario = temporario(destino);
        Files.write(temporario, linhas, StandardCharsets.UTF_8);
        substituir(temporario, destino);
    }

    static void gravarObjeto(Path destino, Object objeto) throws IOException {
        Path temporario = temporario(destino);
        try (OutputStream saida = Files.newOutputStream(temporario);
                ObjectOutputStream objetos = new ObjectOutputStream(saida)) {
            objetos.writeObject(objeto);
        }
        substituir(temporario, destino);
    }

    private static Path temporario(Path destino) throws IOException {
        Files.createDirectories(destino.toAbsolutePath().getParent());
        return destino.resolveSibling(destino.getFileName() + ".tmp");
    }

    private static void substituir(Path temporario, Path destino) throws IOException {
        Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
    }
}
