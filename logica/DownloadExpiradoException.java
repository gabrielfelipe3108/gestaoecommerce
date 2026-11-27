package logica;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DownloadExpiradoException extends EcommerceException {
    public DownloadExpiradoException(String nomeProduto, LocalDateTime expiracao) {
        super("O prazo de download de \"" + nomeProduto + "\" expirou em "
                + expiracao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ".");
    }
}
