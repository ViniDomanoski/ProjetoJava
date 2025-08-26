package model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PedidoVenda {
    private int numeroPedido;
    private Pessoa cliente;
    private Endereco enderecoEntrega;
    private List<ItemPedido> itens;
    private double montanteTotal;

    public PedidoVenda(int numeroPedido, Pessoa cliente, Endereco enderecoEntrega) {
        this.numeroPedido = numeroPedido;
        this.cliente = cliente;
        this.enderecoEntrega = enderecoEntrega;
        this.itens = new ArrayList<>();
        this.montanteTotal = 0.0;
    }

    // Getters
    public int getNumeroPedido() { return numeroPedido; }
    public Pessoa getCliente() { return cliente; }
    public Endereco getEnderecoEntrega() { return enderecoEntrega; }
    public List<ItemPedido> getItens() { return new ArrayList<>(itens); } // Retorna cópia
    public double getMontanteTotal() { return montanteTotal; }

    // Setters
    public void setNumeroPedido(int numeroPedido) { this.numeroPedido = numeroPedido; }
    public void setCliente(Pessoa cliente) { this.cliente = cliente; }
    public void setEnderecoEntrega(Endereco enderecoEntrega) { this.enderecoEntrega = enderecoEntrega; }
    // Itens são gerenciados por adicionar/removerItem
    // Montante total é calculado

    public void adicionarItem(ItemPedido item) {
        if (item != null) {
            this.itens.add(item);
            recalcularMontanteTotal();
        }
    }

    public void removerItem(ItemPedido item) {
        if (this.itens.remove(item)) {
            recalcularMontanteTotal();
        }
    }

    public void recalcularMontanteTotal() {
        this.montanteTotal = 0.0;
        for (ItemPedido item : this.itens) {
            this.montanteTotal += item.getSubtotal();
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido Nº: ").append(numeroPedido).append("\n");
        sb.append("Cliente: ").append(cliente.getNome()).append(" (Cód: ").append(cliente.getCodigo()).append(")\n");
        sb.append("Endereço de Entrega: ").append(enderecoEntrega != null ? enderecoEntrega.toString() : "N/A").append("\n");
        sb.append("Itens do Pedido:\n");
        if (itens.isEmpty()) {
            sb.append("  Nenhum item no pedido.\n");
        } else {
            for (ItemPedido item : itens) {
                sb.append("  - ").append(item.toString()).append("\n");
            }
        }
        sb.append("Montante Total: R$").append(String.format("%.2f", montanteTotal));
        return sb.toString();
    }

    // Formato para arquivo:
    // numeroPedido;codigoCliente;enderecoEntregaFileString;item1FileString|item2FileString|...
    public String toFileString() {
        String itensStr = itens.stream()
                               .map(ItemPedido::toFileString)
                               .collect(Collectors.joining("|"));
        String enderecoStr = enderecoEntrega != null ? enderecoEntrega.toFileString() : "null"; // Handle null endereco
        return numeroPedido + ";" +
               cliente.getCodigo() + ";" +
               enderecoStr + ";" +
               (itensStr.isEmpty() ? " " : itensStr); // Adiciona um espaço se não houver itens para evitar split issues
    }
}