package logica;

public final class Dinheiro {
    private Dinheiro() {
    }

    public static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public static String formatar(double valor) {
        return String.format("R$ %.2f", valor);
    }
}
