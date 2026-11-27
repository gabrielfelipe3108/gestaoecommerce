package dados;

import java.io.IOException;
import java.nio.file.Path;
import logica.Loja;

/** Contrato de um formato de armazenamento. Cada implementação decide como gravar e ler a Loja. */
public interface Repositorio {
    String getNome();

    boolean existeDados(Path pasta);

    void salvar(Loja loja, Path pasta) throws IOException;

    Loja carregar(Path pasta) throws IOException;
}
