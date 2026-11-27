package gui;

import dados.Armazenamento;
import java.awt.Component;
import logica.Loja;
import logica.Pessoa;

/** O que os painéis precisam da janela principal: navegar entre telas e salvar os dados. */
public interface Controle {
    Loja getLoja();

    /** Grava os dados no formato escolhido (avisa o usuário se falhar). */
    void salvar();

    void mostrarLogin();

    void mostrarCadastro();

    /** Abre a área correspondente ao tipo do usuário (cliente, funcionário ou distribuidor). */
    void entrar(Pessoa usuario);

    Armazenamento.Formato getFormato();

    void trocarFormato(Armazenamento.Formato formato);

    Component getJanela();
}
