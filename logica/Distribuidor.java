package logica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Distribuidor extends Pessoa {
    private static final long serialVersionUID = 1L;

    private String cnpj;
    private final Map<Integer, Produto> catalogo;

    /** Distribuidor não faz login: a senha interna é aleatória e ninguém a conhece. */
    public Distribuidor(String nome, String cpf, String email, String cnpj) {
        super(nome, cpf, email, UUID.randomUUID().toString());
        setCnpj(cnpj);
        this.catalogo = new LinkedHashMap<>();
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        String d = somenteDigitos(cnpj);
        if (d.length() != 14) {
            throw new IllegalArgumentException("CNPJ deve ter 14 dígitos.");
        }
        this.cnpj = d.substring(0, 2) + "." + d.substring(2, 5) + "." + d.substring(5, 8) + "/"
                + d.substring(8, 12) + "-" + d.substring(12);
    }

    /** Produtos que este distribuidor tem para fornecer. */
    public void cadastrarNoCatalogo(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (catalogo.containsKey(produto.getCodigo())) {
            throw new IllegalArgumentException("Já existe um produto com esse código no catálogo.");
        }
        catalogo.put(produto.getCodigo(), produto);
    }

    public List<Produto> listarCatalogo() {
        return Collections.unmodifiableList(new ArrayList<>(catalogo.values()));
    }

    public Produto buscarNoCatalogo(int codigo) {
        return catalogo.get(codigo);
    }

    /** Entrega unidades de um produto do catálogo ao estoque da loja (a loja passa a ter o seu próprio produto). */
    public void fornecerProdutos(Estoque estoque, int codigo, int quantidade) {
        Produto produto = catalogo.get(codigo);
        if (produto == null) {
            throw new IllegalArgumentException("Este distribuidor não fornece o produto de código " + codigo + ".");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        Produto existente = estoque.buscarProduto(codigo);
        if (existente != null && !existente.getNome().equals(produto.getNome())) {
            throw new IllegalArgumentException("O código " + codigo + " já existe na loja com outro nome (\""
                    + existente.getNome() + "\"). Se for o mesmo produto, reponha pelo estoque (\"Adicionar unidades\").");
        }
        estoque.adicionarEstoque(existente != null ? existente : produto.copiar(), quantidade);
    }

    @Override
    public String getPerfil() {
        return "Distribuidor";
    }

    @Override
    public boolean permiteLogin() {
        return false;
    }
}
