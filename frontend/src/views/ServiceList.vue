<template>
  <div class="page service-list-page">
    <section class="page-hero">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link><span class="sep">/</span><span>康护服务</span>
        </div>
        <span class="eyebrow">CARE SERVICES</span>
        <h1>找到适合您家的照护</h1>
        <p>持证护士、康复治疗师、母婴护理师、养老护理员与专业家政师，按需上门，把专业带到家里。</p>
      </div>
    </section>

    <div class="container">
      <div class="filter-panel">
        <div class="category-chips" role="tablist" aria-label="服务分类">
          <button type="button" class="chip" :class="{ active: !filters.categoryId }" @click="selectCategory(undefined)">全部服务</button>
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
          <form class="search-box" role="search" @submit.prevent="submitSearch">
            <Search :size="17" />
            <input v-model.trim="filters.keyword" type="search" placeholder="搜索服务名称、标签，如：术后、月嫂、陪诊" aria-label="搜索服务" />
            <button type="submit" class="text-link">搜索</button>
          </form>
          <div class="sort-box">
            <SlidersHorizontal :size="15" />
            <select v-model="filters.sort" aria-label="排序方式" @change="applyAndLoad(true)">
              <option value="popular">综合排序</option>
              <option value="rating">评分优先</option>
              <option value="priceAsc">价格从低到高</option>
              <option value="priceDesc">价格从高到低</option>
            </select>
          </div>
        </div>
      </div>

      <div class="result-bar">
        <p>共找到 <strong>{{ result.total }}</strong> 项服务<span v-if="filters.keyword">，关键词「{{ filters.keyword }}」</span></p>
        <span class="result-tip"><BadgeCheck :size="15" /> 所有服务者经平台资质审核</span>
      </div>

      <div v-if="loading" class="service-grid">
        <div v-for="n in 6" :key="n" class="skeleton service-skeleton"></div>
      </div>
      <div v-else-if="result.records.length > 0" class="service-grid">
        <ServiceCard v-for="service in result.records" :key="service.id" :service="service" />
      </div>
      <EmptyState v-else title="暂时没有匹配的服务" description="换一个关键词或分类看看，也可以直接浏览全部康护服务。">
        <template #action>
          <button type="button" class="btn btn-primary btn-sm" @click="clearFilters">查看全部服务</button>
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
import { BadgeCheck, Search, SlidersHorizontal } from 'lucide-vue-next'
import ServiceCard from '@/components/ServiceCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Category, PageResult, ServiceItem } from '@/types'

const route = useRoute()
const router = useRouter()
const categories = ref<Category[]>([])
const loading = ref(true)
const result = ref<PageResult<ServiceItem>>({ records: [], total: 0, page: 1, size: 12 })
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
    result.value = await api.get<PageResult<ServiceItem>>('/catalog/services', {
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
  router.push({ path: '/services', query: queryFromFilters() })
}

function selectCategory(id?: number) {
  filters.categoryId = id
  applyAndLoad(true)
}

function submitSearch() {
  applyAndLoad(true)
}

function clearFilters() {
  filters.categoryId = undefined
  filters.keyword = ''
  filters.sort = 'popular'
  router.push('/services')
}

function goPage() {
  router.push({ path: '/services', query: queryFromFilters() })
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
  categories.value = await api.get<Category[]>('/catalog/categories', { type: 'service' })
})
</script>

<style scoped>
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
  align-items: center;
  justify-content: space-between;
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

.result-bar {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 8px 18px;
  padding: 22px 3px 17px;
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
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--pine-soft);
  font-size: 12px;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.service-skeleton {
  height: 390px;
  border-radius: 22px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 34px 0 0;
}

@media (max-width: 900px) {
  .service-grid {
    grid-template-columns: repeat(2, 1fr);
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

  .service-grid {
    grid-template-columns: 1fr;
  }
}
</style>
