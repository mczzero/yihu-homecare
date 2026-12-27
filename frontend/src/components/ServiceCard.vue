<template>
  <article class="service-card">
    <router-link :to="`/services/${service.id}`" class="service-card__art" :aria-label="`查看${service.name}`">
      <ArtPanel :cover-key="service.coverKey" :label="service.isFeatured ? '安心推荐' : ''" />
    </router-link>
    <div class="service-card__body">
      <div class="service-card__meta">
        <span class="pill pill-soft">{{ service.categoryName }}</span>
        <span class="rating"><Star :size="13" fill="currentColor" /> {{ Number(service.rating).toFixed(1) }}</span>
      </div>
      <router-link :to="`/services/${service.id}`">
        <h3>{{ service.name }}</h3>
      </router-link>
      <p class="service-card__subtitle line-clamp-2">{{ service.subtitle }}</p>
      <div class="service-card__foot">
        <div class="price">
          <span class="yen">¥</span>
          <strong>{{ numberText(service.price) }}</strong>
          <small>/{{ service.unit }}</small>
          <del v-if="service.originalPrice > service.price">¥{{ numberText(service.originalPrice) }}</del>
        </div>
        <button type="button" class="quick-add" :disabled="adding" :aria-label="`预约${service.name}`" title="加入预约清单" @click="add">
          <LoaderCircle v-if="adding" :size="18" class="spin" />
          <Plus v-else :size="19" />
        </button>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { LoaderCircle, Plus, Star } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import type { ServiceItem } from '@/types'
import { numberText } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const props = defineProps<{ service: ServiceItem }>()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const adding = ref(false)

async function add() {
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可预约康护服务')
    router.push({ path: '/login', query: { redirect: `/services/${props.service.id}` } })
    return
  }
  if (adding.value) return
  adding.value = true
  try {
    await cartStore.add('SERVICE', props.service.id)
  } finally {
    adding.value = false
  }
}
</script>

<style scoped>
.service-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: var(--paper);
  border: 1px solid rgba(218, 224, 215, 0.85);
  border-radius: 22px;
  transition: transform 0.3s cubic-bezier(0.2, 0.7, 0.2, 1), box-shadow 0.3s ease, border-color 0.3s ease;
}

.service-card:hover {
  transform: translateY(-6px);
  border-color: rgba(23, 64, 57, 0.16);
  box-shadow: var(--shadow-md);
}

.service-card__art {
  display: block;
  height: 174px;
  overflow: hidden;
}

.service-card__art :deep(.art-panel) {
  transition: transform 0.5s cubic-bezier(0.2, 0.7, 0.2, 1);
}

.service-card:hover .service-card__art :deep(.art-panel) {
  transform: scale(1.025);
}

.service-card__body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 18px 20px 19px;
}

.service-card__meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-bottom: 11px;
}

.rating {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #a57d43;
  font-family: var(--font-display);
  font-size: 13px;
  font-weight: 600;
}

.service-card h3 {
  font-size: 20px;
  line-height: 1.4;
  color: var(--ink);
  transition: color 0.2s ease;
}

.service-card h3:hover {
  color: var(--coral-deep);
}

.service-card__subtitle {
  min-height: 44px;
  margin: 7px 0 15px;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.7;
}

.service-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 14px;
  border-top: 1px solid rgba(227, 230, 221, 0.75);
}

.service-card .price strong {
  font-size: 24px;
}

.service-card .price del {
  display: none;
}

.quick-add {
  flex-shrink: 0;
  display: inline-grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border: none;
  border-radius: 12px;
  background: var(--pine);
  color: #fffaf1;
  transition: transform 0.2s ease, background 0.2s ease;
}

.quick-add:hover:not(:disabled) {
  background: var(--coral);
  transform: translateY(-2px) rotate(4deg);
}

.quick-add:disabled {
  opacity: 0.65;
  cursor: wait;
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (min-width: 700px) {
  .service-card .price del {
    display: inline;
  }
}
</style>
