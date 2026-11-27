package logica;

public class Boleto extends FormaPagamento {
    public static final int PRAZO_VENCIMENTO_DIAS = 3;

    @Override
    public String getCodigo() {
        return "BOLETO";
    }

    @Override
    public String getNome() {
        return "Boleto";
    }

    @Override
    public String getDescricao() {
        return "Boleto (vencimento em " + PRAZO_VENCIMENTO_DIAS + " dias)";
    }

    @Override
    public double calcularValorFinal(Vendivel venda) {
        return Dinheiro.arredondar(venda.calcularPrecoFinal());
    }
}
