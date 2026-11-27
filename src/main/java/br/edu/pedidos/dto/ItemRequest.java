package br.edu.pedidos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemRequest {

    @NotNull(message = "Selecione o produto")
    private Long produtoId;

    private String descricao;

    @NotNull(message = "Informe a quantidade")
    @Min(value = 1, message = "A quantidade deve ser maior que zero")
    private Integer quantidade;
}
