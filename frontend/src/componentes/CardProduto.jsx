import { Link } from 'react-router'
import { formatarEmbalagem, formatarPreco } from '../formatos.js'

// Um produto na lista do catálogo (HU-01). O card inteiro é um link para o detalhe.
function CardProduto({ produto }) {
  return (
    <Link
      to={`/produtos/${produto.id}`}
      className="flex flex-col rounded-lg border border-gray-200 bg-white p-4 hover:border-green-600"
    >
      <span className="text-xs text-gray-500">{produto.categoria.nome}</span>
      <span className="mt-1 font-semibold">{produto.nome}</span>
      <span className="text-sm text-gray-600">
        {produto.marca} · {formatarEmbalagem(produto.quantidadeEmbalagem, produto.unidade)}
      </span>
      <span className="mt-auto pt-3 text-lg font-bold text-green-700">
        {formatarPreco(produto.preco)}
      </span>
      {!produto.disponivel && (
        <span className="mt-1 text-sm font-semibold text-red-700">Sem estoque</span>
      )}
    </Link>
  )
}

export default CardProduto
