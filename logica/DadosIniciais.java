package logica;

/** Dados de demonstração, criados apenas na primeira execução (quando ainda não há dados salvos). */
public final class DadosIniciais {
    public static final String EMAIL_CLIENTE = "ana@email.com";
    public static final String SENHA_CLIENTE = "senha123";
    public static final String EMAIL_FUNCIONARIO = "carlos@email.com";
    public static final String SENHA_FUNCIONARIO = "func123";

    private DadosIniciais() {
    }

    public static void carregar(Estoque estoque, GerenciadorUsuarios usuarios) {
        Cliente cliente = new Cliente("Ana Souza", "123.456.789-00", EMAIL_CLIENTE, SENHA_CLIENTE,
                "Rua das Flores, 100 - Centro");
        Funcionario funcionario = new Funcionario("Carlos Lima", "987.654.321-11", EMAIL_FUNCIONARIO,
                SENHA_FUNCIONARIO, "F-001", estoque);
        Distribuidor alfa = new Distribuidor("Distribuidora Alfa", "111.222.333-44", "contato@alfa.com",
                "12.345.678/0001-90");
        Distribuidor beta = new Distribuidor("Distribuidora Beta", "555.666.777-88", "contato@beta.com",
                "98.765.432/0001-10");

        usuarios.cadastrar(cliente);
        usuarios.cadastrar(funcionario);
        usuarios.cadastrar(alfa);
        usuarios.cadastrar(beta);

        Produto teclado = new ProdutoFisico(1, "Teclado Mecânico", 250.00, 0.9, "45x15x4 cm");
        Produto curso = new ProdutoDigital(2, "Curso de Java", 120.00, 850.0, "https://exemplo.com/download/curso-java");
        funcionario.cadastrarProduto(teclado, 10);
        funcionario.cadastrarProduto(curso, 100);

        alfa.cadastrarNoCatalogo(teclado.copiar());
        alfa.cadastrarNoCatalogo(curso.copiar());
        alfa.cadastrarNoCatalogo(new ProdutoFisico(3, "Mouse Sem Fio", 80.00, 0.2, "10x6x4 cm"));
        alfa.cadastrarNoCatalogo(new ProdutoDigital(4, "E-book de Estruturas de Dados", 45.00, 12.5,
                "https://exemplo.com/download/ebook-ed"));
        alfa.cadastrarNoCatalogo(new ProdutoFisico(5, "Monitor 24 pol", 900.00, 3.8, "55x40x18 cm"));

        beta.cadastrarNoCatalogo(new ProdutoFisico(6, "Webcam Full HD", 220.00, 0.3, "9x7x6 cm"));
        beta.cadastrarNoCatalogo(new ProdutoDigital(7, "Pacote de Ícones", 35.00, 20.0,
                "https://exemplo.com/download/icones"));
    }

    public static String descricaoContasDemo() {
        return "Contas de demonstração:\n"
                + "  Cliente:      " + EMAIL_CLIENTE + " / " + SENHA_CLIENTE + "\n"
                + "  Funcionário:  " + EMAIL_FUNCIONARIO + " / " + SENHA_FUNCIONARIO;
    }
}
