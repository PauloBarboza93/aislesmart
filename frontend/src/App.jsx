import { Route, Routes } from 'react-router'
import WidgetChat from './chat/WidgetChat.jsx'
import Cabecalho from './componentes/Cabecalho.jsx'
import Carrinho from './paginas/Carrinho.jsx'
import Catalogo from './paginas/Catalogo.jsx'
import Pedido from './paginas/Pedido.jsx'
import Pedidos from './paginas/Pedidos.jsx'
import Produto from './paginas/Produto.jsx'

// Diz qual página aparece em cada endereço (02-Arquitetura, seção 4).
function App() {
  return (
    <div className="min-h-screen bg-gray-50">
      <Cabecalho />
      <main className="mx-auto max-w-5xl p-6">
        <Routes>
          <Route path="/" element={<Catalogo />} />
          <Route path="/produtos/:id" element={<Produto />} />
          <Route path="/carrinho" element={<Carrinho />} />
          <Route path="/pedidos" element={<Pedidos />} />
          <Route path="/pedidos/:id" element={<Pedido />} />
          <Route path="*" element={<p>Página não encontrada.</p>} />
        </Routes>
      </main>
      {/* Fora das rotas: aparece em todas as páginas e a conversa continua ao trocar de página. */}
      <WidgetChat />
    </div>
  )
}

export default App
