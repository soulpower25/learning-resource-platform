<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import TopBar from '../components/TopBar.vue'
import AppModal from '../components/AppModal.vue'
import ResourceCard from '../components/ResourceCard.vue'
import { store } from '../store'
import { api } from '../api'
import { toast } from '../toast'
import {
  avatarClass, buildQuery, fmtDate, fmtDateTime, fmtSize, fmtTime,
  initialOf, num, statusMeta, typeMeta
} from '../utils'

const route = useRoute()
const router = useRouter()

const resource = ref(null)
const loadError = ref('')
const comments = ref([])
const related = ref([])
const author = ref(null)
const following = ref(false)
const favorited = ref(false)
const favoriteCount = ref(0)
const parentId = ref(null)
const tab = ref(route.query.tab === 'comments' ? 'comments' : 'intro')
const commentInput = ref('')
const commentBox = ref(null)
const reportOpen = ref(false)
const commentReportOpen = ref(false)
const reportReason = ref('侵犯版权')
const reportDesc = ref('')
const crReason = ref('垃圾广告')
const crDesc = ref('')
const reportCommentId = ref(null)

const rid = computed(() => Number(route.params.id) || 0)
const me = computed(() => store.user)
const isOwn = computed(() => !!me.value && !!author.value && me.value.id === author.value.id)
const ext = computed(() => {
  const name = resource.value && resource.value.fileName
  return name && name.indexOf('.') > -1 ? name.split('.').pop().toUpperCase() : '文件'
})
const heroMeta = computed(() => typeMeta(resource.value ? resource.value.type : '文档'))

function requireLogin() {
  if (!store.user) {
    toast('请先登录')
    setTimeout(() => router.push('/login'), 700)
    return true
  }
  return false
}

async function loadResource() {
  if (!rid.value) {
    loadError.value = '资源不存在'
    return
  }
  loadError.value = ''
  resource.value = null
  try {
    resource.value = await api('GET', '/api/resources/' + rid.value)
    loadFavorite()
    loadAuthor()
    loadComments()
    loadRelated()
  } catch (e) {
    loadError.value = e.message
  }
}

async function loadFavorite() {
  try {
    const data = await api('GET', `/api/resources/${rid.value}/favorite`)
    favorited.value = !!data.favorited
    favoriteCount.value = data.favoriteCount || 0
  } catch (e) { /* ignore */ }
}

async function loadAuthor() {
  if (!resource.value) return
  try {
    const data = await api('GET', '/api/users/' + resource.value.uploaderId)
    author.value = data.user
    following.value = !!data.following
  } catch (e) { /* ignore */ }
}

async function loadComments() {
  try {
    comments.value = await api('GET', `/api/resources/${rid.value}/comments`)
  } catch (e) { /* ignore */ }
}

async function loadRelated() {
  if (!resource.value) return
  try {
    const query = buildQuery({ categoryId: resource.value.categoryId, sort: 'hot', page: 1, size: 6 })
    const page = await api('GET', '/api/resources?' + query)
    related.value = (page.list || []).filter(r => r.id !== resource.value.id).slice(0, 3)
  } catch (e) { /* ignore */ }
}

async function toggleFav() {
  if (requireLogin()) return
  try {
    const data = await api(favorited.value ? 'DELETE' : 'POST', `/api/resources/${rid.value}/favorite`)
    favorited.value = !!data.favorited
    favoriteCount.value = data.favoriteCount || 0
    toast(data.favorited ? '已加入收藏' : '已取消收藏')
  } catch (e) {
    toast(e.message)
  }
}

async function toggleFollow() {
  if (requireLogin() || !author.value) return
  try {
    const data = await api(following.value ? 'DELETE' : 'POST', `/api/users/${author.value.id}/follow`)
    following.value = !!data.following
    toast(following.value ? '已关注' : '已取消关注')
    loadAuthor()
  } catch (e) {
    toast(e.message)
  }
}

function canDelete(c) {
  return !!me.value && (me.value.id === c.userId || me.value.role === 'ADMIN')
}

async function startReply(c) {
  if (requireLogin()) return
  parentId.value = c.id
  await nextTick()
  if (commentBox.value) commentBox.value.focus()
}

function cancelReply() {
  parentId.value = null
}

async function postComment() {
  if (requireLogin()) return
  const content = commentInput.value.trim()
  if (!content) { toast('请先输入评论内容'); return }
  try {
    await api('POST', `/api/resources/${rid.value}/comments`, { content, parentId: parentId.value })
    commentInput.value = ''
    cancelReply()
    toast('评论已发布')
    loadComments()
  } catch (e) {
    toast(e.message)
  }
}

const editingId = ref(null)
const editText = ref('')

function startEdit(c) {
  if (requireLogin()) return
  editingId.value = c.id
  editText.value = c.content
}

function cancelEdit() {
  editingId.value = null
  editText.value = ''
}

async function saveEdit(id) {
  const content = editText.value.trim()
  if (!content) { toast('评论内容不能为空'); return }
  try {
    await api('PUT', '/api/comments/' + id, { content })
    cancelEdit()
    toast('评论已更新')
    loadComments()
  } catch (e) {
    toast(e.message)
  }
}

async function deleteComment(id) {
  if (!confirm('确定删除这条评论吗？')) return
  try {
    await api('DELETE', '/api/comments/' + id)
    toast('评论已删除')
    loadComments()
  } catch (e) {
    toast(e.message)
  }
}

function openCommentReport(c) {
  if (requireLogin()) return
  reportCommentId.value = c.id
  crReason.value = '垃圾广告'
  crDesc.value = ''
  commentReportOpen.value = true
}

async function submitCommentReport() {
  const reason = crReason.value
  const desc = crDesc.value.trim()
  try {
    await api('POST', '/api/reports', {
      targetType: 'COMMENT',
      targetId: reportCommentId.value,
      reason: desc ? reason + '：' + desc : reason
    })
    commentReportOpen.value = false
    toast('举报已提交，管理员会尽快核实')
  } catch (e) {
    toast(e.message)
  }
}

function askReport() {
  if (requireLogin()) return
  reportReason.value = '侵犯版权'
  reportDesc.value = ''
  reportOpen.value = true
}

async function submitReport() {
  const reason = reportReason.value
  const desc = reportDesc.value.trim()
  try {
    await api('POST', '/api/reports', {
      targetType: 'RESOURCE',
      targetId: rid.value,
      reason: desc ? reason + '：' + desc : reason
    })
    reportOpen.value = false
    toast('举报已提交，管理员会尽快核实')
  } catch (e) {
    toast(e.message)
  }
}

async function download() {
  if (requireLogin()) return
  try {
    const data = await api('POST', `/api/resources/${rid.value}/download`)
    if (resource.value) resource.value.downloadCount = data.downloadCount
    toast('开始下载：' + (data.fileName || resource.value.title))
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

watch(() => route.params.id, () => {
  tab.value = route.query.tab === 'comments' ? 'comments' : 'intro'
  parentId.value = null
  commentInput.value = ''
  loadResource()
})

onMounted(loadResource)
</script>

<template>
  <TopBar title="资源详情" sub="浏览信息、下载与参与讨论">
    <template #leading>
      <router-link class="muted" to="/browse" style="display:inline-flex;align-items:center;gap:6px;margin-bottom:2px">← 返回资源列表</router-link>
    </template>
  </TopBar>

  <main class="content">
    <section class="hero-card">
      <template v-if="resource">
        <span class="badge">{{ resource.type || '文档' }}</span>
        <span v-if="resource.status !== 'APPROVED'" class="pill" :class="statusMeta(resource.status).cls" style="margin-left:8px">{{ statusMeta(resource.status).label }}</span>
        <h2 class="hero-title">{{ resource.title }}</h2>
        <p class="hero-desc">{{ resource.description || '暂无简介' }}</p>
        <div class="hero-stats">
          <div><b>{{ num(resource.viewCount) }}</b><span>浏览</span></div>
          <div><b>{{ num(resource.downloadCount) }}</b><span>下载</span></div>
          <div><b>{{ num(favoriteCount) }}</b><span>收藏</span></div>
          <div><b>{{ fmtSize(resource.fileSize) }}</b><span>大小</span></div>
        </div>
      </template>
      <template v-else>
        <span class="badge">资源</span>
        <h2 class="hero-title">{{ loadError || '正在加载资源…' }}</h2>
        <p class="hero-desc"></p>
        <div class="hero-stats">
          <div><b>0</b><span>浏览</span></div>
          <div><b>0</b><span>下载</span></div>
          <div><b>0</b><span>收藏</span></div>
          <div><b>—</b><span>大小</span></div>
        </div>
      </template>
    </section>

    <div v-if="resource" class="two-col">
      <div style="display:flex;flex-direction:column;gap:18px">
        <section class="card">
          <div style="padding:6px 22px 0">
            <div class="tabs">
              <button class="tab" :class="{ active: tab === 'intro' }" @click="tab = 'intro'">资源介绍</button>
              <button class="tab" :class="{ active: tab === 'comments' }" @click="tab = 'comments'">评论<span class="count">{{ comments.length }}</span></button>
              <button class="tab" :class="{ active: tab === 'related' }" @click="tab = 'related'">相关推荐</button>
            </div>
          </div>

          <div v-show="tab === 'intro'" class="card-pad">
            <h3 style="font-size:15px;margin-bottom:10px">内容简介</h3>
            <p style="color:#334155;font-size:13.5px;line-height:1.9">{{ resource.description || '暂无简介' }}</p>
            <h3 style="font-size:15px;margin:18px 0 10px">资源文件</h3>
            <div class="file-box">
              <div class="ico">
                <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6a2 2 0 0 1 2-2h4l2 2h6a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6Z"/></svg>
              </div>
              <div style="flex:1">
                <b style="font-size:13px">{{ resource.fileName || '未上传文件' }}</b>
                <div class="muted">{{ ext }} · {{ fmtSize(resource.fileSize) }} · 来自 {{ resource.uploaderName || '匿名用户' }}</div>
              </div>
              <button class="btn btn-ghost btn-sm" @click="download">下载</button>
            </div>
            <div class="row wrap" style="margin-top:16px;gap:8px">
              <template v-if="resource.tags && resource.tags.length">
                <span v-for="t in resource.tags" :key="t.name" class="chip">{{ t.name }}</span>
              </template>
              <span v-else class="muted">暂无标签</span>
            </div>
          </div>

          <div v-show="tab === 'comments'" class="card-pad">
            <div class="row" style="gap:10px;margin-bottom:6px;align-items:flex-start">
              <span class="avatar" :class="me ? avatarClass(me.id) : 'blue'">{{ me ? initialOf(me.nickname || me.username) : '我' }}</span>
              <div style="flex:1">
                <div v-if="parentId" class="muted" style="margin-bottom:4px">
                  回复 @{{ (comments.find(c => c.id === parentId) || {}).nickname }} ·
                  <span style="color:#4F46E5;cursor:pointer" @click="cancelReply">取消</span>
                </div>
                <textarea ref="commentBox" v-model="commentInput" class="textarea" placeholder="写下你的疑问或补充，帮助更多同学…"></textarea>
              </div>
            </div>
            <div class="row" style="justify-content:flex-end;margin-bottom:6px">
              <button class="btn btn-primary btn-sm" @click="postComment">发表评论</button>
            </div>
            <div>
              <div v-for="c in comments" :key="c.id" class="comment">
                <span class="avatar" :class="avatarClass(c.userId)">{{ initialOf(c.nickname) }}</span>
                <div class="body">
                  <div class="head">
                    <b>{{ c.nickname }}</b>
                    <span v-if="c.replyToNickname" class="muted">回复 @{{ c.replyToNickname }}</span>
                    <span class="muted">{{ fmtTime(c.createdAt) }}</span>
                  </div>
                  <div v-if="editingId === c.id" style="margin:6px 0">
                    <textarea v-model="editText" class="input" rows="3" maxlength="1000" placeholder="修改你的评论"></textarea>
                    <div class="row" style="justify-content:flex-end;gap:8px;margin-top:6px">
                      <button class="btn btn-ghost btn-sm" @click="cancelEdit">取消</button>
                      <button class="btn btn-primary btn-sm" @click="saveEdit(c.id)">保存</button>
                    </div>
                  </div>
                  <p v-else>{{ c.content }}</p>
                  <div class="acts">
                    <span @click="startReply(c)">回复</span>
                    <span v-if="me && me.id === c.userId" @click="startEdit(c)">编辑</span>
                    <span v-if="!me || me.id !== c.userId" @click="openCommentReport(c)">举报</span>
                    <span v-if="canDelete(c)" style="color:#B91C1C" @click="deleteComment(c.id)">删除</span>
                  </div>
                </div>
              </div>
              <div v-if="!comments.length" class="muted" style="padding:24px 0;text-align:center">还没有评论，来发表第一条吧</div>
            </div>
          </div>

          <div v-show="tab === 'related'" class="card-pad">
            <div class="grid-cards">
              <ResourceCard v-for="r in related" :key="r.id" :r="r" />
              <div v-if="!related.length" class="muted" style="padding:20px 0">暂无相关资源</div>
            </div>
          </div>
        </section>
      </div>

      <aside style="display:flex;flex-direction:column;gap:16px">
        <section class="card card-pad">
          <div class="row" style="gap:10px">
            <span class="avatar" :class="author ? avatarClass(author.id) : 'blue'" style="width:46px;height:46px;font-size:16px">{{ author ? initialOf(author.nickname || author.username) : '?' }}</span>
            <div style="flex:1">
              <b style="font-size:14px">{{ author ? (author.nickname || author.username) : '加载中' }}</b>
              <div class="muted">{{ resource.categoryName || '资源' }} · 已分享 {{ author ? (author.resourceCount || 0) : 0 }} 个资源</div>
            </div>
            <button v-if="author && !isOwn" class="btn" :class="following ? 'btn-ghost' : 'btn-soft'" style="padding:6px 12px;font-size:12px;border-radius:9px" @click="toggleFollow">
              {{ following ? '已关注' : '＋ 关注' }}
            </button>
          </div>
          <div v-if="author" class="row" style="margin-top:14px;font-size:12px;color:#64748B">
            <span>粉丝 {{ num(author.followerCount) }}</span>
            <span>资源 {{ num(author.resourceCount) }}</span>
            <span>收藏 {{ num(author.favoriteCount) }}</span>
          </div>
        </section>

        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:14px">资源信息</h3>
          <div class="stat-list">
            <div class="stat-item">资源类型 <b>{{ (resource.type || '文档') + ' / ' + ext }}</b></div>
            <div class="stat-item">文件大小 <b>{{ fmtSize(resource.fileSize) }}</b></div>
            <div class="stat-item">上传时间 <b>{{ fmtDate(resource.publishedAt || resource.createdAt) }}</b></div>
            <div class="stat-item">审核状态 <b><span class="pill" :class="statusMeta(resource.status).cls">{{ statusMeta(resource.status).label }}</span></b></div>
            <div class="stat-item">浏览量 <b>{{ num(resource.viewCount) }}</b></div>
            <div class="stat-item">下载次数 <b>{{ num(resource.downloadCount) }}</b></div>
          </div>
          <button class="btn btn-primary btn-block" style="margin-top:16px" @click="download">下载资源（{{ fmtSize(resource.fileSize) }}）</button>
          <div class="row" style="margin-top:10px;gap:8px">
            <button class="btn btn-ghost" style="flex:1" :style="favorited ? { color: '#EF4444' } : null" @click="toggleFav">{{ favorited ? '♥' : '♡' }} 收藏 {{ num(favoriteCount) }}</button>
            <button class="btn btn-ghost" style="flex:1" @click="toggleFav">{{ favorited ? '★ 已收藏' : '☆ 收藏' }}</button>
          </div>
          <button v-if="!isOwn" class="btn btn-ghost btn-block" style="margin-top:10px;color:#B91C1C" @click="askReport">举报该资源</button>
        </section>

        <section class="card card-pad">
          <h3 style="font-size:14px;margin-bottom:12px">温馨提示</h3>
          <p class="muted" style="line-height:1.8">下载前请确认资源用途，尊重原作者版权。若发现侵权或违规内容，可通过举报功能反馈，管理员会在 24 小时内处理。</p>
        </section>
      </aside>
    </div>
  </main>

  <AppModal :open="reportOpen" @close="reportOpen = false">
    <div class="modal-head"><h3>举报资源</h3></div>
    <div class="modal-body">
      <div class="field" style="margin-bottom:14px">
        <label>举报原因</label>
        <select v-model="reportReason" class="select">
          <option>侵犯版权</option>
          <option>广告引流</option>
          <option>内容不实</option>
          <option>含违规内容</option>
          <option>其他</option>
        </select>
      </div>
      <div class="field">
        <label>补充说明</label>
        <textarea v-model="reportDesc" class="textarea" placeholder="请描述具体问题，便于管理员核实…"></textarea>
      </div>
    </div>
    <div class="modal-foot">
      <button class="btn btn-ghost" @click="reportOpen = false">取消</button>
      <button class="btn btn-primary" style="background:linear-gradient(135deg,#EF4444,#DC2626)" @click="submitReport">提交举报</button>
    </div>
  </AppModal>

  <AppModal :open="commentReportOpen" @close="commentReportOpen = false">
    <div class="modal-head"><h3>举报评论</h3></div>
    <div class="modal-body">
      <div style="background:#FAFBFE;border:1px solid var(--line);border-radius:12px;padding:12px 14px;font-size:13px;line-height:1.7;color:#475569;margin-bottom:14px">“{{ (comments.find(c => c.id === reportCommentId) || {}).content }}”</div>
      <div class="field" style="margin-bottom:14px">
        <label>举报原因</label>
        <select v-model="crReason" class="select">
          <option>垃圾广告</option>
          <option>人身攻击</option>
          <option>侵犯版权</option>
          <option>含违规内容</option>
          <option>其他</option>
        </select>
      </div>
      <div class="field">
        <label>补充说明</label>
        <textarea v-model="crDesc" class="textarea" placeholder="请描述该评论的具体问题，便于管理员核实…"></textarea>
      </div>
    </div>
    <div class="modal-foot">
      <button class="btn btn-ghost" @click="commentReportOpen = false">取消</button>
      <button class="btn btn-primary" style="background:linear-gradient(135deg,#EF4444,#DC2626)" @click="submitCommentReport">提交举报</button>
    </div>
  </AppModal>
</template>
