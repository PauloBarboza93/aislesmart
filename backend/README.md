# Back-end (Parte A)

Java 21 + Spring Boot 4 + Spring AI 2.0, organizado como monólito modular.

Prontos: catálogo, carrinho, pedido simulado e chat com o assistente (LLM local no Ollama, resposta aos poucos e memória da conversa). O Flyway cria o banco pelos arquivos de `src/main/resources/db/migration/`. A estrutura de pastas está na seção 3 do documento [02-Arquitetura](../docs/02-Arquitetura.md).

## Como rodar

Precisa de:

- Java 21 instalado (`java -version`);
- o arquivo `.env` na raiz do repositório (`cp .env.example .env`, depois trocar a senha);
- o banco ligado: na raiz, `docker compose up -d`. O back-end e os testes conectam no banco, e o Flyway cria ou atualiza as tabelas ao ligar;
- para o chat, o Ollama ligado com o modelo `qwen3:8b` (comandos no [AGENTS.md](../AGENTS.md), seção 6). Sem ele, a loja e os testes funcionam, e o chat avisa que o assistente está fora do ar.

Dentro desta pasta:

```bash
./mvnw spring-boot:run   # liga a aplicação na porta 8080 (Ctrl + C para parar)
./mvnw test              # roda os testes automáticos
```
