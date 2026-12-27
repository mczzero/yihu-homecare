<template>
  <div class="account-page">
    <div class="container">
      <div class="account-heading">
        <div>
          <span class="eyebrow">MY YIHU</span>
          <h1>我的颐护</h1>
          <p>把家人的健康与每一次上门服务，都安放得井井有条。</p>
        </div>
      </div>

      <div class="account-grid">
        <aside class="account-aside">
          <div class="account-user">
            <span class="account-user__avatar">{{ initial }}</span>
            <div>
              <strong>{{ userStore.user?.nickname || '颐护会员' }}</strong>
              <small>{{ maskedPhone }}</small>
            </div>
          </div>

          <nav class="account-nav" aria-label="个人中心导航">
            <router-link v-for="item in navItems" :key="item.to" :to="item.to" class="account-nav__link" :class="{ active: isActive(item) }">
              <component :is="item.icon" :size="18" :stroke-width="1.7" />
              <span>{{ item.label }}</span>
              <ArrowUpRight :size="14" class="account-nav__arrow" />
            </router-link>
          </nav>

          <div class="account-care">
            <HeartHandshake :size="22" :stroke-width="1.5" />
            <div>
              <strong>需要康护建议？</strong>
              <span>康护顾问 08:00 - 22:00 在线</span>
              <a href="tel:4008002026">400-800-2026</a>
            </div>
          </div>
        </aside>

        <section class="account-content">
          <router-view />
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowUpRight, ClipboardList, Heart, HeartHandshake, HeartPulse, MapPin, UserRound } from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const navItems = [
  { label: '个人资料', to: '/account/profile', icon: UserRound },
  { label: '服务地址', to: '/account/addresses', icon: MapPin },
  { label: '家庭健康档案', to: '/account/family', icon: HeartPulse },
  { label: '我的收藏', to: '/account/favorites', icon: Heart },
  { label: '我的订单', to: '/orders', icon: ClipboardList },
]

const initial = computed(() => userStore.user?.nickname?.slice(0, 1) || '颐')
const maskedPhone = computed(() => {
  const phone = userStore.user?.phone || ''
  return phone.length === 11 ? `${phone.slice(0, 3)} **** ${phone.slice(-4)}` : phone
})

function isActive(item: { to: string }) {
  if (item.to === '/orders') return route.path.startsWith('/orders')
  return route.path === item.to || route.path.startsWith(`${item.to}/`)
}
</script>

<style scoped>
.account-page {
  padding: 42px 0 86px;
  min-height: 68vh;
}

.account-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 28px;
}

.account-heading h1 {
  margin: 8px 0 8px;
  font-size: clamp(31px, 4vw, 44px);
}

.account-heading p {
  color: var(--muted);
  font-size: 14px;
}

.account-grid {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  align-items: start;
  gap: 26px;
}

.account-aside {
  position: sticky;
  top: 98px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.account-user {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.account-user__avatar {
  display: inline-grid;
  place-items: center;
  width: 46px;
  height: 46px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
}

.account-user strong {
  display: block;
  color: var(--ink);
  font-size: 15px;
  line-height: 1.5;
}

.account-user small {
  color: var(--muted);
  font-size: 12px;
}

.account-nav {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 8px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.account-nav__link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 12px;
  border-radius: 12px;
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s ease, color 0.2s ease;
}

.account-nav__link:hover {
  background: var(--mint-2);
  color: var(--pine);
}

.account-nav__link.active {
  background: var(--pine);
  color: #fffaf1;
  box-shadow: 0 8px 18px rgba(23, 64, 57, 0.16);
}

.account-nav__arrow {
  margin-left: auto;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.account-nav__link.active .account-nav__arrow {
  opacity: 0.7;
}

.account-care {
  display: flex;
  gap: 11px;
  padding: 17px 15px;
  border-radius: 18px;
  background: linear-gradient(135deg, #e4efe7, #f0f5ed);
  color: var(--pine);
}

.account-care svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.account-care strong {
  display: block;
  font-size: 12px;
  line-height: 1.5;
}

.account-care span {
  display: block;
  margin: 3px 0 5px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.6;
}

.account-care a {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.account-content {
  min-width: 0;
}

@media (max-width: 900px) {
  .account-grid {
    grid-template-columns: 1fr;
    gap: 18px;
  }

  .account-aside {
    position: static;
  }

  .account-user {
    display: none;
  }

  .account-nav {
    flex-direction: row;
    overflow-x: auto;
    padding: 6px;
  }

  .account-nav__link {
    flex-shrink: 0;
    white-space: nowrap;
    padding: 9px 12px;
  }

  .account-nav__arrow {
    display: none;
  }

  .account-care {
    display: none;
  }
}

@media (max-width: 560px) {
  .account-page {
    padding-top: 28px;
  }
}
</style>
