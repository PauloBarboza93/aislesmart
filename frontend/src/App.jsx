import { useEffect, useState } from 'react'
import { listarCategorias } from './servicos/api.js'

function App() {
  const [categorias, setCategorias] = useState([])
  const [erro, setErro] = useState(null)

  // Busca as categorias uma vez, quando a página abre.
  useEffect(() => {
    listarCategorias()
      .then(setCategorias)
      .catch((e) => setErro(e.message))
  }, [])

  return (
    <main className="min-h-screen bg-gray-50 p-8">
      <h1 className="text-3xl font-bold text-green-700">AisleSmart</h1>
      <p className="mt-2 text-gray-600">
        Loja de alimentos com assistente de compras por IA. Telas em construção.
      </p>

      {erro && <p className="mt-6 text-red-700">{erro}</p>}

      <ul className="mt-6 space-y-2">
        {categorias.map((grupo) => (
          <li key={grupo.id}>
            <strong>{grupo.nome}</strong>: {grupo.subcategorias.length} subcategorias
          </li>
        ))}
      </ul>
    </main>
  )
}

export default App
