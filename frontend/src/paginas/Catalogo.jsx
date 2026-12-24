import { useEffect, useState } from 'react'
import CardProduto from '../componentes/CardProduto.jsx'
import { listarCategorias, listarProdutos } from '../servicos/api.js'

// Página inicial (HU-01): busca, filtro por categoria e produtos em cards, 12 por página.
function Catalogo() {
  const [categorias, setCategorias] = useState([])
  const [textoDigitado, setTextoDigitado] = useState('') // o que está na caixa de busca
  const [busca, setBusca] = useState('') // o texto que foi buscado de fato
  const [categoriaId, setCategoriaId] = useState('') // '' = todas as categorias
  const [pagina, setPagina] = useState(0) // a API conta as páginas a partir de 0
  const [resultado, setResultado] = useState(null) // { content, page }
  const [erro, setErro] = useState(null)

  // Busca as categorias uma vez, para montar o menu do filtro.
  useEffect(() => {
    listarCategorias()
      .then(setCategorias)
      .catch((e) => setErro(e.message))
  }, [])

  // Busca os produtos sempre que a busca, a categoria ou a página mudam.
  useEffect(() => {
    listarProdutos({ busca, categoriaId, page: pagina })
      .then((dados) => {
        setResultado(dados)
        setErro(null)
      })
      .catch((e) => setErro(e.message))
  }, [busca, categoriaId, pagina])

  // A busca só acontece ao apertar Enter ou o botão, não a cada letra digitada.
  function buscar(evento) {
    evento.preventDefault() // impede o formulário de recarregar a página
    setBusca(textoDigitado.trim())
    setPagina(0)
  }

  function trocarCategoria(evento) {
    setCategoriaId(evento.target.value)
    setPagina(0)
  }

  function limparFiltros() {
    setTextoDigitado('')
    setBusca('')
    setCategoriaId('')
    setPagina(0)
  }

  const temFiltro = busca !== '' || categoriaId !== ''

  return (
    <section>
      <h1 className="text-2xl font-bold">Catálogo</h1>

      <div className="mt-4 flex flex-wrap items-center gap-3">
        <form onSubmit={buscar} className="flex gap-2">
          <input
            type="search"
            value={textoDigitado}
            onChange={(e) => setTextoDigitado(e.target.value)}
            maxLength={60}
            placeholder="Buscar por nome ou marca"
            className="w-64 rounded border border-gray-300 bg-white px-3 py-1"
          />
          <button type="submit" className="rounded bg-green-700 px-3 py-1 text-white">
            Buscar
          </button>
        </form>

        <select
          value={categoriaId}
          onChange={trocarCategoria}
          className="rounded border border-gray-300 bg-white px-3 py-1"
        >
          <option value="">Todas as categorias</option>
          {categorias.map((grupo) => (
            <optgroup key={grupo.id} label={grupo.nome}>
              <option value={grupo.id}>{grupo.nome} (todas)</option>
              {grupo.subcategorias.map((sub) => (
                <option key={sub.id} value={sub.id}>
                  {sub.nome}
                </option>
              ))}
            </optgroup>
          ))}
        </select>

        {temFiltro && (
          <button type="button" onClick={limparFiltros} className="text-sm text-gray-600 underline">
            Limpar filtros
          </button>
        )}
      </div>

      {erro && <p className="mt-6 text-red-700">{erro}</p>}
      {!erro && !resultado && <p className="mt-6 text-gray-600">Carregando...</p>}

      {!erro && resultado && (
        <>
          <p className="mt-4 text-gray-600">
            {resultado.page.totalElements}{' '}
            {resultado.page.totalElements === 1 ? 'produto' : 'produtos'}
          </p>

          {resultado.content.length === 0 && (
            <p className="mt-6 text-gray-600">Nenhum produto encontrado.</p>
          )}

          <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {resultado.content.map((produto) => (
              <CardProduto key={produto.id} produto={produto} />
            ))}
          </div>

          {resultado.page.totalPages > 1 && (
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
                Página {resultado.page.number + 1} de {resultado.page.totalPages}
              </span>
              <button
                type="button"
                onClick={() => setPagina(pagina + 1)}
                disabled={pagina + 1 >= resultado.page.totalPages}
                className="rounded border border-gray-300 px-3 py-1 disabled:opacity-40"
              >
                Próxima
              </button>
            </nav>
          )}
        </>
      )}
    </section>
  )
}

export default Catalogo
