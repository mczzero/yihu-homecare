<template>
  <div class="auth-page">
    <div class="container">
      <div class="auth-shell">
        <section class="auth-visual">
          <div class="auth-visual__rings"></div>
          <div class="auth-visual__top">
            <BrandMark light to="/" />
          </div>
          <div class="auth-visual__copy">
            <span class="eyebrow light">WELCOME BACK</span>
            <h1>回来后，<br />继续安心安排。</h1>
            <p>在这里，预约进度、服务记录与家人的健康档案，都在同一个地方。</p>
            <ul>
              <li><span><ShieldCheck :size="17" /></span> 持证服务者，平台审核资质</li>
              <li><span><ClipboardCheck :size="17" /></span> 从预约到回访，全程有迹可循</li>
              <li><span><HeartHandshake :size="17" /></span> 康护顾问协助每一个细节</li>
            </ul>
          </div>
          <div class="auth-visual__stats">
            <div><strong>6</strong><span>大专业服务类别</span></div>
            <div><strong>14+</strong><span>项专业上门服务</span></div>
            <div><strong>4.9</strong><span>真实服务评分</span></div>
          </div>
        </section>

        <section class="auth-form-panel">
          <div class="auth-form-head">
            <span class="eyebrow">SIGN IN</span>
            <h2>欢迎回到颐护到家</h2>
            <p>还没有账号？<router-link :to="{ path: '/register', query: route.query }">立即注册</router-link></p>
          </div>

          <form class="auth-form" @submit.prevent="submit">
            <div class="auth-field">
              <label for="login-account">账号 / 手机号</label>
              <div class="auth-field__control">
                <UserRound :size="17" />
                <input id="login-account" v-model.trim="form.account" type="text" autocomplete="username" placeholder="请输入用户名或手机号" />
              </div>
            </div>
            <div class="auth-field">
              <label for="login-password">登录密码</label>
              <div class="auth-field__control">
                <LockKeyhole :size="17" />
                <input id="login-password" v-model="form.password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password" placeholder="请输入登录密码" />
                <button type="button" class="eye-btn" :aria-label="showPassword ? '隐藏密码' : '显示密码'" @click="showPassword = !showPassword">
                  <EyeOff v-if="showPassword" :size="17" /><Eye v-else :size="17" />
                </button>
              </div>
            </div>
            <p v-if="errorText" class="auth-error"><CircleAlert :size="15" /> {{ errorText }}</p>
            <button type="submit" class="btn btn-coral btn-lg btn-block" :disabled="loading">
              <LoaderCircle v-if="loading" :size="17" class="spin" />
              {{ loading ? '正在登录…' : '登录' }}
              <ArrowRight v-if="!loading" :size="17" />
            </button>
          </form>

          <div class="demo-box">
            <div class="demo-box__head">
              <span>演示账号 · 快速体验</span>
              <small>密码均为 123456</small>
            </div>
            <div class="demo-grid">
              <button type="button" class="demo-account" :class="{ selected: form.account === 'customer' }" @click="fillDemo('customer')">
                <span class="demo-avatar demo-avatar--customer">客</span>
                <span><strong>客户体验</strong><small>customer · 预约 / 订单 / 评价</small></span>
              </button>
              <button type="button" class="demo-account" :class="{ selected: form.account === 'admin' }" @click="fillDemo('admin')">
                <span class="demo-avatar demo-avatar--admin">管</span>
                <span><strong>管理员</strong><small>admin · 派单 / 管理 / 看板</small></span>
              </button>
              <button type="button" class="demo-account" :class="{ selected: form.account === 'elder01' }" @click="fillDemo('elder01')">
                <span class="demo-avatar demo-avatar--staff">服</span>
                <span><strong>服务者</strong><small>elder01 · 接单 / 服务记录</small></span>
              </button>
            </div>
          </div>

          <p class="auth-agreement"><ShieldCheck :size="14" /> 登录即表示您已阅读并同意平台的隐私保护与服务说明</p>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, CircleAlert, ClipboardCheck, Eye, EyeOff, HeartHandshake, LoaderCircle, LockKeyhole, ShieldCheck, UserRound } from 'lucide-vue-next'
import BrandMark from '@/components/BrandMark.vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const form = reactive({ account: '', password: '' })
const loading = ref(false)
const errorText = ref('')
const showPassword = ref(false)
const demoAccounts = ['customer', 'admin', 'elder01']

function fillDemo(account: string) {
  form.account = account
  form.password = '123456'
  errorText.value = ''
  if (!demoAccounts.includes(form.account)) form.account = account
}

function roleHome(role: string) {
  if (role === 'ADMIN') return '/admin'
  if (role === 'STAFF') return '/staff'
  return '/'
}

async function submit() {
  errorText.value = ''
  if (!form.account) {
    errorText.value = '请输入账号或手机号'
    return
  }
  if (!form.password) {
    errorText.value = '请输入登录密码'
    return
  }
  if (loading.value) return
  loading.value = true
  try {
    const user = await userStore.login(form.account, form.password)
    await cartStore.load().catch(() => undefined)
    ElMessage.success(`欢迎回来，${user.nickname}`)
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/') && !route.query.redirect.startsWith('//')
      ? route.query.redirect
      : ''
    router.replace(redirect || roleHome(user.role))
  } catch (err) {
    const anyErr = err as { response?: { data?: { message?: string } }; message?: string }
    errorText.value = anyErr?.response?.data?.message || anyErr?.message || '登录失败，请检查账号和密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  padding: 34px 0 66px;
  background:
    radial-gradient(circle at 90% 12%, rgba(223, 237, 228, 0.7), transparent 28%),
    var(--cream);
}

.auth-shell {
  display: grid;
  grid-template-columns: 0.92fr 1.08fr;
  max-width: 1020px;
  margin: 0 auto;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 28px;
  background: var(--paper);
  box-shadow: var(--shadow-lg);
}

.auth-visual {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 610px;
  padding: 34px 34px 28px;
  overflow: hidden;
  background:
    radial-gradient(circle at 86% 16%, rgba(92, 142, 122, 0.45), transparent 30%),
    linear-gradient(155deg, #1e564b 0%, #174039 45%, #0e2d28 100%);
  color: #fffaf1;
}

.auth-visual__rings {
  position: absolute;
  right: -170px;
  bottom: -160px;
  width: 420px;
  height: 420px;
  border: 1px solid rgba(255, 250, 241, 0.11);
  border-radius: 50%;
  box-shadow: 0 0 0 48px rgba(255, 250, 241, 0.03), 0 0 0 96px rgba(255, 250, 241, 0.025);
}

.auth-visual__top {
  position: relative;
  z-index: 1;
}

.auth-visual__copy {
  position: relative;
  z-index: 1;
  margin: auto 0;
  padding: 30px 0;
}

.auth-visual__copy h1 {
  margin: 13px 0 16px;
  color: #fffaf1;
  font-size: clamp(34px, 4vw, 46px);
  line-height: 1.35;
}

.auth-visual__copy > p {
  max-width: 330px;
  color: rgba(255, 250, 241, 0.65);
  font-size: 13px;
  line-height: 1.9;
}

.auth-visual__copy ul {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 28px;
}

.auth-visual__copy li {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 250, 241, 0.82);
  font-size: 12px;
}

.auth-visual__copy li span {
  display: inline-grid;
  place-items: center;
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  border-radius: 9px;
  background: rgba(255, 250, 241, 0.1);
  color: var(--gold);
}

.auth-visual__stats {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 21px;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 250, 241, 0.12);
}

.auth-visual__stats strong {
  display: block;
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 23px;
  font-weight: 600;
  line-height: 1.35;
}

.auth-visual__stats span {
  display: block;
  color: rgba(255, 250, 241, 0.48);
  font-size: 10px;
}

.auth-form-panel {
  padding: 45px 50px 32px;
}

.auth-form-head h2 {
  margin: 9px 0 6px;
  font-size: 30px;
}

.auth-form-head p {
  color: var(--muted);
  font-size: 12px;
}

.auth-form-head p a {
  color: var(--coral-deep);
  font-weight: 600;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 25px;
}

.auth-field label {
  display: block;
  margin-bottom: 6px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.auth-field__control {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 46px;
  padding: 0 13px;
  border: 1px solid var(--line);
  border-radius: 11px;
  background: #fffefb;
  color: var(--muted);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.auth-field__control:focus-within {
  border-color: var(--pine);
  box-shadow: 0 0 0 3px rgba(23, 64, 57, 0.07);
}

.auth-field__control input {
  flex: 1;
  min-width: 0;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  color: var(--ink);
  font-size: 13px;
}

.auth-field__control input::placeholder {
  color: var(--faint);
}

.eye-btn {
  display: inline-grid;
  place-items: center;
  padding: 3px;
  border: none;
  background: transparent;
  color: var(--faint);
}

.eye-btn:hover {
  color: var(--pine);
}

.auth-error {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 10px;
  border-radius: 8px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-size: 12px;
}

.auth-form .btn {
  margin-top: 3px;
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.demo-box {
  margin-top: 25px;
  padding: 14px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: #f9f7f1;
}

.demo-box__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.demo-box__head span {
  color: var(--ink-2);
  font-size: 11px;
  font-weight: 600;
}

.demo-box__head small {
  color: var(--faint);
  font-size: 10px;
}

.demo-grid {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.demo-account {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 100%;
  padding: 7px 9px;
  border: 1px solid transparent;
  border-radius: 10px;
  background: transparent;
  text-align: left;
  transition: background 0.2s ease, border-color 0.2s ease;
}

.demo-account:hover {
  background: var(--paper);
}

.demo-account.selected {
  border-color: rgba(23, 64, 57, 0.2);
  background: var(--paper);
}

.demo-avatar {
  display: inline-grid;
  place-items: center;
  width: 31px;
  height: 31px;
  flex-shrink: 0;
  border-radius: 9px;
  font-family: var(--font-display);
  font-size: 13px;
  font-weight: 600;
}

.demo-avatar--customer { background: var(--mint); color: var(--pine); }
.demo-avatar--admin { background: var(--gold-soft); color: #826234; }
.demo-avatar--staff { background: var(--coral-soft); color: var(--coral-deep); }

.demo-account strong {
  display: block;
  color: var(--ink);
  font-size: 11px;
  line-height: 1.4;
}

.demo-account small {
  display: block;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.45;
}

.auth-agreement {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 16px;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.65;
}

.auth-agreement svg {
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--pine-soft);
}

@media (max-width: 900px) {
  .auth-shell {
    grid-template-columns: 1fr;
    max-width: 560px;
  }

  .auth-visual {
    min-height: 250px;
    padding: 25px 25px 22px;
  }

  .auth-visual__copy {
    padding: 26px 0 16px;
  }

  .auth-visual__copy h1 {
    font-size: 31px;
    br { display: none; }
  }

  .auth-visual__copy > p,
  .auth-visual__copy ul,
  .auth-visual__stats {
    display: none;
  }

  .auth-form-panel {
    padding: 28px 25px 25px;
  }
}

@media (max-width: 560px) {
  .auth-page {
    padding: 14px 0 40px;
  }

  .auth-visual {
    min-height: 210px;
    padding: 21px 18px;
  }

  .auth-visual__copy {
    padding: 20px 0 5px;
  }

  .auth-visual__copy h1 {
    font-size: 27px;
    margin-bottom: 0;
  }

  .auth-form-panel {
    padding: 24px 18px 20px;
  }

  .auth-form-head h2 {
    font-size: 25px;
  }
}
</style>
