import '@/assets/styles/base.css';
import '@/assets/styles/tailwind.css';

import { createApp } from 'vue';


import App from './App.vue';
import router from './router';
import pinia from './store';
import * as Icons from '@ant-design/icons-vue';
import 'nprogress/nprogress.css';
import 'vue3-emoji-picker/css';
import CommentTemplate from './components/CommentTemplate/index.vue';
import GoodsCommentTemplate from './components/GoodsCommentTemplate/index.vue';

const app = createApp(App);

app.use(pinia);
app.use(router);
app.component('CommentTemplate', CommentTemplate);
app.component('GoodsCommentTemplate', GoodsCommentTemplate);
// 注册图标组件
for (const i in Icons) {
    app.component(i, Icons[i]);
};
app.mount('#app');
