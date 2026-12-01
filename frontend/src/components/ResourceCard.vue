<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { store } from '../store'
import { api } from '../api'
import { toast } from '../toast'
import { avatarClass, initialOf, num, icon, typeMeta } from '../utils'

const props = defineProps({
  r: { type: Object, required: true }
})

const router = useRouter()
const favorited = ref(!!props.r.favorited)

watch(() => props.r.favorited, value => { favorited.value = !!value })

const meta = computed(() => typeMeta(props.r.type))
const author = computed(() => props.r.uploaderName || '匿名用户')
const av = computed(() => avatarClass(props.r.uploaderId || author.value))
const coverStyle = computed(() => props.r.coverUrl
  ? { backgroundImage: `url('${props.r.coverUrl}')`, backgroundSize: 'cover', backgroundPosition: 'center' }
  : { background: meta.value.grad })

function goDetail() {
  router.push('/detail/' + props.r.id)
}

async function toggleFavorite() {
  if (!store.user) {
    toast('请先登录后再收藏')
    setTimeout(() => router.push('/login'), 700)
    return
  }
  try {
    const data = await api(favorited.value ? 'DELETE' : 'POST', `/api/resources/${props.r.id}/favorite`)
    favorited.value = !!data.favorited
    props.r.favorited = !!data.favorited
    toast(data.favorited ? '已加入收藏' : '已取消收藏')
  } catch (e) {
    toast(e.message)
  }
}
</script>

<template>
  <article class="res-card" @click="goDetail">
    <div class="cover" :style="coverStyle">
      <span class="badge" :class="meta.cls">{{ r.type || '文档' }}</span>
      <button class="collect" :class="{ on: favorited }" title="收藏" @click.stop="toggleFavorite">
        <span v-html="icon('star')"></span>
      </button>
      <span v-if="!r.coverUrl" class="glyph">{{ meta.glyph }}</span>
    </div>
    <div class="res-body">
      <h3 class="res-title">{{ r.title }}</h3>
      <p class="res-desc">{{ r.description || '暂无简介' }}</p>
      <div class="res-meta">
        <span class="who"><span class="avatar" :class="av">{{ initialOf(author) }}</span>{{ author }}</span>
        <span class="spacer"></span>
        <span>↓ {{ num(r.downloadCount) }}</span>
      </div>
    </div>
  </article>
</template>
