package br.com.aislesmart.carrinho;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.aislesmart.catalogo.CatalogoService;
import br.com.aislesmart.compartilhado.UsuarioAtual;

/**
 * Regras do carrinho (HU-03; 04, seção 5). O carrinho é sempre o do usuário atual (C03).
 * Nome, preço e estoque vêm do CatalogoService: o carrinho nunca lê as tabelas do catálogo (03, seção 4.5).
 */
@Service
public class CarrinhoService {

    // Carrinho vazio: total 0.00, com duas casas (04, C05).
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private final CarrinhoRepository carrinhoRepository;
    private final CatalogoService catalogoService;
    private final UsuarioAtual usuarioAtual;

    CarrinhoService(CarrinhoRepository carrinhoRepository, CatalogoService catalogoService,
            UsuarioAtual usuarioAtual) {
        this.carrinhoRepository = carrinhoRepository;
        this.catalogoService = catalogoService;
        this.usuarioAtual = usuarioAtual;
    }

    /**
     * GET /api/carrinho (04, seção 5.1). Nunca dá 404: se o usuário ainda não tem
     * carrinho, ele é criado agora. Por isso a transação não é readOnly.
     */
    @Transactional
    public CarrinhoDTO verCarrinho() {
        return montarResposta(carrinhoDoUsuario());
    }

    // Busca o carrinho do usuário atual; se não existir, cria um vazio.
    private Carrinho carrinhoDoUsuario() {
        Long usuarioId = usuarioAtual.id();
        return carrinhoRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> carrinhoRepository.save(new Carrinho(usuarioId)));
    }

    // Monta a resposta com o preço e o estoque de agora, e soma tudo no back-end (C10).
    private CarrinhoDTO montarResposta(Carrinho carrinho) {
        List<ItemCarrinhoDTO> itens = carrinho.getItens().stream()
                .map(item -> ItemCarrinhoDTO.de(item, catalogoService.buscarProduto(item.getProdutoId())))
                .toList();

        int quantidadeTotalItens = itens.stream().mapToInt(ItemCarrinhoDTO::quantidade).sum();
        BigDecimal total = itens.stream()
                .map(ItemCarrinhoDTO::subtotal)
                .reduce(ZERO, BigDecimal::add);

        return new CarrinhoDTO(itens, quantidadeTotalItens, total, carrinho.getAtualizadoEm());
    }
}
