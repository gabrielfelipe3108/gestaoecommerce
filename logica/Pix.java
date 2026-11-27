package logica;

public class Pix extends FormaPagamento {
    public static final double DESCONTO_PERCENTUAL = 5.0;

    @Override
    public String getCodigo() {
        return "PIX";
    }

    @Override
    public String getNome() {
        return "Pix";
    }

    @Override
    public String getDescricao() {
        return "Pix (" + (int) DESCONTO_PERCENTUAL + "% de desconto)";
    }

    @Override
    public double calcularValorFinal(Vendivel venda) {
        return venda.aplicarDesconto(DESCONTO_PERCENTUAL);
    }
}
