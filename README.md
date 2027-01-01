# AisleSmart 🛒🤖

> Loja online de alimentos com um assistente de compras por IA (Inteligência Artificial).
> Projeto de estudo e portfólio, focado em engenharia de software com IA e em Machine Learning.

**Status:** 🟡 em desenvolvimento. A documentação está completa (documentos 01 a 07). A loja básica está pronta, no back-end e nas telas em React: catálogo com busca sem acento e filtro por categoria, detalhe do produto, carrinho com conferência de estoque, pedido simulado (fechar o carrinho, baixar o estoque e ver "Meus pedidos") e página de testes Swagger UI. O assistente já conversa em todas as páginas, com um LLM local, resposta aos poucos e memória da conversa. O próximo passo é ele conhecer os produtos e as políticas da loja (RAG).

O nome vem de *aisle* (corredor do supermercado) + *smart* (inteligente): um "corredor inteligente" que ajuda o cliente a encontrar o que precisa conversando em português.

## O que o projeto faz

O cliente pode navegar pela loja normalmente ou conversar com o assistente:

- *"Quero um café em grãos de torra média, até R$40."* → o assistente mostra produtos reais do catálogo.
- *"Vocês aceitam troca?"* → a resposta vem dos documentos de política da loja, com a fonte citada.
- *"Coloca o segundo no carrinho."* → o assistente verifica o estoque e pede confirmação antes de alterar o carrinho.

## Duas partes

| Parte | O que é | Tecnologias |
| --- | --- | --- |
| **A: loja e assistente** | E-commerce com assistente que usa LLM (Large Language Model, modelo de linguagem grande), RAG (Retrieval-Augmented Generation, busca nos dados antes de responder), MCP (Model Context Protocol, protocolo de ferramentas) e agentes | React, Tailwind, Java 21, Spring Boot 4, Spring AI 2.0, PostgreSQL + pgvector, Ollama |
| **B: Machine Learning** | Pesquisa sobre a tarefa do roteador do assistente: identificar o assunto (intenção) de cada mensagem. Conjunto de dados em português, modelo clássico de referência, fine-tuning (ajuste fino) de um LLM pequeno com QLoRA, avaliação comparativa e publicação no Hugging Face | Python, scikit-learn, Hugging Face, Unsloth |

A pergunta da pesquisa é: *para identificar a intenção das mensagens de uma loja, um LLM pequeno ajustado vale a pena, ou um modelo clássico já resolve?* O modelo treinado só passa a funcionar no assistente da Parte A, rodando localmente no Ollama, se passar numa régua definida antes do resultado: pelo menos 85% de acerto e não pior que o modelo usado hoje ([07-Machine Learning](docs/07-Machine-Learning.md), seção 9).

## Arquitetura

```mermaid
flowchart TB
    F["Front-end<br/>React + Vite + Tailwind"]
    subgraph B["Back-end · monólito Spring Boot 4"]
        direction LR
        CAT["Catálogo"]
        CAR["Carrinho"]
        PED["Pedidos"]
        AS["Assistente IA<br/>agentes + servidor MCP"]
    end
    F -->|HTTP/JSON e streaming| B
    CAT & CAR & PED -->|JPA| DB[("PostgreSQL + pgvector")]
    AS -->|vetores| DB
    AS -->|chat e embeddings| OL["Ollama (LLM local)"]
    ML["Parte B: ML em Python"] -.->|modelo ajustado| OL
```

Tudo roda localmente e sem custo: o LLM roda no Ollama, com a placa de vídeo do próprio computador.

## Estrutura do repositório

```
aislesmart/
  AGENTS.md    instruções para a IA de código
  docs/        documentação do projeto (documentos 01 a 07)
  docker-compose.yml  banco PostgreSQL + pgvector no Docker
  .env.example        modelo das senhas e nomes do banco (o .env fica fora do Git)
  backend/     Parte A: Java + Spring Boot (prontos: catálogo, carrinho, pedido e chat com o LLM local)
  frontend/    Parte A: React + Tailwind (prontas: telas da loja e janela do chat)
  ml/          Parte B: Python, Machine Learning (em breve)
```

## Documentação

| Documento | Conteúdo | Status |
| --- | --- | --- |
| [01-PRD](docs/01-PRD.md) | O que o produto faz e por quê: objetivos, escopo, histórias de usuário, métricas | ✅ Rascunho v0.5 |
| [02-Arquitetura](docs/02-Arquitetura.md) | Como o sistema é montado: componentes, módulos, fluxos e decisões | ✅ Rascunho v0.12 |
| [03-Modelo de dados](docs/03-Modelo-de-dados.md) | Tabelas, relacionamentos, vetores do RAG e dados de exemplo | ✅ Rascunho v0.4 |
| [04-Contratos de API](docs/04-Contratos-de-API.md) | Endpoints da loja e do chat, formato de erros e eventos do streaming | ✅ Rascunho v0.10 |
| [05-Ferramentas MCP](docs/05-Ferramentas-MCP.md) | Ferramentas que o assistente pode usar: entrada, saída, erros e servidor MCP | ✅ Rascunho v0.5 |
| [06-Agentes](docs/06-Agentes.md) | Roteador, papel e instruções de cada agente, segurança e perguntas de teste | ✅ v1.1 |
| [07-Machine Learning](docs/07-Machine-Learning.md) | Dados, treino, avaliação e publicação (Parte B) | ✅ v1.0 |

## Roteiro

- [x] Documentação inicial (PRD e arquitetura)
- [x] Modelo de dados (03)
- [x] Contratos de API (04)
- [x] Ferramentas MCP (05)
- [x] Agentes (06)
- [x] Machine Learning (07)
- [x] Loja básica no back-end (catálogo, carrinho e pedido simulado)
- [x] Telas da loja no front-end (React)
- [x] Assistente com LLM local e respostas em streaming
- [ ] RAG com pgvector
- [ ] Ferramentas e servidor MCP
- [ ] Agentes especializados
- [ ] Parte B: dados, modelo de referência, fine-tuning, avaliação e publicação no Hugging Face
- [ ] Artigo técnico com os resultados
- [ ] Vídeo de demonstração

## Como o projeto é desenvolvido

O código é escrito com apoio de IA, seguindo um processo organizado: **documentação primeiro**, depois instruções para a IA de código, depois o código em etapas pequenas, sempre revisadas e explicadas.

As instruções ficam no arquivo [AGENTS.md](AGENTS.md), na raiz do repositório: tecnologias aprovadas, regras de código e de commits, e quais documentos ler antes de cada tarefa. É um formato aberto, lido por várias ferramentas de IA de código.

## Autoria

Projeto de estudo desenvolvido por Paulo Oliveira, estudante de Engenharia de Software.
