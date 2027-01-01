import '@/assets/styles/base.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './store'
import * as Icons from '@ant-design/icons-vue'
import 'nprogress/nprogress.css'
import 'vue3-emoji-picker/css'
import GoodsCommentTemplate from './components/GoodsCommentTemplate/index.vue'

const app = createApp(App)
const hasInstalledPinia = Reflect.ownKeys(app._context.provides).some(
    (key) => typeof key === 'symbol' && String(key) === 'Symbol(pinia)'
)

app.use(router)
if (!hasInstalledPinia) {
    app.use(pinia)
}
app.component('GoodsCommentTemplate', GoodsCommentTemplate)

for (const key in Icons) {
    app.component(key, Icons[key])
}

app.mount('#app')
