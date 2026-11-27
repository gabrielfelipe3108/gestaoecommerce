package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Cores, fontes e componentes prontos para dar o mesmo visual a todas as telas. */
public final class Tema {
    public static final Color PRIMARIA = new Color(0x2563EB);
    public static final Color PRIMARIA_ESCURA = new Color(0x1D4ED8);
    public static final Color FUNDO = new Color(0xF3F4F6);
    public static final Color CARTAO = Color.WHITE;
    public static final Color TEXTO = new Color(0x111827);
    public static final Color TEXTO_SUAVE = new Color(0x6B7280);
    public static final Color BORDA = new Color(0xE5E7EB);
    public static final Color BORDA_FORTE = new Color(0xD1D5DB);
    public static final Color SUCESSO = new Color(0x15803D);
    public static final Color PERIGO = new Color(0xDC2626);
    public static final Color PERIGO_ESCURO = new Color(0xB91C1C);
    public static final Color SELECAO = new Color(0xDBEAFE);
    public static final Color LINHA_ALTERNADA = new Color(0xF9FAFB);

    private static final String FAMILIA = Font.SANS_SERIF;

    public enum Estilo {
        PRIMARIO, SECUNDARIO, PERIGO
    }

    private Tema() {
    }

    public static void aplicarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // segue com o visual padrão do Java
        }
        UIManager.put("OptionPane.messageFont", fonte(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", fonte(Font.PLAIN, 13));
    }

    public static Font fonte(int estilo, int tamanho) {
        return new Font(FAMILIA, estilo, tamanho);
    }

    // ------------------------------------------------------------ textos

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.BOLD, 22));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel secao(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.BOLD, 15));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.BOLD, 12));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    public static JLabel texto(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.PLAIN, 13));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel textoSuave(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.PLAIN, 12));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    /** Rótulo de mensagem (erro ou sucesso) que começa vazio. */
    public static JLabel mensagem(Color cor) {
        JLabel l = new JLabel(" ");
        l.setFont(fonte(Font.PLAIN, 12));
        l.setForeground(cor);
        return l;
    }

    // ----------------------------------------------------------- campos

    public static JTextField campo(int colunas) {
        JTextField f = new JTextField(colunas);
        estilizar(f);
        return f;
    }

    public static JPasswordField campoSenha(int colunas) {
        JPasswordField f = new JPasswordField(colunas);
        estilizar(f);
        return f;
    }

    private static void estilizar(JTextField f) {
        f.setFont(fonte(Font.PLAIN, 14));
        f.setBackground(Color.WHITE);
        f.setForeground(TEXTO);
        f.setBorder(new CompoundBorder(new LineBorder(BORDA_FORTE, 1, true), new EmptyBorder(7, 10, 7, 10)));
    }

    public static JComboBox<String> combo(String... itens) {
        JComboBox<String> c = new JComboBox<>(itens);
        c.setFont(fonte(Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
        return c;
    }

    public static JSpinner spinner(int inicial, int minimo, int maximo) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(inicial, minimo, maximo, 1));
        s.setFont(fonte(Font.PLAIN, 13));
        return s;
    }

    // ----------------------------------------------------------- painéis

    public static JPanel cartao() {
        JPanel p = new JPanel();
        p.setBackground(CARTAO);
        p.setBorder(new CompoundBorder(new LineBorder(BORDA, 1, true), new EmptyBorder(20, 24, 20, 24)));
        return p;
    }

    /** Restrições para empilhar componentes em um GridBagLayout, um por linha. */
    public static GridBagConstraints linha(int y, int espacoDepois) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = y;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, espacoDepois, 0);
        return g;
    }

    public static JPanel cabecalho(String titulo, String subtitulo, Runnable aoSair) {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(PRIMARIA);
        barra.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.setFont(fonte(Font.BOLD, 18));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel(subtitulo);
        s.setFont(fonte(Font.PLAIN, 12));
        s.setForeground(new Color(0xBFDBFE));
        textos.add(t);
        textos.add(s);

        JButton sair = botao("Sair", Estilo.SECUNDARIO);
        sair.addActionListener(e -> aoSair.run());

        barra.add(textos, BorderLayout.WEST);
        barra.add(sair, BorderLayout.EAST);
        return barra;
    }

    // ----------------------------------------------------------- botões

    public static JButton botao(String texto, Estilo estilo) {
        return new Botao(texto, estilo);
    }

    private static class Botao extends JButton {
        private final Estilo estilo;
        private boolean sobre = false;

        Botao(String texto, Estilo estilo) {
            super(texto);
            this.estilo = estilo;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(fonte(Font.BOLD, 13));
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sobre = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sobre = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fundo;
            Color letra;
            if (!isEnabled()) {
                fundo = BORDA;
                letra = TEXTO_SUAVE;
            } else if (estilo == Estilo.PRIMARIO) {
                fundo = sobre ? PRIMARIA_ESCURA : PRIMARIA;
                letra = Color.WHITE;
            } else if (estilo == Estilo.PERIGO) {
                fundo = sobre ? PERIGO_ESCURO : PERIGO;
                letra = Color.WHITE;
            } else {
                fundo = sobre ? new Color(0xE5E7EB) : Color.WHITE;
                letra = TEXTO;
            }

            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (estilo == Estilo.SECUNDARIO && isEnabled()) {
                g2.setColor(BORDA_FORTE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(letra);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    // ----------------------------------------------------------- tabelas

    public static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    /** Tabela de uma linha selecionável por vez; "colunasDireita" são alinhadas à direita (valores). */
    public static JTable tabela(DefaultTableModel modelo, int... colunasDireita) {
        JTable t = new JTable(modelo);
        t.setRowHeight(32);
        t.setFont(fonte(Font.PLAIN, 13));
        t.setForeground(TEXTO);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(SELECAO);
        t.setSelectionForeground(TEXTO);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(fonte(Font.BOLD, 12));
        t.getTableHeader().setBackground(LINHA_ALTERNADA);
        t.getTableHeader().setForeground(TEXTO_SUAVE);
        t.setDefaultRenderer(Object.class, new Renderizador(colunasDireita));
        return t;
    }

    public static JScrollPane rolagem(JTable tabela) {
        JScrollPane sp = new JScrollPane(tabela);
        sp.setBorder(new LineBorder(BORDA));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setColumnHeaderView(tabela.getTableHeader());
        return sp;
    }

    private static class Renderizador extends DefaultTableCellRenderer {
        private final int[] direita;

        Renderizador(int[] direita) {
            this.direita = direita;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionada, false, linha, coluna);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(LEFT);
            for (int c : direita) {
                if (c == coluna) {
                    setHorizontalAlignment(RIGHT);
                }
            }
            if (!selecionada) {
                setBackground(linha % 2 == 0 ? Color.WHITE : LINHA_ALTERNADA);
            }
            return this;
        }
    }

    // ----------------------------------------------------------- diálogos

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Mostra um texto de várias linhas (como o resumo de um pedido) numa caixa selecionável. */
    public static void mostrarTexto(Component pai, String titulo, String texto) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(520, 220));
        JOptionPane.showMessageDialog(pai, sp, titulo, JOptionPane.INFORMATION_MESSAGE);
    }
}
