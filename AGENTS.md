# AGENTS.md — AisleSmart

Instruções para a IA de código que trabalha neste repositório. O README é para pessoas; este arquivo é para a IA.

## 1. O projeto em poucas linhas

- **AisleSmart:** loja online de alimentos com um assistente de compras por IA (Inteligência Artificial).
- Projeto de estudo e portfólio de **Paulo Oliveira**, estudante de Engenharia de Software e **iniciante**: é o primeiro projeto dele com IA.
- **Parte A (loja e assistente):** back-end Java + Spring Boot, front-end React, banco PostgreSQL + pgvector, LLM (Large Language Model, modelo de linguagem grande) local no Ollama.
- **Parte B (Machine Learning):** pesquisa em Python na pasta `ml/` para classificar a intenção das mensagens do chat.

## 2. Leia antes de escrever código

A documentação em `docs/` é a fonte da verdade. Antes de cada tarefa, leia o documento da área:

| Tarefa | Documento |
| --- | --- |
| O que construir, histórias de usuário (HU) e regras da IA | `docs/01-PRD.md` |
| Módulos, pastas, versões e fases | `docs/02-Arquitetura.md` |
| Tabelas, Flyway e dados de exemplo (seed) | `docs/03-Modelo-de-dados.md` |
| Endpoints, formato de erros e eventos do chat | `docs/04-Contratos-de-API.md` |
| Ferramentas do assistente e servidor MCP (Model Context Protocol) | `docs/05-Ferramentas-MCP.md` |
| Roteador, agentes e perguntas de teste | `docs/06-Agentes.md` |
| Parte B: dados, treino e avaliação | `docs/07-Machine-Learning.md` |

- Siga as decisões registradas nos documentos (códigos como D16, C17, A11 e M12).
- **Se o documento não responder, ou se o código precisar contrariar um documento, pare e pergunte.** Não invente e não altere os documentos sem pedido.

## 3. Tecnologias aprovadas

| Parte | Tecnologias |
| --- | --- |
| Back-end | Java 21, Spring Boot 4.1.3 (não subir para 4.2 enquanto o Spring AI 2.0 só der suporte a 4.0 e 4.1), Spring AI 2.0.4 (não subir para a 2.1, que exige o Spring Boot 4.2) com os starters do Ollama e da memória do chat no banco, Maven com wrapper (`mvnw`), Flyway, springdoc-openapi 3.2.0 (não subir para 3.2.1, que já é da linha do Spring Boot 4.2), `spring-boot-starter-validation` (Bean Validation: regras como `@NotNull` e `@Min` nos records de requisição, com mensagens em português) |
| Front-end | React + Vite + Tailwind, em **JavaScript** (sem TypeScript); React Router 8 para as rotas (aprovado em 19/12; modo declarativo com `BrowserRouter`; pacote `react-router`, não `react-router-dom`); Tailwind 4 pelo plugin `@tailwindcss/vite` (sem `tailwind.config.js`); oxlint para conferir o código (veio no modelo oficial do Vite) |
| Banco | PostgreSQL 18 + pgvector (imagem Docker `pgvector/pgvector:pg18`, no `docker-compose.yml`) |
| IA | Ollama no WSL2: `qwen3:8b` (chat) e `embeddinggemma` (embeddings; precisa dos prefixos do 03, seção 6.1); MCP Inspector para testes (fase 7) |
| Parte B | Python, scikit-learn, Hugging Face, Unsloth |

**Regra mais importante:** nunca adicione uma linguagem, biblioteca, dependência ou ferramenta que não esteja nesta lista ou nos documentos sem **avisar antes e esperar a aprovação**. Explique o que ela é, por que é necessária e qual é a alternativa sem ela.

## 4. Como trabalhar

- **Passos pequenos:** uma tarefa por vez, com poucos arquivos por mudança. Prefira a solução mais simples que resolve; evite abstrações, padrões e camadas extras "para o futuro".
- **Explique para iniciante:** ao terminar, diga em linguagem simples o que cada arquivo faz e por quê. Diga o que uma coisa é antes de usar o nome dela. Toda sigla vem com o significado entre parênteses.
- Paulo precisa conseguir explicar todo o código em entrevistas e corrigir bugs sozinho. Código claro vale mais que código esperto.
- Siga as fases da `docs/02-Arquitetura.md` (seção 9): não adiante peças de uma fase seguinte.
- Ao terminar uma tarefa, diga como testar (comando ou passo no navegador).

## 5. Regras de código

**Back-end**

- Pacote base `br.com.aislesmart`. Módulos: `catalogo`, `carrinho`, `pedidos`, `assistente`, `compartilhado` (monólito modular).
- Um módulo só usa outro pela classe `Service` pública dele; nunca pelo `Repository` de outro módulo.
- O módulo `assistente` não acessa o banco da loja: usa ferramentas, que chamam os `Service`. Os módulos da loja não dependem do `assistente`.
- Nomes do domínio em português, como nos documentos (ex.: `ProdutoController`, `CatalogoService`).
- A API devolve DTOs (Data Transfer Objects, objetos só para transporte), nunca entidades JPA (Java Persistence API). Erros no formato `ProblemDetail`, com o campo `codigo`.
- O LLM nunca altera dados sozinho: mudanças no carrinho pedem confirmação do cliente por botão.

**Banco (Flyway)**

- Tabelas e seed são criados pelos arquivos de `backend/src/main/resources/db/migration/`.
- **Um arquivo de migração que já rodou nunca é editado.** Uma mudança vira um arquivo novo com o próximo número (ex.: `V4__...sql`).
- `spring.jpa.hibernate.ddl-auto: validate`.

**Front-end**

- Todas as chamadas ao back-end ficam em `src/servicos/api.js`.
- Sem regra de negócio no front-end: o back-end calcula totais e valida estoque.

**Segurança**

- Senhas, chaves e endereços vêm de variáveis de ambiente, nunca escritos no código.
- Nunca envie ao Git: `.env`, modelos treinados (`*.gguf`, `*.safetensors`) e a pasta `ml/modelos/`.

## 6. Comandos

**Banco de dados (Docker)**, na raiz do repositório:

| Para | Comando |
| --- | --- |
| Criar o `.env` (só na primeira vez; depois trocar a senha) | `cp .env.example .env` |
| Ligar o banco | `docker compose up -d` |
| Ver se está rodando | `docker compose ps` |
| Desligar (mantém os dados) | `docker compose down` |
| Apagar os dados e começar do zero (pergunte antes) | `docker compose down -v` |

**Ollama (LLM local)**, em qualquer pasta do WSL2. Ele inicia sozinho com o WSL2 e atende em `http://localhost:11434`.

| Para | Comando |
| --- | --- |
| Instalar (só na primeira vez; precisa do `zstd`; não instalar driver NVIDIA no WSL2) | `curl -fsSL https://ollama.com/install.sh \| sh` |
| Baixar o modelo do chat (cerca de 5 GB, só na primeira vez) | `ollama pull qwen3:8b` |
| Baixar o modelo de embeddings (622 MB, só na primeira vez) | `ollama pull embeddinggemma` |
| Ver se está ligado | `systemctl is-active ollama` |
| Ver o modelo carregado e se usa a placa de vídeo (`100% GPU`) | `ollama ps` |

**Back-end (Spring Boot)**, dentro da pasta `backend/`. Antes, o banco precisa estar ligado (`docker compose up -d`) e o `.env` criado: o back-end lê usuário, senha e nome do banco desse arquivo, e o Flyway roda as migrações ao ligar.

| Para | Comando |
| --- | --- |
| Rodar a aplicação (porta 8080; parar com Ctrl + C) | `./mvnw spring-boot:run` |
| Rodar os testes automáticos | `./mvnw test` |

**Front-end (React + Vite)**, dentro da pasta `frontend/`. Precisa do Node.js 22.22 ou mais novo (o projeto usa o Node 24, instalado com o nvm no WSL2).

| Para | Comando |
| --- | --- |
| Instalar as bibliotecas (na primeira vez e quando o `package.json` mudar) | `npm install` |
| Rodar em modo de desenvolvimento (porta 5173; parar com Ctrl + C) | `npm run dev` |
| Conferir o código com o oxlint | `npm run lint` |
| Gerar a versão final em `dist/` (confere se tudo compila) | `npm run build` |

## 7. Commits

- **Não faça commit nem push.** Paulo faz os commits. Ao fim de cada mudança, sugira a mensagem.
- Mensagens em **inglês**, no padrão Conventional Commits (ex.: `feat: add product search endpoint`, `docs: ...`).
- Commits pequenos: um por mudança lógica.
- Documentação e comentários de código em **português**.
