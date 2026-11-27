package logica;

import java.io.Serializable;

public abstract class Produto implements Vendivel, Serializable {
    private static final long serialVersionUID = 1L;

    private final int codigo;
    private String nome;
    private double precoBase;

    public Produto(int codigo, String nome, double precoBase) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código deve ser maior que zero.");
        }
        validarNome(nome);
        validarPreco(precoBase);
        this.codigo = codigo;
        this.nome = nome.trim();
        this.precoBase = precoBase;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        validarNome(nome);
        this.nome = nome.trim();
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(double precoBase) {
        validarPreco(precoBase);
        this.precoBase = precoBase;
    }

    /** Rótulo do tipo do produto (cada subclasse informa o seu). */
    public abstract String getTipo();

    @Override
    public abstract double calcularPrecoFinal();

    /** Cria um produto independente com os mesmos dados (o estoque da loja não divide objeto com o catálogo). */
    public abstract Produto copiar();

    private static void validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
    }

    private static void validarPreco(double preco) {
        if (preco < 0) {
            throw new IllegalArgumentException("Preço base não pode ser negativo.");
        }
    }

    /** Dois produtos são o mesmo se têm o mesmo código. */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Produto)) {
            return false;
        }
        return codigo == ((Produto) outro).codigo;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(codigo);
    }

    @Override
    public String toString() {
        return getTipo() + " #" + codigo + " - " + nome + " (" + Dinheiro.formatar(calcularPrecoFinal()) + ")";
    }
}
