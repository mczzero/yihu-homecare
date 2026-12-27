<template>
  <div class="admin-shell">
    <div v-if="asideOpen" class="admin-overlay" @click="asideOpen = false"></div>

    <aside class="admin-aside" :class="{ 'is-open': asideOpen }">
      <div class="admin-brand">
        <BrandMark light to="/admin" />
        <span class="admin-brand__tag">管理后台</span>
      </div>

      <nav class="admin-nav" aria-label="管理后台导航">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="admin-nav__item"
          :class="{ active: isActive(item) }"
          @click="asideOpen = false"
        >
          <component :is="item.icon" :size="18" :stroke-width="1.7" />
          <span>{{ item.label }}</span>
          <span v-if="item.to === '/admin/orders' && pendingDispatch" class="admin-nav__dot">{{ pendingDispatch }}</span>
        </router-link>
      </nav>

      <div class="admin-aside__bottom">
        <div class="admin-aside__note">
          <ShieldCheck :size="19" />
          <p>所有订单、服务者与评价数据，都在同一套康护服务闭环中同步。</p>
        </div>
        <router-link to="/" class="admin-aside__link"><ExternalLink :size="15" /> 返回用户端</router-link>
      </div>
    </aside>

    <div class="admin-body">
      <header class="admin-topbar">
        <div class="admin-topbar__left">
          <button type="button" class="admin-menu-btn" aria-label="打开管理导航" @click="asideOpen = true">
            <Menu :size="21" />
          </button>
          <div class="admin-crumb">
            <span>管理后台</span>
            <span>/</span>
            <strong>{{ route.meta.title || '经营总览' }}</strong>
          </div>
        </div>
        <div class="admin-topbar__right">
          <div class="admin-account">
            <span class="admin-account__avatar">{{ initial }}</span>
            <div>
              <strong>{{ userStore.user?.nickname || '平台管理员' }}</strong>
              <small>超级管理员</small>
            </div>
          </div>
          <button type="button" class="admin-logout" @click="logout"><LogOut :size="16" /> 退出</button>
        </div>
      </header>

      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ClipboardList,
  ExternalLink,
  LayoutDashboard,
  LogOut,
  Menu,
  MessageSquareText,
  ShieldCheck,
  ShoppingBag,
  Stethoscope,
  UserRoundCog,
  UsersRound,
} from 'lucide-vue-next'
import BrandMark from '@/components/BrandMark.vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { api } from '@/api/http'
import type { DashboardView } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const asideOpen = ref(false)
const pendingDispatch = ref(0)

onMounted(async () => {
  try {
    const dashboard = await api.get<DashboardView>('/admin/dashboard')
    pendingDispatch.value = dashboard.summary.pendingDispatch
  } catch {
    // 看板请求失败不阻断导航
  }
})

const navItems = [
  { label: '经营总览', to: '/admin', icon: LayoutDashboard },
  { label: '订单管理', to: '/admin/orders', icon: ClipboardList },
  { label: '服务管理', to: '/admin/services', icon: Stethoscope },
  { label: '商品管理', to: '/admin/products', icon: ShoppingBag },
  { label: '服务者管理', to: '/admin/caregivers', icon: UserRoundCog },
  { label: '用户管理', to: '/admin/users', icon: UsersRound },
  { label: '评价管理', to: '/admin/reviews', icon: MessageSquareText },
]

const initial = computed(() => userStore.user?.nickname?.slice(0, 1) || '管')

function isActive(item: { to: string }) {
  if (item.to === '/admin') return route.path === '/admin'
  return route.path === item.to || route.path.startsWith(`${item.to}/`)
}

async function logout() {
  await userStore.logout()
  cartStore.reset()
  ElMessage.success('已退出管理后台')
  router.push('/login')
}

watch(
  () => route.fullPath,
  () => {
    asideOpen.value = false
  },
)
</script>

<style scoped>
.admin-shell {
  display: flex;
  min-height: 100vh;
  background: #f4f2eb;
}

.admin-aside {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 60;
  display: flex;
  flex-direction: column;
  width: 246px;
  padding: 26px 16px 20px;
  background:
    radial-gradient(circle at 10% 0%, rgba(73, 117, 102, 0.35), transparent 32%),
    var(--pine-deep);
  color: rgba(251, 247, 238, 0.8);
}

.admin-brand {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 0 8px 26px;
}

.admin-brand :deep(.brand__text strong) {
  font-size: 20px;
}

.admin-brand__tag {
  padding: 3px 7px;
  border: 1px solid rgba(250, 246, 237, 0.18);
  border-radius: 6px;
  color: rgba(250, 246, 237, 0.55);
  font-size: 10px;
  white-space: nowrap;
}

.admin-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.admin-nav__item {
  display: flex;
  align-items: center;
  gap: 11px;
  min-height: 44px;
  padding: 0 13px;
  border-radius: 11px;
  color: rgba(251, 247, 238, 0.62);
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s ease, color 0.2s ease;
}

.admin-nav__item:hover {
  background: rgba(250, 246, 237, 0.075);
  color: #fffaf1;
}

.admin-nav__item.active {
  background: rgba(250, 246, 237, 0.12);
  color: #fffaf1;
  font-weight: 600;
  box-shadow: inset 3px 0 0 var(--coral);
}

.admin-nav__dot {
  margin-left: auto;
  min-width: 20px;
  padding: 1px 5px;
  border-radius: 999px;
  background: var(--coral);
  color: #fff;
  font-size: 10px;
  line-height: 1.6;
  text-align: center;
}

.admin-aside__bottom {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: auto;
  padding: 16px 8px 0;
  border-top: 1px solid rgba(250, 246, 237, 0.09);
}

.admin-aside__note {
  display: flex;
  gap: 9px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(250, 246, 237, 0.055);
  color: rgba(251, 247, 238, 0.55);
  font-size: 11px;
  line-height: 1.7;
}

.admin-aside__note svg {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--gold);
}

.admin-aside__link {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 4px 2px;
  color: rgba(251, 247, 238, 0.65);
  font-size: 12px;
}

.admin-aside__link:hover {
  color: #fffaf1;
}

.admin-body {
  flex: 1;
  min-width: 0;
  margin-left: 246px;
}

.admin-topbar {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  min-height: 66px;
  padding: 0 30px;
  border-bottom: 1px solid rgba(220, 225, 215, 0.82);
  background: rgba(250, 249, 244, 0.9);
  backdrop-filter: blur(14px);
}

.admin-topbar__left,
.admin-topbar__right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.admin-menu-btn {
  display: none;
  width: 38px;
  height: 38px;
  place-items: center;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--paper);
  color: var(--ink);
}

.admin-crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--faint);
  font-size: 12px;
}

.admin-crumb strong {
  color: var(--ink);
  font-weight: 600;
}

.admin-account {
  display: flex;
  align-items: center;
  gap: 9px;
}

.admin-account__avatar {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.admin-account strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.4;
}

.admin-account small {
  display: block;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.4;
}

.admin-logout {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 7px 10px;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: transparent;
  color: var(--muted);
  font-size: 12px;
}

.admin-logout:hover {
  color: var(--coral-deep);
  border-color: rgba(217, 120, 88, 0.35);
}

.admin-content {
  width: min(1440px, 100%);
  padding: 30px;
  margin: 0 auto;
}

.admin-overlay {
  display: none;
}

@media (max-width: 1080px) {
  .admin-aside {
    transform: translateX(-102%);
    transition: transform 0.25s ease;
  }

  .admin-aside.is-open {
    transform: translateX(0);
  }

  .admin-overlay {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 55;
    background: rgba(12, 25, 21, 0.42);
    backdrop-filter: blur(2px);
  }

  .admin-body {
    margin-left: 0;
  }

  .admin-menu-btn {
    display: inline-grid;
  }
}

@media (max-width: 700px) {
  .admin-topbar {
    min-height: 60px;
    padding: 0 16px;
  }

  .admin-content {
    padding: 18px 14px 34px;
  }

  .admin-account div,
  .admin-crumb span:first-child,
  .admin-crumb span:nth-child(2) {
    display: none;
  }

  .admin-logout {
    padding: 7px 8px;
  }
}
</style>
