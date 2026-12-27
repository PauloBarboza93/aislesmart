import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import './index.css'
import App from './App.jsx'
import CarrinhoProvider from './contextos/CarrinhoProvider.jsx'

// O BrowserRouter liga as rotas ao endereço do navegador (React Router, modo declarativo).
// O CarrinhoProvider deixa a quantidade de itens do carrinho disponível para todas as páginas.
createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <CarrinhoProvider>
        <App />
      </CarrinhoProvider>
    </BrowserRouter>
  </StrictMode>,
)
