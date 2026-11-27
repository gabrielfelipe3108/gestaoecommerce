package logica;

import java.io.Serializable;
/** Forma de pagamento: cada subclasse define como o valor final de uma venda é calculado. */
public abstract class FormaPagamento implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Identificador estável usado ao salvar em arquivo: PIX, CARTAO ou BOLETO. */
    public abstract String getCodigo();

    public abstract String getNome();

    public int getParcelas() {
        return 1;
    }

    /** Recria a forma de pagamento a partir do que foi salvo em arquivo. */
    public static FormaPagamento criar(String codigo, int parcelas) {
        switch (codigo) {
            case "PIX":
                return new Pix();
            case "BOLETO":
                return new Boleto();
            case "CARTAO":
                return new CartaoCredito(parcelas);
            default:
                throw new IllegalArgumentException("Forma de pagamento desconhecida: " + codigo);
        }
    }

    public abstract String getDescricao();

    public abstract double calcularValorFinal(Vendivel venda);

    /** Texto da cobrança (padrão: pagamento único). Cartão sobrescreve para mostrar as parcelas. */
    public String descreverCobranca(Vendivel venda) {
        return Dinheiro.formatar(calcularValorFinal(venda)) + " à vista";
    }
}
