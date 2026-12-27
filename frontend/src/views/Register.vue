<template>
  <div class="auth-page">
    <div class="container">
      <div class="auth-shell">
        <section class="auth-visual">
          <div class="auth-visual__rings"></div>
          <div class="auth-visual__top"><BrandMark light to="/" /></div>
          <div class="auth-visual__copy">
            <span class="eyebrow light">JOIN YIHU</span>
            <h1>让照护这件事，<br />第一次就更从容。</h1>
            <p>注册颐护到家，为家人建立健康档案，把需要的专业服务与居家好物放在同一个账号里。</p>
            <ul>
              <li><span><HeartPulse :size="17" /></span> 家庭健康档案，服务前有准备</li>
              <li><span><CalendarCheck :size="17" /></span> 灵活预约，服务进度随时查看</li>
              <li><span><Star :size="17" /></span> 真实评价，帮助每个家庭做出选择</li>
            </ul>
          </div>
          <div class="auth-visual__quote">
            <p>“把医院的专业，和家里的温度，放在一起。”</p>
            <span>颐护到家 · 服务理念</span>
          </div>
        </section>

        <section class="auth-form-panel">
          <div class="auth-form-head">
            <span class="eyebrow">CREATE ACCOUNT</span>
            <h2>注册颐护账号</h2>
            <p>已经有账号？<router-link :to="{ path: '/login', query: route.query }">直接登录</router-link></p>
          </div>
          <form class="auth-form" @submit.prevent="submit">
            <div class="form-row">
              <div class="auth-field">
                <label for="reg-username">用户名</label>
                <input id="reg-username" v-model.trim="form.username" type="text" autocomplete="username" placeholder="3-20 位字母、数字或下划线" />
              </div>
              <div class="auth-field">
                <label for="reg-nickname">怎么称呼您</label>
                <input id="reg-nickname" v-model.trim="form.nickname" maxlength="20" placeholder="例如：林女士" />
              </div>
            </div>
            <div class="auth-field">
              <label for="reg-phone">手机号</label>
              <input id="reg-phone" v-model.trim="form.phone" type="tel" maxlength="11" autocomplete="tel" placeholder="用于登录与订单联系，请输入 11 位手机号" />
            </div>
            <div class="form-row">
              <div class="auth-field">
                <label for="reg-password">登录密码</label>
                <input id="reg-password" v-model="form.password" type="password" autocomplete="new-password" placeholder="6-30 位密码" />
              </div>
              <div class="auth-field">
                <label for="reg-confirm">确认密码</label>
                <input id="reg-confirm" v-model="form.confirm" type="password" autocomplete="new-password" placeholder="请再输入一次密码" />
              </div>
            </div>
            <p v-if="errorText" class="auth-error"><CircleAlert :size="15" /> {{ errorText }}</p>
            <button type="submit" class="btn btn-coral btn-lg btn-block" :disabled="loading">
              <LoaderCircle v-if="loading" :size="17" class="spin" />
              {{ loading ? '正在创建账号…' : '注册并开始使用' }}
              <ArrowRight v-if="!loading" :size="17" />
            </button>
          </form>
          <p class="auth-agreement"><ShieldCheck :size="14" /> 注册即表示您已阅读并同意平台的隐私保护与服务说明；我们只收集提供服务所必需的信息。</p>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, CalendarCheck, CircleAlert, HeartPulse, LoaderCircle, ShieldCheck, Star } from 'lucide-vue-next'
import BrandMark from '@/components/BrandMark.vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const form = reactive({ username: '', nickname: '', phone: '', password: '', confirm: '' })
const loading = ref(false)
const errorText = ref('')

function validate(): string {
  if (!/^[a-zA-Z0-9_]{3,20}$/.test(form.username)) return '用户名需为 3-20 位字母、数字或下划线'
  if (!form.nickname) return '请填写您的称呼'
  if (!/^1[3-9]\d{9}$/.test(form.phone)) return '请输入正确的 11 位手机号'
  if (form.password.length < 6 || form.password.length > 30) return '密码长度需为 6-30 位'
  if (form.password !== form.confirm) return '两次输入的密码不一致'
  return ''
}

async function submit() {
  errorText.value = validate()
  if (errorText.value || loading.value) return
  loading.value = true
  try {
    const user = await userStore.register({
      username: form.username,
      nickname: form.nickname,
      phone: form.phone,
      password: form.password,
    })
    await cartStore.load().catch(() => undefined)
    ElMessage.success(`注册成功，欢迎您，${user.nickname}`)
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/') && !route.query.redirect.startsWith('//')
      ? route.query.redirect
      : '/'
    router.replace(redirect)
  } catch (err) {
    const anyErr = err as { response?: { data?: { message?: string } }; message?: string }
    errorText.value = anyErr?.response?.data?.message || anyErr?.message || '注册未完成，请稍后重试'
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
  grid-template-columns: 0.88fr 1.12fr;
  max-width: 1040px;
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
  min-height: 590px;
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

.auth-visual__top,
.auth-visual__copy,
.auth-visual__quote {
  position: relative;
  z-index: 1;
}

.auth-visual__copy {
  margin: auto 0;
  padding: 28px 0;
}

.auth-visual__copy h1 {
  margin: 13px 0 16px;
  color: #fffaf1;
  font-size: clamp(32px, 3.8vw, 44px);
  line-height: 1.38;
}

.auth-visual__copy > p {
  max-width: 320px;
  color: rgba(255, 250, 241, 0.65);
  font-size: 13px;
  line-height: 1.9;
}

.auth-visual__copy ul {
  display: flex;
  flex-direction: column;
  gap: 11px;
  margin-top: 25px;
}

.auth-visual__copy li {
  display: flex;
  align-items: center;
  gap: 9px;
  color: rgba(255, 250, 241, 0.82);
  font-size: 12px;
}

.auth-visual__copy li span {
  display: inline-grid;
  place-items: center;
  width: 29px;
  height: 29px;
  flex-shrink: 0;
  border-radius: 9px;
  background: rgba(255, 250, 241, 0.1);
  color: var(--gold);
}

.auth-visual__quote {
  padding-top: 17px;
  border-top: 1px solid rgba(255, 250, 241, 0.12);
}

.auth-visual__quote p {
  color: rgba(255, 250, 241, 0.82);
  font-family: var(--font-display);
  font-size: 14px;
  line-height: 1.7;
}

.auth-visual__quote span {
  display: block;
  margin-top: 4px;
  color: rgba(255, 250, 241, 0.42);
  font-size: 10px;
}

.auth-form-panel {
  padding: 42px 48px 30px;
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
  gap: 14px;
  margin-top: 24px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.auth-field label {
  display: block;
  margin-bottom: 6px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.auth-field input {
  width: 100%;
  height: 44px;
  padding: 0 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  outline: none;
  background: #fffefb;
  color: var(--ink);
  font-size: 13px;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.auth-field input:focus {
  border-color: var(--pine);
  box-shadow: 0 0 0 3px rgba(23, 64, 57, 0.07);
}

.auth-field input::placeholder {
  color: var(--faint);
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
  margin-top: 4px;
}

.auth-agreement {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 18px;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.65;
}

.auth-agreement svg {
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--pine-soft);
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 900px) {
  .auth-shell {
    grid-template-columns: 1fr;
    max-width: 580px;
  }

  .auth-visual {
    min-height: 230px;
    padding: 25px 25px 22px;
  }

  .auth-visual__copy {
    padding: 24px 0 8px;
  }

  .auth-visual__copy h1 {
    font-size: 30px;
    br { display: none; }
  }

  .auth-visual__copy > p,
  .auth-visual__copy ul,
  .auth-visual__quote {
    display: none;
  }

  .auth-form-panel {
    padding: 28px 25px 24px;
  }
}

@media (max-width: 560px) {
  .auth-page {
    padding: 14px 0 40px;
  }

  .auth-visual {
    min-height: 200px;
    padding: 20px 18px;
  }

  .auth-visual__copy {
    padding: 18px 0 4px;
  }

  .auth-visual__copy h1 {
    font-size: 26px;
    margin-bottom: 0;
  }

  .auth-form-panel {
    padding: 24px 18px 20px;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .auth-form-head h2 {
    font-size: 25px;
  }
}
</style>
