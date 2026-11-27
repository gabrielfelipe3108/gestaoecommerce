package logica;

public class ProdutoFisico extends Produto {
    private static final long serialVersionUID = 1L;

    private static final double FRETE_FIXO = 10.00;
    private static final double FRETE_POR_KG = 2.00;

    private double peso;
    private String dimensoes;

    public ProdutoFisico(int codigo, String nome, double precoBase, double peso, String dimensoes) {
        super(codigo, nome, precoBase);
        validarPeso(peso);
        validarDimensoes(dimensoes);
        this.peso = peso;
        this.dimensoes = dimensoes.trim();
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        validarPeso(peso);
        this.peso = peso;
    }

    public String getDimensoes() {
        return dimensoes;
    }

    public void setDimensoes(String dimensoes) {
        validarDimensoes(dimensoes);
        this.dimensoes = dimensoes.trim();
    }

    public double calcularFrete() {
        return Dinheiro.arredondar(FRETE_FIXO + FRETE_POR_KG * peso);
    }

    @Override
    public String getTipo() {
        return "Físico";
    }

    @Override
    public Produto copiar() {
        return new ProdutoFisico(getCodigo(), getNome(), getPrecoBase(), peso, dimensoes);
    }

    /** Preço base mais o frete (R$ 10,00 fixos + R$ 2,00 por kg). */
    @Override
    public double calcularPrecoFinal() {
        return Dinheiro.arredondar(getPrecoBase() + calcularFrete());
    }

    private static void validarPeso(double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("Peso deve ser maior que zero.");
        }
    }

    private static void validarDimensoes(String dimensoes) {
        if (dimensoes == null || dimensoes.trim().isEmpty()) {
            throw new IllegalArgumentException("Dimensões não podem ser vazias.");
        }
    }
}
