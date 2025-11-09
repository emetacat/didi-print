import { defineConfig, loadEnv } from 'vite';
import vue from '@vitejs/plugin-vue';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const rootDir = fileURLToPath(new URL('.', import.meta.url));

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  const proxyTarget = env.VITE_API_PROXY_TARGET || 'http://localhost:8080';
  const target = process.env.BUILD_TARGET || 'all'; // public | admin | all
  const inputs = {};
  if (target === 'public' || target === 'all') {
    inputs.main = path.resolve(rootDir, 'index.html');
  }
  if (target === 'admin' || target === 'all') {
    inputs.admin = path.resolve(rootDir, 'admin.html');
  }

  const outDir = target === 'public' ? 'dist-public' : (target === 'admin' ? 'dist-admin' : 'dist');

  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': path.resolve(rootDir, 'src')
      }
    },
    server: {
      port: 5173,
      open: true,
      proxy: {
        '/api': {
          target: proxyTarget,
          changeOrigin: true
        }
      }
    },
    build: {
      outDir,
      sourcemap: true,
      rollupOptions: {
        input: inputs
      }
    }
  };
});
