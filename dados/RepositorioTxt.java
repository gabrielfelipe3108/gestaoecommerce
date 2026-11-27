package dados;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import logica.*;

/**
 * Formato texto legível, um arquivo por assunto, campos separados por "|":
 * usuarios.txt, produtos.txt, catalogo.txt, pedidos.txt e carrinhos.txt.
 */
public class RepositorioTxt implements Repositorio {
    static final String USUARIOS = "usuarios.txt";
    static final String PRODUTOS = "produtos.txt";
    static final String CATALOGO = "catalogo.txt";
    static final String PEDIDOS = "pedidos.txt";
    static final String CARRINHOS = "carrinhos.txt";

    @Override
    public String getNome() {
        return "TXT";
    }

    @Override
    public boolean existeDados(Path pasta) {
        return Files.exists(pasta.resolve(USUARIOS)) && Files.exists(pasta.resolve(PRODUTOS));
    }

    // ------------------------------------------------------------- salvar

    @Override
    public void salvar(Loja loja, Path pasta) throws IOException {
        List<String> usuarios = cabecalho("TIPO|nome|cpf|email|senhaHash|extra (endereco, matricula ou cnpj)");
        List<String> produtos = cabecalho("TIPO|codigo|nome|precoBase|peso ou tamanhoMB|dimensoes ou link|quantidadeEmEstoque");
        List<String> catalogo = cabecalho("emailDistribuidor|TIPO|codigo|nome|precoBase|peso ou tamanhoMB|dimensoes ou link");
        List<String> pedidos = cabecalho("PEDIDO|numero|emailCliente|data|formaPagamento|parcelas  /  ITEM|numero|codigoProduto|quantidade|precoUnitario");
        List<String> carrinhos = cabecalho("emailCliente|codigoProduto|quantidade");

        for (Produto p : loja.getEstoque().listarProdutos()) {
            List<Object> campos = camposProduto(p);
            campos.add(loja.getEstoque().consultarEstoque(p.getCodigo()));
            produtos.add(Texto.juntar(campos.toArray()));
        }

        for (Pessoa u : loja.getUsuarios().listar()) {
            usuarios.add(linhaUsuario(u));
            if (u instanceof Distribuidor) {
                for (Produto p : ((Distribuidor) u).listarCatalogo()) {
                    List<Object> campos = camposProduto(p);
                    campos.add(0, u.getEmail());
                    catalogo.add(Texto.juntar(campos.toArray()));
                }
            }
            if (u instanceof Cliente) {
                Cliente c = (Cliente) u;
                for (Pedido pedido : c.getPedidos()) {
                    pedidos.add(Texto.juntar("PEDIDO", pedido.getNumero(), c.getEmail(), pedido.getData(),
                            pedido.getFormaPagamento().getCodigo(), pedido.getFormaPagamento().getParcelas()));
                    for (ItemPedido item : pedido.getItens()) {
                        pedidos.add(Texto.juntar("ITEM", pedido.getNumero(), item.getProduto().getCodigo(),
                                item.getQuantidade(), item.getPrecoUnitario()));
                    }
                }
                for (Map.Entry<Produto, Integer> item : c.getCarrinho().getItens().entrySet()) {
                    carrinhos.add(Texto.juntar(c.getEmail(), item.getKey().getCodigo(), item.getValue()));
                }
            }
        }

        Arquivos.gravarLinhas(pasta.resolve(PRODUTOS), produtos);
        Arquivos.gravarLinhas(pasta.resolve(CATALOGO), catalogo);
        Arquivos.gravarLinhas(pasta.resolve(USUARIOS), usuarios);
        Arquivos.gravarLinhas(pasta.resolve(PEDIDOS), pedidos);
        Arquivos.gravarLinhas(pasta.resolve(CARRINHOS), carrinhos);
    }

    private static List<String> cabecalho(String descricao) {
        List<String> linhas = new ArrayList<>();
        linhas.add("# " + descricao);
        return linhas;
    }

    private static List<Object> camposProduto(Produto p) {
        List<Object> campos = new ArrayList<>();
        if (p instanceof ProdutoFisico) {
            ProdutoFisico f = (ProdutoFisico) p;
            campos.add("FISICO");
            campos.add(p.getCodigo());
            campos.add(p.getNome());
            campos.add(p.getPrecoBase());
            campos.add(f.getPeso());
            campos.add(f.getDimensoes());
        } else {
            ProdutoDigital d = (ProdutoDigital) p;
            campos.add("DIGITAL");
            campos.add(p.getCodigo());
            campos.add(p.getNome());
            campos.add(p.getPrecoBase());
            campos.add(d.getTamanhoArquivoMB());
            campos.add(d.getLinkDownload());
        }
        return campos;
    }

    private static String linhaUsuario(Pessoa u) {
        String tipo;
        String extra;
        if (u instanceof Cliente) {
            tipo = "CLIENTE";
            extra = ((Cliente) u).getEndereco();
        } else if (u instanceof Funcionario) {
            tipo = "FUNCIONARIO";
            extra = ((Funcionario) u).getMatricula();
        } else {
            tipo = "DISTRIBUIDOR";
            extra = ((Distribuidor) u).getCnpj();
        }
        return Texto.juntar(tipo, u.getNome(), u.getCpf(), u.getEmail(), u.getSenhaHash(), extra);
    }

    // ------------------------------------------------------------ carregar

    @Override
    public Loja carregar(Path pasta) throws IOException {
        Estoque estoque = new Estoque();
        GerenciadorUsuarios usuarios = new GerenciadorUsuarios();

        carregarProdutos(pasta, estoque);
        carregarUsuarios(pasta, estoque, usuarios);
        carregarCatalogos(pasta, estoque, usuarios);
        carregarPedidos(pasta, estoque, usuarios);
        carregarCarrinhos(pasta, estoque, usuarios);
        return new Loja(estoque, usuarios);
    }

    private void carregarProdutos(Path pasta, Estoque estoque) throws IOException {
        lerArquivo(pasta, PRODUTOS, (campos) -> {
            estoque.registrarProduto(criarProduto(campos, 0), Integer.parseInt(campos[6]));
        });
    }

    private void carregarUsuarios(Path pasta, Estoque estoque, GerenciadorUsuarios usuarios) throws IOException {
        lerArquivo(pasta, USUARIOS, (campos) -> {
            Pessoa pessoa;
            switch (campos[0]) {
                case "CLIENTE":
                    pessoa = new Cliente(campos[1], campos[2], campos[3], SENHA_PROVISORIA, campos[5]);
                    break;
                case "FUNCIONARIO":
                    pessoa = new Funcionario(campos[1], campos[2], campos[3], SENHA_PROVISORIA, campos[5], estoque);
                    break;
                case "DISTRIBUIDOR":
                    pessoa = new Distribuidor(campos[1], campos[2], campos[3], campos[5]);
                    break;
                default:
                    throw new IllegalArgumentException("Tipo de usuário desconhecido: " + campos[0]);
            }
            pessoa.carregarSenhaHash(campos[4]);
            usuarios.cadastrar(pessoa);
        });
    }

    private void carregarCatalogos(Path pasta, Estoque estoque, GerenciadorUsuarios usuarios) throws IOException {
        lerArquivo(pasta, CATALOGO, (campos) -> {
            Pessoa dono = usuarios.buscarPorEmail(campos[0]);
            if (!(dono instanceof Distribuidor)) {
                throw new IllegalArgumentException("Distribuidor não encontrado: " + campos[0]);
            }
            ((Distribuidor) dono).cadastrarNoCatalogo(criarProduto(campos, 1));
        });
    }

    private void carregarPedidos(Path pasta, Estoque estoque, GerenciadorUsuarios usuarios) throws IOException {
        List<ItemPedido> itens = new ArrayList<>();
        Object[] atual = new Object[5]; // numero, cliente, data, forma, (nao usado)
        lerArquivo(pasta, PEDIDOS, (campos) -> {
            if (campos[0].equals("PEDIDO")) {
                fecharPedido(atual, itens);
                Pessoa dono = usuarios.buscarPorEmail(campos[2]);
                if (!(dono instanceof Cliente)) {
                    throw new IllegalArgumentException("Cliente não encontrado: " + campos[2]);
                }
                atual[0] = Integer.parseInt(campos[1]);
                atual[1] = dono;
                atual[2] = LocalDateTime.parse(campos[3]);
                atual[3] = FormaPagamento.criar(campos[4], Integer.parseInt(campos[5]));
            } else if (campos[0].equals("ITEM")) {
                Produto produto = estoque.buscarProduto(Integer.parseInt(campos[2]));
                if (produto == null) {
                    throw new IllegalArgumentException("Produto do pedido não existe: " + campos[2]);
                }
                itens.add(new ItemPedido(produto, Integer.parseInt(campos[3]), Double.parseDouble(campos[4])));
            } else {
                throw new IllegalArgumentException("Linha desconhecida: " + campos[0]);
            }
        });
        fecharPedido(atual, itens);
    }

    private static void fecharPedido(Object[] atual, List<ItemPedido> itens) {
        if (atual[0] != null) {
            Pedido pedido = new Pedido((Integer) atual[0], (LocalDateTime) atual[2], itens, (FormaPagamento) atual[3]);
            ((Cliente) atual[1]).registrarPedido(pedido);
        }
        itens.clear();
        atual[0] = null;
    }

    private void carregarCarrinhos(Path pasta, Estoque estoque, GerenciadorUsuarios usuarios) throws IOException {
        lerArquivo(pasta, CARRINHOS, (campos) -> {
            Pessoa dono = usuarios.buscarPorEmail(campos[0]);
            Produto produto = estoque.buscarProduto(Integer.parseInt(campos[1]));
            if (!(dono instanceof Cliente) || produto == null) {
                throw new IllegalArgumentException("Item de carrinho inválido.");
            }
            ((Cliente) dono).getCarrinho().adicionarProduto(produto, Integer.parseInt(campos[2]));
        });
    }

    private static final String SENHA_PROVISORIA = "provisoria";

    /** Cria o produto a partir dos campos TIPO|codigo|nome|preco|peso ou MB|dimensoes ou link, começando em "inicio". */
    private static Produto criarProduto(String[] c, int inicio) {
        int codigo = Integer.parseInt(c[inicio + 1]);
        double preco = Double.parseDouble(c[inicio + 3]);
        double medida = Double.parseDouble(c[inicio + 4]);
        if (c[inicio].equals("FISICO")) {
            return new ProdutoFisico(codigo, c[inicio + 2], preco, medida, c[inicio + 5]);
        } else if (c[inicio].equals("DIGITAL")) {
            return new ProdutoDigital(codigo, c[inicio + 2], preco, medida, c[inicio + 5]);
        }
        throw new IllegalArgumentException("Tipo de produto desconhecido: " + c[inicio]);
    }

    private interface Linha {
        void processar(String[] campos);
    }

    /** Lê o arquivo linha a linha (ignorando vazias e comentários) e indica a linha em caso de erro. */
    private static void lerArquivo(Path pasta, String nome, Linha acao) throws IOException {
        Path arquivo = pasta.resolve(nome);
        if (!Files.exists(arquivo)) {
            return;
        }
        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            if (linha.trim().isEmpty() || linha.startsWith("#")) {
                continue;
            }
            try {
                acao.processar(Texto.dividir(linha));
            } catch (RuntimeException e) {
                throw new IOException(nome + ", linha " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
    }
}
