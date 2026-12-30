// Todas as chamadas ao back-end ficam neste arquivo (02-Arquitetura, seção 4).
// Os caminhos e os formatos seguem o 04-Contratos de API.

// Faz a requisição e devolve o JSON da resposta.
// Se o back-end responder com erro (Problem Details, 04 seção 3.3), lança um Error
// com a mensagem em português do campo "detail" e guarda o resto da resposta.
async function pedir(caminho, opcoes = {}) {
  let resposta
  try {
    resposta = await fetch(caminho, {
      ...opcoes,
      headers: { 'Content-Type': 'application/json', ...opcoes.headers },
    })
  } catch {
    throw new Error('Não foi possível falar com o servidor.')
  }

  const corpo = await lerJson(resposta)
  if (!resposta.ok) throw criarErro(resposta.status, corpo)
  return corpo
}

// Lê o JSON da resposta; se ela vier vazia ou não for JSON, devolve null.
async function lerJson(resposta) {
  const texto = await resposta.text()
  try {
    return texto ? JSON.parse(texto) : null
  } catch {
    return null
  }
}

function criarErro(status, corpo) {
  const mensagem =
    corpo?.detail ?? 'Não foi possível falar com o servidor. Confira se o back-end está ligado.'
  const erro = new Error(mensagem)
  erro.status = status
  erro.codigo = corpo?.codigo // ex.: "ESTOQUE_INSUFICIENTE"
  erro.dados = corpo // resposta inteira (ex.: produtoId, estoqueDisponivel)
  return erro
}

// ---------- Catálogo (04, seção 4) ----------

// Grupos com as subcategorias, em ordem alfabética (4.1).
export function listarCategorias() {
  return pedir('/api/categorias')
}

// Lista de produtos em páginas (4.2). Todos os filtros são opcionais:
// busca (texto), categoriaId (grupo ou subcategoria) e page (começa em 0).
// Devolve { content: [produtos], page: { size, number, totalElements, totalPages } }.
export function listarProdutos({ busca, categoriaId, page } = {}) {
  const parametros = new URLSearchParams()
  if (busca) parametros.set('busca', busca)
  if (categoriaId) parametros.set('categoriaId', categoriaId)
  if (page) parametros.set('page', page)
  const consulta = parametros.toString()
  return pedir(consulta ? `/api/produtos?${consulta}` : '/api/produtos')
}

// Detalhe completo de um produto (4.3). Produto que não existe → erro 404 PRODUTO_NAO_ENCONTRADO.
export function buscarProduto(id) {
  return pedir(`/api/produtos/${id}`)
}

// ---------- Carrinho (04, seção 5) ----------

// Carrinho atual da usuária de teste (5.1). Nunca dá 404: é criado na primeira consulta.
// Devolve { itens, quantidadeTotalItens, total, atualizadoEm }.
export function verCarrinho() {
  return pedir('/api/carrinho')
}

// Adiciona um produto ao carrinho (5.2). Se ele já estiver lá, o back-end soma a quantidade.
// Devolve o carrinho atualizado. Erros possíveis: 409 PRODUTO_INDISPONIVEL e 409 ESTOQUE_INSUFICIENTE.
export function adicionarAoCarrinho(produtoId, quantidade) {
  return pedir('/api/carrinho/itens', {
    method: 'POST',
    body: JSON.stringify({ produtoId, quantidade }),
  })
}

// Define a quantidade exata de um item que já está no carrinho (5.3). Devolve o carrinho atualizado.
export function alterarQuantidade(produtoId, quantidade) {
  return pedir(`/api/carrinho/itens/${produtoId}`, {
    method: 'PUT',
    body: JSON.stringify({ quantidade }),
  })
}

// Tira o item do carrinho (5.4). Devolve o carrinho atualizado, já com o novo total.
export function removerDoCarrinho(produtoId) {
  return pedir(`/api/carrinho/itens/${produtoId}`, { method: 'DELETE' })
}

// ---------- Pedidos (04, seção 6) ----------

// Fecha o carrinho e cria o pedido simulado (6.1). Não tem corpo: usa o carrinho do usuário.
// Devolve o pedido criado (formato da seção 6.3). Erros: 409 CARRINHO_VAZIO e
// 409 ESTOQUE_INSUFICIENTE, com a lista "itens" ([{ produtoId, estoqueDisponivel }]) em erro.dados.
export function fecharPedido() {
  return pedir('/api/pedidos', { method: 'POST' })
}

// Pedidos da usuária, do mais novo para o mais antigo (6.2).
// Cada um: { id, status, total, quantidadeItens, criadoEm }.
export function listarPedidos() {
  return pedir('/api/pedidos')
}

// Detalhe de um pedido (6.3): itens com nome e preço copiados na hora da compra (D09).
// Pedido inexistente ou de outro usuário → erro 404 PEDIDO_NAO_ENCONTRADO (C12).
export function buscarPedido(id) {
  return pedir(`/api/pedidos/${id}`)
}

// ---------- Chat com o assistente (04, seção 7) ----------

// Envia a mensagem e chama aoReceberEvento(tipo, dados) para cada evento que chega:
// "texto" ({ conteudo }), várias vezes, e por último "fim" ou "erro" ({ codigo, mensagem }).
// Não usa a função pedir porque a resposta chega aos poucos, e não num JSON só.
export async function enviarMensagem(conversaId, mensagem, aoReceberEvento) {
  const resposta = await fetch('/api/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'text/event-stream' },
    body: JSON.stringify({ conversaId, mensagem }),
  })
  if (!resposta.ok) throw criarErro(resposta.status, await lerJson(resposta))

  const leitor = resposta.body.pipeThrough(new TextDecoderStream()).getReader()
  let sobra = ''
  while (true) {
    const { value, done } = await leitor.read()
    if (done) break
    // Uma linha em branco separa os eventos. O último bloco pode ter chegado pela metade,
    // então fica guardado até o resto chegar.
    sobra += value
    const blocos = sobra.split('\n\n')
    sobra = blocos.pop()
    for (const bloco of blocos) {
      const tipo = bloco.match(/^event:(.*)$/m)?.[1].trim()
      const dados = bloco.match(/^data:(.*)$/m)?.[1]
      if (tipo && dados) aoReceberEvento(tipo, JSON.parse(dados))
    }
  }
}
