import { useEffect, useState } from 'react'
import { listarCategorias } from '../servicos/api.js'

// Página inicial (HU-01). Por enquanto mostra só os grupos de categorias.
function Catalogo() {
  const [categorias, setCategorias] = useState([])
  const [erro, setErro] = useState(null)

  // Busca as categorias uma vez, quando a página abre.
  useEffect(() => {
    listarCategorias()
      .then(setCategorias)
      .catch((e) => setErro(e.message))
  }, [])

  return (
    <section>
      <h1 className="text-2xl font-bold">Catálogo</h1>
      <p className="mt-1 text-gray-600">Em construção.</p>

      {erro && <p className="mt-6 text-red-700">{erro}</p>}

      <ul className="mt-6 space-y-2">
        {categorias.map((grupo) => (
          <li key={grupo.id}>
            <strong>{grupo.nome}</strong>: {grupo.subcategorias.length} subcategorias
          </li>
        ))}
      </ul>
    </section>
  )
}

export default Catalogo
