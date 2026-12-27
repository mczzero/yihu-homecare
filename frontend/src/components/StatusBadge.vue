<template>
  <span class="status-badge" :class="`tone-${meta.tone}`">{{ meta.label }}</span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { assignmentStatusMeta, orderStatusMeta } from '@/utils/format'

const props = defineProps<{
  status: string
  orderType?: string
  kind?: 'order' | 'assignment'
}>()

const meta = computed(() =>
  props.kind === 'assignment' ? assignmentStatusMeta(props.status) : orderStatusMeta(props.status, props.orderType || 'SERVICE'),
)
</script>
