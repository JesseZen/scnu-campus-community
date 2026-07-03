<template>
  <div class="notifications-page">
    <div class="page-container">
      <div class="page-header">
        <h1 class="page-title">消息通知</h1>
        <button v-if="hasUnread" class="mark-all-btn" @click="markAllAsRead">全部已读</button>
      </div>

      <div v-if="loading && notifications.length === 0" class="loading-container">
        <el-icon class="is-loading" size="32"><Loading /></el-icon>
      </div>

      <div v-else-if="error && notifications.length === 0" class="error-container">
        <div class="error-icon">⚠️</div>
        <div class="error-text">{{ error }}</div>
        <button class="retry-btn" @click="loadNotifications">重试</button>
      </div>

      <div v-else-if="notifications.length === 0" class="empty-container">
        <div class="empty-icon">🔔</div>
        <div class="empty-text">暂无通知</div>
      </div>

      <div v-else class="notifications-list">
        <div
          v-for="item in notifications"
          :key="item.id"
          class="notification-item"
          :class="{ unread: !item.isRead }"
          @click="handleNotificationClick(item)"
        >
          <div class="notification-icon">
            {{ item.type === 'comment' ? '💬' : item.type === 'reply' ? '↩️' : '📢' }}
          </div>
          <div class="notification-content">
            <div class="notification-title">{{ item.title }}</div>
            <div class="notification-desc">{{ item.content }}</div>
            <div class="notification-time">{{ formatDate(item.createTime) }}</div>
          </div>
          <div v-if="!item.isRead" class="unread-dot"></div>
        </div>
      </div>

      <div v-if="loadingMore && notifications.length > 0" class="loading-more">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <div v-if="noMore && notifications.length > 0" class="no-more">
        <span>— 已经到底了 —</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { getNotifications, markNotificationAsRead, markAllNotificationsAsRead } from '@/api'
import { useNotificationsStore } from '@/stores/notifications'
import { formatDate, throttle } from '@/utils/common'
import { setupNotificationAutoRefresh } from '@/utils/notificationAutoRefresh'

const router = useRouter()
const notificationsStore = useNotificationsStore()

const notifications = ref([])
const loading = ref(false)
const error = ref('')
const loadingMore = ref(false)
const page = ref(1)
const pageSize = ref(10)
const noMore = ref(false)
let stopNotificationRefresh = null

const hasUnread = computed(() => notifications.value.some(item => !item.isRead))

const loadNotifications = async (reset = false) => {
  if (loading.value || loadingMore.value) {
    return
  }

  if (reset) {
    page.value = 1
    noMore.value = false
    loading.value = true
  } else {
    loadingMore.value = true
  }

  try {
    const res = await getNotifications({
      page: page.value,
      pageSize: pageSize.value
    })

    const newItems = Array.isArray(res?.data?.records) ? res.data.records : Array.isArray(res?.data) ? res.data : []

    if (reset) {
      notifications.value = newItems
    } else {
      notifications.value = [...notifications.value, ...newItems]
    }

    if (newItems.length < pageSize.value) {
      noMore.value = true
    } else {
      page.value++
    }
  } catch (err) {
    error.value = '加载失败，请重试'
    console.error('Load notifications error:', err)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const handleNotificationClick = async (item) => {
  if (!item.isRead) {
    try {
      await markNotificationAsRead(item.id)
      item.isRead = true
      notificationsStore.setUnreadCount(Math.max(0, notificationsStore.unreadCount - 1))
    } catch (err) {
      console.error('Mark as read error:', err)
    }
  }

  if (item.postId) {
    router.push(`/post/${item.postId}`)
  }
}

const markAllAsRead = async () => {
  try {
    await markAllNotificationsAsRead()
    notifications.value.forEach(item => {
      item.isRead = true
    })
    notificationsStore.setUnreadCount(0)
    ElMessage.success('已全部标记为已读')
  } catch (err) {
    console.error('Mark all as read error:', err)
  }
}

const handleScroll = throttle(() => {
  if (noMore.value || loadingMore.value) return

  const scrollTop = window.scrollY
  const windowHeight = window.innerHeight
  const docHeight = document.documentElement.scrollHeight

  if (scrollTop + windowHeight >= docHeight - 200) {
    loadNotifications()
  }
}, 200)

const refreshNotifications = async () => {
  await loadNotifications(true)
  await notificationsStore.refreshUnreadCount()
}

onMounted(() => {
  refreshNotifications().catch((error) => {
    console.error('Refresh notifications error:', error)
  })
  stopNotificationRefresh = setupNotificationAutoRefresh({
    onRefresh: () => {
      refreshNotifications().catch((error) => {
        console.error('Auto refresh notifications error:', error)
      })
    }
  })
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  stopNotificationRefresh?.()
  stopNotificationRefresh = null
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style lang="scss" scoped>
.notifications-page {
  min-height: calc(100vh - 120px);
  padding-top: var(--app-header-height);
  background: transparent;
}

.page-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #333;
  }

  .mark-all-btn {
    padding: 8px 16px;
    background: white;
    color: #C8102E;
    border: 1px solid #C8102E;
    border-radius: 20px;
    font-size: 14px;
    transition: all 0.3s;

    &:hover {
      background: #C8102E;
      color: white;
    }
  }
}

.notifications-list {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  border: 1px solid #E5E5E5;
  overflow: hidden;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  cursor: pointer;
  transition: background 0.3s;
  position: relative;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: #f8f8f8;
  }

  &.unread {
    background: rgba(200, 16, 46, 0.03);

    .notification-title {
      font-weight: 600;
    }
  }

  .notification-icon {
    width: 40px;
    height: 40px;
    background: #f5f5f5;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    flex-shrink: 0;
  }

  .notification-content {
    flex: 1;
    min-width: 0;

    .notification-title {
      font-size: 15px;
      color: #333;
      margin-bottom: 4px;
    }

    .notification-desc {
      font-size: 14px;
      color: #666;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .notification-time {
      font-size: 12px;
      color: #999;
    }
  }

  .unread-dot {
    width: 8px;
    height: 8px;
    background: #C8102E;
    border-radius: 50%;
    position: absolute;
    top: 24px;
    right: 20px;
  }
}

.loading-more, .no-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
