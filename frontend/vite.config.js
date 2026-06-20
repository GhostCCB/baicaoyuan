import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [
    vue(),
  ],
  define: {
    global: 'globalThis',
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  optimizeDeps: {
    esbuildOptions: {
      define: {
        global: 'globalThis',
      },
    },
    include: [
      'element-plus/es',
      'element-plus/es/components/base/style/index',
      'element-plus/es/components/form/style/index',
      'element-plus/es/components/form-item/style/index',
      'element-plus/es/components/input/style/index',
      'element-plus/es/components/button/style/index',
      'element-plus/es/components/icon/style/index',
      'element-plus/es/components/dropdown/style/index',
      'element-plus/es/components/dropdown-menu/style/index',
      'element-plus/es/components/dropdown-item/style/index',
      'element-plus/es/components/breadcrumb/style/index',
      'element-plus/es/components/breadcrumb-item/style/index',
      'element-plus/es/components/menu/style/index',
      'element-plus/es/components/menu-item/style/index',
      'element-plus/es/components/loading/style/index',
      'element-plus/es/components/empty/style/index',
      'element-plus/es/components/table/style/index',
      'element-plus/es/components/table-column/style/index',
      'element-plus/es/components/tag/style/index',
      'element-plus/es/components/card/style/index',
      'element-plus/es/components/row/style/index',
      'element-plus/es/components/col/style/index',
      'element-plus/es/components/select/style/index',
      'element-plus/es/components/option/style/index',
      'element-plus/es/components/date-picker/style/index',
      'element-plus/es/components/dialog/style/index',
      'element-plus/es/components/input-number/style/index',
      'element-plus/es/components/tabs/style/index',
      'element-plus/es/components/tab-pane/style/index',
      'element-plus/es/components/descriptions/style/index',
      'element-plus/es/components/descriptions-item/style/index',
      'element-plus/es/components/radio/style/index',
      'element-plus/es/components/badge/style/index',
      'element-plus/es/components/drawer/style/index',
    ],
  },
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
  build: {
    chunkSizeWarningLimit: 1300,
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules')) return
          if (id.includes('/echarts/') || id.includes('/zrender/')) return 'vendor-echarts'
          if (id.includes('/element-plus/') || id.includes('/@element-plus/')) return 'vendor-element-plus'
          if (id.includes('/@phosphor-icons/')) return 'vendor-icons'
          if (id.includes('/sockjs-client/') || id.includes('/stompjs/')) return 'vendor-realtime'
          if (id.includes('/vue/') || id.includes('/vue-router/') || id.includes('/pinia/')) return 'vendor-vue'
          return 'vendor'
        },
      },
    },
  },
  css: {
    postcss: {
      plugins: []
    },
    preprocessorOptions: {
      scss: {
        quietDeps: true,
        silenceDeprecations: ['import', 'if-function'],
        api: 'modern-compiler'
      },
    },
  },
})
