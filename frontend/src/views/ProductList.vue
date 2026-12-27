<template>
  <div class="page store-page">
    <section class="page-hero store-hero">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link><span class="sep">/</span><span>健康商城</span>
        </div>
        <span class="eyebrow">HOME HEALTH STORE</span>
        <h1>居家康护好物，少一点临时慌张</h1>
        <p>康复辅具、监测设备、护理耗材与营养膳食，精选经得起日常使用的居家康护物件。</p>
      </div>
    </section>

    <div class="container">
      <div class="filter-panel">
        <div class="category-chips">
          <button type="button" class="chip" :class="{ active: !filters.categoryId }" @click="selectCategory(undefined)">全部好物</button>
          <button
            v-for="category in categories"
            :key="category.id"
            type="button"
            class="chip"
            :class="{ active: filters.categoryId === category.id }"
            @click="selectCategory(category.id)"
          >
            {{ category.name }}
          </button>
        </div>
        <div class="filter-row">
          <form class="search-box" role="search" @submit.prevent="applyAndLoad()">
            <Search :size="17" />
            <input v-model.trim="filters.keyword" type="search" placeholder="搜索血压计、护理垫、轮椅…" aria-label="搜索商品" />
            <button type="submit" class="text-link">搜索</button>
          </form>
          <div class="sort-box">
            <SlidersHorizontal :size="15" />
            <select v-model="filters.sort" aria-label="排序方式" @change="applyAndLoad()">
              <option value="popular">销量优先</option>
              <option value="priceAsc">价格从低到高</option>
              <option value="priceDesc">价格从高到低</option>
            </select>
          </div>
        </div>
      </div>

      <div class="store-assurance">
        <span><BadgeCheck :size="16" /> 平台严选好物</span>
        <span><Box :size="16" /> 库存实时同步</span>
        <span><RotateCcw :size="16" /> 未发货或符合规则可申请退款</span>
        <span><Headphones :size="16" /> 康护顾问协助选购</span>
      </div>

      <div class="result-bar">
        <p>共找到 <strong>{{ result.total }}</strong> 件居家好物</p>
        <span class="result-tip">下单后由平台安排发货或配送安装</span>
      </div>

      <div v-if="loading" class="product-grid">
        <div v-for="n in 8" :key="n" class="skeleton product-skeleton"></div>
      </div>
      <div v-else-if="result.records.length > 0" class="product-grid">
        <ProductCard v-for="product in result.records" :key="product.id" :product="product" />
      </div>
      <EmptyState v-else title="没有找到匹配的好物" description="试试其他分类或关键词，或者浏览全部居家康护好物。">
        <template #action>
          <button type="button" class="btn btn-primary btn-sm" @click="clearFilters">查看全部好物</button>
        </template>
      </EmptyState>

      <div v-if="result.total > filters.size" class="pagination-wrap">
        <el-pagination
          v-model:current-page="filters.page"
          :page-size="filters.size"
          :total="result.total"
          layout="prev, pager, next"
          background
          hide-on-single-page
          @current-change="goPage"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { BadgeCheck, Box, Headphones, RotateCcw, Search, SlidersHorizontal } from 'lucide-vue-next'
import ProductCard from '@/components/ProductCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Category, PageResult, Product } from '@/types'

const route = useRoute()
const router = useRouter()
const categories = ref<Category[]>([])
const loading = ref(true)
const result = ref<PageResult<Product>>({ records: [], total: 0, page: 1, size: 12 })
const filters = reactive({
  categoryId: undefined as number | undefined,
  keyword: '',
  sort: 'popular',
  page: 1,
  size: 12,
})

function readQuery() {
  const cid = Number(route.query.categoryId)
  filters.categoryId = Number.isFinite(cid) && cid > 0 ? cid : undefined
  filters.keyword = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  filters.sort = typeof route.query.sort === 'string' ? route.query.sort : 'popular'
  filters.page = Math.max(1, Number(route.query.page) || 1)
}

function queryFromFilters() {
  const query: Record<string, string> = {}
  if (filters.categoryId) query.categoryId = String(filters.categoryId)
  if (filters.keyword) query.keyword = filters.keyword
  if (filters.sort && filters.sort !== 'popular') query.sort = filters.sort
  if (filters.page > 1) query.page = String(filters.page)
  return query
}

async function load() {
  loading.value = true
  try {
    result.value = await api.get<PageResult<Product>>('/catalog/products', {
      categoryId: filters.categoryId,
      keyword: filters.keyword || undefined,
      sort: filters.sort,
      page: filters.page,
      size: filters.size,
    })
  } finally {
    loading.value = false
  }
}

function applyAndLoad(resetPage = true) {
  if (resetPage) filters.page = 1
  router.push({ path: '/store', query: queryFromFilters() })
}

function selectCategory(id?: number) {
  filters.categoryId = id
  applyAndLoad()
}

function clearFilters() {
  filters.categoryId = undefined
  filters.keyword = ''
  filters.sort = 'popular'
  router.push('/store')
}

function goPage() {
  router.push({ path: '/store', query: queryFromFilters() })
}

watch(
  () => route.query,
  () => {
    readQuery()
    load()
  },
  { immediate: true },
)

onMounted(async () => {
  categories.value = await api.get<Category[]>('/catalog/categories', { type: 'product' })
})
</script>

<style scoped>
.store-hero {
  background:
    radial-gradient(circle at 85% 20%, rgba(235, 220, 201, 0.76), transparent 33%),
    linear-gradient(135deg, #f2eee4 0%, #f8f5ed 55%, #f1f5ef 100%);
}

.filter-panel {
  padding: 22px 24px 20px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.category-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--line);
}

.chip {
  padding: 8px 16px;
  border: 1px solid transparent;
  border-radius: 999px;
  background: rgba(23, 64, 57, 0.045);
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s ease, color 0.2s ease, border-color 0.2s ease;
}

.chip:hover {
  color: var(--pine);
  background: var(--mint);
}

.chip.active {
  border-color: var(--pine);
  background: var(--pine);
  color: #fffaf1;
  font-weight: 600;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding-top: 17px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 260px;
  max-width: 560px;
  height: 42px;
  padding: 0 13px;
  border: 1px solid var(--line);
  border-radius: 11px;
  background: #fffefb;
  color: var(--muted);
}

.search-box:focus-within {
  border-color: var(--pine);
}

.search-box input {
  flex: 1;
  min-width: 0;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  color: var(--ink);
  font-size: 13px;
}

.search-box .text-link {
  font-size: 13px;
}

.sort-box {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 42px;
  padding: 0 10px 0 12px;
  border: 1px solid var(--line);
  border-radius: 11px;
  color: var(--muted);
  background: #fffefb;
}

.sort-box select {
  border: none;
  outline: none;
  background: transparent;
  color: var(--ink-2);
  font-size: 13px;
  cursor: pointer;
}

.store-assurance {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 10px 26px;
  padding: 18px 12px 0;
  color: var(--muted);
  font-size: 12px;
}

.store-assurance span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.store-assurance svg {
  color: var(--pine-soft);
}

.result-bar {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 8px 18px;
  padding: 20px 3px 17px;
  color: var(--muted);
  font-size: 13px;
}

.result-bar strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 19px;
  font-weight: 600;
}

.result-tip {
  color: var(--faint);
  font-size: 12px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.product-skeleton {
  height: 342px;
  border-radius: 20px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 34px 0 0;
}

@media (max-width: 960px) {
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 760px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}

@media (max-width: 600px) {
  .filter-panel {
    padding: 16px 14px;
  }

  .chip {
    padding: 7px 12px;
    font-size: 12px;
  }

  .search-box {
    min-width: 100%;
  }

  .sort-box {
    width: 100%;
  }

  .sort-box select {
    flex: 1;
  }

  .store-assurance {
    justify-content: flex-start;
    padding: 16px 2px 0;
    gap: 7px 15px;
    font-size: 11px;
  }

  .product-skeleton {
    height: 255px;
  }
}
</style>
