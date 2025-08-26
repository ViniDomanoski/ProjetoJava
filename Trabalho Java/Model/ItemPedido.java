package model;

public class ItemPedido {
    private Produto produto;
    private int quantidade;
    private double precoUnitario; // Preço no momento da venda
    private double subtotal;

    // Construtor para quando um novo item é adicionado ao pedido (usa preço atual do produto)
    public ItemPedido(Produto produto, int quantidade) {
        this(produto, quantidade, produto.getPrecoVenda());
    }

    // Construtor para carregar de arquivo ou quando o preço é especificado
    public ItemPedido(Produto produto, int quantidade, double precoUnitario) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.subtotal = this.quantidade * this.precoUnitario;
    }

    // Getters
    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public double getPrecoUnitario() { return precoUnitario; }
    public double getSubtotal() { return subtotal; }

    // Setters (quantidade pode ser alterada, recalculando subtotal)
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
        this.subtotal = this.quantidade * this.precoUnitario;
    }

    @Override
    public String toString() {
        return produto.getDescricao() + " (Qtd: " + quantidade + ", PU: R$" + String.format("%.2f", precoUnitario) + ", Subtotal: R$" + String.format("%.2f", subtotal) + ")";
    }

    // Para salvar/carregar: "codigoProduto;quantidade;precoUnitario"
    public String toFileString() {
        return produto.getCodigo() + ";" + quantidade + ";" + precoUnitario;
    }
}