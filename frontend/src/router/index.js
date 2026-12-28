import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import MainLayout from '@/layout/MainLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/venues',
    children: [
      { path: 'venues', name: 'VenueList', component: () => import('@/views/VenueList.vue'), meta: { public: true, title: '场地浏览' } },
      { path: 'my-reservations', name: 'MyReservations', component: () => import('@/views/MyReservations.vue'), meta: { title: '我的预约' } },
      { path: 'approvals', name: 'Approval', component: () => import('@/views/Approval.vue'), meta: { title: '预约审批', perms: ['reservation:view:all'] } },
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '统计概览', perms: ['stats:view'] } },
      { path: 'venues-manage', name: 'VenueManage', component: () => import('@/views/VenueManage.vue'), meta: { title: '场地管理', perms: ['venue:manage', 'venue_category:manage'] } },
      { path: 'users', name: 'UserManage', component: () => import('@/views/UserManage.vue'), meta: { title: '用户管理', perms: ['user:list'] } },
      { path: 'roles', name: 'RoleManage', component: () => import('@/views/RoleManage.vue'), meta: { title: '角色权限', perms: ['role:list'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/venues' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：游客可访问的页面直接放行；其余页面要求登录，并在首次进入或刷新时
// 调用 /api/auth/me 拉取最新权限后再做页面级权限判断
router.beforeEach(async (to) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '校园场地预约管理系统'
  const store = useUserStore()
  if (to.meta.public) {
    if (to.path === '/login' && store.token) {
      return '/venues'
    }
    if (to.meta.title !== '登录' && store.token && !store.permissions.length) {
      try {
        await store.fetchMe()
      } catch (e) {
        store.clear()
      }
    }
    return true
  }
  if (!store.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (!store.permissions.length) {
    try {
      await store.fetchMe()
    } catch (e) {
      store.clear()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }
  const need = to.meta.perms
  if (need && need.length && !store.hasAny(need)) {
    ElMessage.error('无访问权限')
    return '/venues'
  }
  return true
})

export default router
