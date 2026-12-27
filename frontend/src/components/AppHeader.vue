<template>
  <header class="site-header">
    <div class="header-inner container">
      <BrandMark to="/" />

      <nav class="desktop-nav" aria-label="主导航">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="nav-link"
          :class="{ active: isActive(item) }"
        >
          {{ item.label }}
        </router-link>
      </nav>

      <div class="header-actions">
        <button type="button" class="cart-entry" aria-label="预约清单" @click="goCart">
          <ShoppingBag :size="19" :stroke-width="1.8" />
          <span class="cart-entry__text">预约清单</span>
          <em v-if="cartStore.count > 0" class="cart-entry__badge">{{ cartStore.count > 99 ? '99+' : cartStore.count }}</em>
        </button>

        <el-dropdown v-if="userStore.isLoggedIn && userStore.user" trigger="click" @command="handleCommand">
          <button type="button" class="user-entry">
            <span class="user-entry__avatar">{{ userStore.user.nickname.slice(0, 1) }}</span>
            <span class="user-entry__name">{{ userStore.user.nickname }}</span>
            <ChevronDown :size="14" />
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="userStore.isAdmin" command="admin">
                <LayoutDashboard :size="15" /> 管理后台
              </el-dropdown-item>
              <el-dropdown-item v-if="userStore.isStaff" command="staff">
                <ClipboardList :size="15" /> 服务者工作台
              </el-dropdown-item>
              <el-dropdown-item v-if="!userStore.isAdmin && !userStore.isStaff" command="orders">
                <ClipboardList :size="15" /> 我的订单
              </el-dropdown-item>
              <el-dropdown-item v-if="!userStore.isAdmin && !userStore.isStaff" command="account">
                <UserRound :size="15" /> 个人中心
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <LogOut :size="15" /> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <template v-else>
          <router-link class="btn btn-ghost btn-sm desktop-login" :to="{ path: '/login', query: { redirect: route.fullPath } }">登录</router-link>
          <router-link class="btn btn-primary btn-sm desktop-register" to="/register">注册</router-link>
        </template>

        <button type="button" class="mobile-toggle" :aria-expanded="mobileOpen" aria-label="打开菜单" @click="mobileOpen = !mobileOpen">
          <X v-if="mobileOpen" :size="22" />
          <Menu v-else :size="22" />
        </button>
      </div>
    </div>

    <transition name="mobile-menu">
      <div v-if="mobileOpen" class="mobile-panel">
        <nav class="mobile-nav" aria-label="移动端导航">
          <router-link v-for="item in navItems" :key="item.to" :to="item.to" class="mobile-nav__link" :class="{ active: isActive(item) }">
            {{ item.label }}
            <ArrowUpRight :size="16" />
          </router-link>
        </nav>
        <div class="mobile-account">
          <template v-if="userStore.isLoggedIn && userStore.user">
            <div class="mobile-account__who">
              <span class="user-entry__avatar">{{ userStore.user.nickname.slice(0, 1) }}</span>
              <div>
                <strong>{{ userStore.user.nickname }}</strong>
                <small>{{ roleLabel }}</small>
              </div>
            </div>
            <div class="mobile-account__links">
              <router-link v-if="userStore.isAdmin" to="/admin">管理后台</router-link>
              <router-link v-if="userStore.isStaff" to="/staff">服务者工作台</router-link>
              <template v-if="!userStore.isAdmin && !userStore.isStaff">
                <router-link to="/orders">我的订单</router-link>
                <router-link to="/account/profile">个人中心</router-link>
              </template>
              <button type="button" @click="handleCommand('logout')">退出登录</button>
            </div>
          </template>
          <template v-else>
            <router-link class="btn btn-outline btn-block" :to="{ path: '/login', query: { redirect: route.fullPath } }">登录</router-link>
            <router-link class="btn btn-primary btn-block" to="/register">注册新账号</router-link>
          </template>
        </div>
      </div>
    </transition>
  </header>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowUpRight, ChevronDown, ClipboardList, LayoutDashboard, LogOut, Menu, ShoppingBag, UserRound, X } from 'lucide-vue-next'
import BrandMark from '@/components/BrandMark.vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const mobileOpen = ref(false)

const navItems = [
  { label: '首页', to: '/' },
  { label: '康护服务', to: '/services' },
  { label: '康护套餐', to: '/packages' },
  { label: '健康商城', to: '/store' },
  { label: '康护团队', to: '/caregivers' },
]

const roleLabel = computed(() => {
  const role = userStore.user?.role
  return role === 'ADMIN' ? '平台管理员' : role === 'STAFF' ? '康护服务者' : '颐护会员'
})

function isActive(item: { to: string }) {
  if (item.to === '/') return route.path === '/'
  return route.path === item.to || route.path.startsWith(`${item.to}/`)
}

function goCart() {
  if (!userStore.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: '/cart' } })
    return
  }
  router.push('/cart')
}

async function handleCommand(command: string) {
  mobileOpen.value = false
  if (command === 'admin') router.push('/admin')
  else if (command === 'staff') router.push('/staff')
  else if (command === 'orders') router.push('/orders')
  else if (command === 'account') router.push('/account/profile')
  else if (command === 'logout') {
    await userStore.logout()
    cartStore.reset()
    ElMessage.success('已安全退出')
    router.push('/')
  }
}

watch(
  () => route.fullPath,
  () => {
    mobileOpen.value = false
  },
)
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 80;
  background: rgba(250, 247, 240, 0.92);
  border-bottom: 1px solid rgba(227, 230, 221, 0.85);
  backdrop-filter: blur(16px) saturate(1.3);
}

.header-inner {
  height: 76px;
  display: flex;
  align-items: center;
  gap: 34px;
}

.desktop-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  justify-content: center;
}

.nav-link {
  position: relative;
  padding: 10px 15px;
  border-radius: 9px;
  color: var(--ink-2);
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  transition: color 0.2s ease, background 0.2s ease;
}

.nav-link:hover {
  color: var(--pine);
  background: rgba(23, 64, 57, 0.055);
}

.nav-link.active {
  color: var(--pine);
  font-weight: 600;
}

.nav-link.active::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 3px;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--coral);
  transform: translateX(-50%);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.cart-entry {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 40px;
  padding: 0 10px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s ease, color 0.2s ease;
}

.cart-entry:hover {
  background: rgba(23, 64, 57, 0.06);
  color: var(--pine);
}

.cart-entry__badge {
  position: absolute;
  top: 1px;
  right: 0;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  border-radius: 999px;
  background: var(--coral);
  color: #fff;
  font-size: 10px;
  font-style: normal;
  font-weight: 700;
  line-height: 17px;
  text-align: center;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 40px;
  padding: 0 8px 0 4px;
  border: none;
  border-radius: 999px;
  background: transparent;
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s ease;
}

.user-entry:hover {
  background: rgba(23, 64, 57, 0.06);
}

.user-entry__avatar {
  display: inline-grid;
  place-items: center;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.user-entry__name {
  max-width: 76px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mobile-toggle {
  display: none;
  width: 40px;
  height: 40px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--paper);
  color: var(--ink);
  align-items: center;
  justify-content: center;
}

.mobile-panel {
  display: none;
  padding: 8px 20px 22px;
  border-top: 1px solid var(--line);
  background: var(--paper);
}

.mobile-nav {
  display: flex;
  flex-direction: column;
}

.mobile-nav__link {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 2px;
  border-bottom: 1px solid var(--line);
  color: var(--ink-2);
  font-size: 15px;
}

.mobile-nav__link.active {
  color: var(--pine);
  font-weight: 600;
}

.mobile-account {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  padding-top: 18px;
}

.mobile-account__who {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.mobile-account__who strong {
  display: block;
  font-size: 14px;
  line-height: 1.4;
}

.mobile-account__who small {
  color: var(--muted);
  font-size: 12px;
}

.mobile-account__links {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 18px;
  width: 100%;
  padding-top: 12px;
  border-top: 1px solid var(--line);
  font-size: 13px;
}

.mobile-account__links a,
.mobile-account__links button {
  border: none;
  background: transparent;
  color: var(--pine);
  padding: 0;
  font-size: 13px;
}

.mobile-account > .btn {
  flex: 1;
}

.mobile-menu-enter-active,
.mobile-menu-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.mobile-menu-enter-from,
.mobile-menu-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

@media (max-width: 1080px) {
  .header-inner {
    gap: 16px;
    justify-content: space-between;
  }

  .desktop-nav {
    display: none;
  }

  .mobile-toggle {
    display: inline-flex;
  }

  .mobile-panel {
    display: block;
  }
}

@media (max-width: 640px) {
  .header-inner {
    height: 66px;
  }

  .cart-entry__text,
  .user-entry__name,
  .user-entry :deep(svg),
  .desktop-login,
  .desktop-register {
    display: none;
  }

  .header-actions {
    gap: 2px;
  }

  .cart-entry {
    width: 40px;
    justify-content: center;
    padding: 0;
  }

  .user-entry {
    padding: 0 3px;
  }
}
</style>
