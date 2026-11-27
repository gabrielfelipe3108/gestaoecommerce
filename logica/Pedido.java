package logica;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido implements Vendivel, Serializable {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static int ultimoNumero = 0;

    private final int numero;
    private final LocalDateTime data;
    private final List<ItemPedido> itens;
    private final FormaPagamento formaPagamento;

    /** Novo pedido: recebe o próximo número e a data atual. */
    public Pedido(List<ItemPedido> itens, FormaPagamento formaPagamento) {
        this(proximoNumero(), LocalDateTime.now(), itens, formaPagamento);
    }

    /** Usado também para reconstruir pedidos salvos (mantém o contador de números em dia). */
    public Pedido(int numero, LocalDateTime data, List<ItemPedido> itens, FormaPagamento formaPagamento) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Um pedido precisa ter ao menos um item.");
        }
        if (formaPagamento == null) {
            throw new IllegalArgumentException("Forma de pagamento não pode ser nula.");
        }
        if (data == null) {
            throw new IllegalArgumentException("Data não pode ser nula.");
        }
        this.numero = numero;
        this.data = data;
        this.itens = Collections.unmodifiableList(new ArrayList<>(itens));
        this.formaPagamento = formaPagamento;
        registrarNumero(numero);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        registrarNumero(numero);
    }

    private static synchronized int proximoNumero() {
        return ++ultimoNumero;
    }

    private static synchronized void registrarNumero(int numero) {
        if (numero > ultimoNumero) {
            ultimoNumero = numero;
        }
    }

    public int getNumero() {
        return numero;
    }

    public LocalDateTime getData() {
        return data;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    /** Subtotal dos itens, antes da forma de pagamento. */
    @Override
    public double calcularPrecoFinal() {
        double total = 0.0;
        for (ItemPedido item : itens) {
            total += item.calcularSubtotal();
        }
        return Dinheiro.arredondar(total);
    }

    /** Valor efetivamente cobrado, já com o desconto ou os juros da forma de pagamento. */
    public double getValorPago() {
        return formaPagamento.calcularValorFinal(this);
    }

    public boolean possuiProdutoDigital() {
        for (ItemPedido item : itens) {
            if (item.getProduto() instanceof ProdutoDigital) {
                return true;
            }
        }
        return false;
    }

    public String obterLinkDownload(int codigoProduto) throws DownloadExpiradoException {
        for (ItemPedido item : itens) {
            if (item.getProduto().getCodigo() == codigoProduto) {
                if (!(item.getProduto() instanceof ProdutoDigital)) {
                    throw new IllegalArgumentException("Produto físico não possui download.");
                }
                return ((ProdutoDigital) item.getProduto()).obterLinkDownload(data);
            }
        }
        throw new IllegalArgumentException("Esse produto não faz parte deste pedido.");
    }

    public String gerarResumo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido #").append(numero).append(" - ").append(data.format(FORMATO_DATA)).append("\n");
        for (ItemPedido item : itens) {
            sb.append(String.format(" - %s x%d | %s cada | %s%n",
                    item.getProduto().getNome(), item.getQuantidade(),
                    Dinheiro.formatar(item.getPrecoUnitario()), Dinheiro.formatar(item.calcularSubtotal())));
        }
        sb.append("Subtotal: ").append(Dinheiro.formatar(calcularPrecoFinal())).append("\n");
        sb.append("Pagamento: ").append(formaPagamento.getDescricao()).append("\n");
        sb.append("Cobrança: ").append(formaPagamento.descreverCobranca(this));
        return sb.toString();
    }
}
