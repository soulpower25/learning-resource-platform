<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { store } from '../store'
import { avatarClass, initialOf, icon } from '../utils'

const props = defineProps({
  title: { type: String, default: '' },
  sub: { type: String, default: '' },
  searchPlaceholder: { type: String, default: '搜索资源名称、标签或上传者…' },
  showSearch: { type: Boolean, default: true },
  showBell: { type: Boolean, default: true },
  showUpload: { type: Boolean, default: false },
  uploadSm: { type: Boolean, default: false },
  adminBadge: { type: Boolean, default: false },
  searchMode: { type: String, default: 'browse' },
  searchValue: { type: String, default: '' }
})

const emit = defineEmits(['search', 'input'])
const router = useRouter()
const kw = ref(props.searchValue)

watch(() => props.searchValue, value => { kw.value = value || '' })

const avatar = computed(() => {
  const user = store.user
  if (!user) return { to: '/login', cls: 'avatar', text: '登', style: 'background:#EEF2FF;color:#4338CA' }
  if (user.role === 'ADMIN') return { to: '/admin', cls: 'avatar violet', text: '管', style: '' }
  return {
    to: '/profile',
    cls: 'avatar ' + avatarClass(user.id),
    text: initialOf(user.nickname || user.username),
    style: ''
  }
})

function onInput() {
  emit('input', kw.value.trim())
}

function onEnter() {
  const value = kw.value.trim()
  emit('search', value)
  if (props.searchMode === 'browse') {
    router.push({ path: '/browse', query: value ? { keyword: value } : {} })
  }
}
</script>

<template>
  <header class="topbar">
    <div>
      <slot name="leading"></slot>
      <div class="page-title">{{ title }}</div>
      <div class="page-sub">{{ sub }}</div>
    </div>
    <div class="spacer"></div>
    <div v-if="showSearch" class="search">
      <span v-html="icon('search')"></span>
      <input v-model="kw" :placeholder="searchPlaceholder" @input="onInput" @keydown.enter="onEnter">
    </div>
    <slot name="actions"></slot>
    <button v-if="showBell && store.user" class="icon-btn" title="消息通知" @click="$router.push('/notices')">
      <span v-html="icon('bell')"></span>
      <span v-show="store.unread > 0" class="dot"></span>
    </button>
    <router-link v-if="showUpload" class="btn btn-primary" :class="{ 'btn-sm': uploadSm }" to="/upload">＋ 上传资源</router-link>
    <span v-if="adminBadge" class="badge" style="background:#EEF2FF;color:#4338CA">管理员</span>
    <router-link :to="avatar.to">
      <span :class="avatar.cls" :style="avatar.style">{{ avatar.text }}</span>
    </router-link>
  </header>
</template>
