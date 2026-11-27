package dados;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import logica.Loja;

/** Formato binário: serializa o objeto Loja inteiro num único arquivo (loja.bin). */
public class RepositorioBin implements Repositorio {
    static final String ARQUIVO = "loja.bin";

    @Override
    public String getNome() {
        return "BIN";
    }

    @Override
    public boolean existeDados(Path pasta) {
        return Files.exists(pasta.resolve(ARQUIVO));
    }

    @Override
    public void salvar(Loja loja, Path pasta) throws IOException {
        Arquivos.gravarObjeto(pasta.resolve(ARQUIVO), loja);
    }

    @Override
    public Loja carregar(Path pasta) throws IOException {
        try (InputStream entrada = Files.newInputStream(pasta.resolve(ARQUIVO));
                ObjectInputStream objetos = new ObjectInputStream(entrada)) {
            return (Loja) objetos.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Arquivo " + ARQUIVO + " inválido ou de outra versão do programa.", e);
        }
    }
}
