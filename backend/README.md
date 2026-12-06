# Back-end (Parte A)

Java 21 + Spring Boot 4 + Spring AI 2.0, organizado como monólito modular.

Em construção: por enquanto é só o esqueleto gerado pelo Spring Initializr (Spring Boot 4.1.3, Maven). A estrutura planejada está na seção 3 do documento [02-Arquitetura](../docs/02-Arquitetura.md).

## Como rodar

Precisa do Java 21 instalado (`java -version`). Dentro desta pasta:

```bash
./mvnw spring-boot:run   # liga a aplicação na porta 8080 (Ctrl + C para parar)
./mvnw test              # roda os testes automáticos
```
