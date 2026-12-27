import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import { api } from '@/api/http'
import type { CartView, ItemType } from '@/types'
import { useUserStore } from '@/stores/user'

export const useCartStore = defineStore('cart', () => {
  const cart = ref<CartView>({ items: [], totalQuantity: 0, totalAmount: 0 })
  const loading = ref(false)
  const count = computed(() => cart.value.totalQuantity)

  function setCart(next: CartView) {
    cart.value = next
  }

  async function load() {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) {
      cart.value = { items: [], totalQuantity: 0, totalAmount: 0 }
      return
    }
    loading.value = true
    try {
      cart.value = await api.get<CartView>('/trade/cart')
    } finally {
      loading.value = false
    }
  }

  async function add(itemType: ItemType, itemId: number, quantity = 1) {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) {
      ElMessage.info('登录后即可预约服务或加购商品')
      return false
    }
    const data = await api.post<CartView>('/trade/cart', { itemType, itemId, quantity })
    cart.value = data
    ElMessage.success('已加入预约清单')
    return true
  }

  function reset() {
    cart.value = { items: [], totalQuantity: 0, totalAmount: 0 }
  }

  return { cart, loading, count, setCart, load, add, reset }
})
