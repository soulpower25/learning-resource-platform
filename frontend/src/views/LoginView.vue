<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'
import { store, ensureUser, refreshUnread } from '../store'
import { toast } from '../toast'

const router = useRouter()
const tab = ref('login')
const role = ref('user')
const logging = ref(false)

const loginForm = reactive({ username: 'linshen', password: '12345678' })
const registerForm = reactive({ username: '', nickname: '', email: '', password: '' })
const agreed = ref(false)

function switchTab(id) {
  tab.value = id
}

function chooseRole(value) {
  role.value = value
}

async function doLogin() {
  if (logging.value) return
  const account = loginForm.username.trim()
  const password = loginForm.password.trim()
  if (!account || !password) { toast('请输入用户名和密码'); return }
  logging.value = true
  try {
    const data = await api('POST', '/api/auth/login', {
      username: account,
      password: password,
      role: role.value === 'admin' ? 'ADMIN' : 'LEARNER'
    })
    const user = data.user || data
    store.user = user
    store.loaded = true
    await refreshUnread()
    const isAdmin = user.role === 'ADMIN' || data.role === 'ADMIN'
    toast(isAdmin ? '管理员登录成功' : '登录成功')
    setTimeout(() => {
      router.push(isAdmin ? '/admin' : '/home')
    }, 450)
  } catch (e) {
    toast(e.message)
    logging.value = false
  }
}

async function doRegister() {
  const username = registerForm.username.trim()
  const nickname = registerForm.nickname.trim()
  const email = registerForm.email.trim()
  const password = registerForm.password
  if (!username || !nickname || !password) { toast('请填写用户名、昵称和密码'); return }
  if (password.length < 8) { toast('密码长度需为 8-20 位'); return }
  if (!agreed.value) { toast('请先阅读并勾选同意《用户协议》与《资源共享规范》'); return }
  try {
    await api('POST', '/api/auth/register', {
      username,
      password,
      nickname,
      email: email || null
    })
    await ensureUser(true)
    await refreshUnread()
    toast('注册成功，已自动登录')
    setTimeout(() => router.push('/home'), 700)
  } catch (e) {
    toast(e.message)
  }
}

function guest() {
  router.push('/home')
}
</script>

<template>
  <div class="auth">
    <aside class="auth-visual">
      <div class="brand" style="padding:0">
        <div class="brand-mark">学</div>
        <div>
          <div class="brand-name">EduShare</div>
          <div class="brand-sub">学习资源分享平台</div>
        </div>
      </div>
      <div class="auth-copy">
        <h1>把每一次整理，<br>变成同学的前进阶梯。</h1>
        <p>上传你的笔记、课件与代码，浏览、收藏、下载与讨论，让优质的学习资源在校园里流动起来。</p>
        <div class="auth-points">
          <div><b>12,400+</b>共享资源</div>
          <div><b>38,600</b>注册学习者</div>
          <div><b>2,900</b>日均下载</div>
        </div>
      </div>
    </aside>

    <main class="auth-form">
      <div class="auth-box">
        <h2>欢迎回来</h2>
        <p class="sub">请登录你的账号，系统会根据账号身份展示对应功能</p>

        <div class="auth-tabs">
          <button :class="{ active: tab === 'login' }" @click="switchTab('login')">账号登录</button>
          <button :class="{ active: tab === 'register' }" @click="switchTab('register')">注册账号</button>
        </div>

        <form v-show="tab === 'login'" class="form" @submit.prevent="doLogin">
          <div class="field">
            <label>登录身份</label>
            <div class="row" style="gap:10px">
              <label class="chip" :class="{ active: role === 'user' }" style="flex:1;justify-content:center;padding:10px" @click="chooseRole('user')">普通学习者</label>
              <label class="chip" :class="{ active: role === 'admin' }" style="flex:1;justify-content:center;padding:10px" @click="chooseRole('admin')">管理员</label>
            </div>
            <span class="hint">登录后按账号实际角色进入系统：学习者进入首页，管理员进入后台</span>
          </div>
          <div class="field">
            <label>用户名</label>
            <input v-model="loginForm.username" class="input" placeholder="请输入用户名">
          </div>
          <div class="field">
            <label>登录密码</label>
            <input v-model="loginForm.password" class="input" type="password" placeholder="请输入密码">
          </div>
          <div class="row" style="justify-content:space-between">
            <label class="row muted" style="gap:8px;cursor:pointer">
              <input type="checkbox" checked style="accent-color:#4F46E5"> 记住登录状态
            </label>
          </div>
          <button class="btn btn-primary btn-block" type="submit" :disabled="logging">
            {{ role === 'admin' ? '以管理员账号登录' : '登录' }}
          </button>
          <div class="divider">或</div>
          <button class="btn btn-ghost btn-block" type="button" @click="guest">以游客身份浏览</button>
        </form>

        <form v-show="tab === 'register'" class="form" @submit.prevent="doRegister">
          <div class="field">
            <label>用户名 <i>*</i></label>
            <input v-model="registerForm.username" class="input" placeholder="2-50 个字符，支持中英文">
          </div>
          <div class="field">
            <label>昵称 <i>*</i></label>
            <input v-model="registerForm.nickname" class="input" placeholder="展示给其他同学的名字">
          </div>
          <div class="field">
            <label>邮箱</label>
            <input v-model="registerForm.email" class="input" placeholder="用于接收审核结果通知">
          </div>
          <div class="field">
            <label>设置密码 <i>*</i></label>
            <input v-model="registerForm.password" class="input" type="password" placeholder="8-20 位，建议字母 + 数字">
          </div>
          <label class="row muted" style="gap:8px;cursor:pointer">
            <input v-model="agreed" type="checkbox" style="accent-color:#4F46E5"> 我已阅读并同意《用户协议》与《资源共享规范》
          </label>
          <button class="btn btn-primary btn-block" type="submit" :disabled="!agreed">创建账号</button>
        </form>
      </div>
    </main>
  </div>
</template>
