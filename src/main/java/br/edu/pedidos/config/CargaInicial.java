package br.edu.pedidos.config;

import br.edu.pedidos.model.Produto;
import br.edu.pedidos.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CargaInicial implements CommandLineRunner {

    private final ProdutoRepository repository;

    public CargaInicial(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        repository.saveAll(List.of(
                new Produto("X-Burguer"),
                new Produto("X-Salada"),
                new Produto("Cachorro-quente"),
                new Produto("Porção de batata frita"),
                new Produto("Pizza de calabresa"),
                new Produto("Refrigerante lata"),
                new Produto("Suco natural"),
                new Produto("Água mineral"),
                new Produto("Cerveja long neck"),
                new Produto("Pudim")
        ));
    }
}
