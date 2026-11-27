package br.edu.pedidos.repository;

import br.edu.pedidos.model.Pedido;
import br.edu.pedidos.model.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByStatusNotInOrderByDataHoraAsc(List<StatusPedido> status);

    List<Pedido> findByStatusInOrderByDataHoraDesc(List<StatusPedido> status);
}
