<template>
  <div class="section-heading" :class="{ center, light }">
    <div class="section-heading__text">
      <span v-if="eyebrow" class="eyebrow" :class="{ center, light }">{{ eyebrow }}</span>
      <h2>{{ title }}</h2>
      <p v-if="description">{{ description }}</p>
    </div>
    <div v-if="$slots.action || actionText" class="section-heading__action">
      <slot name="action">
        <router-link v-if="actionTo" :to="actionTo" class="more-link">
          {{ actionText }}
          <ArrowRight :size="15" />
        </router-link>
      </slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ArrowRight } from 'lucide-vue-next'

withDefaults(
  defineProps<{
    eyebrow?: string
    title: string
    description?: string
    center?: boolean
    light?: boolean
    actionText?: string
    actionTo?: string
  }>(),
  { center: false, light: false },
)
</script>

<style scoped>
.section-heading__text {
  min-width: 0;
}

.section-heading__action {
  flex-shrink: 0;
}

.section-heading.light h2,
.section-heading.light p {
  color: #fbf7ee;
}

.section-heading.light p {
  opacity: 0.66;
}
</style>
