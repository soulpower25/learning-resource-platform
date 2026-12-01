<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import TopBar from '../components/TopBar.vue'
import ResourceCard from '../components/ResourceCard.vue'
import { store } from '../store'
import { api } from '../api'
import { toast } from '../toast'

const route = useRoute()
const categories = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const error = ref('')
const keyword = ref(route.query.keyword || route.query.q || '')
const categoryId = ref(route.query.categoryId || '')
const sort = ref('latest')
let timer = null

const isUser = computed(() => !!store.user && store.user.role !== 'ADMIN')
const listTitle = computed(() => {
  const selected = categories.value.find(c => String(c.id) === String(categoryId.value))
  return selected ? selected.name : '全部资源'
})

async function loadCategories() {
  try {
    categories.value = await api('GET', '/api/categories')
  } catch (e) {
    toast(e.message)
  }
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const params = new URLSearchParams()
    if (keyword.value) params.set('keyword', keyword.value)
    if (categoryId.value) params.set('categoryId', categoryId.value)
    params.set('sort', sort.value)
    params.set('page', '1')
    params.set('size', '50')
    const page = await api('GET', '/api/resources?' + params.toString())
    list.value = page.list || []
    total.value = page.total || 0
  } catch (e) {
    error.value = e.message
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function onInput(value) {
  keyword.value = value
  clearTimeout(timer)
  timer = setTimeout(load, 300)
}

function selectCategory(id) {
  categoryId.value = id
  load()
}

function selectSort(value) {
  sort.value = value
  load()
}

watch(() => route.query, q => {
  keyword.value = q.keyword || q.q || ''
  categoryId.value = q.categoryId || ''
  load()
})

onMounted(async () => {
  await loadCategories()
  load()
})
</script>

<template>
  <TopBar
    title="浏览资源"
    sub="发现同学整理的优质学习资料"
    :show-upload="isUser"
    search-mode="none"
    :search-value="keyword"
    @input="onInput"
    @search="load"
  />

  <main class="content">
    <section>
      <div class="section-head" style="margin-bottom:12px">
        <h2>资源分类</h2>
        <span class="muted">按学习方向快速筛选</span>
        <div class="spacer"></div>
        <router-link class="muted" to="/home">← 返回首页</router-link>
      </div>
      <div class="row wrap">
        <span class="chip" :class="{ active: !categoryId }" @click="selectCategory('')">全部资源</span>
        <span
          v-for="c in categories"
          :key="c.id"
          class="chip"
          :class="{ active: String(categoryId) === String(c.id) }"
          @click="selectCategory(String(c.id))"
        >{{ c.name }}</span>
      </div>
    </section>

    <section>
      <div class="section-head" style="margin-bottom:14px">
        <h2>{{ listTitle }}</h2>
        <span class="muted">共 {{ total }} 个资源</span>
        <div class="spacer"></div>
        <div class="row" style="gap:8px">
          <span class="chip" :class="{ active: sort === 'latest' }" @click="selectSort('latest')">最新上传</span>
          <span class="chip" :class="{ active: sort === 'download' }" @click="selectSort('download')">下载最多</span>
          <span class="chip" :class="{ active: sort === 'hot' }" @click="selectSort('hot')">最热门</span>
        </div>
      </div>
      <div class="grid-cards">
        <template v-if="loading">
          <div class="card card-pad" style="grid-column:1/-1;color:#64748B">正在加载资源…</div>
        </template>
        <template v-else-if="error">
          <div class="card card-pad" style="grid-column:1/-1;color:#B91C1C">{{ error }}</div>
        </template>
        <template v-else>
          <ResourceCard v-for="r in list" :key="r.id" :r="r" />
          <div v-if="!list.length" class="card card-pad" style="grid-column:1/-1;text-align:center;color:#64748B">
            没有找到匹配的资源，试试其他关键词或
            <router-link style="color:#4F46E5" to="/upload"> 上传一个资源</router-link>
          </div>
        </template>
      </div>
    </section>
  </main>
</template>
