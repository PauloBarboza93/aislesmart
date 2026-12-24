import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { formatarData, formatarEmbalagem, formatarPreco } from '../formatos.js'
import { buscarProduto } from '../servicos/api.js'

// Detalhe de um produto (HU-02). O número vem do endereço: /produtos/5 → id "5".
function Produto() {
  const { id } = useParams()
  const [produto, setProduto] = useState(null)
  const [erro, setErro] = useState(null)

  // Busca o produto quando a página abre (e se o id do endereço mudar).
  useEffect(() => {
    buscarProduto(id)
      .then((dados) => {
        setProduto(dados)
        setErro(null)
      })
      .catch((e) => setErro(e.message))
  }, [id])

  const voltar = (
    <Link to="/" className="text-sm text-green-700 hover:underline">
      ← Voltar ao catálogo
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
  if (!produto) return <p className="text-gray-600">Carregando...</p>

  const { alergenicos } = produto
  const atributos = Object.entries(produto.atributos) // { torra: "média" } → [["torra", "média"]]

  return (
    <section>
      {voltar}

      <div className="mt-4 rounded-lg border border-gray-200 bg-white p-6">
        <span className="text-sm text-gray-500">
          {produto.categoria.grupo} › {produto.categoria.nome}
        </span>
        <h1 className="mt-1 text-2xl font-bold">{produto.nome}</h1>
        <p className="text-gray-600">
          {produto.marca} · {formatarEmbalagem(produto.quantidadeEmbalagem, produto.unidade)}
        </p>

        <p className="mt-4 text-3xl font-bold text-green-700">{formatarPreco(produto.preco)}</p>
        {produto.disponivel ? (
          <p className="mt-1 text-sm text-gray-600">{produto.estoque} em estoque</p>
        ) : (
          <p className="mt-1 font-semibold text-red-700">Indisponível</p>
        )}

        <p className="mt-6">{produto.descricao}</p>

        <dl className="mt-6 space-y-3 text-sm">
          <div>
            <dt className="font-semibold">Ingredientes</dt>
            <dd className="text-gray-700">{produto.ingredientes}</dd>
          </div>
          <div>
            <dt className="font-semibold">Lactose e glúten</dt>
            <dd className="text-gray-700">
              {produto.contemLactose ? 'Contém lactose' : 'Não contém lactose'} ·{' '}
              {produto.contemGluten ? 'Contém glúten' : 'Não contém glúten'}
            </dd>
          </div>
          <div>
            <dt className="font-semibold">Alergênicos</dt>
            <dd className="text-gray-700">
              {alergenicos.contem.length === 0 && alergenicos.podeConter.length === 0 && (
                <span>Nenhum informado.</span>
              )}
              {alergenicos.contem.length > 0 && (
                <span className="block">Contém: {alergenicos.contem.join(', ')}</span>
              )}
              {alergenicos.podeConter.length > 0 && (
                <span className="block">Pode conter: {alergenicos.podeConter.join(', ')}</span>
              )}
            </dd>
          </div>
          {atributos.length > 0 && (
            <div>
              <dt className="font-semibold">Características</dt>
              <dd className="text-gray-700">
                {atributos.map(([nome, valor]) => (
                  <span key={nome} className="block">
                    {nome}: {String(valor)}
                  </span>
                ))}
              </dd>
            </div>
          )}
          <div>
            <dt className="font-semibold">Validade</dt>
            <dd className="text-gray-700">{formatarData(produto.dataValidade)}</dd>
          </div>
        </dl>
      </div>
    </section>
  )
}

export default Produto
