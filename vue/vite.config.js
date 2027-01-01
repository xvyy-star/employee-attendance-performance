import { fileURLToPath, URL } from 'node:url'

import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'
import vueDevTools from 'vite-plugin-vue-devtools'


import AutoImport from "unplugin-auto-import/vite";
import Components from "unplugin-vue-components/vite";
import { AntDesignVueResolver } from "unplugin-vue-components/resolvers";

import Icons from 'unplugin-icons/vite';
import { FileSystemIconLoader } from 'unplugin-icons/loaders';
import IconsResolver from 'unplugin-icons/resolver';

// https://vitejs.dev/config/
//   /* 官方写法：process.cwd()，可以理解为当前目录就是和vite.config文件同级目录
//     根据当前工作目录中的 `mode` 加载 .env 文件
//     设置第三个参数为 '' 来加载所有环境变量，而不管是否有 `VITE_` 前缀
//     const env = loadEnv(mode, process.cwd(), '')
//   */
const env = loadEnv(process.env.NODE_ENV, process.cwd());
const renameHtmlPlugin = () => {
    return {
        name: 'rename-index-html',
        enforce: 'post',
        generateBundle(_, bundle) {
            // 定义一个新的文件名
            const newFileName = `behind.html`;
            bundle['index.html'].fileName = newFileName;
        },
    };
};
export default defineConfig({
    plugins: [
        vue(),
        vueDevTools(),
        renameHtmlPlugin(),
        tailwindcss(),
        AutoImport({
            // 自动导入的目标库
            imports: [
                'vue', // 导入 Vue 相关 API
                'vue-router', // 导入 VueRouter 相关 API
                'pinia', // 导入 Pinia 相关 API
                // 自定义导入（例如导入自定义工具函数）
                {
                    '@/utils': ['formatDate', 'deepClone'] // 导入 @/utils 中的 formatDate 和 deepClone
                }
            ],
            // 生成类型声明文件的路径（默认在根目录）
            dts: 'src/auto-imports.d.ts',
        }),
        Icons({
            compiler: 'vue3',
            customCollections: {
                custom: FileSystemIconLoader('./src/assets/icons'),
            },
            scale: 1.2,
            defaultClass: 'inline-icon',
            autoInstall: true,
        }),
        Components({
            // 组件解析器配置
            resolvers: [
                AntDesignVueResolver({
                    importStyle: false, // css in js
                }),
                IconsResolver({
                    prefix: 'Icon', // 组件前缀（如 IconMdiError）
                    enabledCollections: ['mdi', 'carbon', 'entypo', 'fa-solid'],
                }),
            ],
            // 自定义组件目录（默认会扫描 src/components）
            dirs: ['src/components'],
            // 组件类型声明文件路径
            dts: 'src/components.d.ts',
            // 允许子目录作为组件的命名空间前缀（例如 <components/Button>）
            directoryAsNamespace: false,
            // 忽略命名空间前缀中的“components”目录（例如 <components/Button> → <Button>）
            globalNamespaces: ['components']
        })
    ],
    css: {
        preprocessorOptions: {
            scss: {
                api: 'modern-compiler', // or 'modern'
                additionalData: (source, filename) => {
                    const normalized = filename.replace(/\\/g, '/');
                    if (
                        normalized.endsWith('/src/assets/styles/variables.scss') ||
                        normalized.endsWith('/src/assets/styles/index.scss')
                    ) {
                        return source;
                    }
                    return `@use "@/assets/styles/variables.scss" as all;${source}`;
                }, // 配置scss 公共文件
            },
        },
    },
    server: {
        port: 8888, // 你想要固定的端口号
        host: true, // 允许外部访问
        open: true, // 自动打开浏览器
        // // 反向代理配置
        // proxy: {
        //   "/api": {
        //     target: env.VITE_APP_BASE_URL,
        //     changeOrigin: true,
        //     rewrite: (path) => path.replace(/^\/api/, ""),
        //   },
        // },
    },
    build: {
        outDir: "dist",
        /** 打包后静态资源目录 */
        assetsDir: "assets",
        /** 消除打包大小超过 500kb 警告 */
        chunkSizeWarningLimit: 2000,
        /** 避免 terser 缺失导致构建失败 */
        minify: "esbuild",
        /** 在打包代码时移除 console.log、debugger 和 注释 */
        terserOptions: {
            compress: {
                drop_console: false,
                drop_debugger: true,
                pure_funcs: ["console.log"],
            },
            format: {
                /** 删除注释 */
                comments: false,
            },
        },
        rollupOptions: {
            // input: ['dist/index.html'],
            output: {
                chunkFileNames: "js/[name]-[hash].js", // 引入文件名的名称
                entryFileNames: "js/[name]-[hash].js", // 包的入口文件名称
                assetFileNames: "[ext]/[name]-[hash].[ext]", // 资源文件像 字体，图片等
            },
        },
    },
    resolve: {
        alias: {
            '@': fileURLToPath(new URL('./src', import.meta.url))
        },
        dedupe: ['vue'], // 防止重复引入 Vue
    },
})
