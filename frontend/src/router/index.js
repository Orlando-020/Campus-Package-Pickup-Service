import { createRouter, createWebHistory } from 'vue-router'

import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { public: true, title: '注册' },
  },
  {
    path: '/',
    component: () => import('@/layouts/Layout.vue'),
    redirect: '/hall',
    children: [
      {
        path: 'hall',
        name: 'Hall',
        component: () => import('@/views/Hall.vue'),
        meta: { title: '任务大厅' },
      },
      {
        path: 'publish',
        name: 'Publish',
        component: () => import('@/views/Publish.vue'),
        meta: { title: '发单' },
      },
      {
        path: 'order/:id',
        name: 'OrderDetail',
        component: () => import('@/views/OrderDetail.vue'),
        meta: { title: '订单详情' },
      },
      {
        path: 'my',
        name: 'MyOrders',
        component: () => import('@/views/MyOrders.vue'),
        meta: { title: '我的订单' },
      },
      {
        path: 'me',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '我的' },
      },
    ],
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { title: '管理后台', requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据看板', requiresAdmin: true },
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', requiresAdmin: true },
      },
      {
        path: 'runner-audit',
        name: 'AdminRunnerAudit',
        component: () => import('@/views/admin/RunnerAudit.vue'),
        meta: { title: '跑腿员审核', requiresAdmin: true },
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/OrderOverview.vue'),
        meta: { title: '订单总览', requiresAdmin: true },
      },
      {
        path: 'contacts',
        name: 'AdminContacts',
        component: () => import('@/views/admin/ContactMessages.vue'),
        meta: { title: '联系消息', requiresAdmin: true },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/hall',
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

// 全局前置守卫：未登录只能访问 /login、/register；管理后台要求角色为 ADMIN
router.beforeEach((to) => {
  const userStore = useUserStore()

  if (!userStore.token) {
    return to.meta.public ? true : '/login'
  }

  // 已登录用户访问登录/注册页时，按角色回到对应首页
  if (to.meta.public) {
    return userStore.role === 'ADMIN' ? '/admin/dashboard' : '/hall'
  }

  const isAdminRoute =
    to.meta.requiresAdmin === true || to.path === '/admin' || to.path.startsWith('/admin/')
  if (isAdminRoute && userStore.role !== 'ADMIN') {
    return '/hall'
  }

  return true
})

router.afterEach((to) => {
  const baseTitle = '校园跑腿代取平台'
  document.title = to.meta.title ? `${to.meta.title} - ${baseTitle}` : baseTitle
})

export default router
