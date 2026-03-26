import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
const serverPort=8889
// Docker 环境下使用 host.docker.internal 访问宿主机
const apiHost = process.env.DOCKER_ENV ? 'host.docker.internal' : 'localhost'
// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    },
  },
  server: {
    host: '0.0.0.0',
    port: 8802,
    open: false,
    compress:false,
    watch: {
      usePolling: true,
      interval: 1000
    },
    hmr: {
      host: 'localhost'
    },
    proxy: {
      '/api': {
        target: `http://${apiHost}:${serverPort}`,
        changeOrigin: true,
        // rewrite: (path) => path.replace(/^\/api/, '')
      },
      '/files': {
        target: `http://${apiHost}:${serverPort}`,
        changeOrigin: true,
        // rewrite: (path) => path.replace(/^\/file/, '')
      }
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        silenceDeprecations: ["legacy-js-api"],
        // 移除自动注入，防止循环导入
        api: 'modern-compiler' // 使用新的 Sass API
      }
    }
  },
  // 定义环境变量
  define: {
    'import.meta.env.VITE_APP_BASE_API': JSON.stringify('/api')
  }
}) 