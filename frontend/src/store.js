import { reactive } from 'vue'
import { api } from './api'

export const store = reactive({
  user: null,
  loaded: false,
  unread: 0,
  keyword: ''
})

export async function ensureUser(force = false) {
  if (store.loaded && !force) return store.user
  try {
    store.user = await api('GET', '/api/auth/me')
  } catch (e) {
    store.user = null
  }
  store.loaded = true
  return store.user
}

export async function refreshUnread() {
  if (!store.user) { store.unread = 0; return 0 }
  try {
    const data = await api('GET', '/api/notices/unread-count')
    store.unread = data && data.unread ? data.unread : 0
  } catch (e) {
    store.unread = 0
  }
  return store.unread
}

export function roleKey(user = store.user) {
  return user ? (user.role === 'ADMIN' ? 'admin' : 'user') : 'guest'
}

export function isAdmin(user = store.user) {
  return !!user && user.role === 'ADMIN'
}
