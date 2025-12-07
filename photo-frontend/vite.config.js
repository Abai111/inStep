import {defineConfig} from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
    plugins: [vue()],
    server: {
        port: 3000,
        open: true,
        proxy: {
            '/web': {
                target: 'http://localhost:7071',
                changeOrigin: true
            },
            '/admin/': {
                target: 'http://localhost:7070',
                changeOrigin: true
            }
        }
    }
})

