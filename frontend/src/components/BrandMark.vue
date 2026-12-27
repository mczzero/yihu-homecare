<template>
  <router-link :to="to" class="brand" :class="{ 'brand--light': light }" aria-label="颐护到家首页">
    <span class="brand__mark" aria-hidden="true">
      <svg viewBox="0 0 44 44" width="42" height="42">
        <rect width="44" height="44" rx="13" fill="currentColor" />
        <path d="M9.5 22.5 22 11l12.5 11.5" fill="none" stroke="#fffaf1" stroke-width="2.8" stroke-linecap="round" stroke-linejoin="round" />
        <rect x="19.6" y="20" width="4.8" height="15" rx="1.4" fill="#fffaf1" />
        <rect x="14.5" y="25.1" width="15" height="4.8" rx="1.4" fill="#dd7a5a" />
      </svg>
    </span>
    <span class="brand__text">
      <strong>颐护到家</strong>
      <small>YIHU HOME CARE</small>
    </span>
  </router-link>
</template>

<script setup lang="ts">
withDefaults(defineProps<{ light?: boolean; to?: string }>(), {
  light: false,
  to: '/',
})
</script>

<style scoped>
.brand {
  display: inline-flex;
  align-items: center;
  gap: 11px;
  color: var(--pine);
  flex-shrink: 0;
}

.brand__mark {
  display: inline-flex;
  color: var(--pine);
  filter: drop-shadow(0 5px 10px rgba(23, 64, 57, 0.16));
}

.brand__text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand__text strong {
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 0.08em;
  white-space: nowrap;
}

.brand__text small {
  margin-top: 4px;
  color: var(--muted);
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.17em;
}

.brand--light {
  color: #fffaf1;
}

.brand--light .brand__mark {
  color: #f6f0e5;
  filter: none;
}

.brand--light .brand__mark rect:first-child {
  fill: rgba(255, 250, 241, 0.13);
}

.brand--light .brand__text small {
  color: rgba(255, 250, 241, 0.55);
}
</style>
