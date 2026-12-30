// Um balão da conversa: verde à direita (cliente) ou cinza à esquerda (assistente).
// O erro aparece embaixo do texto que já tinha chegado (04-Contratos de API, seção 7.2).
function MensagemChat({ mensagem }) {
  const doCliente = mensagem.autor === 'cliente'
  const esperando = !doCliente && !mensagem.texto && !mensagem.erro

  return (
    <li
      className={`max-w-[85%] rounded-lg px-3 py-2 text-sm break-words whitespace-pre-wrap ${
        doCliente ? 'self-end bg-green-700 text-white' : 'self-start bg-gray-100 text-gray-900'
      }`}
    >
      {esperando ? <span className="text-gray-500">Escrevendo...</span> : mensagem.texto}
      {mensagem.erro && <p className="text-red-700">{mensagem.erro}</p>}
    </li>
  )
}

export default MensagemChat
