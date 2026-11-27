package br.edu.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PedidoRequest {

    @NotNull(message = "Informe a mesa")
    @Min(value = 1, message = "A mesa deve ser maior que zero")
    private Integer mesa;

    @Valid
    @NotEmpty(message = "Adicione pelo menos um item")
    private List<ItemRequest> itens = new ArrayList<>();
}
