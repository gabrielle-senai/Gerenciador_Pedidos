package br.edu.pedidos.controller;

import br.edu.pedidos.dto.ItemRequest;
import br.edu.pedidos.dto.PedidoRequest;
import br.edu.pedidos.model.StatusPedido;
import br.edu.pedidos.repository.ProdutoRepository;
import br.edu.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoService service, ProdutoRepository produtoRepository) {
        this.service = service;
        this.produtoRepository = produtoRepository;
    }

    @GetMapping
    public String mural(@RequestParam(required = false) StatusPedido status,
                        @RequestParam(required = false) Integer mesa,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                        Model model) {
        model.addAttribute("pedidos", service.listarMural());
        model.addAttribute("historico", service.consultar(status, mesa, data));
        model.addAttribute("statusMural", List.of(StatusPedido.PENDENTE, StatusPedido.EM_PRODUCAO,
                StatusPedido.PRONTO, StatusPedido.RETIRADO));
        model.addAttribute("statusFiltro", List.of(StatusPedido.RETIRADO, StatusPedido.CANCELADO));
        model.addAttribute("filtroStatus", status);
        model.addAttribute("filtroMesa", mesa);
        model.addAttribute("filtroData", data);
        return "pedidos/mural";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        PedidoRequest pedido = new PedidoRequest();
        pedido.getItens().add(new ItemRequest());
        model.addAttribute("pedido", pedido);
        model.addAttribute("produtos", produtoRepository.findAll());
        return "pedidos/formulario";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("pedido") PedidoRequest pedido,
                         BindingResult result,
                         Model model) {
        if (result.hasErrors()) {
            if (pedido.getItens().isEmpty()) {
                pedido.getItens().add(new ItemRequest());
            }
            model.addAttribute("produtos", produtoRepository.findAll());
            return "pedidos/formulario";
        }
        service.criar(pedido);
        return "redirect:/pedidos";
    }

    @PostMapping("/{id}/status")
    public String alterarStatus(@PathVariable Long id, @RequestParam StatusPedido status) {
        service.alterarStatus(id, status);
        return "redirect:/pedidos";
    }

    @GetMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id) {
        service.cancelar(id);
        return "redirect:/pedidos";
    }
}
