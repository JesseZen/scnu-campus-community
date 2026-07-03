import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

export function createNotificationsState(api) {
  const unreadCountRef = ref(0)

  const unreadCount = computed(() => unreadCountRef.value)

  async function refreshUnreadCount() {
    const fetchUnreadCount = api?.getUnreadNotificationCount
      || (await import('../api/notifications.js')).getUnreadNotificationCount
    const res = await fetchUnreadCount()
    unreadCountRef.value = Number(res?.data?.count ?? 0)
  }

  function setUnreadCount(count) {
    unreadCountRef.value = Number(count ?? 0)
  }

  function resetUnreadCount() {
    unreadCountRef.value = 0
  }

  return {
    unreadCount,
    refreshUnreadCount,
    setUnreadCount,
    resetUnreadCount
  }
}

export const useNotificationsStore = defineStore('notifications', () => createNotificationsState())
