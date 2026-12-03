<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import TopBar from '../components/TopBar.vue'
import AppModal from '../components/AppModal.vue'
import ResourceCard from '../components/ResourceCard.vue'
import { store } from '../store'
import { api } from '../api'
import { toast } from '../toast'
import { avatarClass, fmtDate, fmtDateTime, initialOf, num, statusMeta } from '../utils'

const router = useRouter()
const tab = ref('res')
const profileUser = ref(null)
const mine = ref([])
const favorites = ref([])
const followingList = ref([])
const followersList = ref([])
const followerFollowing = ref([])
const deleteOpen = ref(false)
const deleteTarget = ref(null)
const deleteName = ref('')
const profileForm = reactive({ username: '', nickname: '', email: '', password: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '' })

const user = computed(() => store.user)

async function loadProfile() {
  if (!store.user) return
  try {
    const data = await api('GET', '/api/users/' + store.user.id)
    profileUser.value = data.user
  } catch (e) {
    toast(e.message)
  }
}

async function loadMine() {
  try {
    const page = await api('GET', '/api/resources/mine?page=1&size=50')
    mine.value = page.list || []
  } catch (e) {
    toast(e.message)
  }
}

async function loadFavorites() {
  try {
    favorites.value = await api('GET', '/api/favorites')
  } catch (e) {
    favorites.value = []
  }
}

async function loadFollowing() {
  if (!store.user) return
  try {
    followingList.value = await api('GET', `/api/users/${store.user.id}/following`)
  } catch (e) {
    followingList.value = []
  }
}

async function loadFollowers() {
  if (!store.user) return
  try {
    followersList.value = await api('GET', `/api/users/${store.user.id}/followers`)
    followerFollowing.value = await Promise.all(followersList.value.map(u =>
      api('GET', `/api/users/${u.id}/follow`).then(d => !!d.following).catch(() => false)
    ))
  } catch (e) {
    followersList.value = []
    followerFollowing.value = []
  }
}

function fillSetting() {
  if (!store.user) return
  profileForm.username = store.user.username || ''
  profileForm.nickname = store.user.nickname || ''
  profileForm.email = store.user.email || ''
  profileForm.password = ''
}

function openMine(r) {
  if (r.status === 'APPROVED') router.push('/detail/' + r.id)
  else if (r.status === 'DRAFT' || r.status === 'REJECTED') router.push('/upload?id=' + r.id)
}

function editMine(r) {
  router.push('/upload?id=' + r.id)
}

async function withdrawMine(r) {
  if (!confirm('确定撤回这条资源的审核申请吗？撤回后将回到草稿状态。')) return
  try {
    await api('POST', '/api/resources/' + r.id + '/withdraw')
    toast('已撤回，资源已转为草稿')
    loadMine()
    loadProfile()
  } catch (e) {
    toast(e.message)
  }
}

function askDelete(r) {
  deleteTarget.value = r.id
  deleteName.value = r.title
  deleteOpen.value = true
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  try {
    await api('DELETE', '/api/resources/' + deleteTarget.value)
    deleteOpen.value = false
    toast('资源已删除')
    deleteTarget.value = null
    loadMine()
    loadProfile()
  } catch (e) {
    toast(e.message)
  }
}

async function unfollow(u) {
  try {
    await api('DELETE', `/api/users/${u.id}/follow`)
    toast('已取消关注')
    loadFollowing()
    loadFollowers()
    loadProfile()
  } catch (e) {
    toast(e.message)
  }
}

async function toggleFan(u, index) {
  try {
    const data = await api(followerFollowing.value[index] ? 'DELETE' : 'POST', `/api/users/${u.id}/follow`)
    followerFollowing.value[index] = !!data.following
    toast(data.following ? '已关注' : '已取消关注')
    loadProfile()
  } catch (e) {
    toast(e.message)
  }
}

async function saveProfile() {
  const username = profileForm.username.trim()
  const nickname = profileForm.nickname.trim()
  const email = profileForm.email.trim()
  if (!username) { toast('用户名不能为空'); return }
  if (!nickname) { toast('昵称不能为空'); return }
  const nameChanged = username !== (store.user.username || '')
  if (nameChanged && !profileForm.password) { toast('修改用户名需输入当前密码'); return }
  try {
    const updated = await api('PUT', '/api/users/me', {
      username,
      nickname,
      email,
      password: profileForm.password || null,
      avatar: store.user.avatar
    })
    store.user = updated
    fillSetting()
    toast(nameChanged ? '用户名与资料已更新' : '资料已保存')
    loadProfile()
  } catch (e) {
    toast(e.message)
  }
}

async function changePassword() {
  const oldPassword = passwordForm.oldPassword
  const newPassword = passwordForm.newPassword
  if (!oldPassword || !newPassword) { toast('请输入原密码和新密码'); return }
  if (newPassword.length < 8 || newPassword.length > 20) { toast('新密码长度需为 8-20 位'); return }
  try {
    await api('PUT', '/api/users/me/password', { oldPassword, newPassword })
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    toast('密码修改成功')
  } catch (e) {
    toast(e.message)
  }
}

async function logout() {
  try { await api('POST', '/api/auth/logout') } catch (e) { /* ignore */ }
  store.user = null
  store.unread = 0
  store.loaded = true
  router.push('/login')
}

onMounted(() => {
  if (!store.user) return
  loadProfile()
  loadMine()
  loadFavorites()
  loadFollowing()
  loadFollowers()
  fillSetting()
})
</script>

<template>
  <TopBar title="个人中心" sub="管理你的资源、收藏与资料" :show-upload="true" upload-sm :show-bell="false" />

  <main class="content narrow">
    <section class="profile-hero">
      <span v-if="profileUser" class="avatar" :class="avatarClass(profileUser.id)">{{ initialOf(profileUser.nickname || profileUser.username) }}</span>
      <span v-else class="avatar blue">?</span>
      <div>
        <h2>{{ profileUser ? (profileUser.nickname || profileUser.username) : '加载中…' }}</h2>
        <div class="tagline">{{ profileUser ? '加入于 ' + fmtDate(profileUser.createdAt) + ' · 累计分享 ' + (profileUser.resourceCount || 0) + ' 个资源' : '—' }}</div>
        <div class="row" style="gap:8px;margin-top:10px">
          <template v-if="profileUser">
            <span class="badge" style="background:rgba(255,255,255,.18);color:#fff">{{ profileUser.role === 'ADMIN' ? '管理员' : '普通学习者' }}</span>
          </template>
        </div>
      </div>
      <div class="profile-stats">
        <div><b>{{ num(profileUser ? profileUser.resourceCount : 0) }}</b><span>资源</span></div>
        <div><b>{{ num(profileUser ? profileUser.followerCount : 0) }}</b><span>粉丝</span></div>
        <div><b>{{ num(profileUser ? profileUser.followingCount : 0) }}</b><span>关注</span></div>
        <div><b>{{ num(profileUser ? profileUser.favoriteCount : 0) }}</b><span>收藏</span></div>
      </div>
    </section>

    <section class="card" style="padding:4px 22px 0">
      <div class="tabs" style="border-bottom:none;padding:0">
        <button class="tab" :class="{ active: tab === 'res' }" @click="tab = 'res'">我的资源</button>
        <button class="tab" :class="{ active: tab === 'fav' }" @click="tab = 'fav'">我的收藏</button>
        <button class="tab" :class="{ active: tab === 'follow' }" @click="tab = 'follow'">我的关注</button>
        <button class="tab" :class="{ active: tab === 'fans' }" @click="tab = 'fans'">我的粉丝</button>
        <button class="tab" :class="{ active: tab === 'setting' }" @click="tab = 'setting'">资料设置</button>
      </div>
    </section>

    <section v-show="tab === 'res'">
      <div class="card" style="overflow:hidden">
        <table class="table">
          <thead><tr><th>资源</th><th>分类</th><th>状态</th><th>浏览 / 下载</th><th>更新时间</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in mine" :key="r.id" style="cursor:pointer" @click="openMine(r)">
              <td>
                <div class="cell-title">{{ r.title }}</div>
                <div v-if="r.status === 'REJECTED' && r.rejectReason" class="muted" style="color:#B91C1C;margin-top:4px">驳回原因：{{ r.rejectReason }}</div>
              </td>
              <td><span class="badge doc">{{ r.categoryName || '未分类' }}</span></td>
              <td><span class="pill" :class="statusMeta(r.status).cls">{{ statusMeta(r.status).label }}</span></td>
              <td class="muted">{{ num(r.viewCount) }} / {{ num(r.downloadCount) }}</td>
              <td class="muted">{{ fmtDateTime(r.updatedAt || r.createdAt) }}</td>
              <td>
                <button v-if="r.status === 'APPROVED'" class="btn btn-ghost btn-sm" @click.stop="router.push('/detail/' + r.id)">查看</button>
                <button v-if="r.status === 'APPROVED'" class="btn btn-soft btn-sm" @click.stop="editMine(r)">编辑</button>
                <button v-if="r.status === 'DRAFT' || r.status === 'REJECTED'" class="btn btn-soft btn-sm" @click.stop="editMine(r)">编辑</button>
                <button v-if="r.status === 'PENDING'" class="btn btn-ghost btn-sm" @click.stop="withdrawMine(r)">撤回</button>
                <button
                  v-if="r.status !== 'PENDING'"
                  class="btn btn-sm"
                  style="background:#FEF2F2;color:#B91C1C;border:1px solid #FECACA"
                  @click.stop="askDelete(r)"
                >删除</button>
              </td>
            </tr>
            <tr v-if="!mine.length">
              <td colspan="6" style="text-align:center;color:#64748B;padding:36px">
                暂无资源，<router-link style="color:#4F46E5" to="/upload">上传第一个资源</router-link>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-show="tab === 'fav'">
      <div class="grid-cards">
        <ResourceCard v-for="r in favorites" :key="r.id" :r="r" />
        <div v-if="!favorites.length" class="card card-pad" style="grid-column:1/-1;color:#64748B">还没有收藏任何资源</div>
      </div>
    </section>

    <section v-show="tab === 'follow'">
      <div class="card card-pad">
        <div class="section-head" style="margin-bottom:14px"><h2>我的关注</h2><span class="muted">共 {{ followingList.length }} 人</span></div>
        <div>
          <div v-for="u in followingList" :key="u.id" class="row" style="padding:14px 0;border-bottom:1px solid #F1F3FA">
            <span class="avatar" :class="avatarClass(u.id)">{{ initialOf(u.nickname) }}</span>
            <div style="flex:1">
              <b style="font-size:13.5px">{{ u.nickname || u.username }}</b>
              <div class="muted">@{{ u.username }} · 粉丝 {{ num(u.followerCount) }}</div>
            </div>
            <button class="btn btn-ghost btn-sm" @click="unfollow(u)">取消关注</button>
          </div>
          <div v-if="!followingList.length" class="muted" style="padding:20px 0">还没有关注任何人</div>
        </div>
      </div>
    </section>

    <section v-show="tab === 'fans'">
      <div class="card card-pad">
        <div class="section-head" style="margin-bottom:14px"><h2>我的粉丝</h2><span class="muted">共 {{ followersList.length }} 人</span></div>
        <div>
          <div v-for="(u, index) in followersList" :key="u.id" class="row" style="padding:14px 0;border-bottom:1px solid #F1F3FA">
            <span class="avatar" :class="avatarClass(u.id)">{{ initialOf(u.nickname) }}</span>
            <div style="flex:1">
              <b style="font-size:13.5px">{{ u.nickname || u.username }}</b>
              <div class="muted">@{{ u.username }} · 关注了你</div>
            </div>
            <button class="btn btn-sm" :class="followerFollowing[index] ? 'btn-ghost' : 'btn-soft'" @click="toggleFan(u, index)">
              {{ followerFollowing[index] ? '已关注' : '回关' }}
            </button>
          </div>
          <div v-if="!followersList.length" class="muted" style="padding:20px 0">还没有粉丝</div>
        </div>
      </div>
    </section>

    <section v-show="tab === 'setting'">
      <div class="card card-pad">
        <h2 style="font-size:16px;margin-bottom:18px">个人资料</h2>
        <form class="form" style="max-width:560px" @submit.prevent="saveProfile">
          <div class="row" style="gap:14px;align-items:center">
            <span class="avatar" :class="profileUser ? avatarClass(profileUser.id) : 'blue'" style="width:56px;height:56px;font-size:20px">{{ profileUser ? initialOf(profileUser.nickname || profileUser.username) : '?' }}</span>
            <button class="btn btn-ghost btn-sm" type="button" @click="toast('演示环境暂不支持上传头像')">更换头像</button>
          </div>
          <div class="field"><label>用户名</label><input v-model="profileForm.username" class="input" placeholder="2-50 个字符，登录时使用"></div>
          <div class="field"><label>昵称</label><input v-model="profileForm.nickname" class="input" placeholder="展示给其他同学的名字"></div>
          <div class="field"><label>邮箱</label><input v-model="profileForm.email" class="input" placeholder="用于接收审核结果通知"></div>
          <div class="field" v-if="profileForm.username.trim() !== (store.user.username || '')">
            <label>当前密码 <i>*</i></label>
            <input v-model="profileForm.password" class="input" type="password" placeholder="修改用户名需验证当前密码">
          </div>
          <div class="row" style="justify-content:flex-end"><button class="btn btn-primary" type="submit">保存修改</button></div>
        </form>

        <hr style="border:none;border-top:1px solid var(--line);margin:22px 0">
        <h3 style="font-size:14px;margin-bottom:12px">账号安全</h3>
        <form class="form" style="max-width:560px" @submit.prevent="changePassword">
          <div class="row" style="gap:14px;align-items:flex-start">
            <div class="field" style="flex:1"><label>原密码</label><input v-model="passwordForm.oldPassword" class="input" type="password" placeholder="请输入原密码"></div>
            <div class="field" style="flex:1"><label>新密码</label><input v-model="passwordForm.newPassword" class="input" type="password" placeholder="8-20 位"></div>
          </div>
          <div class="row" style="justify-content:flex-end"><button class="btn btn-ghost btn-sm" type="submit">修改密码</button></div>
        </form>
        <div class="row" style="justify-content:space-between;padding:12px 14px;border:1px solid var(--line);border-radius:12px;margin-top:10px">
          <div><b style="font-size:13px">退出登录</b><div class="hint">退出后需重新验证身份</div></div>
          <button class="btn btn-ghost btn-sm" @click="logout">退出</button>
        </div>
      </div>
    </section>
  </main>

  <AppModal :open="deleteOpen" @close="deleteOpen = false">
    <div class="modal-head">
      <span style="width:34px;height:34px;border-radius:10px;display:grid;place-items:center;background:#FEF2F2;color:#DC2626">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"/><path d="M8 6V4h8v2"/><path d="M6 6l1 14h10l1-14"/></svg>
      </span>
      <h3>确认删除这个资源？</h3>
    </div>
    <div class="modal-body">
      资源《{{ deleteName }}》将被永久删除，已产生的收藏与评论也会一并移除，此操作不可撤销。
    </div>
    <div class="modal-foot">
      <button class="btn btn-ghost" @click="deleteOpen = false">取消</button>
      <button class="btn" style="background:#DC2626;color:#fff" @click="confirmDelete">确认删除</button>
    </div>
  </AppModal>
</template>
