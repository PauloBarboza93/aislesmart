import { useEffect, useRef, useState } from 'react'
import { enviarMensagem } from '../servicos/api.js'
import MensagemChat from './MensagemChat.jsx'

// Nome da conversa guardada no sessionStorage, a memória do navegador que dura enquanto a aba
// estiver aberta. É por isso que a conversa continua na tela depois do F5.
const CHAVE = 'aislesmart-chat'

function novaConversa() {
  // O conversaId separa a memória desta conversa das outras no back-end (04, seção 7.1).
  return { conversaId: crypto.randomUUID(), mensagens: [] }
}

function lerConversaGuardada() {
  const guardada = sessionStorage.getItem(CHAVE)
  if (!guardada) return novaConversa()
  const conversa = JSON.parse(guardada)
  // Se a página foi recarregada no meio de uma resposta, o resto dela não chega mais.
  const mensagens = conversa.mensagens.map((m) =>
    m.escrevendo ? { ...m, escrevendo: false, erro: 'A resposta foi interrompida.' } : m,
  )
  return { ...conversa, mensagens }
}

// Janela do chat com o assistente, no canto da tela, em todas as páginas (HU-05).
function WidgetChat() {
  const [aberto, setAberto] = useState(false)
  // { conversaId, mensagens }. Cada mensagem: { id, autor: 'cliente' ou 'assistente', texto,
  // erro, escrevendo }.
  const [conversa, setConversa] = useState(lerConversaGuardada)
  const [digitado, setDigitado] = useState('')
  const [respondendo, setRespondendo] = useState(false)
  const listaRef = useRef(null) // a lista de mensagens na tela, para rolar até o fim

  useEffect(() => {
    sessionStorage.setItem(CHAVE, JSON.stringify(conversa))
  }, [conversa])

  // Rola até a última mensagem ao abrir a janela e a cada pedaço que chega.
  useEffect(() => {
    if (listaRef.current) listaRef.current.scrollTop = listaRef.current.scrollHeight
  }, [conversa, aberto])

  // Muda só a lista de mensagens; o conversaId continua o mesmo.
  function mudarMensagens(mudar) {
    setConversa((atual) => ({ ...atual, mensagens: mudar(atual.mensagens) }))
  }

  async function enviar(evento) {
    evento.preventDefault() // não recarrega a página
    const texto = digitado.trim()
    if (!texto || respondendo) return

    // Mostra a pergunta e um balão vazio, que vai sendo preenchido com a resposta.
    const respostaId = crypto.randomUUID()
    mudarMensagens((atuais) => [
      ...atuais,
      { id: crypto.randomUUID(), autor: 'cliente', texto },
      { id: respostaId, autor: 'assistente', texto: '', escrevendo: true },
    ])
    setDigitado('')
    setRespondendo(true)

    // Troca só o balão da resposta; os outros continuam iguais.
    function mudarResposta(mudar) {
      mudarMensagens((atuais) => atuais.map((m) => (m.id === respostaId ? mudar(m) : m)))
    }

    let terminou = false
    try {
      await enviarMensagem(conversa.conversaId, texto, (tipo, dados) => {
        if (tipo === 'texto') mudarResposta((m) => ({ ...m, texto: m.texto + dados.conteudo }))
        if (tipo === 'erro') mudarResposta((m) => ({ ...m, erro: dados.mensagem }))
        if (tipo === 'fim' || tipo === 'erro') terminou = true
      })
      if (!terminou) throw new Error('A resposta foi interrompida. Tente de novo.')
    } catch (erro) {
      // Os erros do servidor já vêm em português (criarErro); os do navegador, em inglês.
      const mensagem =
        erro instanceof TypeError ? 'Não foi possível falar com o servidor.' : erro.message
      mudarResposta((m) => ({ ...m, erro: mensagem }))
    } finally {
      mudarResposta((m) => ({ ...m, escrevendo: false }))
      setRespondendo(false)
    }
  }

  if (!aberto) {
    return (
      <button
        type="button"
        onClick={() => setAberto(true)}
        className="fixed right-4 bottom-4 rounded-full bg-green-700 px-5 py-3 text-white shadow-lg"
      >
        Falar com o assistente
      </button>
    )
  }

  return (
    <section
      aria-label="Assistente da AisleSmart"
      className="fixed right-4 bottom-4 flex h-[30rem] max-h-[calc(100vh-2rem)] w-96 max-w-[calc(100vw-2rem)] flex-col rounded-lg border border-gray-200 bg-white shadow-xl"
    >
      <div className="flex items-center justify-between rounded-t-lg bg-green-700 px-4 py-3 text-white">
        <h2 className="font-bold">Assistente</h2>
        <div className="flex gap-4 text-sm">
          <button
            type="button"
            onClick={() => setConversa(novaConversa())}
            disabled={respondendo || conversa.mensagens.length === 0}
            className="underline disabled:opacity-50"
          >
            Nova conversa
          </button>
          <button type="button" onClick={() => setAberto(false)} className="underline">
            Fechar
          </button>
        </div>
      </div>

      <ul ref={listaRef} className="flex flex-1 flex-col gap-2 overflow-y-auto p-4">
        {conversa.mensagens.length === 0 && (
          <li className="text-sm text-gray-600">Olá! Escreva a sua mensagem para começar.</li>
        )}
        {conversa.mensagens.map((mensagem) => (
          <MensagemChat key={mensagem.id} mensagem={mensagem} />
        ))}
      </ul>

      <form onSubmit={enviar} className="flex gap-2 border-t border-gray-200 p-3">
        <input
          type="text"
          value={digitado}
          onChange={(evento) => setDigitado(evento.target.value)}
          maxLength={1000}
          aria-label="Mensagem"
          placeholder="Escreva aqui"
          className="min-w-0 flex-1 rounded border border-gray-300 px-3 py-2 text-sm"
        />
        <button
          type="submit"
          disabled={respondendo || !digitado.trim()}
          className="rounded bg-green-700 px-4 py-2 text-sm text-white disabled:opacity-40"
        >
          Enviar
        </button>
      </form>
    </section>
  )
}

export default WidgetChat
