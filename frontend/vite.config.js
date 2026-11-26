import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // Startar översättningarna (svenska) innan testerna körs
  test: { setupFiles: ['./src/i18n/index.js'] },
})
