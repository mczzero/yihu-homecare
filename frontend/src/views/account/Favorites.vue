<template>
  <div class="account-panel">
    <div class="account-panel__head">
      <span class="eyebrow">MY FAVORITES</span>
      <h2>我的收藏</h2>
      <p>把喜欢的服务、套餐和好物先放在这里，需要的时候再回来看看。</p>
    </div>

    <div v-if="loading" class="favorite-grid">
      <div v-for="n in 3" :key="n" class="skeleton" style="height: 310px; border-radius: 19px"></div>
    </div>
    <EmptyState v-else-if="views.length === 0" title="还没有收藏" description="在服务、套餐或商品详情页点击心形按钮，就能把它们收藏到这里。">
      <template #action>
        <router-link to="/services" class="btn btn-primary btn-sm">去逛逛康护服务</router-link>
      </template>
    </EmptyState>
    <div v-else class="favorite-grid">
      <article v-for="item in views" :key="`${item.type}-${item.id}`" class="favorite-card">
        <router-link :to="linkOf(item)" class="favorite-card__art">
          <ArtPanel :cover-key="item.coverKey" :label="itemTypeLabel(item.type)" />
        </router-link>
        <div class="favorite-card__body">
          <div class="favorite-card__meta">
            <span class="pill pill-soft">{{ itemTypeLabel(item.type) }}</span>
            <button type="button" class="remove-fav" aria-label="取消收藏" title="取消收藏" @click="removeFavorite(item)"><Heart :size="16" fill="currentColor" /></button>
          </div>
          <router-link :to="linkOf(item)"><h3>{{ item.name }}</h3></router-link>
          <p class="line-clamp-2">{{ item.subtitle }}</p>
          <div class="favorite-card__foot">
            <div class="price"><span class="yen">¥</span><strong>{{ numberText(item.price) }}</strong><small>/{{ item.unit }}</small></div>
            <router-link :to="linkOf(item)" class="btn btn-soft btn-sm">查看详情</router-link>
          </div>
        </div>
      </article>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Heart } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { CarePackage, Favorite, ItemType, PackageDetail, Product, ServiceItem } from '@/types'
import { itemTypeLabel, numberText } from '@/utils/format'

interface FavoriteView {
  favoriteId: number
  type: ItemType
  id: number
  name: string
  subtitle: string
  coverKey: string
  price: number
  unit: string
}

const loading = ref(true)
const views = ref<FavoriteView[]>([])

function linkOf(item: FavoriteView) {
  if (item.type === 'SERVICE') return `/services/${item.id}`
  if (item.type === 'PRODUCT') return `/store/${item.id}`
  return `/packages/${item.id}`
}

async function load() {
  loading.value = true
  try {
    const favorites = await api.get<Favorite[]>('/auth/favorites')
    const list: FavoriteView[] = []
    for (const favorite of favorites) {
      try {
        if (favorite.targetType === 'SERVICE') {
          const data = await api.get<ServiceItem>(`/catalog/services/${favorite.targetId}`)
          list.push({ favoriteId: favorite.id, type: 'SERVICE', id: data.id, name: data.name, subtitle: data.subtitle, coverKey: data.coverKey, price: Number(data.price), unit: data.unit })
        } else if (favorite.targetType === 'PRODUCT') {
          const data = await api.get<Product>(`/catalog/products/${favorite.targetId}`)
          list.push({ favoriteId: favorite.id, type: 'PRODUCT', id: data.id, name: data.name, subtitle: data.subtitle, coverKey: data.coverKey, price: Number(data.price), unit: data.unit })
        } else {
          const data = await api.get<PackageDetail>(`/catalog/packages/${favorite.targetId}`)
          const info: CarePackage = data.packageInfo
          list.push({ favoriteId: favorite.id, type: 'PACKAGE', id: info.id, name: info.name, subtitle: info.subtitle, coverKey: info.coverKey, price: Number(info.price), unit: info.unit })
        }
      } catch {
        // 已下架或已删除的收藏项目不展示
      }
    }
    views.value = list
  } catch {
    views.value = []
  } finally {
    loading.value = false
  }
}

async function removeFavorite(item: FavoriteView) {
  await api.post('/auth/favorites/toggle', { targetType: item.type, targetId: item.id })
  views.value = views.value.filter((v) => !(v.type === item.type && v.id === item.id))
  ElMessage.success('已取消收藏')
}

onMounted(load)
</script>

<style scoped>
.account-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.account-panel__head h2 {
  margin: 8px 0 6px;
  font-size: 28px;
}

.account-panel__head p {
  color: var(--muted);
  font-size: 13px;
  line-height: 1.7;
}

.favorite-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 15px;
}

.favorite-card {
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 19px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.favorite-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}

.favorite-card__art {
  display: block;
  height: 142px;
  overflow: hidden;
}

.favorite-card__body {
  padding: 15px 17px 16px;
}

.favorite-card__meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 7px;
}

.favorite-card__meta .pill {
  padding: 2px 8px;
  font-size: 10px;
}

.remove-fav {
  display: inline-grid;
  place-items: center;
  width: 29px;
  height: 29px;
  border: none;
  border-radius: 50%;
  background: var(--coral-soft);
  color: var(--coral-deep);
  transition: background 0.2s ease;
}

.remove-fav:hover {
  background: #f2d6cb;
}

.favorite-card h3 {
  font-size: 19px;
  line-height: 1.45;
  transition: color 0.2s ease;
}

.favorite-card h3:hover {
  color: var(--coral-deep);
}

.favorite-card__body > p {
  min-height: 38px;
  margin: 5px 0 10px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.65;
}

.favorite-card__foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  padding-top: 11px;
  border-top: 1px solid var(--line);
}

.favorite-card__foot .price strong {
  font-size: 22px;
}

@media (max-width: 680px) {
  .favorite-grid {
    grid-template-columns: 1fr;
  }
}
</style>
