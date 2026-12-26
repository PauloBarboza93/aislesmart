import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { formatarDataHora, formatarPreco, textoDoStatus } from '../formatos.js'
import { listarPedidos } from '../servicos/api.js'

// Meus pedidos (HU-09): do mais novo para o mais antigo, como o back-end já manda.
// Cada pedido é um link para o detalhe (/pedidos/10).
function Pedidos() {
  const [pedidos, setPedidos] = useState(null)
  const [erro, setErro] = useState(null)

  // Busca os pedidos quando a página abre.
  useEffect(() => {
    listarPedidos()
      .then(setPedidos)
      .catch((e) => setErro(e.message))
  }, [])

  if (erro) return <p className="text-red-700">{erro}</p>
  if (!pedidos) return <p className="text-gray-600">Carregando...</p>

  return (
    <section>
      <h1 className="text-2xl font-bold">Meus pedidos</h1>

      {pedidos.length === 0 ? (
        <>
          <p className="mt-4 text-gray-600">Você ainda não fez nenhum pedido.</p>
          <Link to="/" className="mt-2 inline-block text-green-700 hover:underline">
            Ir para o catálogo
          </Link>
        </>
      ) : (
        <ul className="mt-4 space-y-3">
          {pedidos.map((pedido) => (
            <li key={pedido.id}>
              <Link
                to={`/pedidos/${pedido.id}`}
                className="flex flex-wrap items-center gap-4 rounded-lg border border-gray-200 bg-white p-4 hover:border-green-600"
              >
              <div className="min-w-48 flex-1">
                <p className="font-semibold">Pedido nº {pedido.id}</p>
                <p className="text-sm text-gray-600">{formatarDataHora(pedido.criadoEm)}</p>
              </div>
              <span
                className={`rounded-full px-3 py-1 text-sm ${
                  pedido.status === 'CANCELADO'
                    ? 'bg-red-50 text-red-700'
                    : 'bg-green-50 text-green-700'
                }`}
              >
                {textoDoStatus(pedido.status)}
              </span>
              <span className="w-24 text-right text-sm text-gray-600">
                {pedido.quantidadeItens} {pedido.quantidadeItens === 1 ? 'unidade' : 'unidades'}
              </span>
              <span className="w-28 text-right font-semibold">{formatarPreco(pedido.total)}</span>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

export default Pedidos
