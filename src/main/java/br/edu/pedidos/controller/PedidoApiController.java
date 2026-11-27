package br.edu.pedidos.controller;

import br.edu.pedidos.dto.PedidoRequest;
import br.edu.pedidos.dto.StatusRequest;
import br.edu.pedidos.model.Pedido;
import br.edu.pedidos.model.StatusPedido;
import br.edu.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoApiController {

    private final PedidoService service;

    public PedidoApiController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Pedido> listarMural() {
        return service.listarMural();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/historico")
    public List<Pedido> consultar(@RequestParam(required = false) StatusPedido status,
                                  @RequestParam(required = false) Integer mesa,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.consultar(status, mesa, data);
    }

    @PostMapping
    public ResponseEntity<Pedido> criar(@Valid @RequestBody PedidoRequest request) {
        Pedido salvo = service.criar(request);
        return ResponseEntity.created(URI.create("/api/pedidos/" + salvo.getId())).body(salvo);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Pedido> alterarStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return ResponseEntity.ok(service.alterarStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        service.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
