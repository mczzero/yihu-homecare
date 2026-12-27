<template>
  <div class="empty-state">
    <div class="empty-state__icon">
      <component :is="icon || PackageOpen" :size="30" :stroke-width="1.5" />
    </div>
    <h3>{{ title }}</h3>
    <p v-if="description">{{ description }}</p>
    <slot name="action">
      <router-link v-if="actionText && actionTo" :to="actionTo" class="btn btn-primary btn-sm">
        {{ actionText }}
        <ArrowRight :size="14" />
      </router-link>
    </slot>
  </div>
</template>

<script setup lang="ts">
import type { Component } from 'vue'
import { ArrowRight, PackageOpen } from 'lucide-vue-next'

defineProps<{
  title: string
  description?: string
  actionText?: string
  actionTo?: string
  icon?: Component
}>()
</script>
