# Back-end (Parte A)

Java 21 + Spring Boot 4 + Spring AI 2.0, organizado como monólito modular.

Em construção: esqueleto gerado pelo Spring Initializr (Spring Boot 4.1.3, Maven), já ligado ao PostgreSQL, com o Flyway criando o banco pelos arquivos de `src/main/resources/db/migration/`. A estrutura planejada está na seção 3 do documento [02-Arquitetura](../docs/02-Arquitetura.md).

## Como rodar

Precisa de:

- Java 21 instalado (`java -version`);
- o arquivo `.env` na raiz do repositório (`cp .env.example .env`, depois trocar a senha);
- o banco ligado: na raiz, `docker compose up -d`. O back-end e os testes conectam no banco, e o Flyway cria ou atualiza as tabelas ao ligar.

Dentro desta pasta:

```bash
./mvnw spring-boot:run   # liga a aplicação na porta 8080 (Ctrl + C para parar)
./mvnw test              # roda os testes automáticos
```
