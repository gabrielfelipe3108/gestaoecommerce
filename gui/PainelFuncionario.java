package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import logica.*;

public class PainelFuncionario extends JPanel {
    private final Controle controle;
    private final Funcionario funcionario;
    private final JTabbedPane abas = new JTabbedPane();

    // aba Estoque
    private final DefaultTableModel modeloEstoque =
            Tema.modelo("Cód.", "Tipo", "Produto", "Preço base", "Preço final", "Estoque");
    private final JTable tabelaEstoque = Tema.tabela(modeloEstoque, 3, 4, 5);

    // aba Distribuidores
    private final List<Distribuidor> distribuidores;
    private final JComboBox<String> comboDistribuidor;
    private final DefaultTableModel modeloCatalogo = Tema.modelo("Cód.", "Tipo", "Produto", "Preço base", "Na loja");
    private final JTable tabelaCatalogo = Tema.tabela(modeloCatalogo, 3, 4);

    public PainelFuncionario(Controle controle, Funcionario funcionario) {
        this.controle = controle;
        this.funcionario = funcionario;
        this.distribuidores = controle.getLoja().getUsuarios().listarDistribuidores();

        String[] nomes = new String[distribuidores.size()];
        for (int i = 0; i < nomes.length; i++) {
            nomes[i] = distribuidores.get(i).getNome() + "  (CNPJ " + distribuidores.get(i).getCnpj() + ")";
        }
        comboDistribuidor = Tema.combo(nomes);

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(Tema.cabecalho("Olá, " + funcionario.getNome(),
                "Funcionário  •  matrícula " + funcionario.getMatricula(), controle::mostrarLogin),
                BorderLayout.NORTH);

        abas.setFont(Tema.fonte(Font.BOLD, 13));
        abas.addTab("Estoque", criarAbaEstoque());
        abas.addTab("Distribuidores", criarAbaDistribuidores());
        abas.addChangeListener(e -> atualizar());

        JPanel moldura = new JPanel(new BorderLayout());
        moldura.setBackground(Tema.FUNDO);
        moldura.setBorder(new EmptyBorder(16, 24, 20, 24));
        moldura.add(abas, BorderLayout.CENTER);
        add(moldura, BorderLayout.CENTER);

        atualizar();
    }

    public void selecionarAba(int indice) {
        abas.setSelectedIndex(indice);
    }

    // ------------------------------------------------------------ aba Estoque

    private JPanel criarAbaEstoque() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(new EmptyBorder(16, 0, 0, 0));
        painel.add(Tema.secao("Produtos e estoque"), BorderLayout.NORTH);
        painel.add(Tema.rolagem(tabelaEstoque), BorderLayout.CENTER);
        ajustarColunas(tabelaEstoque, 60, 90, 300, 110, 110, 80);

        JButton novoFisico = Tema.botao("Novo físico", Tema.Estilo.PRIMARIO);
        JButton novoDigital = Tema.botao("Novo digital", Tema.Estilo.PRIMARIO);
        JButton editar = Tema.botao("Editar produto", Tema.Estilo.SECUNDARIO);
        JButton adicionar = Tema.botao("Adicionar unidades", Tema.Estilo.SECUNDARIO);
        JButton remover = Tema.botao("Remover unidades", Tema.Estilo.SECUNDARIO);
        novoFisico.addActionListener(e -> novoProduto(false));
        novoDigital.addActionListener(e -> novoProduto(true));
        editar.addActionListener(e -> editarProduto());
        adicionar.addActionListener(e -> ajustarEstoque(true));
        remover.addActionListener(e -> ajustarEstoque(false));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(novoFisico);
        botoes.add(novoDigital);
        botoes.add(editar);
        botoes.add(adicionar);
        botoes.add(remover);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private void novoProduto(boolean digital) {
        boolean cadastrou = FormularioProduto.solicitar(this, digital, true,
                (produto, quantidade) -> funcionario.cadastrarProduto(produto, quantidade));
        if (cadastrou) {
            controle.salvar();
            atualizar();
        }
    }

    private Produto produtoSelecionadoNoEstoque() {
        int linha = tabelaEstoque.getSelectedRow();
        if (linha < 0) {
            Tema.erro(this, "Selecione um produto na tabela.");
            return null;
        }
        return funcionario.getEstoque().buscarProduto((Integer) modeloEstoque.getValueAt(linha, 0));
    }

    private void editarProduto() {
        Produto produto = produtoSelecionadoNoEstoque();
        if (produto == null) {
            return;
        }
        int linha = tabelaEstoque.getSelectedRow();
        boolean editou = FormularioProduto.solicitarEdicao(this, produto, form -> {
            if (produto instanceof ProdutoDigital) {
                funcionario.editarProdutoDigital(produto.getCodigo(), form.getNome(), form.getPreco(),
                        form.getMedida(), form.getDetalhe());
            } else {
                funcionario.editarProdutoFisico(produto.getCodigo(), form.getNome(), form.getPreco(),
                        form.getMedida(), form.getDetalhe());
            }
        });
        if (editou) {
            controle.salvar();
            atualizar();
            tabelaEstoque.setRowSelectionInterval(linha, linha);
        }
    }

    private void ajustarEstoque(boolean adicionar) {
        Produto produto = produtoSelecionadoNoEstoque();
        if (produto == null) {
            return;
        }
        int linha = tabelaEstoque.getSelectedRow();
        String resposta = JOptionPane.showInputDialog(this,
                adicionar ? "Quantas unidades adicionar ao estoque?" : "Quantas unidades remover do estoque?", 1);
        if (resposta == null) {
            return;
        }
        try {
            int quantidade = Integer.parseInt(resposta.trim());
            if (adicionar) {
                funcionario.adicionarUnidades(produto.getCodigo(), quantidade);
            } else {
                funcionario.removerUnidades(produto.getCodigo(), quantidade);
            }
            controle.salvar();
            atualizar();
            tabelaEstoque.setRowSelectionInterval(linha, linha);
        } catch (NumberFormatException e) {
            Tema.erro(this, "Digite um número inteiro válido.");
        } catch (EcommerceException | IllegalArgumentException e) {
            Tema.erro(this, e.getMessage());
        }
    }

    // ------------------------------------------------- aba Distribuidores

    private JPanel criarAbaDistribuidores() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JPanel topo = new JPanel(new GridBagLayout());
        topo.setOpaque(false);
        topo.add(Tema.secao("Catálogo dos distribuidores"), Tema.linha(0, 2));
        topo.add(Tema.textoSuave("Os distribuidores só disponibilizam produtos. Escolha um e traga unidades para o estoque da loja."),
                Tema.linha(1, 10));
        topo.add(comboDistribuidor, Tema.linha(2, 0));
        comboDistribuidor.addActionListener(e -> atualizarCatalogo());
        painel.add(topo, BorderLayout.NORTH);

        painel.add(Tema.rolagem(tabelaCatalogo), BorderLayout.CENTER);
        ajustarColunas(tabelaCatalogo, 60, 90, 330, 120, 90);

        JButton receber = Tema.botao("Receber na loja", Tema.Estilo.PRIMARIO);
        receber.addActionListener(e -> receberNaLoja());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(receber);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private Distribuidor distribuidorSelecionado() {
        int indice = comboDistribuidor.getSelectedIndex();
        return indice < 0 ? null : distribuidores.get(indice);
    }

    private void receberNaLoja() {
        Distribuidor distribuidor = distribuidorSelecionado();
        int linha = tabelaCatalogo.getSelectedRow();
        if (distribuidor == null || linha < 0) {
            Tema.erro(this, "Selecione um produto do catálogo.");
            return;
        }
        int codigo = (Integer) modeloCatalogo.getValueAt(linha, 0);
        String resposta = JOptionPane.showInputDialog(this, "Quantas unidades receber do distribuidor?", 10);
        if (resposta == null) {
            return;
        }
        try {
            funcionario.receberDoDistribuidor(distribuidor, codigo, Integer.parseInt(resposta.trim()));
            controle.salvar();
            atualizar();
            tabelaCatalogo.setRowSelectionInterval(linha, linha);
        } catch (NumberFormatException e) {
            Tema.erro(this, "Digite um número inteiro válido.");
        } catch (IllegalArgumentException e) {
            Tema.erro(this, e.getMessage());
        }
    }

    // ------------------------------------------------------------ atualizar

    private void atualizar() {
        modeloEstoque.setRowCount(0);
        for (Produto p : funcionario.listarProdutos()) {
            modeloEstoque.addRow(new Object[] { p.getCodigo(), p.getTipo(), p.getNome(),
                    Dinheiro.formatar(p.getPrecoBase()), Dinheiro.formatar(p.calcularPrecoFinal()),
                    funcionario.consultarQuantidade(p.getCodigo()) });
        }
        atualizarCatalogo();
    }

    private void atualizarCatalogo() {
        modeloCatalogo.setRowCount(0);
        Distribuidor distribuidor = distribuidorSelecionado();
        if (distribuidor == null) {
            return;
        }
        for (Produto p : distribuidor.listarCatalogo()) {
            modeloCatalogo.addRow(new Object[] { p.getCodigo(), p.getTipo(), p.getNome(),
                    Dinheiro.formatar(p.getPrecoBase()), funcionario.consultarQuantidade(p.getCodigo()) });
        }
    }

    private static void ajustarColunas(JTable tabela, int... larguras) {
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }
}
