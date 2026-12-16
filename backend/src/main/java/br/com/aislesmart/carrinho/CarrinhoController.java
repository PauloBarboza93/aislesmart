package br.com.aislesmart.carrinho;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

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

    /**
     * POST /api/carrinho/itens: adiciona um produto; se já está no carrinho, soma (04, seção 5.2).
     * Responde 200 (e não 201) com o carrinho inteiro, porque pode só ter aumentado uma linha.
     * @Valid confere as regras do AdicionarItemRequest antes de chamar o Service.
     * Erros: 400 VALIDACAO, 404 PRODUTO_NAO_ENCONTRADO, 409 PRODUTO_INDISPONIVEL e 409 ESTOQUE_INSUFICIENTE.
     */
    @PostMapping("/itens")
    public CarrinhoDTO adicionar(@Valid @RequestBody AdicionarItemRequest pedido) {
        return carrinhoService.adicionarItem(pedido.produtoId(), pedido.quantidade());
    }

    /**
     * PUT /api/carrinho/itens/{produtoId}: define a quantidade exata do item (04, seção 5.3).
     * Erros: 400 VALIDACAO, 404 ITEM_NAO_ENCONTRADO, 409 ESTOQUE_INSUFICIENTE e 409 PRODUTO_INDISPONIVEL.
     */
    @PutMapping("/itens/{produtoId}")
    public CarrinhoDTO alterar(@PathVariable Long produtoId, @Valid @RequestBody AlterarQuantidadeRequest pedido) {
        return carrinhoService.alterarQuantidade(produtoId, pedido.quantidade());
    }

    /**
     * DELETE /api/carrinho/itens/{produtoId}: remove o item (04, seção 5.4).
     * Devolve o carrinho (e não 204 sem corpo), para a tela já receber o novo total.
     * Erros: 400 VALIDACAO (id que não é número) e 404 PRODUTO_NAO_ENCONTRADO.
     */
    @DeleteMapping("/itens/{produtoId}")
    public CarrinhoDTO remover(@PathVariable Long produtoId) {
        return carrinhoService.removerItem(produtoId);
    }
}
