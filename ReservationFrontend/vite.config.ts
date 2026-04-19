import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({
  plugins: [react()],
  base: '/ui',
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
      '/me': 'http://localhost:8080',
      '/logout': 'http://localhost:8080',
      '/oauth2': 'http://localhost:8080',
},
  },
  build: {
    emptyOutDir: true,
    outDir: '../ReservationService/reservation/src/main/resources/ui', //Direct build output
  },
});
