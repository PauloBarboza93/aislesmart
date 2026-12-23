import { useEffect, useState } from 'react'
import CardProduto from '../componentes/CardProduto.jsx'
import { listarProdutos } from '../servicos/api.js'

// Página inicial (HU-01): produtos em cards, 12 por página.
function Catalogo() {
  const [pagina, setPagina] = useState(0) // a API conta as páginas a partir de 0
  const [resultado, setResultado] = useState(null) // { content, page }
  const [erro, setErro] = useState(null)

  // Busca os produtos sempre que a página muda.
  useEffect(() => {
    listarProdutos({ page: pagina })
      .then((dados) => {
        setResultado(dados)
        setErro(null)
      })
      .catch((e) => setErro(e.message))
  }, [pagina])

  if (erro) return <p className="text-red-700">{erro}</p>
  if (!resultado) return <p className="text-gray-600">Carregando...</p>

  const { content: produtos, page } = resultado

  return (
    <section>
      <h1 className="text-2xl font-bold">Catálogo</h1>
      <p className="mt-1 text-gray-600">{page.totalElements} produtos</p>

      <div className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {produtos.map((produto) => (
          <CardProduto key={produto.id} produto={produto} />
        ))}
      </div>

      {page.totalPages > 1 && (
        <nav className="mt-6 flex items-center justify-center gap-4">
          <button
            type="button"
            onClick={() => setPagina(pagina - 1)}
            disabled={pagina === 0}
            className="rounded border border-gray-300 px-3 py-1 disabled:opacity-40"
          >
            Anterior
          </button>
          <span className="text-gray-600">
            Página {page.number + 1} de {page.totalPages}
          </span>
          <button
            type="button"
            onClick={() => setPagina(pagina + 1)}
            disabled={pagina + 1 >= page.totalPages}
            className="rounded border border-gray-300 px-3 py-1 disabled:opacity-40"
          >
            Próxima
          </button>
        </nav>
      )}
    </section>
  )
}

export default Catalogo
