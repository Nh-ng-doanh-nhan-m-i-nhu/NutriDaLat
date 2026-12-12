import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => ({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 1573,
    proxy: {
      '/api': {
        target: loadEnv(mode, process.cwd(), 'NUTRI_').NUTRI_API_TARGET || 'http://localhost:8085',
        changeOrigin: true,
      },
    },
  },
}))
