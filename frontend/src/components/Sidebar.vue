<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { store, roleKey } from '../store'
import { api } from '../api'
import { icon } from '../utils'

const route = useRoute()
const router = useRouter()

const MENUS = {
  user: [
    { group: '学习' },
    { key: 'home', label: '首页', to: '/home', icon: 'home' },
    { key: 'browse', label: '浏览资源', to: '/browse', icon: 'compass' },
    { key: 'upload', label: '上传资源', to: '/upload', icon: 'upload' },
    { group: '社区' },
    { key: 'notice', label: '消息通知', to: '/notices', icon: 'bell' },
    { key: 'announce', label: '平台公告', to: '/announcements', icon: 'megaphone' },
    { key: 'profile', label: '个人中心', to: '/profile', icon: 'user' }
  ],
  admin: [
    { group: '管理' },
    { key: 'dash', label: '数据概览', to: '/admin/dash', icon: 'chart' },
    { key: 'audit', label: '资源审核', to: '/admin/audit', icon: 'check' },
    { key: 'users', label: '用户管理', to: '/admin/users', icon: 'users' },
    { key: 'reports', label: '举报处理', to: '/admin/reports', icon: 'flag' },
    { key: 'ann', label: '公告管理', to: '/admin/ann', icon: 'megaphone' }
  ],
  guest: [
    { group: '学习' },
    { key: 'home', label: '首页', to: '/home', icon: 'home' },
    { key: 'browse', label: '浏览资源', to: '/browse', icon: 'compass' },
    { key: 'announce', label: '平台公告', to: '/announcements', icon: 'megaphone' }
  ]
}

const role = computed(() => roleKey(store.user))
const menus = computed(() => MENUS[role.value] || MENUS.guest)
const roleName = computed(() => (role.value === 'admin' ? '管理员' : role.value === 'user' ? '普通学习者' : '游客'))
const dotColor = computed(() => (role.value === 'admin' ? '#F59E0B' : role.value === 'user' ? '#10B981' : '#94A3B8'))

const activeKey = computed(() => {
  if (route.path.startsWith('/admin')) return route.params.tab || 'dash'
  if (route.name === 'notices') return 'notice'
  if (route.name === 'announcements') return 'announce'
  if (route.name === 'profile') return 'profile'
  if (route.name === 'upload') return 'upload'
  if (route.name === 'browse' || route.name === 'detail') return 'browse'
  return 'home'
})

async function logout() {
  try { await api('POST', '/api/auth/logout') } catch (e) { /* ignore */ }
  store.user = null
  store.unread = 0
  store.loaded = true
  router.push('/login')
}
</script>

<template>
  <aside class="sidebar">
    <div class="brand">
      <div class="brand-mark">学</div>
      <div>
        <div class="brand-name">EduShare</div>
        <div class="brand-sub">学习资源分享平台</div>
      </div>
    </div>

    <template v-for="(item, index) in menus" :key="index">
      <div v-if="item.group" class="nav-label">{{ item.group }}</div>
      <router-link
        v-else
        class="nav-item"
        :class="{ active: item.key === activeKey }"
        :to="item.to"
      >
        <i class="nav-ico" v-html="icon(item.icon)"></i>
        <span>{{ item.label }}</span>
        <span v-if="item.key === 'notice' && store.unread > 0" class="nav-badge">{{ store.unread > 99 ? '99+' : store.unread }}</span>
      </router-link>
    </template>

    <a class="nav-item" href="#" @click.prevent="logout">
      <i class="nav-ico" v-html="icon('close')"></i><span>退出系统</span>
    </a>
    <div class="sidebar-foot">
      <div style="display:flex;align-items:center;gap:6px;margin-bottom:4px">
        <span :style="{ width: '6px', height: '6px', borderRadius: '50%', background: dotColor }"></span>
        当前身份：<b style="color:#334155">{{ roleName }}</b>
      </div>
      资源由社区共建，上传前请确认版权与合规性。
    </div>
  </aside>
</template>

<style scoped>
.nav-ico{display:inline-flex;align-items:center}
</style>
