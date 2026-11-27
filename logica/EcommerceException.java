package logica;

/** Base das exceções de regra de negócio do sistema (checked, para obrigar o tratamento). */
public abstract class EcommerceException extends Exception {
    public EcommerceException(String mensagem) {
        super(mensagem);
    }
}
