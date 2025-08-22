import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { resolve } from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],
  resolve: {
    alias: {
      // '@': fileURLToPath(new URL('./src', import.meta.url)),
      // '@': path.resolve(__dirname, 'src'),
      // '@/*': 'src/*' ,// 将@/路径别名指向/src目录
      '@': resolve(__dirname, './src'),
    },
     //在引入文件的时候自动加上后缀,配置这个之后就不用写后缀
    //但是在vue-router的index.ts中引入vue组件依旧需要加.vue的后缀
    extensions: ['.js', '.ts', '.json', '.vue']
  },
  server:{
    // port: 3000,
    // open: true,
    proxy: {
      '/api': {
        target: 'ws://localhost:7888',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      },
      
    }
  }
  // css: {
  //   preprocessorOptions: {
  //     scss: { api: 'modern-compiler' },
  //   }
  // }
  
})
