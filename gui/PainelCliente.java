package gui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import logica.*;

public class PainelCliente extends JPanel {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Controle controle;
    private final Cliente cliente;
    private final Estoque estoque;
    private final JTabbedPane abas = new JTabbedPane();

    // aba Loja
    private final DefaultTableModel modeloLoja = Tema.modelo("Cód.", "Tipo", "Produto", "Preço final", "Estoque");
    private final JTable tabelaLoja = Tema.tabela(modeloLoja, 3, 4);
    private final JSpinner quantidade = Tema.spinner(1, 1, 999);
    private final JLabel statusLoja = Tema.mensagem(Tema.SUCESSO);

    // aba Carrinho
    private final DefaultTableModel modeloCarrinho = Tema.modelo("Cód.", "Produto", "Unitário", "Qtd.", "Subtotal");
    private final JTable tabelaCarrinho = Tema.tabela(modeloCarrinho, 2, 3, 4);
    private final JComboBox<String> comboPagamento = Tema.combo("Pix", "Cartão de crédito", "Boleto");
    private final JSpinner parcelas = Tema.spinner(1, 1, CartaoCredito.MAX_PARCELAS);
    private final JLabel resumoPagamento = new JLabel();
    private final JButton botaoFinalizar = Tema.botao("Finalizar compra", Tema.Estilo.PRIMARIO);

    // aba Pedidos
    private final DefaultTableModel modeloPedidos = Tema.modelo("Nº", "Data", "Pagamento", "Total pago");
    private final JTable tabelaPedidos = Tema.tabela(modeloPedidos, 3);
    private final JTextArea detalhePedido = new JTextArea();
    private final JButton botaoDownload = Tema.botao("Baixar produto digital", Tema.Estilo.PRIMARIO);
    private final List<Pedido> pedidosExibidos = new ArrayList<>();

    public PainelCliente(Controle controle, Cliente cliente) {
        this.controle = controle;
        this.cliente = cliente;
        this.estoque = controle.getLoja().getEstoque();

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(Tema.cabecalho("Olá, " + cliente.getNome(), "Cliente  •  " + cliente.getEmail(),
                controle::mostrarLogin), BorderLayout.NORTH);

        abas.setFont(Tema.fonte(Font.BOLD, 13));
        abas.addTab("Loja", criarAbaLoja());
        abas.addTab("Carrinho", criarAbaCarrinho());
        abas.addTab("Meus pedidos", criarAbaPedidos());
        abas.addChangeListener(e -> atualizarTudo());

        JPanel moldura = new JPanel(new BorderLayout());
        moldura.setBackground(Tema.FUNDO);
        moldura.setBorder(new EmptyBorder(16, 24, 20, 24));
        moldura.add(abas, BorderLayout.CENTER);
        add(moldura, BorderLayout.CENTER);

        atualizarTudo();
    }

    public void selecionarAba(int indice) {
        abas.setSelectedIndex(indice);
    }

    // ------------------------------------------------------------- aba Loja

    private JPanel criarAbaLoja() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.setOpaque(false);
        topo.add(Tema.secao("Produtos disponíveis"));
        topo.add(Tema.textoSuave("O preço de produtos físicos já inclui o frete (R$ 10,00 + R$ 2,00 por kg, por unidade)."));
        painel.add(topo, BorderLayout.NORTH);

        painel.add(Tema.rolagem(tabelaLoja), BorderLayout.CENTER);
        ajustarColunas(tabelaLoja, 60, 90, 330, 120, 80);

        JButton adicionar = Tema.botao("Adicionar ao carrinho", Tema.Estilo.PRIMARIO);
        adicionar.addActionListener(e -> adicionarAoCarrinho());

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(statusLoja, BorderLayout.WEST);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setOpaque(false);
        acoes.add(Tema.texto("Quantidade:"));
        acoes.add(quantidade);
        acoes.add(adicionar);
        rodape.add(acoes, BorderLayout.EAST);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void adicionarAoCarrinho() {
        int linha = tabelaLoja.getSelectedRow();
        if (linha < 0) {
            Tema.erro(this, "Selecione um produto na tabela.");
            return;
        }
        Produto produto = estoque.buscarProduto((Integer) modeloLoja.getValueAt(linha, 0));
        int qtd = (Integer) quantidade.getValue();
        try {
            cliente.adicionarAoCarrinho(produto, qtd, estoque);
            controle.salvar();
            statusLoja.setText("Adicionado ao carrinho: " + qtd + "x " + produto.getNome());
            quantidade.setValue(1);
            atualizarTudo();
        } catch (EcommerceException | IllegalArgumentException e) {
            statusLoja.setText(" ");
            Tema.erro(this, e.getMessage());
        }
    }

    // --------------------------------------------------------- aba Carrinho

    private JPanel criarAbaCarrinho() {
        JPanel painel = new JPanel(new BorderLayout(16, 12));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JPanel esquerda = new JPanel(new BorderLayout(0, 12));
        esquerda.setOpaque(false);
        esquerda.add(Tema.secao("Itens do carrinho"), BorderLayout.NORTH);
        esquerda.add(Tema.rolagem(tabelaCarrinho), BorderLayout.CENTER);
        ajustarColunas(tabelaCarrinho, 60, 260, 100, 60, 100);

        JButton remover = Tema.botao("Remover item", Tema.Estilo.SECUNDARIO);
        JButton esvaziar = Tema.botao("Esvaziar carrinho", Tema.Estilo.SECUNDARIO);
        remover.addActionListener(e -> removerItem());
        esvaziar.addActionListener(e -> esvaziar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(remover);
        botoes.add(esvaziar);
        esquerda.add(botoes, BorderLayout.SOUTH);
        painel.add(esquerda, BorderLayout.CENTER);

        JPanel pagamento = Tema.cartao();
        pagamento.setLayout(new GridBagLayout());
        pagamento.setPreferredSize(new Dimension(320, 100));
        resumoPagamento.setFont(Tema.fonte(Font.PLAIN, 13));
        resumoPagamento.setVerticalAlignment(SwingConstants.TOP);
        botaoFinalizar.addActionListener(e -> finalizarCompra());
        comboPagamento.addActionListener(e -> atualizarPagamento());
        parcelas.addChangeListener(e -> atualizarPagamento());

        int y = 0;
        pagamento.add(Tema.secao("Pagamento"), Tema.linha(y++, 14));
        pagamento.add(Tema.rotulo("FORMA DE PAGAMENTO"), Tema.linha(y++, 4));
        pagamento.add(comboPagamento, Tema.linha(y++, 10));
        pagamento.add(Tema.rotulo("PARCELAS (SOMENTE CARTÃO)"), Tema.linha(y++, 4));
        pagamento.add(parcelas, Tema.linha(y++, 14));
        GridBagConstraints g = Tema.linha(y++, 14);
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        pagamento.add(resumoPagamento, g);
        pagamento.add(botaoFinalizar, Tema.linha(y, 0));
        painel.add(pagamento, BorderLayout.EAST);
        return painel;
    }

    private Produto produtoSelecionadoNoCarrinho() {
        int linha = tabelaCarrinho.getSelectedRow();
        if (linha < 0) {
            Tema.erro(this, "Selecione um item do carrinho.");
            return null;
        }
        int codigo = (Integer) modeloCarrinho.getValueAt(linha, 0);
        for (Produto p : cliente.getCarrinho().getItens().keySet()) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        return null;
    }

    private void removerItem() {
        Produto produto = produtoSelecionadoNoCarrinho();
        if (produto == null) {
            return;
        }
        CarrinhoDeCompras carrinho = cliente.getCarrinho();
        int naCesta = carrinho.getQuantidade(produto);
        int remover = naCesta;
        if (naCesta > 1) {
            String resposta = JOptionPane.showInputDialog(this,
                    "Quantas unidades de \"" + produto.getNome() + "\" remover? (1 a " + naCesta + ")", naCesta);
            if (resposta == null) {
                return;
            }
            try {
                remover = Integer.parseInt(resposta.trim());
            } catch (NumberFormatException e) {
                Tema.erro(this, "Digite um número inteiro válido.");
                return;
            }
        }
        try {
            carrinho.removerProduto(produto, remover);
            controle.salvar();
            atualizarTudo();
        } catch (IllegalArgumentException e) {
            Tema.erro(this, e.getMessage());
        }
    }

    private void esvaziar() {
        if (cliente.getCarrinho().estaVazio()) {
            return;
        }
        if (Tema.confirmar(this, "Remover todos os itens do carrinho?")) {
            cliente.getCarrinho().limpar();
            controle.salvar();
            atualizarTudo();
        }
    }

    private FormaPagamento formaSelecionada() {
        switch (comboPagamento.getSelectedIndex()) {
            case 0:
                return new Pix();
            case 1:
                return new CartaoCredito((Integer) parcelas.getValue());
            default:
                return new Boleto();
        }
    }

    private void atualizarPagamento() {
        parcelas.setEnabled(comboPagamento.getSelectedIndex() == 1);
        CarrinhoDeCompras carrinho = cliente.getCarrinho();
        boolean vazio = carrinho.estaVazio();
        botaoFinalizar.setEnabled(!vazio);
        if (vazio) {
            resumoPagamento.setText("<html><span style='color:#6B7280'>Seu carrinho está vazio.</span></html>");
            return;
        }
        FormaPagamento forma = formaSelecionada();
        resumoPagamento.setText("<html>Subtotal: " + Dinheiro.formatar(carrinho.calcularTotal())
                + "<br><br><b style='font-size:15px'>Total a pagar: "
                + Dinheiro.formatar(forma.calcularValorFinal(carrinho)) + "</b>"
                + "<br><span style='color:#6B7280'>" + forma.getDescricao() + "</span>"
                + (forma.getParcelas() > 1
                        ? "<br><span style='color:#6B7280'>" + forma.descreverCobranca(carrinho) + "</span>" : "")
                + "</html>");
    }

    private void finalizarCompra() {
        try {
            Pedido pedido = cliente.realizarCompra(estoque, formaSelecionada());
            controle.salvar();
            atualizarTudo();
            abas.setSelectedIndex(2);
            Tema.mostrarTexto(this, "Compra realizada com sucesso!", pedido.gerarResumo());
        } catch (EcommerceException | IllegalArgumentException | IllegalStateException e) {
            Tema.erro(this, e.getMessage());
            atualizarTudo();
        }
    }

    // ---------------------------------------------------------- aba Pedidos

    private JPanel criarAbaPedidos() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(new EmptyBorder(16, 0, 0, 0));
        painel.add(Tema.secao("Histórico de pedidos"), BorderLayout.NORTH);

        ajustarColunas(tabelaPedidos, 40, 120, 300, 100);
        JPanel direita = new JPanel(new BorderLayout(0, 10));
        direita.setOpaque(false);
        detalhePedido.setEditable(false);
        detalhePedido.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detalhePedido.setBorder(new EmptyBorder(10, 10, 10, 10));
        detalhePedido.setText("Selecione um pedido para ver os detalhes.");
        JScrollPane rolagem = new JScrollPane(detalhePedido);
        rolagem.setBorder(new javax.swing.border.LineBorder(Tema.BORDA));
        direita.add(rolagem, BorderLayout.CENTER);
        botaoDownload.addActionListener(e -> baixarProdutoDigital());
        botaoDownload.setEnabled(false);
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rodape.setOpaque(false);
        rodape.add(botaoDownload);
        direita.add(rodape, BorderLayout.SOUTH);

        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, Tema.rolagem(tabelaPedidos), direita);
        divisor.setResizeWeight(0.6);
        divisor.setBorder(null);
        divisor.setOpaque(false);
        painel.add(divisor, BorderLayout.CENTER);

        tabelaPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalhePedido();
            }
        });
        return painel;
    }

    private Pedido pedidoSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        return linha < 0 || linha >= pedidosExibidos.size() ? null : pedidosExibidos.get(linha);
    }

    private void mostrarDetalhePedido() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            detalhePedido.setText("Selecione um pedido para ver os detalhes.");
            botaoDownload.setEnabled(false);
            return;
        }
        detalhePedido.setText(pedido.gerarResumo());
        detalhePedido.setCaretPosition(0);
        botaoDownload.setEnabled(pedido.possuiProdutoDigital());
    }

    private void baixarProdutoDigital() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            return;
        }
        List<Produto> digitais = new ArrayList<>();
        for (ItemPedido item : pedido.getItens()) {
            if (item.getProduto() instanceof ProdutoDigital) {
                digitais.add(item.getProduto());
            }
        }
        Produto escolhido = digitais.get(0);
        if (digitais.size() > 1) {
            Object resposta = JOptionPane.showInputDialog(this, "Qual produto deseja baixar?", "Download",
                    JOptionPane.QUESTION_MESSAGE, null, digitais.toArray(), digitais.get(0));
            if (resposta == null) {
                return;
            }
            escolhido = (Produto) resposta;
        }
        try {
            Tema.mostrarTexto(this, "Download disponível",
                    escolhido.getNome() + "\n\nLink de download:\n" + pedido.obterLinkDownload(escolhido.getCodigo())
                            + "\n\n(O link vale " + ProdutoDigital.PRAZO_DOWNLOAD_DIAS + " dias após a compra.)");
        } catch (EcommerceException | IllegalArgumentException e) {
            Tema.erro(this, e.getMessage());
        }
    }

    // ------------------------------------------------------------- atualizar

    private void atualizarTudo() {
        modeloLoja.setRowCount(0);
        for (Produto p : estoque.listarProdutos()) {
            modeloLoja.addRow(new Object[] { p.getCodigo(), p.getTipo(), p.getNome(),
                    Dinheiro.formatar(p.calcularPrecoFinal()), estoque.consultarEstoque(p.getCodigo()) });
        }

        modeloCarrinho.setRowCount(0);
        int unidades = 0;
        for (Map.Entry<Produto, Integer> item : cliente.getCarrinho().getItens().entrySet()) {
            Produto p = item.getKey();
            unidades += item.getValue();
            modeloCarrinho.addRow(new Object[] { p.getCodigo(), p.getNome(),
                    Dinheiro.formatar(p.calcularPrecoFinal()), item.getValue(),
                    Dinheiro.formatar(p.calcularPrecoFinal() * item.getValue()) });
        }
        abas.setTitleAt(1, unidades == 0 ? "Carrinho" : "Carrinho (" + unidades + ")");
        atualizarPagamento();

        pedidosExibidos.clear();
        modeloPedidos.setRowCount(0);
        List<Pedido> todos = cliente.getPedidos();
        for (int i = todos.size() - 1; i >= 0; i--) { // mais recentes primeiro
            Pedido p = todos.get(i);
            pedidosExibidos.add(p);
            modeloPedidos.addRow(new Object[] { p.getNumero(), p.getData().format(FORMATO_DATA),
                    p.getFormaPagamento().getDescricao(), Dinheiro.formatar(p.getValorPago()) });
        }
        mostrarDetalhePedido();
    }

    private static void ajustarColunas(JTable tabela, int... larguras) {
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }
}
