<template>
  <router-view />
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const userStore = useUserStore()
const cartStore = useCartStore()

onMounted(async () => {
  if (userStore.token) {
    try {
      await userStore.fetchMe()
      await cartStore.load()
    } catch {
      // 登录失效由接口层统一处理，这里保持页面可访问
    }
  }
})
</script>
