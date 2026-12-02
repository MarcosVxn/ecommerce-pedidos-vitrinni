import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";

// O backend não habilita CORS: o navegador fala com /api (mesma origem) e o Vite repassa ao Spring.
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");
  const proxy = {
    "/api": {
      target: env.VITE_PROXY_TARGET || "http://localhost:8080",
      changeOrigin: true,
      rewrite: (path) => path.replace(/^\/api/, ""),
    },
  };
  return {
    plugins: [react()],
    server: { proxy },
    preview: { proxy },
  };
});
