import { createRouter, createWebHashHistory } from 'vue-router'
import { store, ensureUser } from './store'
import AppLayout from './layouts/AppLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('./views/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '', redirect: '/home' },
      {
        path: 'home',
        name: 'home',
        component: () => import('./views/HomeView.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'browse',
        name: 'browse',
        component: () => import('./views/BrowseView.vue'),
        meta: { title: '浏览资源' }
      },
      {
        path: 'detail/:id',
        name: 'detail',
        component: () => import('./views/DetailView.vue'),
        meta: { title: '资源详情' }
      },
      {
        path: 'upload',
        name: 'upload',
        component: () => import('./views/UploadView.vue'),
        meta: { title: '上传资源', requiresUser: true }
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('./views/ProfileView.vue'),
        meta: { title: '个人中心', requiresUser: true }
      },
      {
        path: 'notices',
        name: 'notices',
        component: () => import('./views/NoticesView.vue'),
        meta: { title: '消息通知', requiresUser: true }
      },
      {
        path: 'announcements',
        name: 'announcements',
        component: () => import('./views/AnnouncementsView.vue'),
        meta: { title: '平台公告' }
      },
      {
        path: 'admin/:tab?',
        name: 'admin',
        component: () => import('./views/AdminView.vue'),
        meta: { title: '管理后台', requiresAdmin: true }
      }
    ]
  },
  {
    path: '/preview',
    name: 'preview',
    component: () => import('./views/PreviewView.vue'),
    meta: { title: '资源预览', requiresAdmin: true }
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior() { return { top: 0 } }
})

router.beforeEach(async to => {
  await ensureUser()
  const user = store.user
  const role = user ? (user.role === 'ADMIN' ? 'admin' : 'user') : 'guest'

  if (to.name === 'login') {
    if (user) return user.role === 'ADMIN' ? '/admin' : '/home'
    return true
  }
  if (to.meta.requiresAdmin && role !== 'admin') {
    return role === 'guest' ? '/login' : '/home'
  }
  if (to.meta.requiresUser && role === 'guest') return '/login'
  if (to.meta.requiresUser && role === 'admin') return '/admin'
  return true
})

router.afterEach(to => {
  const title = to.meta && to.meta.title
  document.title = title ? `${title} · EduShare 学习资源分享平台` : 'EduShare · 学习资源分享平台'
})

export default router
