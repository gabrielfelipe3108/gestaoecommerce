import dados.Armazenamento;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import logica.*;

public class Main {
    private static final boolean USAR_CORES = true;

    private static final String RESET = USAR_CORES ? "\u001B[0m" : "";
    private static final String NEGRITO = USAR_CORES ? "\u001B[1m" : "";
    private static final String CIANO = USAR_CORES ? "\u001B[36m" : "";
    private static final String AMARELO = USAR_CORES ? "\u001B[33m" : "";
    private static final String VERMELHO = USAR_CORES ? "\u001B[31m" : "";
    private static final String VERDE = USAR_CORES ? "\u001B[32m" : "";

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static Armazenamento armazenamento;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        armazenamento = new Armazenamento(Paths.get("dados_salvos"));
        Loja loja = armazenamento.carregarOuCriar();
        Estoque estoque = loja.getEstoque();
        GerenciadorUsuarios usuarios = loja.getUsuarios();
        System.out.println(armazenamento.getMensagem());

        try {
            int opcao = -1;
            while (opcao != 0) {
                titulo("LOJA ONLINE");
                opcao("1", "Entrar");
                opcao("2", "Cadastrar-se como cliente");
                opcao("3", "Formato de armazenamento (atual: " + armazenamento.getFormato() + ")");
                opcao("0", "Sair");
                System.out.println(AMARELO + "\n" + DadosIniciais.descricaoContasDemo() + RESET);

                try {
                    opcao = lerInt(scanner, "\nEscolha uma opcao: ");
                    switch (opcao) {
                        case 1:
                            entrar(scanner, usuarios, estoque);
                            break;
                        case 2:
                            cadastrarCliente(scanner, usuarios);
                            break;
                        case 3:
                            trocarFormato(scanner);
                            break;
                        case 0:
                            System.out.println("Encerrando o sistema...");
                            break;
                        default:
                            erro("Opcao invalida! Tente novamente.");
                    }
                } catch (EcommerceException | IllegalArgumentException | IllegalStateException e) {
                    erro("Erro: " + e.getMessage());
                    pausar(scanner);
                }
                salvarDados();
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada.");
            salvarDados();
        }
        scanner.close();
    }

    private static void salvarDados() {
        if (!armazenamento.salvar()) {
            erro("Aviso: não foi possível salvar os dados (" + armazenamento.getUltimoErro() + ").");
        }
    }

    private static void trocarFormato(Scanner scanner) {
        titulo("FORMATO DE ARMAZENAMENTO");
        System.out.println("Atual: " + armazenamento.getFormato() + "  (pasta: " + armazenamento.getPasta().toAbsolutePath() + ")");
        opcao("1", "TXT - arquivos de texto legiveis (usuarios.txt, produtos.txt, pedidos.txt...)");
        opcao("2", "BIN - arquivo binario unico (loja.bin)");
        opcao("0", "Voltar");
        int escolha = lerInt(scanner, "Escolha uma opcao: ");
        Armazenamento.Formato novo;
        if (escolha == 1) {
            novo = Armazenamento.Formato.TXT;
        } else if (escolha == 2) {
            novo = Armazenamento.Formato.BIN;
        } else {
            return;
        }
        try {
            armazenamento.trocarFormato(novo);
            sucesso("Dados gravados no formato " + novo + ". As proximas execucoes usarao esse formato.");
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível gravar em " + novo + ": " + e.getMessage());
        }
        pausar(scanner);
    }

    // ---------------------------------------------------------------- acesso

    private static void entrar(Scanner scanner, GerenciadorUsuarios usuarios, Estoque estoque)
            throws AutenticacaoException {
        titulo("LOGIN");
        String email = lerTexto(scanner, "E-mail: ");
        String senha = lerTexto(scanner, "Senha: ");
        Pessoa usuario = usuarios.autenticar(email, senha);
        sucesso("Bem-vindo(a), " + usuario.getNome() + " (" + usuario.getPerfil() + ")!");

        if (usuario instanceof Cliente) {
            menuCliente(scanner, (Cliente) usuario, estoque);
        } else if (usuario instanceof Funcionario) {
            menuFuncionario(scanner, (Funcionario) usuario, usuarios);
        }
    }

    private static void cadastrarCliente(Scanner scanner, GerenciadorUsuarios usuarios) {
        titulo("CADASTRO DE CLIENTE");
        String nome = lerTexto(scanner, "Nome: ");
        String cpf = lerTexto(scanner, "CPF (11 digitos): ");
        String email = lerTexto(scanner, "E-mail: ");
        String endereco = lerTexto(scanner, "Endereco: ");
        String senha = lerTexto(scanner, "Senha (minimo 6 caracteres): ");
        String confirmacao = lerTexto(scanner, "Confirme a senha: ");
        if (!senha.equals(confirmacao)) {
            throw new IllegalArgumentException("As senhas não conferem.");
        }
        usuarios.cadastrar(new Cliente(nome, cpf, email, senha, endereco));
        sucesso("Cadastro realizado! Agora voce ja pode entrar.");
        pausar(scanner);
    }

    // --------------------------------------------------------------- cliente

    private static void menuCliente(Scanner scanner, Cliente cliente, Estoque estoque) {
        int opcao = -1;
        while (opcao != 0) {
            titulo("AREA DO CLIENTE - " + cliente.getNome());
            opcao("1", "Ver produtos");
            opcao("2", "Adicionar produto ao carrinho");
            opcao("3", "Ver carrinho");
            opcao("4", "Remover item do carrinho");
            opcao("5", "Finalizar compra");
            opcao("6", "Meus pedidos");
            opcao("0", "Sair da conta");

            try {
                opcao = lerInt(scanner, "Escolha uma opcao: ");
                switch (opcao) {
                    case 1:
                        listarProdutosCliente(scanner, estoque);
                        break;
                    case 2:
                        adicionarAoCarrinho(scanner, cliente, estoque);
                        break;
                    case 3:
                        imprimirCarrinho(cliente.getCarrinho());
                        pausar(scanner);
                        break;
                    case 4:
                        removerDoCarrinho(scanner, cliente);
                        break;
                    case 5:
                        finalizarCompra(scanner, cliente, estoque);
                        break;
                    case 6:
                        meusPedidos(scanner, cliente);
                        break;
                    case 0:
                        break;
                    default:
                        erro("Opcao invalida! Tente novamente.");
                }
            } catch (EcommerceException | IllegalArgumentException | IllegalStateException e) {
                erro("Erro: " + e.getMessage());
                pausar(scanner);
            }
            salvarDados();
        }
    }

    private static void listarProdutosCliente(Scanner scanner, Estoque estoque) {
        List<Produto> produtos = estoque.listarProdutos();
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto disponivel no momento.");
        } else {
            titulo("PRODUTOS DISPONIVEIS");
            System.out.println(NEGRITO + "COD | TIPO    | NOME                      | PRECO FINAL | ESTOQUE" + RESET);
            for (Produto p : produtos) {
                System.out.printf("%-3d | %-7s | %-25s | R$ %8.2f | %d%n", p.getCodigo(), p.getTipo(),
                        p.getNome(), p.calcularPrecoFinal(), estoque.consultarEstoque(p.getCodigo()));
            }
        }
        pausar(scanner);
    }

    private static void adicionarAoCarrinho(Scanner scanner, Cliente cliente, Estoque estoque)
            throws ProdutoForaDeEstoqueException {
        List<Produto> produtos = estoque.listarProdutos();
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto disponivel no momento.");
            pausar(scanner);
            return;
        }
        titulo("ADICIONAR AO CARRINHO");
        for (Produto p : produtos) {
            System.out.printf("%-3d | %-25s | R$ %8.2f | estoque: %d%n", p.getCodigo(), p.getNome(),
                    p.calcularPrecoFinal(), estoque.consultarEstoque(p.getCodigo()));
        }
        int codigo = lerInt(scanner, "\nCodigo do produto: ");
        Produto produto = estoque.buscarProduto(codigo);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        int quantidade = lerInt(scanner, "Quantidade: ");
        cliente.adicionarAoCarrinho(produto, quantidade, estoque);
        sucesso(quantidade + "x \"" + produto.getNome() + "\" adicionado(s) ao carrinho!");
        pausar(scanner);
    }

    /** Mostra o carrinho; devolve false se estiver vazio. */
    private static boolean imprimirCarrinho(CarrinhoDeCompras carrinho) {
        if (carrinho.estaVazio()) {
            System.out.println("\nSeu carrinho esta vazio.");
            return false;
        }
        titulo("MEU CARRINHO");
        System.out.println(NEGRITO + "COD | NOME                      | UNITARIO    | QTD | SUBTOTAL" + RESET);
        for (Map.Entry<Produto, Integer> item : carrinho.getItens().entrySet()) {
            Produto p = item.getKey();
            int qtd = item.getValue();
            System.out.printf("%-3d | %-25s | R$ %8.2f | %3d | R$ %8.2f%n", p.getCodigo(), p.getNome(),
                    p.calcularPrecoFinal(), qtd, p.calcularPrecoFinal() * qtd);
        }
        System.out.printf(NEGRITO + "%nTOTAL: R$ %.2f%n" + RESET, carrinho.calcularTotal());
        return true;
    }

    private static void removerDoCarrinho(Scanner scanner, Cliente cliente) {
        CarrinhoDeCompras carrinho = cliente.getCarrinho();
        if (!imprimirCarrinho(carrinho)) {
            pausar(scanner);
            return;
        }
        int codigo = lerInt(scanner, "\nCodigo do produto a remover: ");
        Produto alvo = null;
        for (Produto p : carrinho.getItens().keySet()) {
            if (p.getCodigo() == codigo) {
                alvo = p;
            }
        }
        if (alvo == null) {
            throw new IllegalArgumentException("Esse produto não está no carrinho.");
        }
        String resposta = lerTexto(scanner, "Quantidade a remover (ENTER = remover tudo): ");
        if (resposta.isEmpty()) {
            carrinho.removerProduto(alvo);
        } else {
            carrinho.removerProduto(alvo, converterInt(resposta));
        }
        sucesso("Carrinho atualizado!");
        pausar(scanner);
    }

    private static void finalizarCompra(Scanner scanner, Cliente cliente, Estoque estoque)
            throws ProdutoForaDeEstoqueException {
        CarrinhoDeCompras carrinho = cliente.getCarrinho();
        if (!imprimirCarrinho(carrinho)) {
            pausar(scanner);
            return;
        }
        FormaPagamento forma = escolherFormaPagamento(scanner);
        if (forma == null) {
            System.out.println("Compra cancelada.");
            pausar(scanner);
            return;
        }
        System.out.println("\nPagamento: " + forma.getDescricao());
        System.out.println("Cobranca: " + forma.descreverCobranca(carrinho));
        int confirmar = lerInt(scanner, "Confirmar compra? (1 = Sim, 2 = Cancelar): ");
        if (confirmar != 1) {
            System.out.println("Compra cancelada.");
            pausar(scanner);
            return;
        }
        Pedido pedido = cliente.realizarCompra(estoque, forma);
        sucesso("Compra realizada com sucesso!");
        System.out.println("\n" + pedido.gerarResumo());
        pausar(scanner);
    }

    private static FormaPagamento escolherFormaPagamento(Scanner scanner) {
        titulo("FORMA DE PAGAMENTO");
        opcao("1", new Pix().getDescricao());
        opcao("2", "Cartao de credito (ate " + CartaoCredito.MAX_PARCELAS + "x; ate "
                + CartaoCredito.PARCELAS_SEM_JUROS + "x sem juros)");
        opcao("3", new Boleto().getDescricao());
        opcao("0", "Cancelar");
        int escolha = lerInt(scanner, "Escolha uma opcao: ");
        switch (escolha) {
            case 1:
                return new Pix();
            case 2:
                return new CartaoCredito(lerInt(scanner, "Numero de parcelas: "));
            case 3:
                return new Boleto();
            case 0:
                return null;
            default:
                throw new IllegalArgumentException("Opção de pagamento inválida.");
        }
    }

    private static void meusPedidos(Scanner scanner, Cliente cliente) throws DownloadExpiradoException {
        List<Pedido> pedidos = cliente.getPedidos();
        if (pedidos.isEmpty()) {
            System.out.println("\nVoce ainda nao fez nenhum pedido.");
            pausar(scanner);
            return;
        }
        titulo("MEUS PEDIDOS");
        for (Pedido p : pedidos) {
            System.out.printf("#%-3d | %s | %-38s | R$ %8.2f%n", p.getNumero(), p.getData().format(FORMATO_DATA),
                    p.getFormaPagamento().getDescricao(), p.getValorPago());
        }
        int numero = lerInt(scanner, "\nNumero do pedido para ver detalhes (0 = voltar): ");
        if (numero == 0) {
            return;
        }
        Pedido escolhido = null;
        for (Pedido p : pedidos) {
            if (p.getNumero() == numero) {
                escolhido = p;
            }
        }
        if (escolhido == null) {
            throw new IllegalArgumentException("Pedido não encontrado.");
        }
        System.out.println("\n" + escolhido.gerarResumo());
        if (escolhido.possuiProdutoDigital()) {
            int codigo = lerInt(scanner, "\nCodigo do produto digital para baixar (0 = nao baixar): ");
            if (codigo != 0) {
                sucesso("Link de download: " + escolhido.obterLinkDownload(codigo));
            }
        }
        pausar(scanner);
    }

    // ----------------------------------------------------------- funcionario

    private static void menuFuncionario(Scanner scanner, Funcionario func, GerenciadorUsuarios usuarios) {
        int opcao = -1;
        while (opcao != 0) {
            titulo("AREA DO FUNCIONARIO - " + func.getNome());
            opcao("1", "Cadastrar produto fisico");
            opcao("2", "Cadastrar produto digital");
            opcao("3", "Listar produtos e estoque");
            opcao("4", "Editar produto");
            opcao("5", "Adicionar unidades ao estoque");
            opcao("6", "Remover unidades do estoque");
            opcao("7", "Receber produtos de um distribuidor");
            opcao("0", "Sair da conta");

            try {
                opcao = lerInt(scanner, "Escolha uma opcao: ");
                switch (opcao) {
                    case 1: {
                        Produto produto = lerProdutoFisico(scanner);
                        int quantidade = lerInt(scanner, "Quantidade inicial em estoque: ");
                        func.cadastrarProduto(produto, quantidade);
                        sucesso("Produto cadastrado com sucesso!");
                        pausar(scanner);
                        break;
                    }
                    case 2: {
                        Produto produto = lerProdutoDigital(scanner);
                        int quantidade = lerInt(scanner, "Quantidade inicial em estoque: ");
                        func.cadastrarProduto(produto, quantidade);
                        sucesso("Produto cadastrado com sucesso!");
                        pausar(scanner);
                        break;
                    }
                    case 3:
                        listarProdutosFuncionario(scanner, func);
                        break;
                    case 4:
                        editarProduto(scanner, func);
                        break;
                    case 5: {
                        int codigo = lerInt(scanner, "Codigo do produto: ");
                        int quantidade = lerInt(scanner, "Quantidade a adicionar: ");
                        func.adicionarUnidades(codigo, quantidade);
                        sucesso("Estoque atualizado!");
                        pausar(scanner);
                        break;
                    }
                    case 6: {
                        int codigo = lerInt(scanner, "Codigo do produto: ");
                        int quantidade = lerInt(scanner, "Quantidade a remover: ");
                        func.removerUnidades(codigo, quantidade);
                        sucesso("Estoque atualizado!");
                        pausar(scanner);
                        break;
                    }
                    case 7:
                        receberDeDistribuidor(scanner, func, usuarios);
                        break;
                    case 0:
                        break;
                    default:
                        erro("Opcao invalida! Tente novamente.");
                }
            } catch (EcommerceException | IllegalArgumentException | IllegalStateException e) {
                erro("Erro: " + e.getMessage());
                pausar(scanner);
            }
            salvarDados();
        }
    }

    private static void listarProdutosFuncionario(Scanner scanner, Funcionario func) {
        List<Produto> produtos = func.listarProdutos();
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
        } else {
            titulo("PRODUTOS E ESTOQUE");
            System.out.println(NEGRITO + "COD | TIPO    | NOME                      | PRECO BASE  | PRECO FINAL | ESTOQUE" + RESET);
            for (Produto p : produtos) {
                System.out.printf("%-3d | %-7s | %-25s | R$ %8.2f | R$ %8.2f | %d%n", p.getCodigo(),
                        p.getTipo(), p.getNome(), p.getPrecoBase(), p.calcularPrecoFinal(),
                        func.consultarQuantidade(p.getCodigo()));
            }
        }
        pausar(scanner);
    }

    /** Em cada campo, ENTER mantem o valor atual. Nada muda se algum dado novo for invalido. */
    private static void editarProduto(Scanner scanner, Funcionario func) {
        int codigo = lerInt(scanner, "Codigo do produto a editar: ");
        Produto atual = func.getEstoque().buscarProduto(codigo);
        if (atual == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        titulo("EDITAR PRODUTO " + atual.getTipo().toUpperCase() + " #" + codigo);
        System.out.println("(ENTER mantem o valor atual)");
        String nome = lerTextoOuAtual(scanner, "Nome", atual.getNome());
        double preco = lerDoubleOuAtual(scanner, "Preco base", atual.getPrecoBase());
        if (atual instanceof ProdutoFisico) {
            ProdutoFisico fisico = (ProdutoFisico) atual;
            double peso = lerDoubleOuAtual(scanner, "Peso (kg)", fisico.getPeso());
            String dimensoes = lerTextoOuAtual(scanner, "Dimensoes", fisico.getDimensoes());
            func.editarProdutoFisico(codigo, nome, preco, peso, dimensoes);
        } else {
            ProdutoDigital digital = (ProdutoDigital) atual;
            double tamanho = lerDoubleOuAtual(scanner, "Tamanho do arquivo (MB)", digital.getTamanhoArquivoMB());
            String link = lerTextoOuAtual(scanner, "Link de download", digital.getLinkDownload());
            func.editarProdutoDigital(codigo, nome, preco, tamanho, link);
        }
        sucesso("Produto atualizado!");
        pausar(scanner);
    }

    private static void receberDeDistribuidor(Scanner scanner, Funcionario func, GerenciadorUsuarios usuarios) {
        List<Distribuidor> distribuidores = usuarios.listarDistribuidores();
        if (distribuidores.isEmpty()) {
            System.out.println("Nenhum distribuidor cadastrado.");
            pausar(scanner);
            return;
        }
        titulo("RECEBER PRODUTOS DE DISTRIBUIDOR");
        for (int i = 0; i < distribuidores.size(); i++) {
            Distribuidor d = distribuidores.get(i);
            opcao(String.valueOf(i + 1), d.getNome() + " (CNPJ " + d.getCnpj() + ")");
        }
        int escolha = lerInt(scanner, "Distribuidor (0 = voltar): ");
        if (escolha == 0) {
            return;
        }
        if (escolha < 1 || escolha > distribuidores.size()) {
            throw new IllegalArgumentException("Distribuidor inválido.");
        }
        Distribuidor distribuidor = distribuidores.get(escolha - 1);

        titulo("CATALOGO - " + distribuidor.getNome());
        System.out.println(NEGRITO + "COD | TIPO    | NOME                      | PRECO BASE  | NA LOJA" + RESET);
        for (Produto p : distribuidor.listarCatalogo()) {
            System.out.printf("%-3d | %-7s | %-25s | R$ %8.2f | %d%n", p.getCodigo(), p.getTipo(), p.getNome(),
                    p.getPrecoBase(), func.consultarQuantidade(p.getCodigo()));
        }
        int codigo = lerInt(scanner, "\nCodigo do produto a receber: ");
        int quantidade = lerInt(scanner, "Quantidade: ");
        func.receberDoDistribuidor(distribuidor, codigo, quantidade);
        sucesso("Produtos recebidos! Estoque atual: " + func.consultarQuantidade(codigo));
        pausar(scanner);
    }

    // ------------------------------------------------- leitura de produtos

    private static Produto lerProdutoFisico(Scanner scanner) {
        titulo("NOVO PRODUTO FISICO");
        int codigo = lerInt(scanner, "Codigo: ");
        String nome = lerTexto(scanner, "Nome: ");
        double preco = lerDouble(scanner, "Preco base: ");
        double peso = lerDouble(scanner, "Peso (kg): ");
        String dimensoes = lerTexto(scanner, "Dimensoes (ex: 30x20x10 cm): ");
        return new ProdutoFisico(codigo, nome, preco, peso, dimensoes);
    }

    private static Produto lerProdutoDigital(Scanner scanner) {
        titulo("NOVO PRODUTO DIGITAL");
        int codigo = lerInt(scanner, "Codigo: ");
        String nome = lerTexto(scanner, "Nome: ");
        double preco = lerDouble(scanner, "Preco base: ");
        double tamanho = lerDouble(scanner, "Tamanho do arquivo (MB): ");
        String link = lerTexto(scanner, "Link de download: ");
        return new ProdutoDigital(codigo, nome, preco, tamanho, link);
    }

    // -------------------------------------------------------------- apoio

    private static void titulo(String texto) {
        System.out.println("\n" + CIANO + NEGRITO + "=== " + texto + " ===" + RESET);
    }

    private static void opcao(String numero, String texto) {
        System.out.println(AMARELO + numero + RESET + " - " + texto);
    }

    private static void erro(String texto) {
        System.out.println(VERMELHO + texto + RESET);
    }

    private static void sucesso(String texto) {
        System.out.println(VERDE + texto + RESET);
    }

    private static void pausar(Scanner scanner) {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }

    private static String lerTexto(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int lerInt(Scanner scanner, String prompt) {
        return converterInt(lerTexto(scanner, prompt));
    }

    private static int converterInt(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Digite um número inteiro válido.");
        }
    }

    private static double lerDouble(Scanner scanner, String prompt) {
        return converterDouble(lerTexto(scanner, prompt));
    }

    private static double converterDouble(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Digite um número válido (ex: 19.90).");
        }
    }

    private static String lerTextoOuAtual(Scanner scanner, String rotulo, String atual) {
        String resposta = lerTexto(scanner, rotulo + " [" + atual + "]: ");
        return resposta.isEmpty() ? atual : resposta;
    }

    private static double lerDoubleOuAtual(Scanner scanner, String rotulo, double atual) {
        String resposta = lerTexto(scanner, rotulo + " [" + atual + "]: ");
        return resposta.isEmpty() ? atual : converterDouble(resposta);
    }
}
