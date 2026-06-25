<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const menuItems = [
  { path: '/admin/statistics', name: 'statistics', label: '数据统计', icon: '📊' },
  { path: '/admin/sites', name: 'sites', label: '站点管理', icon: '📍' },
  { path: '/admin/personnel', name: 'personnel', label: '人员管理', icon: '👥' },
]

const pageTitle = computed(() => route.meta.title || '后台管理')

function isActive(path) {
  return route.path === path
}

function goHome() {
  router.push('/')
}
</script>

<template>
  <div class="admin">
    <aside class="sidebar">
      <div class="sidebar-header">
        <button class="logo-btn" type="button" @click="goHome" title="返回数据大屏">
          💧 水库服务平台
        </button>
      </div>

      <nav class="menu">
        <router-link
          v-for="item in menuItems"
          :key="item.name"
          :to="item.path"
          class="menu-item"
          :class="{ active: isActive(item.path) }"
        >
          <span class="menu-icon">{{ item.icon }}</span>
          <span class="menu-label">{{ item.label }}</span>
        </router-link>
      </nav>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <h2 class="page-title">{{ pageTitle }}</h2>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.admin {
  display: flex;
  min-height: 100svh;
  background: #f0f4f8;
}

.sidebar {
  width: 240px;
  flex-shrink: 0;
  background: linear-gradient(180deg, #0c4a6e 0%, #075985 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.logo-btn {
  background: none;
  border: none;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  padding: 0;
  letter-spacing: 1px;
  transition: opacity 0.2s;
}

.logo-btn:hover {
  opacity: 0.85;
}

.menu {
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.75);
  text-decoration: none;
  font-size: 15px;
  transition: background 0.2s, color 0.2s;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.menu-item.active {
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  font-weight: 600;
}

.menu-icon {
  font-size: 18px;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  background: #fff;
  border-bottom: 1px solid #e2e8f0;
  padding: 20px 32px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.page-title {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #0f172a;
}

.content {
  flex: 1;
  padding: 32px;
  overflow: auto;
}

@media (max-width: 768px) {
  .admin {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
  }

  .menu {
    flex-direction: row;
    overflow-x: auto;
    padding: 12px;
  }

  .menu-item {
    white-space: nowrap;
  }

  .content {
    padding: 20px 16px;
  }
}
</style>
