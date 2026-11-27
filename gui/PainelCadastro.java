package gui;

import java.awt.*;
import javax.swing.*;
import logica.Cliente;

public class PainelCadastro extends JPanel {
    private final Controle controle;
    private final JTextField campoNome = Tema.campo(22);
    private final JTextField campoCpf = Tema.campo(22);
    private final JTextField campoEmail = Tema.campo(22);
    private final JTextField campoEndereco = Tema.campo(22);
    private final JPasswordField campoSenha = Tema.campoSenha(22);
    private final JPasswordField campoConfirmacao = Tema.campoSenha(22);
    private final JLabel erro = Tema.mensagem(Tema.PERIGO);

    public PainelCadastro(Controle controle) {
        this.controle = controle;
        setLayout(new GridBagLayout());
        setBackground(Tema.FUNDO);

        JPanel cartao = Tema.cartao();
        cartao.setLayout(new GridBagLayout());
        cartao.setPreferredSize(new Dimension(460, 640));

        JButton criar = Tema.botao("Criar conta", Tema.Estilo.PRIMARIO);
        JButton voltar = Tema.botao("Voltar ao login", Tema.Estilo.SECUNDARIO);
        criar.addActionListener(e -> cadastrar());
        voltar.addActionListener(e -> controle.mostrarLogin());
        campoConfirmacao.addActionListener(e -> cadastrar());

        int y = 0;
        cartao.add(Tema.titulo("Criar conta de cliente"), Tema.linha(y++, 2));
        cartao.add(Tema.textoSuave("Preencha seus dados para começar a comprar"), Tema.linha(y++, 18));
        cartao.add(Tema.rotulo("NOME COMPLETO"), Tema.linha(y++, 4));
        cartao.add(campoNome, Tema.linha(y++, 10));
        cartao.add(Tema.rotulo("CPF (11 DÍGITOS)"), Tema.linha(y++, 4));
        cartao.add(campoCpf, Tema.linha(y++, 10));
        cartao.add(Tema.rotulo("E-MAIL"), Tema.linha(y++, 4));
        cartao.add(campoEmail, Tema.linha(y++, 10));
        cartao.add(Tema.rotulo("ENDEREÇO"), Tema.linha(y++, 4));
        cartao.add(campoEndereco, Tema.linha(y++, 10));
        cartao.add(Tema.rotulo("SENHA (MÍNIMO 6 CARACTERES)"), Tema.linha(y++, 4));
        cartao.add(campoSenha, Tema.linha(y++, 10));
        cartao.add(Tema.rotulo("CONFIRMAR SENHA"), Tema.linha(y++, 4));
        cartao.add(campoConfirmacao, Tema.linha(y++, 6));
        cartao.add(erro, Tema.linha(y++, 8));
        cartao.add(criar, Tema.linha(y++, 8));
        cartao.add(voltar, Tema.linha(y++, 0));

        add(cartao);
    }

    private void cadastrar() {
        String senha = new String(campoSenha.getPassword());
        if (!senha.equals(new String(campoConfirmacao.getPassword()))) {
            erro.setText("As senhas não conferem.");
            return;
        }
        try {
            Cliente cliente = new Cliente(campoNome.getText(), campoCpf.getText(), campoEmail.getText(),
                    senha, campoEndereco.getText());
            controle.getLoja().getUsuarios().cadastrar(cliente);
            controle.salvar();
            controle.entrar(cliente);
        } catch (IllegalArgumentException e) {
            erro.setText(e.getMessage());
        }
    }
}
