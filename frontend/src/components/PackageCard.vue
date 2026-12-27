<template>
  <article class="package-card">
    <router-link :to="`/packages/${pack.id}`" class="package-card__art" :aria-label="`查看${pack.name}`">
      <ArtPanel :cover-key="pack.coverKey" label="省心组合" />
      <span class="period-tag"><CalendarDays :size="13" /> {{ pack.period }}</span>
    </router-link>
    <div class="package-card__body">
      <div class="package-card__top">
        <span class="pill pill-gold">{{ pack.tags.split(',')[0] }}</span>
        <span class="sold">已售 {{ pack.sales }} 套</span>
      </div>
      <h3>{{ pack.name }}</h3>
      <p class="package-card__subtitle line-clamp-2">{{ pack.subtitle }}</p>
      <ul class="package-card__list">
        <li v-for="item in highlights" :key="item">
          <span class="check"><Check :size="11" :stroke-width="3" /></span>
          {{ item }}
        </li>
      </ul>
      <div class="package-card__foot">
        <div class="price">
          <span class="yen">¥</span>
          <strong>{{ numberText(pack.price) }}</strong>
          <del>¥{{ numberText(pack.originalPrice) }}</del>
        </div>
        <router-link :to="`/packages/${pack.id}`" class="btn btn-dark btn-sm">
          查看套餐 <ArrowUpRight :size="14" />
        </router-link>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowUpRight, CalendarDays, Check } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import type { CarePackage } from '@/types'
import { numberText, splitText } from '@/utils/format'

const props = defineProps<{ pack: CarePackage }>()
const highlights = computed(() => splitText(props.pack.highlights).slice(0, 3))
</script>

<style scoped>
.package-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  border: 1px solid rgba(227, 230, 221, 0.82);
  border-radius: 24px;
  background: var(--paper);
  box-shadow: 0 8px 28px rgba(8, 30, 25, 0.06);
  transition: transform 0.3s cubic-bezier(0.2, 0.7, 0.2, 1), box-shadow 0.3s ease;
}

.package-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-md);
}

.package-card__art {
  position: relative;
  display: block;
  height: 170px;
  overflow: hidden;
}

.period-tag {
  position: absolute;
  right: 14px;
  top: 14px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(255, 253, 248, 0.85);
  color: var(--ink-2);
  font-size: 11px;
  font-weight: 600;
  backdrop-filter: blur(6px);
}

.package-card__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 18px 20px 20px;
}

.package-card__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.sold {
  color: var(--faint);
  font-size: 11px;
}

.package-card h3 {
  font-size: 22px;
  line-height: 1.4;
  color: var(--ink);
}

.package-card__subtitle {
  min-height: 42px;
  margin: 6px 0 12px;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.65;
}

.package-card__list {
  display: grid;
  gap: 7px;
  margin-bottom: 16px;
}

.package-card__list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.6;
}

.check {
  display: inline-grid;
  place-items: center;
  width: 17px;
  height: 17px;
  flex-shrink: 0;
  margin-top: 1px;
  border-radius: 50%;
  background: var(--mint);
  color: var(--pine);
}

.package-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 14px;
  border-top: 1px solid rgba(227, 230, 221, 0.8);
}

.package-card .price strong {
  font-size: 25px;
}

.package-card .price del {
  display: block;
  margin-left: 2px;
  font-size: 11px;
}

.btn-dark {
  background: var(--pine);
  color: #fffaf1;
}

.btn-dark:hover {
  background: var(--coral-deep);
}
</style>
