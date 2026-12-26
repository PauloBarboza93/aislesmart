import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { formatarDataHora, formatarPreco, textoDoStatus } from '../formatos.js'
import { buscarPedido } from '../servicos/api.js'

// Detalhe de um pedido (HU-04 e HU-09). Nome e preço de cada item são os da hora da compra
// (D09): se o preço do produto mudar depois, este pedido continua igual.
function Pedido() {
  const { id } = useParams()
  const [pedido, setPedido] = useState(null)
  const [erro, setErro] = useState(null)

  // Busca o pedido quando a página abre (e se o id do endereço mudar).
  useEffect(() => {
    buscarPedido(id)
      .then((dados) => {
        setPedido(dados)
        setErro(null)
      })
      .catch((e) => setErro(e.message))
  }, [id])

  const voltar = (
    <Link to="/pedidos" className="text-sm text-green-700 hover:underline">
      ← Voltar aos meus pedidos
    </Link>
  )

  if (erro) {
    return (
      <section>
        {voltar}
        <p className="mt-4 text-red-700">{erro}</p>
      </section>
    )
  }
  if (!pedido) return <p className="text-gray-600">Carregando...</p>

  return (
    <section>
      {voltar}

      <div className="mt-4 rounded-lg border border-gray-200 bg-white p-6">
        <div className="flex flex-wrap items-center gap-3">
          <h1 className="text-2xl font-bold">Pedido nº {pedido.id}</h1>
          <span
            className={`rounded-full px-3 py-1 text-sm ${
              pedido.status === 'CANCELADO' ? 'bg-red-50 text-red-700' : 'bg-green-50 text-green-700'
            }`}
          >
            {textoDoStatus(pedido.status)}
          </span>
        </div>
        <p className="mt-1 text-sm text-gray-600">Feito em {formatarDataHora(pedido.criadoEm)}</p>
        <p className="text-sm text-gray-600">
          Status atualizado em {formatarDataHora(pedido.statusAtualizadoEm)}
        </p>

        <table className="mt-6 w-full text-sm">
          <thead>
            <tr className="border-b border-gray-200 text-left text-gray-600">
              <th className="py-2 font-normal">Produto</th>
              <th className="py-2 text-right font-normal">Preço</th>
              <th className="py-2 text-right font-normal">Qtd.</th>
              <th className="py-2 text-right font-normal">Subtotal</th>
            </tr>
          </thead>
          <tbody>
            {pedido.itens.map((item) => (
              <tr key={item.produtoId} className="border-b border-gray-100">
                <td className="py-2">{item.nomeProduto}</td>
                <td className="py-2 text-right">{formatarPreco(item.precoUnitario)}</td>
                <td className="py-2 text-right">{item.quantidade}</td>
                <td className="py-2 text-right">{formatarPreco(item.subtotal)}</td>
              </tr>
            ))}
          </tbody>
        </table>

        <p className="mt-4 text-right text-2xl font-bold text-green-700">
          Total: {formatarPreco(pedido.total)}
        </p>
      </div>
    </section>
  )
}

export default Pedido
