<script setup>
import { onMounted, ref } from 'vue'
import TopBar from '../components/TopBar.vue'
import AppModal from '../components/AppModal.vue'
import { api } from '../api'
import { toast } from '../toast'
import { fmtDate, fmtDateTime, icon, num } from '../utils'

const list = ref([])
const loading = ref(true)
const detailOpen = ref(false)
const current = ref(null)
const switches = ref([true, true, true])

async function loadAnnouncements() {
  try {
    const page = await api('GET', '/api/announcements?page=1&size=50')
    list.value = page.list || []
  } catch (e) {
    toast(e.message)
  } finally {
    loading.value = false
  }
}

async function openAnnouncement(id) {
  try {
    current.value = await api('GET', '/api/announcements/' + id)
    detailOpen.value = true
    loadAnnouncements()
  } catch (e) {
    toast(e.message)
  }
}

onMounted(loadAnnouncements)
</script>

<template>
  <TopBar title="平台公告" sub="活动、规则与系统维护通知" :show-search="false" :show-bell="false">
    <template #actions>
      <router-link class="btn btn-ghost btn-sm" to="/notices">我的消息</router-link>
    </template>
  </TopBar>

  <main class="content narrow">
    <div class="two-col" style="grid-template-columns:1fr 330px">
      <section class="card">
        <div style="padding:22px 22px 12px">
          <div class="section-head" style="margin:0"><h2>全部公告</h2><span class="muted">仅展示已发布公告</span></div>
        </div>
        <div style="padding:0 22px">
          <div
            v-for="a in list"
            :key="a.id"
            class="notice"
            style="cursor:pointer;border-radius:12px;align-items:flex-start"
            @click="openAnnouncement(a.id)"
          >
            <div class="ico b"><span v-html="icon('megaphone')"></span></div>
            <div class="txt">
              <b>{{ a.title }}</b>
              <p>发布于 {{ fmtDate(a.publishedAt || a.createdAt) }} · 阅读 {{ num(a.views) }}</p>
            </div>
          </div>
          <div v-if="!loading && !list.length" style="padding:40px;text-align:center;color:#64748B">暂无公告</div>
          <div v-if="loading" style="padding:40px;text-align:center;color:#64748B">正在加载公告…</div>
        </div>
      </section>

      <aside style="display:flex;flex-direction:column;gap:16px">
        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:10px">公告订阅</h3>
          <div class="row" style="justify-content:space-between;padding:8px 0">
            <span style="font-size:12.5px">活动通知</span>
            <button class="switch" :class="{ on: switches[0] }" @click="switches[0] = !switches[0]"></button>
          </div>
          <div class="row" style="justify-content:space-between;padding:8px 0">
            <span style="font-size:12.5px">审核规则更新</span>
            <button class="switch" :class="{ on: switches[1] }" @click="switches[1] = !switches[1]"></button>
          </div>
          <div class="row" style="justify-content:space-between;padding:8px 0">
            <span style="font-size:12.5px">系统维护提醒</span>
            <button class="switch" :class="{ on: switches[2] }" @click="switches[2] = !switches[2]"></button>
          </div>
        </section>
        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:8px">公告规范</h3>
          <p class="muted" style="font-size:12.5px;line-height:1.7;margin:0">平台公告由管理员发布，内容需包含生效时间、影响范围与处理方式；涉及资源规则的变更会同步推送到消息通知。</p>
        </section>
      </aside>
    </div>
  </main>

  <AppModal :open="detailOpen" width="min(620px,100%)" @close="detailOpen = false">
    <div class="modal-head"><h3>{{ current ? current.title : '公告' }}</h3></div>
    <div class="modal-body">
      <div class="muted" style="margin-bottom:12px">{{ current ? '发布于 ' + fmtDateTime(current.publishedAt || current.createdAt) + ' · 阅读 ' + num(current.views) : '' }}</div>
      <div style="font-size:13.5px;line-height:1.9;color:#334155;white-space:pre-wrap">{{ current ? (current.content || '暂无内容') : '' }}</div>
    </div>
    <div class="modal-foot">
      <button class="btn btn-primary" @click="detailOpen = false">知道了</button>
    </div>
  </AppModal>
</template>
