package br.com.aislesmart.carrinho;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints do carrinho (04, seção 5). Só recebe a requisição e chama o
 * CarrinhoService; as regras ficam no Service.
 */
@RestController
@RequestMapping("/api/carrinho")
public class CarrinhoController {

    private final CarrinhoService carrinhoService;

    CarrinhoController(CarrinhoService carrinhoService) {
        this.carrinhoService = carrinhoService;
    }

    /** GET /api/carrinho: o carrinho do usuário, com o total (HU-03). Nunca dá 404. */
    @GetMapping
    public CarrinhoDTO ver() {
        return carrinhoService.verCarrinho();
    }
}
