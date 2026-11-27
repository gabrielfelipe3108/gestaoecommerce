package gui;

import dados.Armazenamento;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Paths;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import logica.*;

/** Janela única do sistema: troca o painel conforme a tela (login, cadastro ou área do usuário). */
public class JanelaPrincipal extends JFrame implements Controle {
    private final Armazenamento armazenamento;
    private final Loja loja;
    private final JPanel conteudo = new JPanel(new BorderLayout());

    public JanelaPrincipal(Armazenamento armazenamento, Loja loja) {
        super("Loja Online");
        this.armazenamento = armazenamento;
        this.loja = loja;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salvar();
            }
        });
        setMinimumSize(new Dimension(900, 620));
        setSize(1040, 700);
        setLocationRelativeTo(null);
        setContentPane(conteudo);
        mostrarLogin();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplicarLookAndFeel();
            Armazenamento armazenamento = new Armazenamento(Paths.get("dados_salvos"));
            Loja loja = armazenamento.carregarOuCriar();
            JanelaPrincipal janela = new JanelaPrincipal(armazenamento, loja);
            janela.setVisible(true);
            if (armazenamento.houveProblema()) {
                Tema.erro(janela, armazenamento.getMensagem());
            }
        });
    }

    private void mostrar(JComponent painel) {
        conteudo.removeAll();
        conteudo.add(painel, BorderLayout.CENTER);
        conteudo.revalidate();
        conteudo.repaint();
    }

    @Override
    public Loja getLoja() {
        return loja;
    }

    @Override
    public void salvar() {
        if (!armazenamento.salvar()) {
            Tema.erro(this, "Não foi possível salvar os dados: " + armazenamento.getUltimoErro());
        }
    }

    @Override
    public void mostrarLogin() {
        mostrar(new PainelLogin(this));
    }

    @Override
    public void mostrarCadastro() {
        mostrar(new PainelCadastro(this));
    }

    @Override
    public void entrar(Pessoa usuario) {
        if (usuario instanceof Cliente) {
            mostrar(new PainelCliente(this, (Cliente) usuario));
        } else if (usuario instanceof Funcionario) {
            mostrar(new PainelFuncionario(this, (Funcionario) usuario));
        }
    }

    @Override
    public Armazenamento.Formato getFormato() {
        return armazenamento.getFormato();
    }

    @Override
    public void trocarFormato(Armazenamento.Formato formato) {
        try {
            armazenamento.trocarFormato(formato);
            Tema.info(this, "Dados gravados no formato " + formato + ". As próximas execuções usarão esse formato.");
        } catch (IOException e) {
            Tema.erro(this, "Não foi possível gravar em " + formato + ": " + e.getMessage());
        }
    }

    @Override
    public Component getJanela() {
        return this;
    }
}
