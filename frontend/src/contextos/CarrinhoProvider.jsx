import { useEffect, useState } from 'react'
import { verCarrinho } from '../servicos/api.js'
import { CarrinhoContext } from './carrinho.js'

// Envolve a aplicação (em main.jsx) e guarda a quantidade de itens do carrinho
// para todas as páginas.
function CarrinhoProvider({ children }) {
  const [quantidadeNoCarrinho, setQuantidadeNoCarrinho] = useState(0)

  // Busca a quantidade uma vez, quando o site abre.
  useEffect(() => {
    verCarrinho()
      .then((carrinho) => setQuantidadeNoCarrinho(carrinho.quantidadeTotalItens))
      .catch(() => {}) // se falhar, o cabeçalho só não mostra o número; cada página mostra o próprio erro
  }, [])

  return (
    <CarrinhoContext value={{ quantidadeNoCarrinho, atualizarQuantidade: setQuantidadeNoCarrinho }}>
      {children}
    </CarrinhoContext>
  )
}

export default CarrinhoProvider
