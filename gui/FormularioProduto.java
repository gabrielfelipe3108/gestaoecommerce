package gui;

import java.awt.*;
import javax.swing.*;
import logica.Produto;
import logica.ProdutoDigital;
import logica.ProdutoFisico;

/** Formulário (dentro de uma caixa de diálogo) para cadastrar produto físico ou digital. */
public class FormularioProduto extends JPanel {
    public interface Acao {
        void executar(Produto produto, int quantidade);
    }

    public interface Edicao {
        void aplicar(FormularioProduto formulario);
    }

    private final boolean digital;
    private final boolean pedirQuantidade;
    private final JTextField codigo = Tema.campo(18);
    private final JTextField nome = Tema.campo(18);
    private final JTextField preco = Tema.campo(18);
    private final JTextField medida = Tema.campo(18);   // peso (kg) ou tamanho (MB)
    private final JTextField detalhe = Tema.campo(18);  // dimensões ou link
    private final JTextField quantidade = Tema.campo(18);

    public FormularioProduto(boolean digital, boolean pedirQuantidade) {
        this.digital = digital;
        this.pedirQuantidade = pedirQuantidade;
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        int y = 0;
        add(Tema.rotulo("CÓDIGO"), Tema.linha(y++, 3));
        add(codigo, Tema.linha(y++, 8));
        add(Tema.rotulo("NOME"), Tema.linha(y++, 3));
        add(nome, Tema.linha(y++, 8));
        add(Tema.rotulo("PREÇO BASE (R$)"), Tema.linha(y++, 3));
        add(preco, Tema.linha(y++, 8));
        add(Tema.rotulo(digital ? "TAMANHO DO ARQUIVO (MB)" : "PESO (KG)"), Tema.linha(y++, 3));
        add(medida, Tema.linha(y++, 8));
        add(Tema.rotulo(digital ? "LINK DE DOWNLOAD" : "DIMENSÕES (EX: 30X20X10 CM)"), Tema.linha(y++, 3));
        add(detalhe, Tema.linha(y++, 8));
        if (pedirQuantidade) {
            add(Tema.rotulo("QUANTIDADE INICIAL EM ESTOQUE"), Tema.linha(y++, 3));
            add(quantidade, Tema.linha(y++, 0));
        }
    }

    /** Formulário já preenchido para editar um produto existente (o código não pode mudar). */
    public FormularioProduto(Produto existente) {
        this(existente instanceof ProdutoDigital, false);
        codigo.setText(String.valueOf(existente.getCodigo()));
        codigo.setEditable(false);
        codigo.setBackground(Tema.FUNDO);
        nome.setText(existente.getNome());
        preco.setText(String.valueOf(existente.getPrecoBase()));
        if (existente instanceof ProdutoDigital) {
            medida.setText(String.valueOf(((ProdutoDigital) existente).getTamanhoArquivoMB()));
            detalhe.setText(((ProdutoDigital) existente).getLinkDownload());
        } else {
            medida.setText(String.valueOf(((ProdutoFisico) existente).getPeso()));
            detalhe.setText(((ProdutoFisico) existente).getDimensoes());
        }
    }

    public String getNome() {
        return nome.getText();
    }

    public double getPreco() {
        return numero(preco);
    }

    /** Peso (kg) do produto físico ou tamanho (MB) do digital. */
    public double getMedida() {
        return numero(medida);
    }

    /** Dimensões do produto físico ou link do digital. */
    public String getDetalhe() {
        return detalhe.getText();
    }

    public Produto criarProduto() {
        int cod = Integer.parseInt(codigo.getText().trim());
        double precoBase = numero(preco);
        double valorMedida = numero(medida);
        if (digital) {
            return new ProdutoDigital(cod, nome.getText(), precoBase, valorMedida, detalhe.getText());
        }
        return new ProdutoFisico(cod, nome.getText(), precoBase, valorMedida, detalhe.getText());
    }

    public int getQuantidade() {
        return pedirQuantidade ? Integer.parseInt(quantidade.getText().trim()) : 0;
    }

    private static double numero(JTextField campo) {
        return Double.parseDouble(campo.getText().trim().replace(',', '.'));
    }

    /** Abre o formulário preenchido e repete até a edição dar certo ou o usuário cancelar. */
    public static boolean solicitarEdicao(Component pai, Produto produto, Edicao acao) {
        FormularioProduto form = new FormularioProduto(produto);
        while (true) {
            int resposta = JOptionPane.showConfirmDialog(pai, form, "Editar produto #" + produto.getCodigo(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resposta != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                acao.aplicar(form);
                return true;
            } catch (NumberFormatException e) {
                Tema.erro(pai, "Preencha os campos numéricos com números válidos (ex: 19,90).");
            } catch (IllegalArgumentException e) {
                Tema.erro(pai, e.getMessage());
            }
        }
    }

    /** Mostra o formulário e repete até dar certo ou o usuário cancelar. Devolve true se cadastrou. */
    public static boolean solicitar(Component pai, boolean digital, boolean pedirQuantidade, Acao acao) {
        FormularioProduto form = new FormularioProduto(digital, pedirQuantidade);
        String titulo = digital ? "Novo produto digital" : "Novo produto físico";
        while (true) {
            int resposta = JOptionPane.showConfirmDialog(pai, form, titulo, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (resposta != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                acao.executar(form.criarProduto(), form.getQuantidade());
                return true;
            } catch (NumberFormatException e) {
                Tema.erro(pai, "Preencha os campos numéricos com números válidos (ex: 19,90).");
            } catch (IllegalArgumentException e) {
                Tema.erro(pai, e.getMessage());
            }
        }
    }
}
