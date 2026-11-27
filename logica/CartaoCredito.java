package logica;

public class CartaoCredito extends FormaPagamento {
    public static final int MAX_PARCELAS = 12;
    public static final int PARCELAS_SEM_JUROS = 3;
    public static final double TAXA_JUROS_MENSAL = 0.02;

    private final int parcelas;

    public CartaoCredito(int parcelas) {
        if (parcelas < 1 || parcelas > MAX_PARCELAS) {
            throw new IllegalArgumentException("O número de parcelas deve estar entre 1 e " + MAX_PARCELAS + ".");
        }
        this.parcelas = parcelas;
    }

    @Override
    public int getParcelas() {
        return parcelas;
    }

    public boolean possuiJuros() {
        return parcelas > PARCELAS_SEM_JUROS;
    }

    @Override
    public String getCodigo() {
        return "CARTAO";
    }

    @Override
    public String getNome() {
        return "Cartão de crédito";
    }

    @Override
    public String getDescricao() {
        if (parcelas == 1) {
            return "Cartão de crédito à vista";
        }
        return "Cartão de crédito em " + parcelas + "x" + (possuiJuros() ? " com juros de 2% a.m." : " sem juros");
    }

    /** Até 3x sem juros; acima disso, juros compostos de 2% ao mês sobre o número de parcelas. */
    @Override
    public double calcularValorFinal(Vendivel venda) {
        double base = venda.calcularPrecoFinal();
        if (!possuiJuros()) {
            return Dinheiro.arredondar(base);
        }
        return Dinheiro.arredondar(base * Math.pow(1 + TAXA_JUROS_MENSAL, parcelas));
    }

    public double calcularValorParcela(Vendivel venda) {
        return Dinheiro.arredondar(calcularValorFinal(venda) / parcelas);
    }

    @Override
    public String descreverCobranca(Vendivel venda) {
        return parcelas + "x de " + Dinheiro.formatar(calcularValorParcela(venda))
                + " (total " + Dinheiro.formatar(calcularValorFinal(venda)) + ")";
    }
}
