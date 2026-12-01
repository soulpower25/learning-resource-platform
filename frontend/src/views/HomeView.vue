<script setup>
import { computed, onMounted, ref } from 'vue'
import TopBar from '../components/TopBar.vue'
import ResourceCard from '../components/ResourceCard.vue'
import { store } from '../store'
import { api } from '../api'
import { toast } from '../toast'
import { fmtDate, fmtTime, greeting, num, parseDate } from '../utils'

const categories = ref([])
const list = ref([])
const totalCount = ref(0)
const announcements = ref([])
const loading = ref(true)

const isUser = computed(() => !!store.user && store.user.role !== 'ADMIN')
const title = computed(() => {
  if (!store.user) return '欢迎来到 EduShare'
  return greeting() + '，' + (store.user.nickname || store.user.username)
})
const sub = computed(() => store.user ? '今天想学点什么？' : '浏览公开资源，登录后可上传、收藏与参与讨论')

const featured = computed(() => list.value[0] || null)
const heroLink = computed(() => featured.value ? '/detail/' + featured.value.id : '/upload')

const weekCount = computed(() => {
  const weekAgo = Date.now() - 7 * 86400000
  return list.value.filter(r => {
    const d = parseDate(r.createdAt)
    return d && d.getTime() >= weekAgo
  }).length
})
const total = computed(() => totalCount.value || list.value.length)
const downloadSum = computed(() => list.value.reduce((sum, r) => sum + Number(r.downloadCount || 0), 0))
const uploaders = computed(() => new Set(list.value.map(r => r.uploaderId)).size)
const recommended = computed(() => list.value.slice(0, 3))

onMounted(async () => {
  try {
    const [cats, page, anns] = await Promise.all([
      api('GET', '/api/categories'),
      api('GET', '/api/resources?sort=latest&page=1&size=50'),
      api('GET', '/api/announcements?page=1&size=3')
    ])
    categories.value = cats || []
    list.value = page.list || []
    totalCount.value = page.total || list.value.length
    announcements.value = anns.list || []
  } catch (e) {
    toast(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <TopBar :title="title" :sub="sub" :show-upload="isUser" />

  <main class="content">
    <section class="hero-card">
      <span class="badge">本周精选 · 编辑推荐</span>
      <template v-if="featured">
        <h2 class="hero-title">{{ featured.title }}</h2>
        <p class="hero-desc">{{ featured.description || '暂无简介' }}</p>
        <div class="row" style="margin-top:18px;position:relative;z-index:1">
          <router-link class="btn" style="background:#fff;color:#4F46E5" :to="heroLink">查看详情</router-link>
          <router-link class="btn" style="background:rgba(255,255,255,.18);color:#fff" to="/browse">浏览全部资源</router-link>
          <span style="font-size:12px;opacity:.85">作者 {{ featured.uploaderName || '匿名用户' }} · 更新于 {{ fmtTime(featured.updatedAt || featured.publishedAt) }}</span>
        </div>
        <div class="hero-stats">
          <div><b>{{ num(featured.viewCount) }}</b><span>浏览</span></div>
          <div><b>{{ num(featured.downloadCount) }}</b><span>下载</span></div>
          <div><b>{{ num(featured.commentCount) }}</b><span>评论</span></div>
        </div>
      </template>
      <template v-else>
        <h2 class="hero-title">{{ loading ? '正在加载推荐资源…' : '还没有已发布的资源' }}</h2>
        <p class="hero-desc">{{ loading ? '' : '登录后上传你的第一份学习资源，审核通过后就会出现在这里。' }}</p>
        <div class="row" style="margin-top:18px;position:relative;z-index:1">
          <router-link class="btn" style="background:#fff;color:#4F46E5" :to="heroLink">{{ loading ? '查看详情' : '上传资源' }}</router-link>
          <router-link class="btn" style="background:rgba(255,255,255,.18);color:#fff" to="/browse">浏览全部资源</router-link>
        </div>
      </template>
    </section>

    <section class="grid-cards" style="grid-template-columns:repeat(4,1fr);margin-bottom:24px">
      <div class="card card-pad">
        <div class="muted" style="font-size:12px">近 7 天新增资源</div>
        <div style="font-size:24px;font-weight:700;margin-top:6px">{{ num(weekCount) }}</div>
        <div style="font-size:12px;color:#10B981;margin-top:4px">↑ 持续更新中</div>
      </div>
      <div class="card card-pad">
        <div class="muted" style="font-size:12px">平台资源总数</div>
        <div style="font-size:24px;font-weight:700;margin-top:6px">{{ num(total) }}</div>
        <div style="font-size:12px;color:#64748B;margin-top:4px">覆盖 {{ categories.length }} 个分类</div>
      </div>
      <div class="card card-pad">
        <div class="muted" style="font-size:12px">累计下载</div>
        <div style="font-size:24px;font-weight:700;margin-top:6px">{{ num(downloadSum) }}</div>
        <div style="font-size:12px;color:#10B981;margin-top:4px">↑ 稳定增长</div>
      </div>
      <div class="card card-pad">
        <div class="muted" style="font-size:12px">活跃分享者</div>
        <div style="font-size:24px;font-weight:700;margin-top:6px">{{ num(uploaders) }}</div>
        <div style="font-size:12px;color:#64748B;margin-top:4px">共 {{ uploaders }} 位同学分享</div>
      </div>
    </section>

    <div class="two-col" style="grid-template-columns:1fr 330px">
      <div style="display:flex;flex-direction:column;gap:24px">
        <section>
          <div class="section-head" style="margin-bottom:14px">
            <h2>为你推荐</h2>
            <span class="muted">根据最新发布与热度精选</span>
            <div class="spacer"></div>
            <router-link class="muted" to="/browse">查看全部 →</router-link>
          </div>
          <div class="grid-cards">
            <ResourceCard v-for="r in recommended" :key="r.id" :r="r" />
            <div v-if="!recommended.length" class="card card-pad" style="grid-column:1/-1;color:#64748B">暂无推荐资源</div>
          </div>
        </section>

        <section class="card card-pad">
          <div class="section-head" style="margin-bottom:12px">
            <h2>热门分类</h2>
            <div class="spacer"></div>
            <router-link class="muted" to="/browse">全部分类 →</router-link>
          </div>
          <div class="row wrap" style="gap:10px">
            <router-link
              v-for="c in categories"
              :key="c.id"
              class="chip"
              :to="{ path: '/browse', query: { categoryId: c.id } }"
            >{{ c.name }} <span style="opacity:.6">{{ c.resourceCount || 0 }}</span></router-link>
          </div>
        </section>
      </div>

      <aside style="display:flex;flex-direction:column;gap:16px">
        <section class="card card-pad">
          <div class="section-head" style="margin-bottom:8px">
            <h2>平台公告</h2>
            <div class="spacer"></div>
            <router-link class="muted" style="font-size:12px" to="/announcements">全部 →</router-link>
          </div>
          <router-link
            v-for="a in announcements"
            :key="a.id"
            to="/announcements"
            style="display:block;padding:11px 0;border-bottom:1px solid #F1F3FA;color:inherit"
          >
            <b style="font-size:13px;display:block;line-height:1.5">{{ a.title }}</b>
            <div class="row" style="margin-top:4px">
              <span class="muted" style="font-size:12px">{{ fmtDate(a.publishedAt || a.createdAt) }}</span>
            </div>
          </router-link>
          <div v-if="!announcements.length" class="muted" style="padding:10px 0">暂无公告</div>
        </section>

        <section v-if="isUser" class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:12px">快捷入口</h3>
          <div style="display:grid;gap:8px">
            <router-link class="btn btn-soft btn-block" to="/upload">上传新资源</router-link>
            <router-link class="btn btn-ghost btn-block" to="/profile">我的资源与收藏</router-link>
            <router-link class="btn btn-ghost btn-block" to="/notices">查看消息通知</router-link>
          </div>
        </section>
      </aside>
    </div>
  </main>
</template>
