import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // Em desenvolvimento, tudo que começa com /api vai para o back-end (porta 8080).
    // Assim o navegador acha que tudo vem do mesmo endereço e não há erro de CORS
    // (02-Arquitetura, seção 4; 04-Contratos de API, seção 1).
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
