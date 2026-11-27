package logica;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** Hash de senha com SHA-256 e salt aleatório. Formato guardado: "salt:hash" (hexadecimal). */
public final class Seguranca {
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Seguranca() {
    }

    public static String gerarHash(String senha) {
        byte[] salt = new byte[16];
        ALEATORIO.nextBytes(salt);
        return paraHex(salt) + ":" + paraHex(calcular(salt, senha));
    }

    public static boolean verificar(String senha, String armazenado) {
        if (senha == null || armazenado == null) {
            return false;
        }
        String[] partes = armazenado.split(":");
        if (partes.length != 2) {
            return false;
        }
        try {
            byte[] salt = deHex(partes[0]);
            byte[] esperado = deHex(partes[1]);
            return MessageDigest.isEqual(calcular(salt, senha), esperado);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static byte[] calcular(byte[] salt, String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(senha.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível na JVM.", e);
        }
    }

    private static String paraHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] deHex(String hex) {
        if (hex.length() % 2 != 0) {
            throw new NumberFormatException("Hex inválido.");
        }
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return bytes;
    }
}
