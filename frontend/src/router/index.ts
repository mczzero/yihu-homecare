import { createRouter, createWebHistory } from 'vue-router'
import type { Role } from '@/types'
import { useUserStore } from '@/stores/user'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    requiresAuth?: boolean
    role?: Role
  }
}

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(to, _from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, behavior: 'smooth' }
    return { top: 0 }
  },
  routes: [
    {
      path: '/',
      component: () => import('@/layouts/PublicLayout.vue'),
      children: [
        { path: '', name: 'home', component: () => import('@/views/Home.vue'), meta: { title: '首页' } },
        { path: 'services', name: 'services', component: () => import('@/views/ServiceList.vue'), meta: { title: '康护服务' } },
        { path: 'services/:id', name: 'service-detail', component: () => import('@/views/ServiceDetail.vue'), meta: { title: '服务详情' } },
        { path: 'packages', name: 'packages', component: () => import('@/views/PackageList.vue'), meta: { title: '康护套餐' } },
        { path: 'packages/:id', name: 'package-detail', component: () => import('@/views/PackageDetail.vue'), meta: { title: '套餐详情' } },
        { path: 'store', name: 'store', component: () => import('@/views/ProductList.vue'), meta: { title: '健康商城' } },
        { path: 'store/:id', name: 'product-detail', component: () => import('@/views/ProductDetail.vue'), meta: { title: '商品详情' } },
        { path: 'caregivers', name: 'caregivers', component: () => import('@/views/Caregivers.vue'), meta: { title: '康护团队' } },
        { path: 'cart', name: 'cart', component: () => import('@/views/Cart.vue'), meta: { title: '预约清单', requiresAuth: true } },
        { path: 'checkout', name: 'checkout', component: () => import('@/views/Checkout.vue'), meta: { title: '确认订单', requiresAuth: true } },
        { path: 'orders', name: 'orders', component: () => import('@/views/OrderList.vue'), meta: { title: '我的订单', requiresAuth: true } },
        { path: 'orders/:id', name: 'order-detail', component: () => import('@/views/OrderDetail.vue'), meta: { title: '订单详情', requiresAuth: true } },
        {
          path: 'account',
          component: () => import('@/layouts/AccountLayout.vue'),
          meta: { requiresAuth: true },
          children: [
            { path: '', redirect: '/account/profile' },
            { path: 'profile', name: 'account-profile', component: () => import('@/views/account/Profile.vue'), meta: { title: '个人资料', requiresAuth: true } },
            { path: 'addresses', name: 'account-addresses', component: () => import('@/views/account/Addresses.vue'), meta: { title: '服务地址', requiresAuth: true } },
            { path: 'family', name: 'account-family', component: () => import('@/views/account/Family.vue'), meta: { title: '家庭健康档案', requiresAuth: true } },
            { path: 'favorites', name: 'account-favorites', component: () => import('@/views/account/Favorites.vue'), meta: { title: '我的收藏', requiresAuth: true } },
          ],
        },
        { path: 'login', name: 'login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
        { path: 'register', name: 'register', component: () => import('@/views/Register.vue'), meta: { title: '注册' } },
      ],
    },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAuth: true, role: 'ADMIN' },
      children: [
        { path: '', name: 'admin-dashboard', component: () => import('@/views/admin/AdminDashboard.vue'), meta: { title: '经营总览', requiresAuth: true, role: 'ADMIN' } },
        { path: 'orders', name: 'admin-orders', component: () => import('@/views/admin/AdminOrders.vue'), meta: { title: '订单管理', requiresAuth: true, role: 'ADMIN' } },
        { path: 'orders/:id', name: 'admin-order-detail', component: () => import('@/views/admin/AdminOrderDetail.vue'), meta: { title: '订单详情', requiresAuth: true, role: 'ADMIN' } },
        { path: 'services', name: 'admin-services', component: () => import('@/views/admin/AdminServices.vue'), meta: { title: '服务管理', requiresAuth: true, role: 'ADMIN' } },
        { path: 'products', name: 'admin-products', component: () => import('@/views/admin/AdminProducts.vue'), meta: { title: '商品管理', requiresAuth: true, role: 'ADMIN' } },
        { path: 'caregivers', name: 'admin-caregivers', component: () => import('@/views/admin/AdminCaregivers.vue'), meta: { title: '服务者管理', requiresAuth: true, role: 'ADMIN' } },
        { path: 'users', name: 'admin-users', component: () => import('@/views/admin/AdminUsers.vue'), meta: { title: '用户管理', requiresAuth: true, role: 'ADMIN' } },
        { path: 'reviews', name: 'admin-reviews', component: () => import('@/views/admin/AdminReviews.vue'), meta: { title: '评价管理', requiresAuth: true, role: 'ADMIN' } },
      ],
    },
    { path: '/staff', name: 'staff', component: () => import('@/views/staff/StaffWorkspace.vue'), meta: { title: '服务者工作台', requiresAuth: true, role: 'STAFF' } },
    { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/views/NotFound.vue'), meta: { title: '页面未找到' } },
  ],
})

router.beforeEach(async (to) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.role) {
    if (!userStore.user && userStore.token) {
      try {
        await userStore.fetchMe()
      } catch {
        userStore.logout()
        return { path: '/login', query: { redirect: to.fullPath } }
      }
    }
    if (userStore.user?.role !== to.meta.role) {
      if (userStore.user?.role === 'ADMIN') return { path: '/admin' }
      if (userStore.user?.role === 'STAFF') return { path: '/staff' }
      return { path: '/' }
    }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title}｜颐护到家` : '颐护到家｜医疗家政一体化服务平台'
})

export default router
