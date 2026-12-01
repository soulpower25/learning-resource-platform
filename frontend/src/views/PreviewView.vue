<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import { toast } from '../toast'
import { fmtDateTime, fmtSize, num, statusMeta } from '../utils'

const route = useRoute()
const router = useRouter()

const resourceId = ref(Number(route.query.id) || 0)
const reportId = ref(Number(route.query.rid) || 0)
const resource = ref(null)
const report = ref(null)
const title = ref('资源预览')
const meta = ref('正在加载…')
const backTo = ref('/admin/audit')
const backText = ref('← 返回资源审核')

const canReview = computed(() => resource.value && resource.value.status === 'PENDING')
const canHandleReport = computed(() => report.value && report.value.status === 'PENDING')

async function loadResourceReview(id) {
  try {
    resource.value = await api('GET', '/api/resources/' + id)
    title.value = resource.value.title
    meta.value = `${resource.value.type} · ${resource.value.categoryName} · 上传者 ${resource.value.uploaderName} · ${fmtDateTime(resource.value.createdAt)} 提交`
  } catch (e) {
    title.value = '资源不存在'
    meta.value = e.message
  }
}

async function loadReportReview(id) {
  try {
    const page = await api('GET', '/api/admin/reports?page=1&size=100')
    report.value = (page.list || []).find(r => r.id === id) || null
  } catch (e) {
    report.value = null
  }
  if (!report.value) {
    title.value = '举报记录不存在'
    meta.value = ''
    return
  }
  backTo.value = '/admin/reports'
  backText.value = '← 返回举报处理'
  title.value = report.value.targetTitle || '被举报内容'
  meta.value = `${report.value.targetType === 'RESOURCE' ? '资源' : report.value.targetType === 'COMMENT' ? '评论' : '用户'} · 举报人 ${report.value.reporterName} · ${fmtDateTime(report.value.createdAt)}`
  if (report.value.targetType === 'RESOURCE') {
    try { resource.value = await api('GET', '/api/resources/' + report.value.targetId) } catch (e) { resource.value = null }
  }
}

async function downloadResource() {
  const id = resource.value ? resource.value.id : 0
  if (!id) return
  try {
    const data = await api('POST', `/api/resources/${id}/download`)
    toast('开始下载：' + (data.fileName || '资源文件'))
    if (data.fileUrl) {
      const a = document.createElement('a')
      a.href = data.fileUrl
      a.download = data.fileName || ''
      a.target = '_blank'
      document.body.appendChild(a)
      a.click()
      a.remove()
    }
  } catch (e) {
    toast(e.message)
  }
}

async function approveResource() {
  try {
    await api('POST', `/api/admin/resources/${resource.value.id}/review`, { result: 'APPROVED', reason: '审核通过' })
    toast('已通过审核并发布')
    setTimeout(() => router.push('/admin/audit'), 600)
  } catch (e) {
    toast(e.message)
  }
}

async function rejectResource() {
  const reason = (prompt('请输入驳回原因', '文件无法正常打开，请重新上传完整文件。') || '').trim()
  if (!reason) return
  try {
    await api('POST', `/api/admin/resources/${resource.value.id}/review`, { result: 'REJECTED', reason })
    toast('已驳回并通知上传者')
    setTimeout(() => router.push('/admin/audit'), 600)
  } catch (e) {
    toast(e.message)
  }
}

async function handleReport(action) {
  if (!report.value) return
  if (!confirm(action === 'IGNORE' ? '确定忽略这条举报吗？' : '确定执行该处理操作吗？')) return
  try {
    await api('POST', `/api/admin/reports/${report.value.id}/handle`, { action, result: '' })
    toast(action === 'IGNORE' ? '已忽略该举报' : '处理完成')
    setTimeout(() => router.push('/admin/reports'), 600)
  } catch (e) {
    toast(e.message)
  }
}

const reportStatus = computed(() => {
  if (!report.value) return { cls: 'wait', label: '—' }
  if (report.value.status === 'PENDING') return { cls: 'wait', label: '待核实' }
  if (report.value.status === 'HANDLED') return { cls: 'ok', label: '已处理' }
  return { cls: 'off', label: '已忽略' }
})

onMounted(() => {
  if (resourceId.value) loadResourceReview(resourceId.value)
  else if (reportId.value) loadReportReview(reportId.value)
  else {
    title.value = '缺少参数'
    meta.value = '请从管理后台进入预览'
  }
})
</script>

<template>
  <div class="preview-page">
    <div class="pv-top">
      <router-link class="btn btn-ghost btn-sm" :to="backTo">{{ backText }}</router-link>
      <div style="flex:1;min-width:0">
        <div class="title">{{ title }}</div>
        <div class="sub">{{ meta }}</div>
      </div>
      <div style="display:flex;gap:8px">
        <template v-if="resource">
          <button class="btn btn-soft btn-sm" @click="downloadResource">下载文件</button>
          <template v-if="canReview">
            <button class="btn btn-ghost btn-sm" style="color:#B91C1C" @click="rejectResource">驳回</button>
            <button class="btn btn-primary btn-sm" @click="approveResource">通过审核</button>
          </template>
        </template>
        <template v-else-if="canHandleReport">
          <button v-if="report.targetType === 'RESOURCE' && resource" class="btn btn-soft btn-sm" @click="downloadResource">下载文件</button>
          <button v-if="report.targetType === 'RESOURCE' && resource" class="btn btn-sm" style="color:#B91C1C;border-color:#FECACA;background:#FEF2F2" @click="handleReport('DELETE_RESOURCE')">下架资源</button>
          <button v-if="report.targetType === 'COMMENT'" class="btn btn-sm" style="color:#B91C1C;border-color:#FECACA;background:#FEF2F2" @click="handleReport('DELETE_COMMENT')">删除评论</button>
          <button class="btn btn-ghost btn-sm" @click="handleReport('IGNORE')">忽略举报</button>
        </template>
        <span v-else-if="report" class="muted">该举报已处理</span>
      </div>
    </div>

    <main class="pv-wrap">
      <div class="paper">
        <template v-if="resourceId">
          <template v-if="resource">
            <h1>{{ resource.title }}</h1>
            <div class="cover-meta">
              <span class="badge doc">{{ resource.categoryName || '未分类' }}</span>
              <span class="pill" :class="statusMeta(resource.status).cls">{{ statusMeta(resource.status).label }}</span>
              <span class="muted" style="font-size:12px">{{ resource.fileName || '未上传文件' }} · {{ fmtSize(resource.fileSize) }}</span>
            </div>
            <div v-if="resource.status === 'REJECTED' && resource.rejectReason" class="report-note">驳回原因：{{ resource.rejectReason }}</div>
            <h2>一、资源简介</h2>
            <p>{{ resource.description || '暂无简介' }}</p>
            <h2>二、资源信息</h2>
            <ul>
              <li>上传者：{{ resource.uploaderName || '匿名用户' }}</li>
              <li>资源分类：{{ resource.categoryName || '未分类' }}</li>
              <li>资源类型：{{ resource.type || '文档' }}</li>
              <li>文件大小：{{ fmtSize(resource.fileSize) }}</li>
              <li>提交时间：{{ fmtDateTime(resource.createdAt) }}</li>
              <li>标签：{{ (resource.tags && resource.tags.length) ? resource.tags.map(t => t.name).join('、') : '无' }}</li>
            </ul>
            <h2>三、审核提示</h2>
            <p>请重点核对资源是否完整可打开、是否包含侵权或广告内容、描述与文件是否一致。通过后资源将立即发布；驳回时请填写具体原因，系统会通知上传者。</p>
          </template>
          <p v-else class="muted">{{ meta }}</p>
        </template>

        <template v-else-if="report">
          <h1>{{ resource ? resource.title : (report.targetTitle || '被举报内容') }}</h1>
          <div class="cover-meta">
            <span class="badge doc">{{ resource ? resource.categoryName : '—' }}</span>
            <span class="pill" :class="reportStatus.cls">{{ reportStatus.label }}</span>
            <span class="muted" style="font-size:12px">{{ resource ? (resource.fileName || '未上传文件') + ' · ' + fmtSize(resource.fileSize) : '—' }}</span>
          </div>
          <div class="report-note">
            举报原因：{{ report.reason }}
            <template v-if="report.handleResult"><br>处理结果：{{ report.handleResult }}</template>
          </div>
          <h2>一、被举报内容</h2>
          <p>{{ resource ? (resource.description || '暂无简介') : (report.targetTitle || '') }}</p>
          <h2>二、举报信息</h2>
          <ul>
            <li>举报人：{{ report.reporterName || '—' }}</li>
            <li>举报对象：{{ report.targetType === 'RESOURCE' ? '资源' : report.targetType === 'COMMENT' ? '评论' : '用户' }}</li>
            <li>举报时间：{{ fmtDateTime(report.createdAt) }}</li>
            <li>当前状态：{{ report.status === 'PENDING' ? '待处理' : report.status === 'HANDLED' ? '已处理' : '已忽略' }}</li>
          </ul>
          <h2>三、处理建议</h2>
          <p>请核实举报内容是否属实。若资源或评论确实违规，可执行下架/删除；若举报不成立，可选择忽略。处理结果会自动通知举报人。</p>
        </template>

        <p v-else class="muted">{{ meta }}</p>
      </div>
    </main>
  </div>
</template>

<style scoped>
.preview-page{min-height:100vh;background:#EEF1F8}
.pv-top{position:sticky;top:0;z-index:10;background:#fff;border-bottom:1px solid #E8ECF6;padding:14px 28px;display:flex;align-items:center;gap:14px}
.pv-top .title{font-size:16px;font-weight:700;color:#0F172A;line-height:1.3}
.pv-top .sub{font-size:12px;color:#64748B;margin-top:2px}
.pv-wrap{max-width:1000px;margin:24px auto 48px;padding:0 24px}
.paper{background:#fff;border-radius:14px;box-shadow:0 10px 30px rgba(15,23,42,.07);padding:56px 64px;line-height:1.85;color:#1E293B}
.paper h1{font-size:24px;line-height:1.5;margin:0 0 10px;color:#0F172A}
.paper h2{font-size:16px;margin:30px 0 10px;padding-left:10px;border-left:3px solid #4F46E5;color:#0F172A}
.paper p{font-size:14px;margin:0 0 12px;color:#334155}
.paper ul{margin:0 0 14px;padding-left:22px;font-size:14px;color:#334155}
.paper li{margin:4px 0}
.paper .cover-meta{display:flex;flex-wrap:wrap;gap:8px;margin:14px 0 26px}
.report-note{background:#FFF7ED;border:1px solid #FED7AA;border-left:4px solid #F59E0B;border-radius:10px;padding:12px 16px;font-size:13.5px;line-height:1.75;color:#9A3412;margin:4px 0 26px}
</style>
