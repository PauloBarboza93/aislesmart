import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { formatarData, formatarEmbalagem, formatarPreco } from '../formatos.js'
import { useCarrinho } from '../contextos/carrinho.js'
import { adicionarAoCarrinho, buscarProduto } from '../servicos/api.js'

// Detalhe de um produto (HU-02). O número vem do endereço: /produtos/5 → id "5".
function Produto() {
  const { id } = useParams()
  const { atualizarQuantidade } = useCarrinho()
  const [produto, setProduto] = useState(null)
  const [erro, setErro] = useState(null)
  const [quantidade, setQuantidade] = useState('1') // texto da caixa; vira número ao enviar
  const [enviando, setEnviando] = useState(false)
  const [aviso, setAviso] = useState(null) // { tipo: 'sucesso' | 'erro', texto }

  // Busca o produto quando a página abre (e se o id do endereço mudar).
  useEffect(() => {
    buscarProduto(id)
      .then((dados) => {
        setProduto(dados)
        setErro(null)
      })
      .catch((e) => setErro(e.message))
  }, [id])

  // Adiciona ao carrinho e mostra o resultado (HU-02 e HU-03).
  function adicionar() {
    const qtd = Number(quantidade)
    setEnviando(true)
    setAviso(null)
    adicionarAoCarrinho(produto.id, qtd)
      .then((carrinho) => {
        atualizarQuantidade(carrinho.quantidadeTotalItens) // o número do cabeçalho muda na hora
        setAviso({
          tipo: 'sucesso',
          texto: `${qtd} ${qtd === 1 ? 'unidade adicionada' : 'unidades adicionadas'} ao carrinho.`,
        })
      })
      .catch((e) => setAviso({ tipo: 'erro', texto: e.message })) // ex.: "Só há 2 unidades de ..."
      .finally(() => setEnviando(false))
  }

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
  // Mesma regra do back-end (04, seção 5.2): número inteiro de 1 a 99.
  const qtd = Number(quantidade)
  const quantidadeValida = Number.isInteger(qtd) && qtd >= 1 && qtd <= 99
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

        <div className="mt-4 flex items-center gap-3">
          <label htmlFor="quantidade" className="text-sm text-gray-600">
            Quantidade
          </label>
          <input
            id="quantidade"
            type="number"
            min={1}
            max={99}
            value={quantidade}
            onChange={(e) => {
              setQuantidade(e.target.value)
              setAviso(null) // o aviso antigo não vale mais para a nova quantidade
            }}
            disabled={!produto.disponivel}
            className="w-20 rounded border border-gray-300 px-2 py-1 disabled:bg-gray-100"
          />
          <button
            type="button"
            onClick={adicionar}
            disabled={!produto.disponivel || !quantidadeValida || enviando}
            className="rounded bg-green-700 px-4 py-2 text-white disabled:opacity-40"
          >
            {enviando ? 'Adicionando...' : 'Adicionar ao carrinho'}
          </button>
        </div>
        {!quantidadeValida && produto.disponivel && (
          <p className="mt-2 text-sm text-red-700">Escolha uma quantidade de 1 a 99.</p>
        )}
        {aviso?.tipo === 'sucesso' && (
          <p className="mt-2 text-sm text-green-700">
            {aviso.texto}{' '}
            <Link to="/carrinho" className="font-semibold underline">
              Ver carrinho
            </Link>
          </p>
        )}
        {aviso?.tipo === 'erro' && <p className="mt-2 text-sm text-red-700">{aviso.texto}</p>}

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
