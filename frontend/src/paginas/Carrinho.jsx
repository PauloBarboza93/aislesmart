import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { useCarrinho } from '../contextos/carrinho.js'
import { formatarEmbalagem, formatarPreco } from '../formatos.js'
import { alterarQuantidade, fecharPedido, removerDoCarrinho, verCarrinho } from '../servicos/api.js'

// Carrinho (HU-03): itens, quantidades, subtotais e total. Fechar o pedido (HU-04).
function Carrinho() {
  const { atualizarQuantidade } = useCarrinho()
  const [carrinho, setCarrinho] = useState(null) // { itens, quantidadeTotalItens, total }
  const [erro, setErro] = useState(null)
  const [ocupado, setOcupado] = useState(false) // true enquanto uma alteração está sendo enviada
  const [semEstoque, setSemEstoque] = useState([]) // itens recusados ao fechar o pedido
  const [pedidoCriado, setPedidoCriado] = useState(null) // pedido devolvido pelo back-end

  // Busca o carrinho quando a página abre.
  useEffect(() => {
    verCarrinho()
      .then((dados) => {
        setCarrinho(dados)
        atualizarQuantidade(dados.quantidadeTotalItens)
      })
      .catch((e) => setErro(e.message))
  }, [atualizarQuantidade]) // atualizarQuantidade nunca muda, então isto roda uma vez só

  // Guarda o carrinho que o back-end devolveu e atualiza o número do cabeçalho.
  function mostrar(dados) {
    setCarrinho(dados)
    atualizarQuantidade(dados.quantidadeTotalItens)
  }

  // Toda alteração devolve o carrinho inteiro já recalculado pelo back-end (subtotais e total).
  function enviar(acao) {
    setOcupado(true)
    setErro(null)
    setSemEstoque([])
    acao()
      .then(mostrar)
      .catch((e) => setErro(e.message)) // ex.: "Só há 3 unidades de Café em estoque."
      .finally(() => setOcupado(false))
  }

  // Fecha o pedido (HU-04). O back-end confere o estoque de todos os itens, cria o pedido,
  // baixa o estoque e esvazia o carrinho, tudo numa transação só (04, seção 6.1).
  function fechar() {
    setOcupado(true)
    setErro(null)
    setSemEstoque([])
    fecharPedido()
      .then((pedido) => {
        setPedidoCriado(pedido)
        atualizarQuantidade(0) // o back-end esvaziou o carrinho
      })
      .catch((e) => {
        setErro(e.message) // ex.: "Alguns itens não têm estoque suficiente."
        if (e.codigo === 'ESTOQUE_INSUFICIENTE') setSemEstoque(e.dados.itens)
      })
      .finally(() => setOcupado(false))
  }

  if (pedidoCriado) {
    return (
      <section>
        <h1 className="text-2xl font-bold">Pedido recebido!</h1>
        <p className="mt-4 text-gray-700">
          Pedido nº {pedidoCriado.id} · Total: {formatarPreco(pedidoCriado.total)}
        </p>
        <p className="mt-1 text-gray-600">O carrinho foi esvaziado e o estoque já foi atualizado.</p>
        <div className="mt-4 flex gap-4">
          <Link to="/pedidos" className="text-green-700 hover:underline">
            Ver meus pedidos
          </Link>
          <Link to="/" className="text-green-700 hover:underline">
            Continuar comprando
          </Link>
        </div>
      </section>
    )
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

  const temIndisponivel = carrinho.itens.some((item) => !item.disponivel)

  // O erro de estoque só traz o id do produto; o nome vem do próprio carrinho.
  function nomeDoProduto(produtoId) {
    return carrinho.itens.find((item) => item.produtoId === produtoId)?.nome ?? `Produto ${produtoId}`
  }

  return (
    <section>
      <h1 className="text-2xl font-bold">Carrinho</h1>
      {erro && <p className="mt-4 text-red-700">{erro}</p>}
      {semEstoque.length > 0 && (
        <ul className="mt-2 list-disc pl-6 text-sm text-red-700">
          {semEstoque.map((problema) => (
            <li key={problema.produtoId}>
              {nomeDoProduto(problema.produtoId)}:{' '}
              {problema.estoqueDisponivel === 0
                ? 'sem estoque'
                : `só há ${problema.estoqueDisponivel} em estoque`}
            </li>
          ))}
        </ul>
      )}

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

      <div className="mt-4 flex flex-col items-end gap-1">
        <button
          type="button"
          onClick={fechar}
          disabled={ocupado || temIndisponivel}
          className="rounded bg-green-700 px-6 py-2 text-white disabled:opacity-40"
        >
          {ocupado ? 'Aguarde...' : 'Fechar pedido'}
        </button>
        {temIndisponivel && (
          <p className="text-sm text-red-700">Remova os itens indisponíveis para fechar o pedido.</p>
        )}
      </div>
    </section>
  )
}

export default Carrinho
