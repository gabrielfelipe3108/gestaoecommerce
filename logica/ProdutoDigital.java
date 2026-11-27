package logica;

import java.time.LocalDateTime;

public class ProdutoDigital extends Produto {
    private static final long serialVersionUID = 1L;

    public static final int PRAZO_DOWNLOAD_DIAS = 7;

    private double tamanhoArquivoMB;
    private String linkDownload;

    public ProdutoDigital(int codigo, String nome, double precoBase, double tamanhoArquivoMB, String linkDownload) {
        super(codigo, nome, precoBase);
        validarTamanho(tamanhoArquivoMB);
        validarLink(linkDownload);
        this.tamanhoArquivoMB = tamanhoArquivoMB;
        this.linkDownload = linkDownload.trim();
    }

    public double getTamanhoArquivoMB() {
        return tamanhoArquivoMB;
    }

    public void setTamanhoArquivoMB(double tamanhoArquivoMB) {
        validarTamanho(tamanhoArquivoMB);
        this.tamanhoArquivoMB = tamanhoArquivoMB;
    }

    public String getLinkDownload() {
        return linkDownload;
    }

    public void setLinkDownload(String linkDownload) {
        validarLink(linkDownload);
        this.linkDownload = linkDownload.trim();
    }

    /** Entrega o link somente dentro do prazo de download contado a partir da data da compra. */
    public String obterLinkDownload(LocalDateTime dataCompra) throws DownloadExpiradoException {
        LocalDateTime expiracao = dataCompra.plusDays(PRAZO_DOWNLOAD_DIAS);
        if (LocalDateTime.now().isAfter(expiracao)) {
            throw new DownloadExpiradoException(getNome(), expiracao);
        }
        return linkDownload;
    }

    @Override
    public String getTipo() {
        return "Digital";
    }

    @Override
    public Produto copiar() {
        return new ProdutoDigital(getCodigo(), getNome(), getPrecoBase(), tamanhoArquivoMB, linkDownload);
    }

    /** Produto digital não tem frete: o preço final é o preço base. */
    @Override
    public double calcularPrecoFinal() {
        return getPrecoBase();
    }

    private static void validarTamanho(double tamanho) {
        if (tamanho <= 0) {
            throw new IllegalArgumentException("Tamanho do arquivo deve ser maior que zero.");
        }
    }

    private static void validarLink(String link) {
        if (link == null || link.trim().isEmpty()) {
            throw new IllegalArgumentException("Link de download não pode ser vazio.");
        }
    }
}
