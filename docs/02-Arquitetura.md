# 02-Arquitetura — AisleSmart

Nov 12, 2026

## Como ler este documento

Este documento descreve **como** o AisleSmart é organizado por dentro: quais partes existem, como elas conversam e onde cada uma roda. O 01-PRD diz **o que** construir; este diz como montar.

- **Status:** rascunho v0.13, em revisão por Paulo Oliveira. v0.13 (01/01/2027): modelo de embeddings trocado do `nomic-embed-text` para o `embeddinggemma` (seções 1, 2 e 6, ADR 14). v0.12 (31/12/2026): chat pronto na fase 5: versão do Spring AI (seção 1), pastas do assistente e do chat (seções 3 e 4) e o caminho atual de uma pergunta (seção 5). v0.11 (27/12/2026): o Ollama roda no WSL2, e não mais direto no Windows (seções 2 e 7, ADR 02). v0.10 (27/12/2026): seção 4 alinhada ao código das telas da loja, já pronto na fase 4 (páginas, `formatos.js` e Context do carrinho). v0.9 (19/12/2026): React Router aprovado para as rotas do front-end (versão 8, modo declarativo), seção 4. v0.8 (06/12/2026): versão do Spring Boot fixada em 4.1.3, a usada no esqueleto do back-end. v0.7 (03/12/2026): versão do PostgreSQL (18) e arquivo .env.example, como no docker-compose.yml da fase 4. v0.6 (02/12/2026): modelo base do fine-tuning registrado como respondido (07, M07). v0.5 (01/12/2026): instruções para a IA de código no arquivo AGENTS.md (ADR 13). v0.4 (30/11/2026): pasta do banco ajustada para o Flyway (03, D16). v0.3 (20/11/2026): o modelo ajustado classifica a intenção para o roteador, em vez de extrair filtros (07-Machine Learning, M01).
- **Base:** decisões tomadas na seção 8 do 01-PRD.
- **Siglas:** toda sigla aparece com o significado entre parênteses; o glossário completo está na seção 11 do 01-PRD.
- **Próximo documento:** 03-Modelo de dados.

> **Para iniciante:** arquitetura é a "planta da casa" do software. A IA de código vai seguir esta planta. Se uma parte não estiver descrita aqui, ela vai construir do jeito dela.

## 1. Decisões de base e versões

A arquitetura parte de cinco decisões já tomadas no PRD (Product Requirements Document, documento de requisitos do produto) e de uma regra de versões: o Spring AI 2.0 só funciona com Spring Boot 4.

| Decisão | Escolha | Motivo |
| --- | --- | --- |
| Arquitetura | Monólito modular | Um único back-end é mais simples de rodar, testar e depurar no primeiro projeto |
| LLM | Ollama, local | Sem custo; a RTX 4060 (8 GB de VRAM, a memória da placa de vídeo) roda modelos de 7 a 8B (bilhões de parâmetros) |
| Usuário | Fixo de teste | Foco na IA, sem tela de login |
| Demo | Vídeo + GitHub | Sem custo de servidor |
| Machine Learning (Parte B) | Python, na pasta ml/ do mesmo repositório | Python é o padrão da área de ML (Machine Learning, aprendizado de máquina) |

**Versões**

| Peça | Versão | Observação |
| --- | --- | --- |
| Java | 21 | O Spring AI 2.0 pede Java 21 para desenvolvimento |
| Spring Boot | 4.1.3 | O Spring AI 2.0 dá suporte só ao Spring Boot 4.0.x e 4.1.x: não roda no 3.x. A 4.2 só funciona com o Spring AI 2.1, então os dois precisariam subir juntos |
| Spring AI | 2.0.4 | Linha 2.0, a do Spring Boot 4.1. A 2.1 já exige o Spring Boot 4.2 |
| Node.js | LTS | Para o front-end |
| React + Vite + Tailwind | Atuais | JavaScript, sem TypeScript |
| PostgreSQL + pgvector | 18 (imagem Docker `pgvector/pgvector:pg18`) | Banco da loja e banco vetorial no mesmo lugar |
| Ollama | Atual | Modelos `qwen3:8b` (chat) e `embeddinggemma` (embeddings) |
| Python | 3.x | Conferir a versão exigida pelo Unsloth antes de instalar |
| scikit-learn, Transformers, Datasets, Unsloth | Atuais | Bibliotecas de ML da Parte B |

Fontes das versões: [anúncio do Spring AI 2.0 GA](https://spring.io/blog/2026/06/12/spring-ai-2-0-0-GA-available-now/) e [Spring AI 2.0.0-M1](https://spring.io/blog/2025/12/11/spring-ai-2-0-0-M1-available-now/).

## 2. Componentes

Tudo roda no seu computador: o navegador com o front-end, um único back-end com quatro módulos, o banco PostgreSQL e o Ollama. Os notebooks Python da Parte B ficam à parte e só entregam o modelo treinado, que passa a rodar no Ollama (seção 8).

```mermaid
flowchart TB
    F["Front-end (navegador)<br/>React + Vite + Tailwind · porta 5173"]
    subgraph B["Back-end · monólito Spring Boot 4 (porta 8080)"]
        direction LR
        CAT["Catálogo<br/>produtos e busca"]
        CAR["Carrinho<br/>itens e total"]
        PED["Pedidos<br/>pedido simulado"]
        AS["Assistente IA<br/>agentes + servidor MCP"]
    end
    F -->|HTTP/JSON e streaming| B
    CAT & CAR & PED -->|JPA| DB[("PostgreSQL + pgvector<br/>Docker · porta 5432")]
    AS -->|vetores| DB
    AS -->|chat e embeddings| OL["Ollama (WSL2, GPU)<br/>qwen3:8b + embeddinggemma"]
    ML["Parte B: ML em Python<br/>WSL2 · treina o modelo ajustado"] -.->|modelo treinado| OL
```

O módulo Assistente IA é o único que conversa com o Ollama. Os demais módulos são a loja comum e funcionam mesmo com o Ollama desligado.

## 3. Módulos do back-end

O back-end é um **monólito modular**: um único projeto Spring Boot, dividido em pacotes que funcionam como módulos independentes. Um monólito bem dividido é mais fácil de separar em serviços depois, porque as fronteiras já estão limpas ([guia de Spring Modulith](https://stevenpg.com/posts/ultimate-guide-spring-modulith/)).

| Módulo | Responsabilidade | Histórias do PRD |
| --- | --- | --- |
| `catalogo` | Produtos, categorias, busca e estoque | HU-01, HU-02 |
| `carrinho` | Itens, quantidades e total | HU-03 |
| `pedidos` | Pedido simulado, status e baixa de estoque | HU-04, HU-09 |
| `assistente` | Chat, RAG, agentes e ferramentas da IA | HU-05 a HU-09 |
| `compartilhado` | Configuração, tratamento de erros, usuário fixo | Todas |

**Regras entre módulos**

1. Um módulo só usa outro pela classe `Service` pública dele. Nunca acessa o `Repository` (banco) de outro módulo.
2. O módulo `assistente` não acessa o banco da loja diretamente. Ele usa ferramentas, e as ferramentas chamam os `Service` de catálogo, carrinho e pedidos.
3. Os módulos da loja não sabem que a IA existe: nenhum deles depende do `assistente`.

**Estrutura de pastas (proposta)**

```
backend/
  pom.xml
  src/main/java/br/com/aislesmart/
    AisleSmartApplication.java
    catalogo/
      ProdutoController.java
      CatalogoService.java      <- porta de entrada pública
      Produto.java
      ProdutoRepository.java
    carrinho/                   (mesmo padrão)
    pedidos/                    (mesmo padrão)
    assistente/
      ChatController.java
      AssistenteService.java    conversa com o LLM, erros e tempo limite
      MemoriaConfig.java        memória do chat: as 10 últimas mensagens
      rag/                      ingestão e busca nos documentos
      agentes/                  roteador, produtos, políticas, pedidos
      ferramentas/              estoque, carrinho, pedido (@Tool)
    compartilhado/
  src/main/resources/
    application.yml
    politicas/                  trocas.md, entrega.md, validade.md, pagamento.md
    db/migration/               arquivos do Flyway: tabelas e dados de exemplo (03, seção 7.1)
```

> **Para iniciante:** *Controller* recebe as requisições do front-end; *Service* tem as regras de negócio; *Repository* fala com o banco. Essa divisão em camadas é o padrão mais comum em Spring Boot.

## 4. Front-end

O front-end é uma aplicação React criada com Vite, estilizada com Tailwind e escrita em JavaScript. Ele não tem regra de negócio: só mostra dados e chama a API do back-end.

```
frontend/
  package.json
  vite.config.js              proxy: /api -> localhost:8080
  src/
    main.jsx                  BrowserRouter + CarrinhoProvider envolvendo o App
    App.jsx                   rotas das páginas
    formatos.js               preço, embalagem, datas e texto do status
    paginas/                  Catalogo.jsx, Produto.jsx, Carrinho.jsx, Pedidos.jsx, Pedido.jsx
    componentes/              Cabecalho.jsx, CardProduto.jsx
    contextos/                carrinho.js, CarrinhoProvider.jsx (número de itens no cabeçalho)
    chat/                     WidgetChat.jsx, MensagemChat.jsx; depois BotaoConfirmar.jsx (com as propostas de carrinho)
    servicos/                 api.js (todas as chamadas ao back-end)
```

| Rota | Página | O que mostra |
| --- | --- | --- |
| `/` | `Catalogo.jsx` | Cards dos produtos, busca, filtro por categoria e páginas de 12 (HU-01) |
| `/produtos/:id` | `Produto.jsx` | Detalhe do produto e botão "Adicionar ao carrinho" (HU-02) |
| `/carrinho` | `Carrinho.jsx` | Itens, quantidades, total e botão "Fechar pedido" (HU-03 e HU-04) |
| `/pedidos` | `Pedidos.jsx` | Lista "Meus pedidos" (HU-09) |
| `/pedidos/:id` | `Pedido.jsx` | Detalhe de um pedido, com nome e preço da compra (D09) |

- **Rotas entre páginas:** React Router 8 (aprovado em 19/12/2026), no modo declarativo: o `BrowserRouter` envolve a aplicação e o `App.jsx` diz qual página aparece em cada endereço (ex.: `/produtos/5`). Assim o botão "voltar" do navegador e o link direto para um produto funcionam. O pacote se chama `react-router` (o antigo `react-router-dom` não existe mais na versão 8).
- **Chamadas à API:** concentradas em `servicos/api.js`, para que nenhum componente fale com o back-end por conta própria. Quando o back-end responde com erro, a função `pedir` lança um erro com a mensagem de `detail` e o `codigo` (04, seção 3), e a página mostra essa mensagem.
- **Formatos:** `formatos.js` reúne o que é só aparência: preço em reais (`Intl.NumberFormat`), embalagem ("500 g", "1,5 L"), data de validade, data e hora no horário de Brasília (`Intl.DateTimeFormat` com `America/Sao_Paulo`) e o texto de cada status do pedido. A validade é só uma data, sem hora, então é montada a partir do texto, sem `new Date`, que a leria em UTC e poderia mostrar o dia anterior.
- **Número de itens no cabeçalho:** feito com o Context do React (`contextos/`). O `CarrinhoProvider` guarda o número e envolve a aplicação; o `Cabecalho` lê esse número, e as páginas que mudam o carrinho o atualizam com o `quantidadeTotalItens` que o back-end devolve (04, seção 5). Assim não é preciso passar o número de componente em componente.
- **Depois de fechar o pedido:** a confirmação ("Pedido recebido!", com o número e o total) aparece na própria página do carrinho, com os links "Ver meus pedidos" e "Continuar comprando", em vez de levar o cliente para outra página.
- **Chat:** o `WidgetChat` fica no `App.jsx`, fora das rotas. Por isso aparece em todas as páginas, e a conversa continua quando o cliente troca de página. O `conversaId` e as mensagens da tela ficam no `sessionStorage` (memória do navegador que dura enquanto a aba estiver aberta), para a conversa não sumir com o F5. "Nova conversa" cria outro `conversaId` (04, seção 7.1).
- **Proxy do Vite:** em desenvolvimento, o front-end (porta 5173) repassa tudo que começa com `/api` para o back-end (porta 8080). Isso evita erros de CORS (Cross-Origin Resource Sharing, compartilhamento entre origens diferentes).

> **Para iniciante:** CORS é uma proteção do navegador que bloqueia chamadas entre endereços diferentes. O proxy faz o navegador "achar" que tudo vem do mesmo lugar.

> **Para iniciante:** Context é um jeito do React deixar um valor disponível para qualquer componente dentro dele, sem passar esse valor de pai para filho em cada nível ([documentação do React](https://react.dev/learn/passing-data-deeply-with-context)).

## 5. Fluxo de uma pergunta

Toda pergunta do chat segue o mesmo caminho, e nenhuma alteração no carrinho acontece sem um clique do cliente.

**Caminho de uma pergunta**

> **Como está hoje (fase 5):** ainda não há roteador, agentes nem ferramentas. Os passos 1, 2 e 5 já funcionam; no lugar dos passos 3 e 4, o `AssistenteService` envia a mensagem direto ao `qwen3:8b`, com uma instrução geral que o proíbe de inventar produtos, preços e regras da loja.

1. O `WidgetChat` envia a mensagem e o identificador da conversa para `POST /api/chat`.
2. O `ChatController` repassa para o `AssistenteService`, que recupera o histórico da conversa (memória).
3. O **agente roteador** pede ao LLM (Large Language Model, modelo de linguagem grande) para classificar a intenção: produtos, políticas ou pedidos. Na fase da Parte B, essa classificação pode passar a ser feita pelo modelo ajustado (07-Machine Learning, M01).
4. O agente escolhido trabalha:
   - **produtos:** busca trechos no banco vetorial (RAG, Retrieval-Augmented Generation: busca nos dados antes de responder), aplica os filtros e confere preço e estoque por ferramenta;
   - **políticas:** busca trechos dos documentos de política (RAG) e cita a fonte;
   - **pedidos:** usa ferramentas para consultar pedido ou propor uma alteração no carrinho.
5. A resposta volta ao front-end aos poucos (streaming) e aparece no chat.

**Confirmação de ações (regra de segurança)**

O LLM nunca altera o carrinho sozinho. A ferramenta de carrinho apenas **propõe** a ação; quem executa é o cliente.

1. O agente de pedidos chama a ferramenta `proporItemCarrinho`, que verifica o estoque e devolve uma proposta (produto, peso ou volume, quantidade, preço).
2. O front-end mostra a proposta com o botão **Confirmar**.
3. Ao clicar, o front-end chama diretamente `POST /api/carrinho/itens`, a mesma rota usada pela loja normal.

Assim, mesmo que o LLM erre ou seja enganado por uma mensagem maliciosa, nada muda sem o clique do cliente (critério da HU-08 no PRD).

## 6. Dados e RAG

Um único PostgreSQL guarda as tabelas da loja e os vetores do RAG, graças à extensão pgvector.

- **Tabelas da loja** (produto, categoria, carrinho, pedido): acessadas com Spring Data JPA (Java Persistence API, a forma padrão do Java de falar com o banco). Detalhes no 03-Modelo de dados.
- **Tabela de vetores:** criada e gerenciada pelo `PgVectorStore` do Spring AI.

**Ingestão (preparar o RAG)**

1. Ao iniciar o back-end, um componente do `assistente/rag` lê os produtos do banco e os arquivos de `politicas/`.
2. Cada texto é dividido em trechos (*chunks*).
3. Cada trecho vira um vetor com o modelo `embeddinggemma` (768 dimensões; o tamanho configurado na tabela precisa ser o mesmo). O modelo espera um texto fixo, o **prefixo**, antes de cada trecho e de cada pergunta (03, seção 6.1).
4. Os vetores são gravados com metadados: tipo (`produto` ou `politica`), id do produto ou nome do documento.

**Consulta**

O agente de produtos filtra por `tipo = produto` e o de políticas por `tipo = politica`. Assim, uma pergunta sobre trocas nunca recebe a descrição de um pacote de café como contexto.

> **Para iniciante:** a ingestão é feita uma vez (ou quando os dados mudam); a consulta acontece a cada pergunta.

## 7. Ambiente local

O PostgreSQL roda em Docker; o Ollama roda no WSL2 (Windows Subsystem for Linux, um Linux dentro do Windows), junto com o back-end. Ele usa a placa de vídeo pelo driver NVIDIA do Windows: **nenhum driver é instalado dentro do WSL2** ([documentação da NVIDIA](https://docs.nvidia.com/cuda/wsl-user-guide/index.html)). Testado em 27/12/2026 com o Ollama 0.40.26: o `qwen3:8b` roda 100% na RTX 4060.

| Serviço | Onde roda | Porta | Como iniciar |
| --- | --- | --- | --- |
| Front-end | Vite | 5173 | `npm run dev` |
| Back-end | Spring Boot | 8080 | `mvnw spring-boot:run` |
| PostgreSQL + pgvector | Docker Desktop | 5432 | `docker compose up -d` |
| Ollama | WSL2 | 11434 | Inicia sozinho com o WSL2 (serviço do `systemd`) |
| Notebooks de ML (Parte B) | Python no WSL2 | 8888 | jupyter lab |

**Repositório (monorepo)**

```
aislesmart/
  README.md
  AGENTS.md                instruções para a IA de código (ADR 13)
  docs/                    01-PRD, 02-Arquitetura, ...
  docker-compose.yml       PostgreSQL + pgvector
  .env.example             modelo do usuário, da senha e do nome do banco (o .env fica fora do Git)
  backend/                 Parte A: Java + Spring Boot
  frontend/                Parte A: React + Tailwind
  ml/                      Parte B: Python (Machine Learning)
```

- **Configuração:** em `application.yml`; senhas e endereços vêm de variáveis de ambiente, nunca escritos no código.
- **Build do back-end:** Maven, com o *wrapper* (`mvnw`) incluso no projeto (ADR 09).

> **Para iniciante:** monorepo é um único repositório no GitHub com front-end, back-end e documentação juntos. Fica mais fácil para você e para a IA de código enxergarem o projeto inteiro.

## 8. Parte B: Machine Learning

A Parte B fica na pasta `ml/` e é escrita em Python. Ela não roda junto com a loja: serve para criar o conjunto de dados, treinar e avaliar os modelos e publicá-los no Hugging Face. O resultado final, o modelo ajustado, volta para a Parte A rodando no Ollama.

```
ml/
  requirements.txt          bibliotecas Python do projeto
  dados/                    perguntas de clientes (treino e teste)
  notebooks/
    01_dados.ipynb          criação e revisão do conjunto de dados
    02_baseline.ipynb       modelo clássico com scikit-learn
    03_finetuning.ipynb     fine-tuning com Unsloth (QLoRA)
    04_avaliacao.ipynb      comparação dos modelos (pesquisa)
  relatorio/                resultados da pesquisa e rascunho do artigo
```

**Etapas**

1. **Dados:** perguntas de clientes em português, cada uma com a intenção esperada (produtos, políticas, pedidos ou fora do tema). Parte escrita à mão e parte gerada com ajuda de um LLM, sempre revisada.
2. **Baseline (modelo de referência):** classificador de intenção com scikit-learn. Serve de base de comparação.
3. **Fine-tuning (ajuste fino):** modelo base de cerca de 4B parâmetros, ajustado com QLoRA (Quantized Low-Rank Adaptation) no Unsloth, na RTX 4060, para a mesma tarefa: classificar a intenção.
4. **Avaliação (pesquisa):** comparar baseline × modelo ajustado × modelo sem ajuste (incluindo o `qwen3:8b`), em taxa de acerto e tempo de resposta.
5. **Publicação:** conjunto de dados e modelo (no formato GGUF, usado pelo Ollama) no Hugging Face, com model card (página de documentação).
6. **Integração:** o Ollama roda o modelo direto do Hugging Face com `ollama run hf.co/<usuario>/<modelo>` ([documentação do Hugging Face](https://huggingface.co/docs/hub/ollama)), e o roteador (`assistente/agentes`) passa a usá-lo na classificação da intenção.

A tarefa foi definida no 07-Machine Learning (M01), e o modelo base foi escolhido lá: `Qwen3-4B-Instruct-2507` (M07).

## 9. Evolução por fases

A arquitetura cresce junto com o projeto: cada fase acrescenta uma peça e só começa quando a anterior está funcionando.

| Fase | O que entra na arquitetura | Teste de "pronto" |
| --- | --- | --- |
| 4. Loja básica | Módulos `catalogo`, `carrinho`, `pedidos` e o front-end | HU-01 a HU-04 passando |
| 5. LLM | Módulo `assistente` com `ChatClient`, Ollama, streaming e memória | Conversa simples no widget |
| 6. RAG | pgvector, ingestão de produtos e políticas | HU-06 e HU-07 passando |
| 7. Ferramentas e MCP | Primeiro ferramentas locais (`@Tool`); depois as mesmas ferramentas expostas via MCP | HU-08 e HU-09 passando |
| 8. Agentes | Roteador e os três agentes especializados | 18 de 20 perguntas de teste certas |
| Parte B (pode correr em paralelo a partir da fase 5) | Pasta ml/, modelo ajustado publicado e rodando no Ollama, usado pelo roteador | HU-10 passando |

**Sobre a fase 7:** no Spring AI 2.0, uma única aplicação Spring Boot pode ser ao mesmo tempo cliente e servidor MCP, e qualquer serviço vira ferramenta MCP com a anotação `@McpTool` ([artigo sobre o Spring AI 2.0](https://www.issoh.co.jp/tech/details/12778/), em japonês). Por isso, o servidor MCP ficará dentro do próprio back-end (ADR 12).

## 10. Decisões registradas e perguntas em aberto

Treze decisões já estão tomadas e não há perguntas em aberto neste documento. A última pergunta, sobre o modelo base do fine-tuning, foi respondida no 07-Machine Learning (M07).

> **Para iniciante:** ADR (*Architecture Decision Record*) é o registro curto de uma decisão e do motivo. Daqui a três meses, ele responde "por que fizemos assim?".

| ADR | Decisão | Motivo |
| --- | --- | --- |
| 01 | Monólito modular | Mais simples para o primeiro projeto; fácil de separar depois |
| 02 | Ollama no WSL2 (até a v0.10: nativo no Windows) | Fica no mesmo lugar que o back-end, que o acessa em `localhost:11434` sem ajuste de rede; usa a GPU (Graphics Processing Unit, placa de vídeo) pelo driver do Windows; todos os comandos no mesmo terminal. Mudança aprovada em 27/12/2026, antes de existir código que usa o Ollama |
| 03 | pgvector no mesmo PostgreSQL | Um banco só para a loja e para o RAG |
| 04 | Confirmação de carrinho por botão | O LLM nunca altera dados sozinho |
| 05 | JavaScript, sem TypeScript | Preferência de stack definida no início |
| 06 | Monorepo | Código e documentos juntos, visíveis para a IA de código |
| 07 | Python para a Parte B, na pasta ml/ | Padrão da área de ML; não mistura com o código Java da loja |
| 08 | Modelo ajustado servido pelo Ollama | Roda do mesmo jeito que os outros modelos, sem custo |
| 09 | Maven como ferramenta de build | Mais comum nos exemplos de Spring |
| 10 | Pacote Java br.com.aislesmart | Segue o nome do projeto |
| 11 | Spring Modulith só depois do MVP | Uma ferramenta a menos para aprender agora |
| 12 | Servidor MCP dentro do próprio back-end | Mais simples para o primeiro projeto; o Spring AI 2.0 permite isso com a anotação @McpTool |
| 13 | Instruções para a IA de código num único arquivo `AGENTS.md`, na raiz | Formato aberto lido pelo Claude Code e por outras ferramentas de IA de código; um arquivo só, sem cópias para manter |
| 14 | `embeddinggemma` para os embeddings (até a v0.12: `nomic-embed-text`) | A loja é em português; o `nomic-embed-text` foi feito para inglês, e o `embeddinggemma` foi treinado com mais de 100 idiomas. Num teste com os 40 produtos e 12 perguntas de cliente, o produto certo veio em 1º lugar em 11 perguntas, contra 6 no melhor resultado do `nomic-embed-text`. Os dois geram 768 números. Cabe na placa de vídeo junto com o `qwen3:8b` (673 MB + 5,6 GB). Licença própria do Google (Gemma Terms of Use); o modelo não é distribuído com o projeto. Aprovado em 01/01/2027 |

**Perguntas (marcadas = respondidas; a resposta está na tabela acima)**

- [x] Ferramenta de build do back-end: Maven ou Gradle? Sugestão: Maven, mais comum em exemplos de Spring.
- [x] Nome do pacote Java: sugestão `br.com.aislesmart`.
- [x] Usar o Spring Modulith para verificar as regras entre módulos com um teste automático? Sugestão: depois do MVP.
- [x] Servidor MCP na fase 7: dentro do próprio monólito (mais simples) ou como projeto separado (mais didático)?
- [x] Docker Desktop: instalado e funcionando (Docker 29.9.2), acessível pelo terminal do WSL2.
- [x] Modelo base para o fine-tuning (cerca de 4B parâmetros): **`Qwen3-4B-Instruct-2507`**, escolhido no 07-Machine Learning (M07, 25/11/2026).

## Fontes

- [Passing Data Deeply with Context (documentação do React)](https://react.dev/learn/passing-data-deeply-with-context)

- [Spring AI 2.0.0 GA (blog oficial do Spring)](https://spring.io/blog/2026/06/12/spring-ai-2-0-0-GA-available-now/)
- [Spring AI 2.0.0-M1: Spring Boot 4 e Java 21 (blog oficial do Spring)](https://spring.io/blog/2025/12/11/spring-ai-2-0-0-M1-available-now/)
- [Spring AI 2.0: Spring Boot 4 e MCP (artigo técnico, em japonês)](https://www.issoh.co.jp/tech/details/12778/)
- [Spring Modulith (repositório oficial)](https://github.com/spring-projects/spring-modulith/blob/main/readme.adoc)
- [Guia de Spring Modulith (Steven Pg)](https://stevenpg.com/posts/ultimate-guide-spring-modulith/)
- [Spring AI: MCP Server Boot Starter (documentação oficial)](https://docs.spring.io/spring-ai/reference/2.1/api/mcp/mcp-server-boot-starter-docs.html)
- [Spring AI 2.0: versões do Spring Boot com suporte (documentação oficial)](https://docs.spring.io/spring-ai/reference/2.0/getting-started.html)
- [Spring AI 2.1: exige o Spring Boot 4.2 (documentação oficial)](https://docs.spring.io/spring-ai/reference/getting-started.html)
- [Hugging Face: usar o Ollama com modelos GGUF (documentação oficial)](https://huggingface.co/docs/hub/ollama)
- [Ollama: instalação no Linux (documentação oficial)](https://docs.ollama.com/linux)
- [Google: página do modelo EmbeddingGemma, idiomas, tamanho do vetor e prefixos (documentação oficial)](https://ai.google.dev/gemma/docs/embeddinggemma/model_card)
- [Nomic Embed Text v1.5: modelo só para inglês (página oficial no Hugging Face)](https://huggingface.co/nomic-ai/nomic-embed-text-v1.5)
- [Gemma Terms of Use: licença do EmbeddingGemma (Google)](https://ai.google.dev/gemma/terms)
- [NVIDIA: CUDA no WSL, só o driver do Windows (documentação oficial)](https://docs.nvidia.com/cuda/wsl-user-guide/index.html)
- [AGENTS.md: formato aberto de instruções para IA de código (site oficial)](https://agents.md/)
- [Guia do Unsloth Studio: modelos por VRAM (InsiderLLM)](https://insiderllm.com/guides/unsloth-studio-setup-guide/)
- [React Router: instalação no modo declarativo (documentação oficial)](https://reactrouter.com/start/declarative/installation)
