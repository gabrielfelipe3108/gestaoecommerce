package logica;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GerenciadorUsuarios implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Pessoa> usuarios = new LinkedHashMap<>();

    public void cadastrar(Pessoa usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        if (usuarios.containsKey(usuario.getEmail())) {
            throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
        }
        for (Pessoa existente : usuarios.values()) {
            if (existente.getCpf().equals(usuario.getCpf())) {
                throw new IllegalArgumentException("Já existe um usuário com este CPF.");
            }
        }
        usuarios.put(usuario.getEmail(), usuario);
    }

    /** A mesma mensagem para e-mail inexistente e senha errada, para não revelar quais e-mails existem. */
    public Pessoa autenticar(String email, String senha) throws AutenticacaoException {
        Pessoa usuario = buscarPorEmail(email);
        if (usuario == null || !usuario.permiteLogin() || !usuario.autenticar(senha)) {
            throw new AutenticacaoException("E-mail ou senha inválidos.");
        }
        return usuario;
    }

    public Pessoa buscarPorEmail(String email) {
        if (email == null) {
            return null;
        }
        return usuarios.get(email.trim().toLowerCase());
    }

    public List<Distribuidor> listarDistribuidores() {
        List<Distribuidor> distribuidores = new ArrayList<>();
        for (Pessoa p : usuarios.values()) {
            if (p instanceof Distribuidor) {
                distribuidores.add((Distribuidor) p);
            }
        }
        return Collections.unmodifiableList(distribuidores);
    }

    public List<Pessoa> listar() {
        return Collections.unmodifiableList(new ArrayList<>(usuarios.values()));
    }
}
