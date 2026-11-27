package logica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente extends Pessoa {
    private static final long serialVersionUID = 1L;

    private String endereco;
    private final CarrinhoDeCompras carrinho;
    private final List<Pedido> pedidos;

    public Cliente(String nome, String cpf, String email, String senha, String endereco) {
        super(nome, cpf, email, senha);
        setEndereco(endereco);
        this.carrinho = new CarrinhoDeCompras();
        this.pedidos = new ArrayList<>();
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        if (endereco == null || endereco.trim().isEmpty()) {
            throw new IllegalArgumentException("Endereço não pode ser vazio.");
        }
        this.endereco = endereco.trim();
    }

    public CarrinhoDeCompras getCarrinho() {
        return carrinho;
    }

    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    public void registrarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo.");
        }
        pedidos.add(pedido);
    }

    /** Considera o que já está no carrinho para não passar do estoque disponível. */
    public void adicionarAoCarrinho(Produto produto, int quantidade, Estoque estoque)
            throws ProdutoForaDeEstoqueException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        estoque.verificarDisponibilidade(produto.getCodigo(), carrinho.getQuantidade(produto) + quantidade);
        carrinho.adicionarProduto(produto, quantidade);
    }

    public Pedido realizarCompra(Estoque estoque, FormaPagamento formaPagamento)
            throws ProdutoForaDeEstoqueException {
        Pedido pedido = carrinho.finalizarCompra(estoque, formaPagamento);
        pedidos.add(pedido);
        return pedido;
    }

    @Override
    public String getPerfil() {
        return "Cliente";
    }
}
