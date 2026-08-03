import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import MainLayout from '@/layouts/MainLayout.vue'
import Login from '@/views/Login.vue'
import Dashboard from '@/views/Dashboard.vue'
import GameManage from '@/views/GameManage.vue'
import GameData from '@/views/GameData.vue'
import AiAssistant from '@/views/AiAssistant.vue'
import UserManage from '@/views/UserManage.vue'

const routes = [
  { path: '/login', component: Login },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: Dashboard, meta: { title: '运营数据大屏' } },
      { path: 'games', component: GameManage, meta: { title: '游戏信息管理' } },
      { path: 'data', component: GameData, meta: { title: '游戏数据管理' } },
      { path: 'ai', component: AiAssistant, meta: { title: 'AI 运营分析助手' } },
      { path: 'users', component: UserManage, meta: { title: '用户管理', admin: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.path !== '/login' && !store.token) {
    return '/login'
  }
  if (to.path === '/login' && store.token) {
    return '/dashboard'
  }
  if (to.meta.admin && store.userInfo?.role !== 'ADMIN') {
    return '/dashboard'
  }
})

export default router
