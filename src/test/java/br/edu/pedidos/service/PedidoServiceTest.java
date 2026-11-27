package br.edu.pedidos.service;

import br.edu.pedidos.dto.ItemRequest;
import br.edu.pedidos.dto.PedidoRequest;
import br.edu.pedidos.model.Pedido;
import br.edu.pedidos.model.Produto;
import br.edu.pedidos.model.StatusPedido;
import br.edu.pedidos.repository.PedidoRepository;
import br.edu.pedidos.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    PedidoRepository pedidoRepository;

    @Mock
    ProdutoRepository produtoRepository;

    @InjectMocks
    PedidoService service;

    Pedido pedido;

    @BeforeEach
    void setUp() {
        pedido = new Pedido();
        pedido.setId(1L);
        pedido.setMesa(5);
        pedido.setDataHora(LocalDateTime.now());
    }

    private ItemRequest novoItem(Long produtoId, Integer quantidade) {
        ItemRequest item = new ItemRequest();
        item.setProdutoId(produtoId);
        item.setQuantidade(quantidade);
        return item;
    }

    private PedidoRequest novoRequest(ItemRequest... itens) {
        PedidoRequest request = new PedidoRequest();
        request.setMesa(5);
        request.setItens(List.of(itens));
        return request;
    }

    @Test
    void deveCriarPedidoComStatusPendente() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(new Produto("X-Burguer")));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido resultado = service.criar(novoRequest(novoItem(1L, 2)));

        assertEquals(StatusPedido.PENDENTE, resultado.getStatus());
        assertEquals(5, resultado.getMesa());
        assertNotNull(resultado.getDataHora());
        verify(pedidoRepository).save(any(Pedido.class));
    }

    @Test
    void deveCriarPedidoComVariosItens() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(new Produto("X-Burguer")));
        when(produtoRepository.findById(6L)).thenReturn(Optional.of(new Produto("Refrigerante lata")));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido resultado = service.criar(novoRequest(novoItem(1L, 2), novoItem(6L, 3)));

        assertEquals(2, resultado.getItens().size());
        assertEquals("X-Burguer", resultado.getItens().get(0).getProduto().getNome());
        assertEquals(3, resultado.getItens().get(1).getQuantidade());
        assertEquals(resultado, resultado.getItens().get(1).getPedido());
    }

    @Test
    void naoDeveCriarPedidoComProdutoInexistente() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.criar(novoRequest(novoItem(99L, 1))));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void devePularEtapaDoStatus() {
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido resultado = service.alterarStatus(1L, StatusPedido.PRONTO);

        assertEquals(StatusPedido.PRONTO, resultado.getStatus());
    }

    @Test
    void deveVoltarStatusAnterior() {
        pedido.setStatus(StatusPedido.PRONTO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido resultado = service.alterarStatus(1L, StatusPedido.EM_PRODUCAO);

        assertEquals(StatusPedido.EM_PRODUCAO, resultado.getStatus());
    }

    @Test
    void naoDeveAlterarPedidoInexistente() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.alterarStatus(99L, StatusPedido.PRONTO));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoDeveAlterarPedidoRetirado() {
        pedido.setStatus(StatusPedido.RETIRADO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(ResponseStatusException.class, () -> service.alterarStatus(1L, StatusPedido.PENDENTE));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoDeveAlterarPedidoCancelado() {
        pedido.setStatus(StatusPedido.CANCELADO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(ResponseStatusException.class, () -> service.alterarStatus(1L, StatusPedido.PRONTO));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void deveCancelarPedido() {
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido resultado = service.cancelar(1L);

        assertEquals(StatusPedido.CANCELADO, resultado.getStatus());
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void muralNaoDeveTrazerRetiradosNemCancelados() {
        service.listarMural();

        verify(pedidoRepository).findByStatusNotInOrderByDataHoraAsc(
                List.of(StatusPedido.RETIRADO, StatusPedido.CANCELADO));
    }

    @Test
    void deveFiltrarConsultaPorMesa() {
        Pedido outraMesa = new Pedido();
        outraMesa.setMesa(8);
        outraMesa.setStatus(StatusPedido.RETIRADO);
        outraMesa.setDataHora(LocalDateTime.now());
        pedido.setStatus(StatusPedido.RETIRADO);
        when(pedidoRepository.findByStatusInOrderByDataHoraDesc(any())).thenReturn(List.of(pedido, outraMesa));

        List<Pedido> resultado = service.consultar(null, 5, null);

        assertEquals(1, resultado.size());
        assertEquals(5, resultado.get(0).getMesa());
    }
}
