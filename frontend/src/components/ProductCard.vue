<template>
  <article class="product-card">
    <router-link :to="`/store/${product.id}`" class="product-card__art" :aria-label="`查看${product.name}`">
      <ArtPanel :cover-key="product.coverKey" :label="product.isFeatured ? '颐护严选' : ''" />
      <span v-if="product.stock <= 0" class="sold-mask">暂时售罄</span>
    </router-link>
    <div class="product-card__body">
      <div class="product-card__meta">
        <span>{{ product.categoryName }}</span>
        <span v-if="product.stock > 0 && product.stock <= 10" class="low-stock">仅剩 {{ product.stock }} 件</span>
        <span v-else-if="product.stock > 10">已售 {{ product.sales }}</span>
      </div>
      <router-link :to="`/store/${product.id}`">
        <h3>{{ product.name }}</h3>
      </router-link>
      <p class="line-clamp-2">{{ product.subtitle }}</p>
      <div class="product-card__foot">
        <div class="price">
          <span class="yen">¥</span>
          <strong>{{ numberText(product.price) }}</strong>
          <del v-if="product.originalPrice > product.price">¥{{ numberText(product.originalPrice) }}</del>
        </div>
        <button type="button" class="quick-add" :disabled="adding || product.stock <= 0" aria-label="加入购物车" title="加入购物车" @click="add">
          <LoaderCircle v-if="adding" :size="17" class="spin" />
          <ShoppingBag v-else :size="17" />
        </button>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { LoaderCircle, ShoppingBag } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import type { Product } from '@/types'
import { numberText } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const props = defineProps<{ product: Product }>()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const adding = ref(false)

async function add() {
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可将好物加入购物车')
    router.push({ path: '/login', query: { redirect: `/store/${props.product.id}` } })
    return
  }
  if (adding.value) return
  adding.value = true
  try {
    await cartStore.add('PRODUCT', props.product.id)
  } finally {
    adding.value = false
  }
}
</script>

<style scoped>
.product-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: var(--paper);
  border: 1px solid rgba(218, 224, 215, 0.85);
  border-radius: 20px;
  transition: transform 0.3s cubic-bezier(0.2, 0.7, 0.2, 1), box-shadow 0.3s ease;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--shadow-md);
}

.product-card__art {
  position: relative;
  display: block;
  height: 158px;
  overflow: hidden;
}

.product-card__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 15px 17px 17px;
}

.product-card__meta {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 7px;
  color: var(--faint);
  font-size: 11px;
  line-height: 1.5;
}

.low-stock {
  color: var(--coral-deep);
  font-weight: 600;
}

.product-card h3 {
  color: var(--ink);
  font-size: 18px;
  line-height: 1.45;
  transition: color 0.2s ease;
}

.product-card h3:hover {
  color: var(--coral-deep);
}

.product-card p {
  min-height: 40px;
  margin: 6px 0 12px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.65;
}

.product-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid rgba(227, 230, 221, 0.72);
}

.product-card .price strong {
  font-size: 22px;
}

.product-card .price del {
  font-size: 11px;
}

.quick-add {
  flex-shrink: 0;
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border: 1px solid rgba(23, 64, 57, 0.16);
  border-radius: 10px;
  background: var(--paper);
  color: var(--pine);
  transition: background 0.2s ease, color 0.2s ease, transform 0.2s ease;
}

.quick-add:hover:not(:disabled) {
  background: var(--pine);
  color: #fffaf1;
  transform: translateY(-1px);
}

.quick-add:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.sold-mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgba(28, 41, 37, 0.38);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 19px;
  letter-spacing: 0.08em;
  backdrop-filter: blur(2px);
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
