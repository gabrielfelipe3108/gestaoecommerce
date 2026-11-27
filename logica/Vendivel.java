package logica;

/**
 * Qualquer coisa que tem um preço final e aceita desconto: produto, carrinho ou pedido.
 * O desconto é um método default, então quem implementa só precisa informar o preço final.
 */
public interface Vendivel {
    double calcularPrecoFinal();

    default double aplicarDesconto(double percentual) {
        if (percentual < 0 || percentual > 100) {
            throw new IllegalArgumentException("Desconto deve estar entre 0 e 100%.");
        }
        return Dinheiro.arredondar(calcularPrecoFinal() * (1 - percentual / 100.0));
    }
}
