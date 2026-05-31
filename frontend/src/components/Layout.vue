<template>
  <div class="layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="logo">SaaS 权限系统</div>
      <ul class="menu-list">
        <li
          v-for="item in menuTree"
          :key="item.id"
          class="menu-item"
          :class="{ active: isActive(item) }"
        >
          <!-- 目录 -->
          <div v-if="item.type === 'M'" class="menu-folder" @click="toggleExpand(item.id)">
            <span class="icon">{{ item.icon || '📁' }}</span>
            <span class="label">{{ item.menuName }}</span>
            <span class="arrow">{{ expanded[item.id] ? '▼' : '▶' }}</span>
          </div>
          <!-- 菜单项 -->
          <router-link
            v-else-if="item.type === 'C'"
            :to="item.path"
            class="menu-link"
          >
            <span class="icon">{{ item.icon || '📄' }}</span>
            <span class="label">{{ item.menuName }}</span>
          </router-link>
          <!-- 子菜单 -->
          <ul v-if="item.children && item.children.length && expanded[item.id]" class="sub-menu">
            <li v-for="child in item.children" :key="child.id" class="menu-item"
              :class="{ active: isActive(child) }">
              <router-link
                v-if="child.type === 'C'"
                :to="child.path"
                class="menu-link sub"
              >
                {{ child.menuName }}
              </router-link>
            </li>
          </ul>
        </li>
      </ul>
    </aside>

    <!-- 主内容 -->
    <main class="main">
      <header class="topbar">
        <span class="breadcrumb">当前位置：{{ currentTitle }}</span>
        <div class="user-info">
          <span>{{ username }}</span>
          <button class="btn-logout" @click="logout">退出</button>
        </div>
      </header>
      <div class="content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getUserMenus } from '../api/index.js'
import { setUserPerms } from '../directives/permission.js'

const router = useRouter()
const route = useRoute()

const menuTree = ref([])
const expanded = reactive({})

// JWT 解码
function decodeJWT(token) {
  try {
    return JSON.parse(atob(token.split('.')[1]))
  } catch {
    return {}
  }
}

const token = localStorage.getItem('token') || ''
const payload = decodeJWT(token)
const username = ref(payload.sub || '')

const currentTitle = ref('')

function isActive(item) {
  if (item.path && route.path.startsWith(item.path)) {
    currentTitle.value = item.menuName
    return true
  }
  return false
}

function toggleExpand(id) {
  expanded[id] = !expanded[id]
}

function logout() {
  localStorage.clear()
  router.push('/login')
}

onMounted(async () => {
  try {
    const res = await getUserMenus()
    menuTree.value = res.data || []

    // 收集所有权限标识
    const perms = []
    function collectPerms(nodes) {
      nodes.forEach(n => {
        if (n.perms) perms.push(n.perms)
        if (n.children) collectPerms(n.children)
      })
    }
    collectPerms(menuTree.value)
    setUserPerms(perms)

    // 默认展开所有目录
    menuTree.value.forEach(item => {
      if (item.type === 'M') expanded[item.id] = true
    })
  } catch (e) {
    if (e.message?.includes('403')) {
      logout()
    }
  }
})
</script>
