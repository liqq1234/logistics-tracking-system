import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
  // 显式加载环境变量，防止中文路径导致的环境变量加载失败
  const env = loadEnv(mode, process.cwd())
  
  return {
    plugins: [vue()],
    // 显式定义环境变量，确保在客户端可以访问
    define: {
      'import.meta.env.VITE_AMAP_KEY': JSON.stringify(env.VITE_AMAP_KEY),
      'import.meta.env.VITE_AMAP_SECURITY_CODE': JSON.stringify(env.VITE_AMAP_SECURITY_CODE)
    },
    server: {
      port: 3000,
      proxy: {
        '/api': {
          target: 'http://localhost:8080',
          changeOrigin: true
        }
      }
    }
  }
})
