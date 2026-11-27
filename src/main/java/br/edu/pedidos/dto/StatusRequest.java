package br.edu.pedidos.dto;

import br.edu.pedidos.model.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "Informe o status") StatusPedido status) {
}
