package logica;

import java.io.Serializable;
import java.util.regex.Pattern;

public abstract class Pessoa implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final Pattern PADRAO_EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final int TAMANHO_MINIMO_SENHA = 6;

    private String nome;
    private String cpf;
    private String email;
    private String senhaHash;

    public Pessoa(String nome, String cpf, String email, String senha) {
        setNome(nome);
        setCpf(cpf);
        setEmail(email);
        definirSenha(senha);
    }

    /** Nome do papel da pessoa no sistema (usado após o login). */
    public abstract String getPerfil();

    /** Se esta pessoa pode entrar no sistema. Distribuidores apenas fornecem produtos, não têm acesso. */
    public boolean permiteLogin() {
        return true;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11) {
            throw new IllegalArgumentException("CPF deve ter 11 dígitos.");
        }
        this.cpf = d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !PADRAO_EMAIL.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        this.email = email.trim().toLowerCase();
    }

    public void definirSenha(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        this.senhaHash = Seguranca.gerarHash(senha);
    }

    public boolean autenticar(String senha) {
        return Seguranca.verificar(senha, senhaHash);
    }

    /** Usado pela persistência: lê o hash já salvo, sem pedir a senha de novo. */
    public String getSenhaHash() {
        return senhaHash;
    }

    public void carregarSenhaHash(String hash) {
        if (hash == null || hash.trim().isEmpty()) {
            throw new IllegalArgumentException("Hash de senha inválido.");
        }
        this.senhaHash = hash;
    }

    protected static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    @Override
    public String toString() {
        return getPerfil() + ": " + nome + " <" + email + ">";
    }
}
