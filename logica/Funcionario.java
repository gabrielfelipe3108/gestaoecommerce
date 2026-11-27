package logica;

import java.util.List;

public class Funcionario extends Pessoa {
    private static final long serialVersionUID = 1L;

    private String matricula;
    private final Estoque estoque;

    public Funcionario(String nome, String cpf, String email, String senha, String matricula, Estoque estoque) {
        super(nome, cpf, email, senha);
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new IllegalArgumentException("Matrícula não pode ser vazia.");
        }
        if (estoque == null) {
            throw new IllegalArgumentException("Estoque não pode ser nulo.");
        }
        this.matricula = matricula.trim();
        this.estoque = estoque;
    }

    public String getMatricula() {
        return matricula;
    }

    public Estoque getEstoque() {
        return estoque;
    }

    public void cadastrarProduto(Produto produto, int quantidadeInicial) {
        if (produto != null && estoque.contem(produto.getCodigo())) {
            throw new IllegalArgumentException("Já existe um produto com esse código.");
        }
        estoque.adicionarEstoque(produto, quantidadeInicial);
    }

    /** Valida tudo antes de alterar: se algum dado for inválido, o produto fica como estava. */
    public void editarProdutoFisico(int codigo, String nome, double precoBase, double peso, String dimensoes) {
        ProdutoFisico produto = buscarComoFisico(codigo);
        new ProdutoFisico(codigo, nome, precoBase, peso, dimensoes);
        produto.setNome(nome);
        produto.setPrecoBase(precoBase);
        produto.setPeso(peso);
        produto.setDimensoes(dimensoes);
    }

    public void editarProdutoDigital(int codigo, String nome, double precoBase, double tamanhoMB, String link) {
        ProdutoDigital produto = buscarComoDigital(codigo);
        new ProdutoDigital(codigo, nome, precoBase, tamanhoMB, link);
        produto.setNome(nome);
        produto.setPrecoBase(precoBase);
        produto.setTamanhoArquivoMB(tamanhoMB);
        produto.setLinkDownload(link);
    }

    private ProdutoFisico buscarComoFisico(int codigo) {
        Produto produto = estoque.buscarProduto(codigo);
        if (!(produto instanceof ProdutoFisico)) {
            throw new IllegalArgumentException("Não existe produto físico com o código " + codigo + ".");
        }
        return (ProdutoFisico) produto;
    }

    private ProdutoDigital buscarComoDigital(int codigo) {
        Produto produto = estoque.buscarProduto(codigo);
        if (!(produto instanceof ProdutoDigital)) {
            throw new IllegalArgumentException("Não existe produto digital com o código " + codigo + ".");
        }
        return (ProdutoDigital) produto;
    }

    /** Traz unidades de um produto do catálogo do distribuidor para o estoque da loja. */
    public void receberDoDistribuidor(Distribuidor distribuidor, int codigo, int quantidade) {
        if (distribuidor == null) {
            throw new IllegalArgumentException("Escolha um distribuidor.");
        }
        distribuidor.fornecerProdutos(estoque, codigo, quantidade);
    }

    public void adicionarUnidades(int codigo, int quantidade) {
        Produto produto = estoque.buscarProduto(codigo);
        if (produto == null) {
            throw new IllegalArgumentException("Código do produto não existe.");
        }
        estoque.adicionarEstoque(produto, quantidade);
    }

    public void removerUnidades(int codigo, int quantidade) throws ProdutoForaDeEstoqueException {
        estoque.removerEstoque(codigo, quantidade);
    }

    public List<Produto> listarProdutos() {
        return estoque.listarProdutos();
    }

    public int consultarQuantidade(int codigo) {
        return estoque.consultarEstoque(codigo);
    }

    @Override
    public String getPerfil() {
        return "Funcionário";
    }
}
