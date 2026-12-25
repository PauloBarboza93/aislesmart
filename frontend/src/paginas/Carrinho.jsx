import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { formatarEmbalagem, formatarPreco } from '../formatos.js'
import { alterarQuantidade, removerDoCarrinho, verCarrinho } from '../servicos/api.js'

// Carrinho (HU-03): itens, quantidades, subtotais e total. Fechar o pedido (HU-04) vem depois.
function Carrinho() {
  const [carrinho, setCarrinho] = useState(null) // { itens, quantidadeTotalItens, total }
  const [erro, setErro] = useState(null)
  const [ocupado, setOcupado] = useState(false) // true enquanto uma alteração está sendo enviada

  // Busca o carrinho quando a página abre.
  useEffect(() => {
    verCarrinho()
      .then(setCarrinho)
      .catch((e) => setErro(e.message))
  }, [])

  // Toda alteração devolve o carrinho inteiro já recalculado pelo back-end (subtotais e total).
  function enviar(acao) {
    setOcupado(true)
    setErro(null)
    acao()
      .then(setCarrinho)
      .catch((e) => setErro(e.message)) // ex.: "Só há 3 unidades de Café em estoque."
      .finally(() => setOcupado(false))
  }

  if (!carrinho) {
    return erro ? <p className="text-red-700">{erro}</p> : <p className="text-gray-600">Carregando...</p>
  }

  if (carrinho.itens.length === 0) {
    return (
      <section>
        <h1 className="text-2xl font-bold">Carrinho</h1>
        <p className="mt-4 text-gray-600">Seu carrinho está vazio.</p>
        <Link to="/" className="mt-2 inline-block text-green-700 hover:underline">
          Ir para o catálogo
        </Link>
      </section>
    )
  }

  return (
    <section>
      <h1 className="text-2xl font-bold">Carrinho</h1>
      {erro && <p className="mt-4 text-red-700">{erro}</p>}

      <ul className="mt-4 space-y-3">
        {carrinho.itens.map((item) => (
          <li
            key={item.produtoId}
            className="flex flex-wrap items-center gap-4 rounded-lg border border-gray-200 bg-white p-4"
          >
            <div className="min-w-48 flex-1">
              <Link to={`/produtos/${item.produtoId}`} className="font-semibold hover:underline">
                {item.nome}
              </Link>
              <p className="text-sm text-gray-600">
                {item.marca} · {formatarEmbalagem(item.quantidadeEmbalagem, item.unidade)} ·{' '}
                {formatarPreco(item.precoUnitario)} cada
              </p>
              {!item.disponivel && (
                <p className="text-sm font-semibold text-red-700">
                  Indisponível: remova este item para fechar o pedido.
                </p>
              )}
            </div>

            <div className="flex items-center gap-2">
              <button
                type="button"
                aria-label={`Diminuir ${item.nome}`}
                onClick={() => enviar(() => alterarQuantidade(item.produtoId, item.quantidade - 1))}
                disabled={ocupado || item.quantidade <= 1}
                className="h-8 w-8 rounded border border-gray-300 disabled:opacity-40"
              >
                −
              </button>
              <span className="w-8 text-center">{item.quantidade}</span>
              <button
                type="button"
                aria-label={`Aumentar ${item.nome}`}
                onClick={() => enviar(() => alterarQuantidade(item.produtoId, item.quantidade + 1))}
                disabled={ocupado || item.quantidade >= 99 || !item.disponivel}
                className="h-8 w-8 rounded border border-gray-300 disabled:opacity-40"
              >
                +
              </button>
            </div>

            <span className="w-28 text-right font-semibold">{formatarPreco(item.subtotal)}</span>

            <button
              type="button"
              onClick={() => enviar(() => removerDoCarrinho(item.produtoId))}
              disabled={ocupado}
              className="text-sm text-red-700 hover:underline disabled:opacity-40"
            >
              Remover
            </button>
          </li>
        ))}
      </ul>

      <div className="mt-6 flex items-center justify-end gap-4 border-t border-gray-200 pt-4">
        <span className="text-gray-600">
          {carrinho.quantidadeTotalItens}{' '}
          {carrinho.quantidadeTotalItens === 1 ? 'unidade' : 'unidades'}
        </span>
        <span className="text-2xl font-bold text-green-700">
          Total: {formatarPreco(carrinho.total)}
        </span>
      </div>
    </section>
  )
}

export default Carrinho
