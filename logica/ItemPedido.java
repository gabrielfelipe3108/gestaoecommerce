package logica;

import java.io.Serializable;
/** Linha de um pedido: guarda o preço da época da compra, mesmo que o produto mude depois. */
public class ItemPedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Produto produto;
    private final int quantidade;
    private final double precoUnitario;

    public ItemPedido(Produto produto, int quantidade) {
        this(produto, quantidade, produto == null ? 0 : produto.calcularPrecoFinal());
    }

    public ItemPedido(Produto produto, int quantidade, double precoUnitario) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        if (precoUnitario < 0) {
            throw new IllegalArgumentException("Preço unitário não pode ser negativo.");
        }
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public double calcularSubtotal() {
        return Dinheiro.arredondar(precoUnitario * quantidade);
    }
}
