package logica;

import java.io.Serializable;

/** Tudo o que precisa ser guardado entre execuções: o estoque e os usuários (com carrinhos e pedidos). */
public class Loja implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Estoque estoque;
    private final GerenciadorUsuarios usuarios;

    public Loja() {
        this(new Estoque(), new GerenciadorUsuarios());
    }

    public Loja(Estoque estoque, GerenciadorUsuarios usuarios) {
        if (estoque == null || usuarios == null) {
            throw new IllegalArgumentException("Estoque e usuários não podem ser nulos.");
        }
        this.estoque = estoque;
        this.usuarios = usuarios;
    }

    public Estoque getEstoque() {
        return estoque;
    }

    public GerenciadorUsuarios getUsuarios() {
        return usuarios;
    }

    public static Loja comDadosDeExemplo() {
        Loja loja = new Loja();
        DadosIniciais.carregar(loja.estoque, loja.usuarios);
        return loja;
    }
}
