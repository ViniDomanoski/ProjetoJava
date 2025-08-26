package repository;

import model.PedidoVenda;
import java.util.ArrayList;
import java.util.List;

public class PedidoVendaRepository {
    private List<PedidoVenda> pedidos = new ArrayList<>();

    public void adicionar(PedidoVenda pedido) {
        pedidos.add(pedido);
    }

    public List<PedidoVenda> listar() {
        return new ArrayList<>(pedidos); // Retorna cópia
    }

    public PedidoVenda buscarPorNumero(int numeroPedido) {
        for (PedidoVenda p : pedidos) {
            if (p.getNumeroPedido() == numeroPedido) {
                return p;
            }
        }
        return null;
    }

    public boolean remover(int numeroPedido) {
        PedidoVenda pedidoParaRemover = buscarPorNumero(numeroPedido);
        if (pedidoParaRemover != null) {
            return pedidos.remove(pedidoParaRemover);
        }
        return false;
    }

    public boolean atualizar(PedidoVenda pedidoAtualizado) {
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getNumeroPedido() == pedidoAtualizado.getNumeroPedido()) {
                pedidos.set(i, pedidoAtualizado);
                return true;
            }
        }
        return false;
    }
    
    public void sobrescrever(List<PedidoVenda> novosPedidos) {
        this.pedidos = new ArrayList<>(novosPedidos);
    }
}