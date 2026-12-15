import { createApp } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { createPinia } from 'pinia'
// ElMessage / ElMessageBox 在代码中显式引入，这里补充它们依赖的样式；
// 其余 Element Plus 组件样式由 vite.config.js 中的按需引入插件自动加载。
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import './style.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)

// 图标全局注册，模板中可直接使用 <House />、<User /> 等图标组件
for (const [name, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(name, component)
}

app.use(createPinia())
app.use(router)

app.mount('#app')
