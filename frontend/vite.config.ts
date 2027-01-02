import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// While developing, the website runs on port 5173 and Spring Boot on 8080.
// This forwards API requests from the website to Spring Boot.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/quotes': 'http://localhost:8080',
      '/services': 'http://localhost:8080',
    },
  },
})
