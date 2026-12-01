<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import TopBar from '../components/TopBar.vue'
import AppModal from '../components/AppModal.vue'
import { store } from '../store'
import { api } from '../api'
import { toast } from '../toast'
import { avatarClass, fmtDateTime, fmtTime, initialOf, num, statusMeta } from '../utils'

const route = useRoute()
const router = useRouter()

const TABS = ['dash', 'audit', 'users', 'reports', 'ann']
const currentTab = ref('dash')
const keyword = ref('')
const stats = ref({})
const auditList = ref([])
const userList = ref([])
const reportList = ref([])
const annList = ref([])
const rejectOpen = ref(false)
const rejectTarget = ref(null)
const rejectReason = ref('文件无法正常打开，请重新上传完整文件。')
const annOpen = ref(false)
const editingAnnId = ref(null)
const annForm = reactive({ title: '', content: '', status: 'PUBLISHED' })

const tab = computed(() => {
  const t = route.params.tab || 'dash'
  return TABS.includes(t) ? t : 'dash'
})

async function loadStats() {
  try {
    const data = await api('GET', '/api/admin/stats')
    stats.value = data
  } catch (e) {
    toast(e.message)
  }
}

const categoryStats = computed(() => {
  const items = (stats.value.categoryStats || []).map(it => ({ name: it.name, value: Number(it.value) || 0 }))
  const max = Math.max(1, ...items.map(it => it.value))
  const total = items.reduce((sum, it) => sum + it.value, 0) || 1
  return items.map((it, i) => ({
    ...it,
    height: Math.max(8, Math.round((it.value / max) * 150)),
    bg: i % 2 ? 'linear-gradient(180deg,#34D399,#10B981)' : 'linear-gradient(180deg,#818CF8,#4F46E5)',
    pct: Math.round((it.value / total) * 100)
  }))
})

async function loadAudit() {
  try {
    const params = new URLSearchParams({ status: 'PENDING', page: '1', size: '50' })
    if (keyword.value) params.set('keyword', keyword.value)
    const page = await api('GET', '/api/admin/resources?' + params.toString())
    auditList.value = page.list || []
  } catch (e) {
    toast(e.message)
  }
}

async function loadUsers() {
  try {
    const params = new URLSearchParams({ page: '1', size: '50' })
    if (keyword.value) params.set('keyword', keyword.value)
    const page = await api('GET', '/api/admin/users?' + params.toString())
    userList.value = page.list || []
  } catch (e) {
    toast(e.message)
  }
}

async function loadReports() {
  try {
    const page = await api('GET', '/api/admin/reports?page=1&size=50')
    reportList.value = page.list || []
  } catch (e) {
    toast(e.message)
  }
}

async function loadAnnouncements() {
  try {
    const page = await api('GET', '/api/admin/announcements?page=1&size=50')
    annList.value = page.list || []
  } catch (e) {
    toast(e.message)
  }
}

function reloadCurrent() {
  if (tab.value === 'dash') loadStats()
  else if (tab.value === 'audit') loadAudit()
  else if (tab.value === 'users') loadUsers()
  else if (tab.value === 'reports') loadReports()
  else loadAnnouncements()
}

function onSearch(value) {
  keyword.value = value
  reloadCurrent()
}

async function approveResource(id) {
  try {
    await api('POST', `/api/admin/resources/${id}/review`, { result: 'APPROVED', reason: '审核通过' })
    toast('已通过审核并发布')
    loadAudit()
    loadStats()
  } catch (e) {
    toast(e.message)
  }
}

function openReject(id) {
  rejectTarget.value = id
  rejectReason.value = '文件无法正常打开，请重新上传完整文件。'
  rejectOpen.value = true
}

async function confirmReject() {
  if (!rejectTarget.value) return
  const reason = rejectReason.value.trim()
  if (!reason) { toast('请填写驳回原因'); return }
  try {
    await api('POST', `/api/admin/resources/${rejectTarget.value}/review`, { result: 'REJECTED', reason })
    rejectOpen.value = false
    toast('已驳回并通知上传者')
    rejectTarget.value = null
    loadAudit()
    loadStats()
  } catch (e) {
    toast(e.message)
  }
}

async function changeUserStatus(u) {
  const next = u.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  if (!confirm(next === 'DISABLED' ? '确定禁用该用户吗？' : '确定恢复该用户吗？')) return
  try {
    await api('PUT', `/api/admin/users/${u.id}/status?status=${next}`)
    toast(next === 'DISABLED' ? '已禁用该用户' : '已恢复该用户')
    loadUsers()
    loadStats()
  } catch (e) {
    toast(e.message)
  }
}

async function handleReport(r, action) {
  if (!confirm(action === 'IGNORE' ? '确定忽略这条举报吗？' : '确定执行该处理操作吗？')) return
  try {
    await api('POST', `/api/admin/reports/${r.id}/handle`, { action, result: '' })
    toast(action === 'IGNORE' ? '已忽略该举报' : '处理完成')
    loadReports()
    loadStats()
  } catch (e) {
    toast(e.message)
  }
}

function reportMeta(r) {
  if (r.status === 'PENDING') return { cls: 'wait', label: '待处理' }
  if (r.status === 'HANDLED') return { cls: 'ok', label: '已处理' }
  return { cls: 'off', label: '已忽略' }
}

function reportType(r) {
  return r.targetType === 'RESOURCE' ? '资源' : r.targetType === 'COMMENT' ? '评论' : '用户'
}

function openAnnCreate() {
  editingAnnId.value = null
  annForm.title = ''
  annForm.content = ''
  annForm.status = 'PUBLISHED'
  annOpen.value = true
}

function openAnnEdit(a) {
  editingAnnId.value = a.id
  annForm.title = a.title || ''
  annForm.content = a.content || ''
  annForm.status = a.status || 'DRAFT'
  annOpen.value = true
}

async function saveAnnouncement() {
  const title = annForm.title.trim()
  const content = annForm.content.trim()
  const status = annForm.status
  if (!title) { toast('请填写公告标题'); return }
  try {
    if (editingAnnId.value) {
      await api('PUT', '/api/admin/announcements/' + editingAnnId.value, { title, content, status })
      toast('公告已更新')
    } else {
      await api('POST', '/api/admin/announcements', { title, content, status })
      toast(status === 'PUBLISHED' ? '公告已发布' : '草稿已保存')
    }
    annOpen.value = false
    loadAnnouncements()
  } catch (e) {
    toast(e.message)
  }
}

async function publishAnnouncement(a) {
  try {
    await api('POST', `/api/admin/announcements/${a.id}/publish`)
    toast('公告已发布')
    loadAnnouncements()
  } catch (e) {
    toast(e.message)
  }
}

async function deleteAnnouncement(a) {
  if (!confirm('确定删除这条公告吗？')) return
  try {
    await api('DELETE', '/api/admin/announcements/' + a.id)
    toast('公告已删除')
    loadAnnouncements()
  } catch (e) {
    toast(e.message)
  }
}

watch(tab, value => {
  currentTab.value = value
  reloadCurrent()
})

onMounted(() => {
  currentTab.value = tab.value
  loadStats()
  loadAudit()
  loadUsers()
  loadReports()
  loadAnnouncements()
})
</script>

<template>
  <TopBar
    title="管理后台"
    sub="资源审核 · 用户治理 · 公告运营"
    search-placeholder="搜索用户 / 资源…"
    :show-bell="false"
    admin-badge
    search-mode="none"
    @search="onSearch"
  />

  <main class="content">
    <section class="card" style="padding:4px 22px 0">
      <div class="tabs" style="border-bottom:none">
        <button class="tab" :class="{ active: currentTab === 'dash' }" @click="router.push('/admin/dash')">数据概览</button>
        <button class="tab" :class="{ active: currentTab === 'audit' }" @click="router.push('/admin/audit')">资源审核<span class="count">{{ stats.pendingResources || 0 }}</span></button>
        <button class="tab" :class="{ active: currentTab === 'users' }" @click="router.push('/admin/users')">用户管理</button>
        <button class="tab" :class="{ active: currentTab === 'reports' }" @click="router.push('/admin/reports')">举报处理<span class="count">{{ stats.pendingReports || 0 }}</span></button>
        <button class="tab" :class="{ active: currentTab === 'ann' }" @click="router.push('/admin/ann')">公告管理</button>
      </div>
    </section>

    <section v-show="currentTab === 'dash'">
      <div class="stats">
        <div class="stat-card ink"><div class="label">今日新增资源</div><div class="value">{{ num(stats.todayResources) }}</div><div class="delta">实时统计</div></div>
        <div class="stat-card"><div class="label">待审核资源</div><div class="value">{{ num(stats.pendingResources) }}</div><div class="delta">需在 24h 内处理</div></div>
        <div class="stat-card"><div class="label">注册用户</div><div class="value">{{ num(stats.totalUsers) }}</div><div class="delta">平台累计注册</div></div>
        <div class="stat-card"><div class="label">待处理举报</div><div class="value">{{ num(stats.pendingReports) }}</div><div class="delta" style="color:#EA580C">优先处理违规内容</div></div>
      </div>

      <div class="two-col" style="margin-top:20px;grid-template-columns:1.4fr 1fr">
        <section class="card card-pad">
          <div class="section-head" style="margin-bottom:16px"><h2>分类资源分布</h2><span class="muted">单位：个</span></div>
          <div style="display:flex;align-items:flex-end;gap:14px;height:180px;padding:10px 4px">
            <div v-for="it in categoryStats" :key="it.name" style="flex:1;text-align:center;min-width:0">
              <div :style="{ height: it.height + 'px', borderRadius: '8px 8px 0 0', background: it.bg }"></div>
              <div class="muted" style="margin-top:6px;font-size:11px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">{{ it.name }}</div>
            </div>
            <div v-if="!categoryStats.length" class="muted">暂无数据</div>
          </div>
        </section>
        <section class="card card-pad">
          <div class="section-head" style="margin-bottom:14px"><h2>热门分类</h2></div>
          <div class="stat-list">
            <template v-for="it in categoryStats.slice(0, 4)" :key="it.name">
              <div class="stat-item">{{ it.name }} <b>{{ it.pct }}%</b></div>
              <div class="progress" style="margin:-4px 0 4px"><i :style="{ width: it.pct + '%' }"></i></div>
            </template>
            <div v-if="!categoryStats.length" class="muted">暂无数据</div>
          </div>
        </section>
      </div>
    </section>

    <section v-show="currentTab === 'audit'">
      <div class="card" style="overflow:hidden">
        <table class="table">
          <thead><tr><th>资源名称</th><th>上传者</th><th>分类</th><th>提交时间</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in auditList" :key="r.id">
              <td><div class="cell-title">{{ r.title }}</div><div class="muted">{{ r.type }} · {{ r.categoryName || '未分类' }}</div></td>
              <td><div class="cell-user"><span class="avatar" :class="avatarClass(r.uploaderId)">{{ initialOf(r.uploaderName) }}</span>{{ r.uploaderName || '匿名' }}</div></td>
              <td><span class="badge doc">{{ r.categoryName || '未分类' }}</span></td>
              <td class="muted">{{ fmtDateTime(r.createdAt) }}</td>
              <td><span class="pill" :class="statusMeta(r.status).cls">{{ statusMeta(r.status).label }}</span></td>
              <td>
                <button class="btn btn-soft btn-sm" @click="approveResource(r.id)">通过</button>
                <button class="btn btn-ghost btn-sm" @click="openReject(r.id)">驳回</button>
                <button class="btn btn-ghost btn-sm" @click="router.push('/preview?id=' + r.id)">查看</button>
              </td>
            </tr>
            <tr v-if="!auditList.length"><td colspan="6" style="padding:36px;text-align:center;color:#64748B">暂无待审核资源</td></tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-show="currentTab === 'users'">
      <div class="card" style="overflow:hidden">
        <table class="table">
          <thead><tr><th>用户</th><th>用户 ID</th><th>邮箱</th><th>角色</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="u in userList" :key="u.id">
              <td><div class="cell-user"><span class="avatar" :class="avatarClass(u.id)">{{ initialOf(u.nickname || u.username) }}</span><b>{{ u.nickname || u.username }}</b></div></td>
              <td class="muted">#{{ u.id }}</td>
              <td class="muted">{{ u.email || '—' }}</td>
              <td class="muted">{{ u.role === 'ADMIN' ? '管理员' : '学习者' }}</td>
              <td><span class="pill" :class="u.status === 'ACTIVE' ? 'ok' : 'reject'">{{ u.status === 'ACTIVE' ? '正常' : '已禁用' }}</span></td>
              <td>
                <span v-if="(store.user && store.user.id === u.id) || u.role === 'ADMIN'" class="muted">—</span>
                <button
                  v-else
                  class="btn btn-ghost btn-sm"
                  :style="{ color: u.status === 'ACTIVE' ? '#B91C1C' : '#047857' }"
                  @click="changeUserStatus(u)"
                >{{ u.status === 'ACTIVE' ? '禁用' : '恢复' }}</button>
              </td>
            </tr>
            <tr v-if="!userList.length"><td colspan="6" style="padding:36px;text-align:center;color:#64748B">没有找到匹配的用户</td></tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-show="currentTab === 'reports'">
      <div class="card" style="overflow:hidden">
        <table class="table">
          <thead><tr><th>被举报内容</th><th>举报原因</th><th>举报人</th><th>时间</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in reportList" :key="r.id">
              <td><div class="cell-title">{{ r.targetTitle || '已删除的内容' }}</div><div class="muted">{{ reportType(r) }}举报</div></td>
              <td>{{ r.reason }}</td>
              <td class="muted">{{ r.reporterName || '—' }}</td>
              <td class="muted">{{ fmtTime(r.createdAt) }}</td>
              <td><span class="pill" :class="reportMeta(r).cls">{{ reportMeta(r).label }}</span></td>
              <td>
                <template v-if="r.status === 'PENDING'">
                  <button v-if="r.targetType === 'RESOURCE'" class="btn btn-ghost btn-sm" @click="router.push('/preview?rid=' + r.id)">查看</button>
                  <button v-if="r.targetType === 'RESOURCE'" class="btn btn-soft btn-sm" @click="handleReport(r, 'DELETE_RESOURCE')">下架资源</button>
                  <button v-if="r.targetType === 'COMMENT'" class="btn btn-soft btn-sm" @click="handleReport(r, 'DELETE_COMMENT')">删除评论</button>
                  <button class="btn btn-ghost btn-sm" @click="handleReport(r, 'IGNORE')">忽略</button>
                </template>
                <span v-else class="muted">{{ r.handleResult || '—' }}</span>
              </td>
            </tr>
            <tr v-if="!reportList.length"><td colspan="6" style="padding:36px;text-align:center;color:#64748B">暂无举报记录</td></tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-show="currentTab === 'ann'">
      <div class="row" style="margin-bottom:14px">
        <span class="muted">共 <b>{{ annList.length }}</b> 条公告</span>
        <span class="spacer"></span>
        <button class="btn btn-primary btn-sm" @click="openAnnCreate">＋ 发布公告</button>
      </div>
      <div class="card" style="overflow:hidden">
        <table class="table">
          <thead><tr><th>公告标题</th><th>发布时间</th><th>浏览量</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="a in annList" :key="a.id">
              <td class="cell-title">{{ a.title }}</td>
              <td class="muted">{{ a.publishedAt ? fmtDateTime(a.publishedAt) : '未发布' }}</td>
              <td class="muted">{{ num(a.views) }}</td>
              <td><span class="pill" :class="a.status === 'PUBLISHED' ? 'ok' : 'off'">{{ a.status === 'PUBLISHED' ? '已发布' : '草稿' }}</span></td>
              <td>
                <button class="btn btn-ghost btn-sm" @click="openAnnEdit(a)">编辑</button>
                <button v-if="a.status !== 'PUBLISHED'" class="btn btn-soft btn-sm" @click="publishAnnouncement(a)">发布</button>
                <button class="btn btn-ghost btn-sm" style="color:#B91C1C" @click="deleteAnnouncement(a)">删除</button>
              </td>
            </tr>
            <tr v-if="!annList.length"><td colspan="5" style="padding:36px;text-align:center;color:#64748B">暂无公告</td></tr>
          </tbody>
        </table>
      </div>
    </section>
  </main>

  <AppModal :open="rejectOpen" @close="rejectOpen = false">
    <div class="modal-head"><h3>驳回资源</h3></div>
    <div class="modal-body">
      <div class="field">
        <label>驳回原因</label>
        <textarea v-model="rejectReason" class="textarea" placeholder="请说明具体原因，便于上传者修改…"></textarea>
      </div>
      <p class="hint" style="margin-top:10px">驳回结果会通过站内消息通知上传者。</p>
    </div>
    <div class="modal-foot">
      <button class="btn btn-ghost" @click="rejectOpen = false">取消</button>
      <button class="btn btn-primary" @click="confirmReject">确认驳回</button>
    </div>
  </AppModal>

  <AppModal :open="annOpen" width="min(560px,100%)" @close="annOpen = false">
    <div class="modal-head"><h3>{{ editingAnnId ? '编辑公告' : '发布公告' }}</h3></div>
    <div class="modal-body">
      <div class="field" style="margin-bottom:14px">
        <label>公告标题</label>
        <input v-model="annForm.title" class="input" placeholder="请输入公告标题">
      </div>
      <div class="field" style="margin-bottom:14px">
        <label>公告内容</label>
        <textarea v-model="annForm.content" class="textarea" style="min-height:130px" placeholder="请输入公告正文…"></textarea>
      </div>
      <div class="field">
        <label>公告状态</label>
        <select v-model="annForm.status" class="select">
          <option value="PUBLISHED">已发布</option>
          <option value="DRAFT">草稿</option>
        </select>
      </div>
    </div>
    <div class="modal-foot">
      <button class="btn btn-ghost" @click="annOpen = false">取消</button>
      <button class="btn btn-primary" @click="saveAnnouncement">保存</button>
    </div>
  </AppModal>
</template>
