package logica;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Estoque implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<Integer, Produto> produtos;
    private final Map<Integer, Integer> quantidades;

    public Estoque() {
        this.produtos = new LinkedHashMap<>();
        this.quantidades = new LinkedHashMap<>();
    }

    public void adicionarEstoque(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        produtos.putIfAbsent(produto.getCodigo(), produto);
        quantidades.merge(produto.getCodigo(), quantidade, Integer::sum);
    }

    /** Usado ao carregar dados salvos: aceita quantidade zero (produto cadastrado mas esgotado). */
    public void registrarProduto(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade não pode ser negativa.");
        }
        produtos.put(produto.getCodigo(), produto);
        quantidades.put(produto.getCodigo(), quantidade);
    }

    public void verificarDisponibilidade(int codigo, int quantidade) throws ProdutoForaDeEstoqueException {
        Produto produto = produtos.get(codigo);
        if (produto == null) {
            throw new IllegalArgumentException("Código do produto não existe.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        int disponivel = consultarEstoque(codigo);
        if (quantidade > disponivel) {
            throw new ProdutoForaDeEstoqueException(produto.getNome(), disponivel, quantidade);
        }
    }

    public void removerEstoque(int codigo, int quantidade) throws ProdutoForaDeEstoqueException {
        verificarDisponibilidade(codigo, quantidade);
        quantidades.put(codigo, consultarEstoque(codigo) - quantidade);
    }

    public int consultarEstoque(int codigo) {
        return quantidades.getOrDefault(codigo, 0);
    }

    public Produto buscarProduto(int codigo) {
        return produtos.get(codigo);
    }

    public boolean contem(int codigo) {
        return produtos.containsKey(codigo);
    }

    public List<Produto> listarProdutos() {
        return Collections.unmodifiableList(new ArrayList<>(produtos.values()));
    }
}
