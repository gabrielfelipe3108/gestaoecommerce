package logica;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CarrinhoDeCompras implements Vendivel, Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<Produto, Integer> itens;

    public CarrinhoDeCompras() {
        this.itens = new LinkedHashMap<>();
    }

    public void adicionarProduto(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        itens.put(produto, getQuantidade(produto) + quantidade);
    }

    /** Remove o produto inteiro do carrinho. */
    public void removerProduto(Produto produto) {
        if (produto == null || !itens.containsKey(produto)) {
            throw new IllegalArgumentException("Produto não está no carrinho.");
        }
        itens.remove(produto);
    }

    /** Remove apenas parte das unidades; se pedir igual ou mais que o existente, remove o produto. */
    public void removerProduto(Produto produto, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        int atual = getQuantidade(produto);
        if (atual == 0) {
            throw new IllegalArgumentException("Produto não está no carrinho.");
        }
        if (quantidade >= atual) {
            itens.remove(produto);
        } else {
            itens.put(produto, atual - quantidade);
        }
    }

    public int getQuantidade(Produto produto) {
        return itens.getOrDefault(produto, 0);
    }

    public Map<Produto, Integer> getItens() {
        return Collections.unmodifiableMap(itens);
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }

    public void limpar() {
        itens.clear();
    }

    public double calcularTotal() {
        double total = 0.0;
        for (Map.Entry<Produto, Integer> entry : itens.entrySet()) {
            total += entry.getKey().calcularPrecoFinal() * entry.getValue();
        }
        return Dinheiro.arredondar(total);
    }

    @Override
    public double calcularPrecoFinal() {
        return calcularTotal();
    }

    /** Valida o estoque de todos os itens antes de dar baixa; se algo falhar, nada é alterado. */
    public Pedido finalizarCompra(Estoque estoque, FormaPagamento formaPagamento)
            throws ProdutoForaDeEstoqueException {
        if (estaVazio()) {
            throw new IllegalStateException("O carrinho está vazio.");
        }
        if (formaPagamento == null) {
            throw new IllegalArgumentException("Escolha uma forma de pagamento.");
        }

        for (Map.Entry<Produto, Integer> entry : itens.entrySet()) {
            estoque.verificarDisponibilidade(entry.getKey().getCodigo(), entry.getValue());
        }

        List<ItemPedido> itensPedido = new ArrayList<>();
        for (Map.Entry<Produto, Integer> entry : itens.entrySet()) {
            estoque.removerEstoque(entry.getKey().getCodigo(), entry.getValue());
            itensPedido.add(new ItemPedido(entry.getKey(), entry.getValue()));
        }

        Pedido pedido = new Pedido(itensPedido, formaPagamento);
        itens.clear();
        return pedido;
    }
}
