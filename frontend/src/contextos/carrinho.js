import { createContext, useContext } from 'react'

// Estado compartilhado: a quantidade de itens no carrinho (soma das quantidades, 04 seção 5).
// O cabeçalho lê esse número; as páginas que mudam o carrinho o atualizam.
// Quem guarda o valor é o CarrinhoProvider (CarrinhoProvider.jsx).
export const CarrinhoContext = createContext(null)

// Como as páginas usam: const { quantidadeNoCarrinho, atualizarQuantidade } = useCarrinho()
export function useCarrinho() {
  return useContext(CarrinhoContext)
}
