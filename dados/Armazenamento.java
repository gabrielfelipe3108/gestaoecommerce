package dados;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import logica.Loja;

/**
 * Cuida de onde e em que formato (TXT ou BIN) os dados ficam. Na primeira execução cria os dados de
 * exemplo; nas seguintes carrega o que foi salvo. O formato escolhido é lembrado em "formato.cfg".
 */
public class Armazenamento {
    public enum Formato {
        TXT, BIN
    }

    private static final String ARQUIVO_FORMATO = "formato.cfg";

    private final Path pasta;
    private final Repositorio txt = new RepositorioTxt();
    private final Repositorio bin = new RepositorioBin();
    private Formato formato = Formato.TXT;
    private Loja loja;
    private String mensagem = "";
    private boolean houveProblema = false;
    private String ultimoErro = "";

    public Armazenamento(Path pasta) {
        this.pasta = pasta;
    }

    public Loja carregarOuCriar() {
        lerFormatoSalvo();
        try {
            Repositorio preferido = repositorio(formato);
            Repositorio outro = repositorio(formato == Formato.TXT ? Formato.BIN : Formato.TXT);
            if (preferido.existeDados(pasta)) {
                loja = preferido.carregar(pasta);
                mensagem = "Dados carregados de " + pasta + " (formato " + formato + ").";
            } else if (outro.existeDados(pasta)) {
                loja = outro.carregar(pasta);
                formato = formato == Formato.TXT ? Formato.BIN : Formato.TXT;
                gravarFormato();
                mensagem = "Dados carregados de " + pasta + " (formato " + formato + ").";
            } else {
                loja = Loja.comDadosDeExemplo();
                salvar();
                mensagem = "Primeira execução: dados de exemplo criados em " + pasta + " (formato " + formato + ").";
            }
        } catch (IOException | RuntimeException e) {
            isolarDadosComProblema(e);
        }
        return loja;
    }

    /** Se os arquivos estiverem ilegíveis, guarda-os de lado (sem apagar) e recomeça com os dados de exemplo. */
    private void isolarDadosComProblema(Exception causa) {
        houveProblema = true;
        String destino = pasta.getFileName() + "_com_erro_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        try {
            Files.move(pasta, pasta.toAbsolutePath().resolveSibling(destino));
            mensagem = "Não foi possível ler os dados salvos (" + causa.getMessage()
                    + "). Os arquivos antigos foram guardados em \"" + destino + "\" e o sistema recomeçou com dados de exemplo.";
        } catch (IOException e) {
            mensagem = "Não foi possível ler os dados salvos (" + causa.getMessage()
                    + ") nem guardá-los de lado: " + e.getMessage() + ". Os dados novos NÃO serão salvos por cima dos antigos.";
        }
        loja = Loja.comDadosDeExemplo();
        salvar();
    }

    /** Grava o estado atual no formato escolhido. Devolve false (e guarda o motivo) se falhar. */
    public boolean salvar() {
        if (loja == null) {
            return false;
        }
        try {
            repositorio(formato).salvar(loja, pasta);
            gravarFormato();
            ultimoErro = "";
            return true;
        } catch (IOException e) {
            ultimoErro = e.getMessage();
            return false;
        }
    }

    /** Muda o formato e já grava todos os dados no novo formato. */
    public void trocarFormato(Formato novo) throws IOException {
        repositorio(novo).salvar(loja, pasta);
        formato = novo;
        gravarFormato();
    }

    public Formato getFormato() {
        return formato;
    }

    public Path getPasta() {
        return pasta;
    }

    public String getMensagem() {
        return mensagem;
    }

    public boolean houveProblema() {
        return houveProblema;
    }

    public String getUltimoErro() {
        return ultimoErro;
    }

    private Repositorio repositorio(Formato f) {
        return f == Formato.TXT ? txt : bin;
    }

    private void lerFormatoSalvo() {
        try {
            Path arquivo = pasta.resolve(ARQUIVO_FORMATO);
            if (Files.exists(arquivo)) {
                formato = Formato.valueOf(new String(Files.readAllBytes(arquivo), StandardCharsets.UTF_8).trim());
            }
        } catch (IOException | IllegalArgumentException e) {
            formato = Formato.TXT;
        }
    }

    private void gravarFormato() throws IOException {
        Files.createDirectories(pasta);
        Files.write(pasta.resolve(ARQUIVO_FORMATO), formato.name().getBytes(StandardCharsets.UTF_8));
    }
}
