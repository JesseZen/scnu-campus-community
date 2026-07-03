import assert from 'node:assert/strict'
import test from 'node:test'

import { createNotificationsState } from '../src/stores/notifications.js'

test('notifications store refreshes unread count and resets on logout', async () => {
  let count = 3
  const api = {
    getUnreadNotificationCount: async () => ({ data: { count } })
  }

  const store = createNotificationsState(api)
  await store.refreshUnreadCount()
  assert.equal(store.unreadCount.value, 3)

  count = 0
  store.resetUnreadCount()
  assert.equal(store.unreadCount.value, 0)
})

test('notifications store tolerates missing unread count payload', async () => {
  const store = createNotificationsState({
    getUnreadNotificationCount: async () => ({ data: null })
  })

  await store.refreshUnreadCount()
  assert.equal(store.unreadCount.value, 0)
})
