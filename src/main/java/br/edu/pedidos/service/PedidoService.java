package br.edu.pedidos.service;

import br.edu.pedidos.dto.ItemRequest;
import br.edu.pedidos.dto.PedidoRequest;
import br.edu.pedidos.model.ItemPedido;
import br.edu.pedidos.model.Pedido;
import br.edu.pedidos.model.Produto;
import br.edu.pedidos.model.StatusPedido;
import br.edu.pedidos.repository.PedidoRepository;
import br.edu.pedidos.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private static final List<StatusPedido> FINALIZADOS = List.of(StatusPedido.RETIRADO, StatusPedido.CANCELADO);

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    public Pedido criar(PedidoRequest request) {
        Pedido pedido = new Pedido();
        pedido.setMesa(request.getMesa());
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setDataHora(LocalDateTime.now());

        for (ItemRequest itemRequest : request.getItens()) {
            Produto produto = produtoRepository.findById(itemRequest.getProdutoId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setDescricao(itemRequest.getDescricao());
            item.setQuantidade(itemRequest.getQuantidade());
            pedido.adicionarItem(item);
        }

        return pedidoRepository.save(pedido);
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));
    }

    public List<Pedido> listarMural() {
        return pedidoRepository.findByStatusNotInOrderByDataHoraAsc(FINALIZADOS);
    }

    public List<Pedido> consultar(StatusPedido status, Integer mesa, LocalDate data) {
        return pedidoRepository.findByStatusInOrderByDataHoraDesc(FINALIZADOS).stream()
                .filter(p -> status == null || p.getStatus() == status)
                .filter(p -> mesa == null || p.getMesa().equals(mesa))
                .filter(p -> data == null || p.getDataHora().toLocalDate().equals(data))
                .toList();
    }

    public Pedido alterarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = buscarPorId(id);
        if (pedido.isFinalizado()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pedido retirado ou cancelado não pode ser alterado");
        }
        pedido.setStatus(novoStatus);
        return pedidoRepository.save(pedido);
    }

    public Pedido cancelar(Long id) {
        return alterarStatus(id, StatusPedido.CANCELADO);
    }
}
