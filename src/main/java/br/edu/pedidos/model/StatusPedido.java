package br.edu.pedidos.model;

public enum StatusPedido {
    PENDENTE("Pendente"),
    EM_PRODUCAO("Em produção"),
    PRONTO("Pronto"),
    RETIRADO("Retirado"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
