<template>
  <header class="header">
    <div class="header-content">
      <div class="header-left">
        <router-link to="/home" class="logo">
          <img src="@/assets/images/logo.svg" alt="logo" class="logo-img" />
          <span class="logo-text">华师校园交流互助平台</span>
        </router-link>
      </div>
      <nav class="header-nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
        >
          {{ item.name }}
        </router-link>
      </nav>
      <div class="header-right">
        <router-link to="/notifications" class="notification-btn">
          <span class="notification-icon">🔔</span>
          <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
        </router-link>
        <router-link to="/profile" class="user-avatar">
          <img :src="userAvatar" alt="avatar" />
        </router-link>
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { logout as logoutApi } from '@/api'
import { useNotificationsStore } from '@/stores/notifications'
import { useUserStore } from '@/stores/user'
import { buildDefaultAvatarUrl } from '@/utils/common'
import { setupNotificationAutoRefresh } from '@/utils/notificationAutoRefresh'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notificationsStore = useNotificationsStore()
let stopNotificationRefresh = null

const navItems = [
  { path: '/home', name: '首页' },
  { path: '/competition', name: '比赛专区' },
  { path: '/qa', name: '学科答疑' },
  { path: '/social', name: '交友活动' },
  { path: '/profile', name: '个人中心' }
]

const isActive = (path) => {
  return route.path === path || route.path.startsWith(path + '/')
}

const userAvatar = computed(() => {
  return userStore.userInfo?.avatar
    || buildDefaultAvatarUrl(
      userStore.userInfo?.studentId || userStore.userInfo?.id || 'default',
      userStore.userInfo?.name || '用户'
    )
})

const unreadCount = computed(() => {
  return notificationsStore.unreadCount
})

const refreshUnreadCount = async () => {
  if (!userStore.isLoggedIn) {
    notificationsStore.resetUnreadCount()
    return
  }

  try {
    await notificationsStore.refreshUnreadCount()
  } catch (error) {
    console.error('Refresh unread count error:', error)
  }
}

const handleLogout = async () => {
  try {
    await logoutApi()
  } catch (error) {
    console.error('Logout request error:', error)
  } finally {
    userStore.logout()
    notificationsStore.resetUnreadCount()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}

watch(() => route.fullPath, () => {
  refreshUnreadCount()
})

onMounted(() => {
  refreshUnreadCount()
  stopNotificationRefresh = setupNotificationAutoRefresh({
    onRefresh: refreshUnreadCount
  })
})

onUnmounted(() => {
  stopNotificationRefresh?.()
  stopNotificationRefresh = null
})
</script>

<style lang="scss" scoped>
.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  min-height: var(--app-header-height);
  background: linear-gradient(135deg, #E63946 0%, #C8102E 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  min-height: 60px;
}

.header-left {
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    color: white;
    font-weight: 600;
    font-size: 16px;
    transition: opacity 0.3s;

    &:hover {
      opacity: 0.9;
    }

    .logo-img {
      width: 36px;
      height: 36px;
    }

    .logo-text {
      white-space: nowrap;
    }
  }
}

.header-nav {
  display: flex;
  gap: 8px;
  flex: 1;
  justify-content: center;
  min-width: 0;

  .nav-item {
    padding: 8px 16px;
    color: rgba(255, 255, 255, 0.85);
    font-size: 15px;
    border-radius: 4px;
    transition: all 0.3s;
    position: relative;

    &:hover {
      color: white;
      background: rgba(255, 255, 255, 0.1);
    }

    &.active {
      color: white;
      font-weight: 500;

      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 60%;
        height: 2px;
        background: white;
        border-radius: 1px;
      }
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-shrink: 0;

  .notification-btn {
    position: relative;
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.15);
    transition: background 0.3s;

    &:hover {
      background: rgba(255, 255, 255, 0.25);
    }

    .notification-icon {
      font-size: 18px;
    }

    .notification-badge {
      position: absolute;
      top: -4px;
      right: -4px;
      min-width: 18px;
      height: 18px;
      padding: 0 5px;
      background: #FFD700;
      color: #333;
      font-size: 11px;
      font-weight: 600;
      border-radius: 9px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }

  .user-avatar {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    overflow: hidden;
    border: 2px solid rgba(255, 255, 255, 0.3);
    transition: border-color 0.3s;

    &:hover {
      border-color: white;
    }

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .logout-btn {
    height: 36px;
    padding: 0 14px;
    border-radius: 18px;
    background: rgba(255, 255, 255, 0.16);
    color: white;
    font-size: 13px;
    transition: background 0.3s;

    &:hover {
      background: rgba(255, 255, 255, 0.28);
    }
  }
}

@media (max-width: 768px) {
  .header-content {
    min-height: auto;
    padding: 10px 16px 12px;
    display: grid;
    grid-template-columns: minmax(0, 1fr) auto;
    grid-template-areas:
      "brand actions"
      "nav nav";
    row-gap: 10px;
    align-items: center;
  }

  .header-left {
    grid-area: brand;
    min-width: 0;

    .logo {
      gap: 8px;
    }

    .logo .logo-img {
      width: 28px;
      height: 28px;
      flex-shrink: 0;
    }

    .logo .logo-text {
      font-size: 14px;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }

  .header-nav {
    grid-area: nav;
    justify-content: flex-start;
    overflow-x: auto;
    gap: 6px;
    padding-bottom: 2px;
    scrollbar-width: none;

    &::-webkit-scrollbar {
      display: none;
    }

    .nav-item {
      flex: 0 0 auto;
      padding: 6px 10px;
      font-size: 13px;
      white-space: nowrap;
    }
  }

  .header-right {
    grid-area: actions;
    gap: 10px;

    .logout-btn {
      display: none;
    }

    .notification-btn,
    .user-avatar {
      width: 32px;
      height: 32px;
    }
  }
}
</style>
