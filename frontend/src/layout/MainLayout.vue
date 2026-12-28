<template>
  <el-container class="layout">
    <el-aside width="200px" class="aside">
      <div class="logo">校园场地预约</div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#1f2d3d"
        text-color="#cfd8e3"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="m in visibleMenus" :key="m.path" :index="m.path">{{ m.title }}</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="crumb">{{ currentTitle }}</div>
        <div v-if="store.token" class="user">
          <span>{{ store.user?.realName || store.user?.username }}（{{ roleText }}）</span>
          <el-button link type="primary" @click="handleLogout">退出登录</el-button>
        </div>
        <div v-else>
          <el-button link type="primary" @click="router.push('/login')">登录 / 注册</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const menus = [
  { path: '/venues', title: '场地浏览', perms: [] },
  { path: '/my-reservations', title: '我的预约', perms: [] },
  { path: '/approvals', title: '预约审批', perms: ['reservation:view:all'] },
  { path: '/dashboard', title: '统计概览', perms: ['stats:view'] },
  { path: '/venues-manage', title: '场地管理', perms: ['venue:manage', 'venue_category:manage'] },
  { path: '/users', title: '用户管理', perms: ['user:list'] },
  { path: '/roles', title: '角色权限', perms: ['role:list'] }
]

const visibleMenus = computed(() => menus.filter((m) => !m.perms.length || store.hasAny(m.perms)))
const currentTitle = computed(() => (menus.find((m) => m.path === route.path) || {}).title || '')
const ROLE_TEXT = { SUPER_ADMIN: '超级管理员', VENUE_MANAGER: '场地管理员', USER: '普通用户' }
const roleText = computed(() => (store.roles || []).map((r) => ROLE_TEXT[r] || r).join('、'))

async function handleLogout() {
  await store.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>
