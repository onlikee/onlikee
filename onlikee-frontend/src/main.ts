import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { loader } from '@guolao/vue-monaco-editor'

//引入全局样式
import './css/style.css'
// 全局主题变量。
import './css/themes/base-size.css'
import './css/themes/base-motion.css'
import './css/themes/typography.css'
import './css/themes/border.css'
import './css/themes/radius.css'
import './css/themes/size.css'
import './css/themes/size-fine.css'
import './css/themes/size-coarse.css'
import './css/themes/light.css'
import './css/themes/dark.css'
// 全局排版、焦点和链接样式，须在主题变量之后加载。
import './css/base-styles.css'

import App from './App.vue'
import router from './router'
import { restoreSession } from '@/modules/auth/utils/session'

loader.config({
  paths: {
    vs: 'https://cdn.jsdelivr.net/npm/monaco-editor@0.55.1/min/vs',
  },
})

async function bootstrap() {
  const app = createApp(App)
  const pinia = createPinia()
  app.use(pinia)

  // 首次导航前恢复会话，路由守卫只读取登录状态。
  await restoreSession()
  app.use(router)
  await router.isReady()

  app.mount('#app')
}

bootstrap()
