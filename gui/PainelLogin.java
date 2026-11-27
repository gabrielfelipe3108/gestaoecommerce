package gui;

import dados.Armazenamento;
import java.awt.*;
import javax.swing.*;
import logica.AutenticacaoException;
import logica.DadosIniciais;
import logica.Pessoa;

public class PainelLogin extends JPanel {
    private final Controle controle;
    private final JTextField campoEmail = Tema.campo(20);
    private final JPasswordField campoSenha = Tema.campoSenha(20);
    private final JLabel erro = Tema.mensagem(Tema.PERIGO);

    public PainelLogin(Controle controle) {
        this.controle = controle;
        setLayout(new GridBagLayout());
        setBackground(Tema.FUNDO);

        JPanel cartao = Tema.cartao();
        cartao.setLayout(new GridBagLayout());
        cartao.setPreferredSize(new Dimension(420, 560));

        JLabel marca = new JLabel("Loja Online");
        marca.setFont(Tema.fonte(Font.BOLD, 28));
        marca.setForeground(Tema.PRIMARIA);

        JButton entrar = Tema.botao("Entrar", Tema.Estilo.PRIMARIO);
        JButton criarConta = Tema.botao("Criar conta de cliente", Tema.Estilo.SECUNDARIO);
        entrar.addActionListener(e -> entrar());
        criarConta.addActionListener(e -> controle.mostrarCadastro());
        campoEmail.addActionListener(e -> campoSenha.requestFocusInWindow());
        campoSenha.addActionListener(e -> entrar());

        int y = 0;
        cartao.add(marca, Tema.linha(y++, 2));
        cartao.add(Tema.textoSuave("Entre para comprar ou gerenciar a loja"), Tema.linha(y++, 22));
        cartao.add(Tema.rotulo("E-MAIL"), Tema.linha(y++, 4));
        cartao.add(campoEmail, Tema.linha(y++, 12));
        cartao.add(Tema.rotulo("SENHA"), Tema.linha(y++, 4));
        cartao.add(campoSenha, Tema.linha(y++, 6));
        cartao.add(erro, Tema.linha(y++, 8));
        cartao.add(entrar, Tema.linha(y++, 8));
        cartao.add(criarConta, Tema.linha(y++, 20));
        cartao.add(contasDemonstracao(), Tema.linha(y++, 18));
        cartao.add(seletorArmazenamento(), Tema.linha(y++, 0));

        add(cartao);
    }

    private JPanel contasDemonstracao() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setOpaque(false);
        painel.add(Tema.rotulo("CONTAS DE DEMONSTRAÇÃO (clique para preencher)"), Tema.linha(0, 6));

        JPanel botoes = new JPanel(new GridLayout(1, 2, 8, 0));
        botoes.setOpaque(false);
        botoes.add(botaoDemo("Cliente", DadosIniciais.EMAIL_CLIENTE, DadosIniciais.SENHA_CLIENTE));
        botoes.add(botaoDemo("Funcionário", DadosIniciais.EMAIL_FUNCIONARIO, DadosIniciais.SENHA_FUNCIONARIO));
        painel.add(botoes, Tema.linha(1, 0));
        return painel;
    }

    private JButton botaoDemo(String texto, String email, String senha) {
        JButton b = Tema.botao(texto, Tema.Estilo.SECUNDARIO);
        b.setFont(Tema.fonte(Font.PLAIN, 12));
        b.addActionListener(e -> {
            campoEmail.setText(email);
            campoSenha.setText(senha);
            erro.setText(" ");
            campoSenha.requestFocusInWindow();
        });
        return b;
    }

    private JPanel seletorArmazenamento() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        painel.setOpaque(false);
        JLabel rotulo = Tema.textoSuave("Salvar dados em:  ");
        JComboBox<String> combo = Tema.combo("TXT (texto legível)", "BIN (binário)");
        combo.setSelectedIndex(controle.getFormato() == Armazenamento.Formato.TXT ? 0 : 1);
        combo.addActionListener(e -> {
            Armazenamento.Formato escolhido = combo.getSelectedIndex() == 0
                    ? Armazenamento.Formato.TXT : Armazenamento.Formato.BIN;
            if (escolhido != controle.getFormato()) {
                controle.trocarFormato(escolhido);
                combo.setSelectedIndex(controle.getFormato() == Armazenamento.Formato.TXT ? 0 : 1);
            }
        });
        painel.add(rotulo);
        painel.add(combo);
        return painel;
    }

    private void entrar() {
        try {
            Pessoa usuario = controle.getLoja().getUsuarios()
                    .autenticar(campoEmail.getText(), new String(campoSenha.getPassword()));
            controle.entrar(usuario);
        } catch (AutenticacaoException e) {
            erro.setText(e.getMessage());
            campoSenha.setText("");
            campoSenha.requestFocusInWindow();
        }
    }
}
