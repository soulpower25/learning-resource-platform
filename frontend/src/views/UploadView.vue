<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import TopBar from '../components/TopBar.vue'
import { store } from '../store'
import { api } from '../api'
import { toast } from '../toast'
import { fmtSize, icon, statusMeta } from '../utils'

const route = useRoute()
const router = useRouter()

const PRESET_TAGS = ['Vue3', 'TypeScript', '工程化', '前端', '后端', '数据库', '算法', '考研', '人工智能', '设计']

const categories = ref([])
const editingId = ref(Number(route.query.id) || 0)
const editingOriginal = reactive({ fileName: '', fileUrl: '', fileSize: 0 })
const fileState = reactive({ fileName: '', fileUrl: '', fileSize: 0 })
const selectedTags = ref([])
const saving = ref(false)
const currentStatus = ref('DRAFT')
const fileInput = ref(null)
const uploadVisible = ref(false)
const uploadName = ref('')
const uploadPct = ref('0%')
const barWidth = ref('0%')
const recent = ref([])
const recentLoading = ref(true)

const form = reactive({ title: '', description: '', categoryId: '', type: '代码' })
const copyright = ref(true)
const statusInfo = computed(() => statusMeta(currentStatus.value))

const allTags = computed(() => {
  const set = new Set(PRESET_TAGS)
  selectedTags.value.forEach(t => set.add(t))
  return Array.from(set)
})

function hasTag(name) { return selectedTags.value.includes(name) }

function toggleTag(name) {
  if (hasTag(name)) selectedTags.value = selectedTags.value.filter(t => t !== name)
  else selectedTags.value = [...selectedTags.value, name]
}

function addTag() {
  const name = (prompt('输入新标签名称') || '').trim()
  if (!name) return
  if (name.length > 50) { toast('标签最多 50 个字符'); return }
  if (selectedTags.value.length >= 8 && !hasTag(name)) { toast('最多选择 8 个标签'); return }
  if (!hasTag(name)) selectedTags.value = [...selectedTags.value, name]
}

function pickFile() { if (fileInput.value) fileInput.value.click() }

function onFileChange(event) {
  const file = event.target.files && event.target.files[0]
  if (file) uploadFile(file)
}

function onDrop(event) {
  const file = event.dataTransfer.files && event.dataTransfer.files[0]
  if (file) uploadFile(file)
}

async function uploadFile(file) {
  uploadVisible.value = true
  uploadName.value = file.name
  barWidth.value = '25%'
  uploadPct.value = '上传中…'
  const data = new FormData()
  data.append('file', file)
  try {
    const result = await api('POST', '/api/files', data)
    fileState.fileName = result.fileName || file.name
    fileState.fileUrl = result.fileUrl || ''
    fileState.fileSize = result.fileSize || file.size
    barWidth.value = '100%'
    uploadPct.value = '100%'
    toast('文件上传完成')
  } catch (e) {
    barWidth.value = '0%'
    uploadPct.value = '失败'
    toast(e.message)
  }
}

async function loadCategories() {
  try {
    categories.value = await api('GET', '/api/categories')
    if (categories.value.length && !form.categoryId) form.categoryId = String(categories.value[0].id)
  } catch (e) {
    toast(e.message)
  }
}

async function loadEditing() {
  try {
    const r = await api('GET', '/api/resources/' + editingId.value)
    if (!store.user || r.uploaderId !== store.user.id) {
      toast('只能编辑自己上传的资源')
      setTimeout(() => router.push('/profile'), 700)
      return
    }
    if (r.status !== 'DRAFT' && r.status !== 'REJECTED' && r.status !== 'APPROVED') {
      toast('当前状态的资源不可编辑')
      setTimeout(() => router.push('/profile'), 900)
      return
    }
    form.title = r.title || ''
    form.description = r.description || ''
    form.categoryId = r.categoryId != null ? String(r.categoryId) : ''
    form.type = r.type || '文档'
    editingOriginal.fileName = r.fileName || ''
    editingOriginal.fileUrl = r.fileUrl || ''
    editingOriginal.fileSize = r.fileSize || 0
    selectedTags.value = (r.tags || []).map(t => t.name)
    currentStatus.value = r.status
    if (r.fileName) {
      uploadVisible.value = true
      uploadName.value = r.fileName
      barWidth.value = '100%'
      uploadPct.value = fmtSize(r.fileSize)
    }
  } catch (e) {
    toast(e.message)
  }
}

async function loadRecent() {
  recentLoading.value = true
  try {
    const page = await api('GET', '/api/resources/mine?page=1&size=5')
    recent.value = page.list || []
  } catch (e) {
    recent.value = []
  } finally {
    recentLoading.value = false
  }
}

function openRecent(r) {
  const editable = r.status === 'DRAFT' || r.status === 'REJECTED' || r.status === 'APPROVED'
  router.push(editable ? '/upload?id=' + r.id : '/detail/' + r.id)
}

async function saveResource(submit) {
  if (saving.value) return
  const title = form.title.trim()
  const description = form.description.trim()
  const categoryId = Number(form.categoryId)
  const type = form.type

  if (!title) { toast('请填写资源名称'); return }
  if (description.length < 10) { toast('请填写至少 10 个字的资源描述'); return }
  if (!categoryId) { toast('请选择资源分类'); return }

  const fileName = fileState.fileName || editingOriginal.fileName
  const fileUrl = fileState.fileUrl || editingOriginal.fileUrl
  const fileSize = fileState.fileSize || editingOriginal.fileSize
  if (submit && !fileName) { toast('请先上传资源文件'); return }

  const body = {
    title,
    description,
    categoryId,
    type,
    fileName,
    fileUrl,
    fileSize,
    tags: selectedTags.value.join(','),
    submit
  }

  saving.value = true
  try {
    if (editingId.value) await api('PUT', '/api/resources/' + editingId.value, body)
    else await api('POST', '/api/resources', body)
    toast(submit ? '已提交审核，请等待管理员处理' : '已保存为草稿')
    setTimeout(() => router.push('/profile'), 700)
  } catch (e) {
    toast(e.message)
    saving.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  if (editingId.value) await loadEditing()
  else await loadRecent()
})
</script>

<template>
  <TopBar title="上传资源" sub="提交后将进入管理员审核队列" :show-bell="false" />

  <main class="content narrow">
    <div class="two-col" style="grid-template-columns:1fr 300px">
      <section class="card card-pad">
        <div class="row" style="margin-bottom:16px">
          <h2 style="font-size:16px">{{ editingId ? '编辑资源' : '资源信息' }}</h2>
          <span class="spacer"></span>
          <span class="pill" :class="statusInfo.cls">{{ statusInfo.label }}</span>
        </div>

        <p v-if="editingId && currentStatus === 'APPROVED'" class="muted" style="font-size:12.5px;margin:-4px 0 14px;line-height:1.7">
          该资源当前已发布。修改后需重新提交审核，审核期间资源将暂不公开展示。
        </p>

        <input ref="fileInput" type="file" hidden @change="onFileChange">
        <div class="dropzone" @click="pickFile" @dragover.prevent @drop.prevent="onDrop">
          <div class="cloud">
            <svg viewBox="0 0 24 24" width="26" height="26" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 16V4"/><path d="m7 9 5-5 5 5"/><path d="M4 16v3a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-3"/></svg>
          </div>
          <b>点击或拖拽文件到此处上传</b>
          <span class="hint">支持 PDF / DOC / PPT / ZIP / MP4 等格式，单个文件不超过 2 GB</span>
        </div>

        <div v-if="uploadVisible" style="margin-top:14px">
          <div class="upload-item">
            <div class="ico">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M14 3v5h5"/><path d="M6 3h8l5 5v13H6V3Z"/></svg>
            </div>
            <div style="flex:1">
              <div class="row"><b style="font-size:12.5px">{{ uploadName }}</b><span class="spacer"></span><span class="muted">{{ uploadPct }}</span></div>
              <div class="progress" style="margin-top:8px"><i :style="{ width: barWidth }"></i></div>
            </div>
          </div>
        </div>

        <form class="form" style="margin-top:20px" @submit.prevent="saveResource(true)">
          <div class="field">
            <label>资源名称 <i>*</i></label>
            <input v-model="form.title" class="input" placeholder="例如：Vue3 + TypeScript 企业级项目实战笔记">
          </div>
          <div class="row" style="gap:14px;align-items:flex-start">
            <div class="field" style="flex:1">
              <label>资源分类 <i>*</i></label>
              <select v-model="form.categoryId" class="select">
                <option v-for="c in categories" :key="c.id" :value="String(c.id)">{{ c.name }}</option>
              </select>
            </div>
            <div class="field" style="flex:1">
              <label>资源类型 <i>*</i></label>
              <select v-model="form.type" class="select">
                <option>代码</option><option>文档</option><option>视频</option><option>课件</option><option>素材</option>
              </select>
            </div>
          </div>
          <div class="field">
            <label>资源描述 <i>*</i></label>
            <textarea v-model="form.description" class="textarea" placeholder="简要介绍资源内容、适用人群与使用方法…"></textarea>
            <span class="hint">建议 30-200 字，帮助同学快速判断是否适合自己</span>
          </div>
          <div class="field">
            <label>标签</label>
            <div class="row wrap" style="gap:8px">
              <span
                v-for="name in allTags"
                :key="name"
                class="chip"
                :class="{ active: hasTag(name) }"
                @click="toggleTag(name)"
              >{{ name }}</span>
              <span class="chip" @click="addTag">＋ 添加标签</span>
            </div>
          </div>
          <div class="row" style="justify-content:space-between;padding:14px;border:1px solid var(--line);border-radius:12px">
            <div>
              <b style="font-size:13px">原创与版权声明</b>
              <div class="hint">我确认该资源为本人原创或已获得授权，不侵犯他人权益</div>
            </div>
            <button type="button" class="switch" :class="{ on: copyright }" @click="copyright = !copyright"></button>
          </div>
          <div class="row" style="justify-content:flex-end;gap:10px;margin-top:4px">
            <button class="btn btn-ghost" type="button" :disabled="saving" @click="saveResource(false)">保存草稿</button>
            <button class="btn btn-primary" type="submit" :disabled="saving">提交审核</button>
          </div>
        </form>
      </section>

      <aside style="display:flex;flex-direction:column;gap:16px">
        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:12px">审核流程</h3>
          <div class="stat-list">
            <div class="stat-item"><span class="pill off">1</span> 提交资源</div>
            <div class="stat-item"><span class="pill wait">2</span> 管理员审核</div>
            <div class="stat-item"><span class="pill ok">3</span> 审核通过并发布</div>
          </div>
          <p class="muted" style="margin-top:12px;line-height:1.8">一般 24 小时内完成审核；若被驳回，可在「我的资源」查看原因并修改后重新提交。</p>
        </section>

        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:12px">上传须知</h3>
          <ul class="doc-list" style="font-size:12.5px;line-height:1.8">
            <li>请勿上传涉密、侵权或含广告的内容</li>
            <li>压缩包请附带说明文件</li>
            <li>同名资源重复上传将被合并处理</li>
            <li>优质资源将获得平台推荐位</li>
          </ul>
        </section>

        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:12px">最近上传</h3>
          <div class="stat-list" style="gap:10px">
            <div v-if="recentLoading" class="muted">加载中…</div>
            <div v-else-if="!recent.length" class="muted">还没有上传记录</div>
            <div
              v-for="r in recent"
              :key="r.id"
              class="stat-item"
              style="cursor:pointer"
              @click="openRecent(r)"
            >
              <span style="max-width:150px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">{{ r.title }}</span>
              <span class="pill" :class="statusMeta(r.status).cls" style="margin-left:auto">{{ statusMeta(r.status).label }}</span>
            </div>
          </div>
        </section>
      </aside>
    </div>
  </main>
</template>
