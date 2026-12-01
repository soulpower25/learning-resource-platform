<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import TopBar from '../components/TopBar.vue'
import { store, refreshUnread } from '../store'
import { api } from '../api'
import { toast } from '../toast'
import { fmtTime, icon } from '../utils'

const router = useRouter()
const allNotices = ref([])
const currentCat = ref('all')
const switches = ref([true, true, false])

const NOTICE_META = {
  REVIEW: { icon: 'shield', tone: 'b', cat: 'audit' },
  COMMENT: { icon: 'message', tone: 'g', cat: 'social' },
  FOLLOW: { icon: 'users', tone: 'g', cat: 'social' },
  REPORT: { icon: 'flag', tone: 'a', cat: 'audit' },
  ANNOUNCEMENT: { icon: 'megaphone', tone: 'b', cat: 'system' },
  SYSTEM: { icon: 'heart', tone: 'a', cat: 'social' }
}

const list = computed(() => {
  if (currentCat.value === 'all') return allNotices.value
  return allNotices.value.filter(n => (NOTICE_META[n.type] || NOTICE_META.SYSTEM).cat === currentCat.value)
})

function metaOf(n) {
  return NOTICE_META[n.type] || NOTICE_META.SYSTEM
}

async function loadNotices() {
  try {
    allNotices.value = await api('GET', '/api/notices?limit=50')
  } catch (e) {
    toast(e.message)
  }
}

async function readAll() {
  try {
    await api('POST', '/api/notices/read-all')
    toast('已全部标记为已读')
    store.unread = 0
    await loadNotices()
    await refreshUnread()
  } catch (e) {
    toast(e.message)
  }
}

async function openNotice(notice) {
  if (!notice.isRead) {
    try {
      await api('POST', `/api/notices/${notice.id}/read`)
      notice.isRead = true
      await refreshUnread()
    } catch (e) { /* ignore */ }
  }
  if (notice.type === 'ANNOUNCEMENT') {
    router.push('/announcements')
  } else if (notice.relatedId) {
    if (notice.type === 'COMMENT') {
      router.push({ path: '/detail/' + notice.relatedId, query: { tab: 'comments' } })
    } else {
      router.push('/detail/' + notice.relatedId)
    }
  }
}

onMounted(loadNotices)
</script>

<template>
  <TopBar title="消息通知" sub="审核结果与互动提醒" :show-bell="false">
    <template #actions>
      <button class="btn btn-ghost btn-sm" @click="readAll">全部已读</button>
    </template>
  </TopBar>

  <main class="content narrow">
    <div class="two-col" style="grid-template-columns:1fr 330px">
      <section class="card">
        <div style="padding:4px 22px 0">
          <div class="tabs">
            <button class="tab" :class="{ active: currentCat === 'all' }" @click="currentCat = 'all'">全部</button>
            <button class="tab" :class="{ active: currentCat === 'audit' }" @click="currentCat = 'audit'">审核</button>
            <button class="tab" :class="{ active: currentCat === 'social' }" @click="currentCat = 'social'">互动</button>
            <button class="tab" :class="{ active: currentCat === 'system' }" @click="currentCat = 'system'">系统</button>
          </div>
        </div>
        <div style="padding:0 22px">
          <div
            v-for="n in list"
            :key="n.id"
            class="notice"
            :style="{ cursor: 'pointer', borderRadius: '12px', background: n.isRead ? '' : '#F8FAFF' }"
            @click="openNotice(n)"
          >
            <div class="ico" :class="metaOf(n).tone"><span v-html="icon(metaOf(n).icon)"></span></div>
            <div class="txt">
              <b>{{ n.title }}</b>
              <p>{{ n.content || '' }}</p>
            </div>
            <span class="time">{{ fmtTime(n.createdAt) }}</span>
          </div>
          <div v-if="!list.length" style="padding:40px;text-align:center;color:#64748B">暂无消息</div>
        </div>
      </section>

      <aside style="display:flex;flex-direction:column;gap:16px">
        <section class="card card-pad">
          <div class="section-head" style="margin-bottom:10px"><h2>平台公告</h2></div>
          <p class="muted" style="font-size:12.5px;line-height:1.7;margin:0 0 12px">活动、规则与系统维护通知已移至独立页面。</p>
          <router-link class="btn btn-ghost btn-block btn-sm" to="/announcements">前往平台公告 →</router-link>
        </section>
        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:10px">消息偏好</h3>
          <div class="row" style="justify-content:space-between;padding:8px 0">
            <span style="font-size:12.5px">审核结果通知</span>
            <button class="switch" :class="{ on: switches[0] }" @click="switches[0] = !switches[0]"></button>
          </div>
          <div class="row" style="justify-content:space-between;padding:8px 0">
            <span style="font-size:12.5px">评论与点赞提醒</span>
            <button class="switch" :class="{ on: switches[1] }" @click="switches[1] = !switches[1]"></button>
          </div>
          <div class="row" style="justify-content:space-between;padding:8px 0">
            <span style="font-size:12.5px">平台活动推送</span>
            <button class="switch" :class="{ on: switches[2] }" @click="switches[2] = !switches[2]"></button>
          </div>
        </section>
      </aside>
    </div>
  </main>
</template>
