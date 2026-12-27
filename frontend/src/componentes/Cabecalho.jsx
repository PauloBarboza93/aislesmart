import { Link, NavLink } from 'react-router'
import { useCarrinho } from '../contextos/carrinho.js'

// Deixa o link da página atual em verde e negrito.
function estiloDoLink({ isActive }) {
  return isActive ? 'font-semibold text-green-700' : 'text-gray-600 hover:text-green-700'
}

function Cabecalho() {
  const { quantidadeNoCarrinho } = useCarrinho()

  return (
    <header className="border-b border-gray-200 bg-white">
      <nav className="mx-auto flex max-w-5xl items-center gap-6 px-6 py-4">
        <Link to="/" className="text-2xl font-bold text-green-700">
          AisleSmart
        </Link>
        <NavLink to="/" end className={estiloDoLink}>
          Catálogo
        </NavLink>
        <NavLink to="/carrinho" className={estiloDoLink}>
          Carrinho
          {quantidadeNoCarrinho > 0 && (
            <span className="ml-1 rounded-full bg-green-700 px-2 py-0.5 text-xs font-semibold text-white">
              {quantidadeNoCarrinho}
            </span>
          )}
        </NavLink>
        <NavLink to="/pedidos" className={estiloDoLink}>
          Meus pedidos
        </NavLink>
      </nav>
    </header>
  )
}

export default Cabecalho
