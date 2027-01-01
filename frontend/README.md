# Front-end (Parte A)

JavaScript + React + Vite + Tailwind CSS.

Criado com o modelo oficial do Vite (React em JavaScript). As telas da loja estão prontas: catálogo, detalhe do produto, carrinho, fechar pedido e "Meus pedidos". A janela do chat com o assistente aparece em todas elas. As páginas, as rotas e a organização das pastas estão na seção 4 do documento [02-Arquitetura](../docs/02-Arquitetura.md).

As telas buscam os dados no back-end, então ligue-o antes (veja "Como rodar" no [README do back-end](../backend/README.md)).

## Como rodar

Precisa do Node.js 22.22 ou mais novo. Dentro desta pasta:

```bash
npm install
npm run dev
```

O site abre em http://localhost:5173. Para parar, use Ctrl + C.

Outros comandos: `npm run lint` (confere o código com o oxlint) e `npm run build` (gera a versão final em `dist/`).
