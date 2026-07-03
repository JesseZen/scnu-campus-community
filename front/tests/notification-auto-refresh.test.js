import assert from 'node:assert/strict'
import test from 'node:test'

import { setupNotificationAutoRefresh } from '../src/utils/notificationAutoRefresh.js'

function createEventTarget() {
  const listeners = new Map()

  return {
    addEventListener(type, listener) {
      listeners.set(type, listener)
    },
    removeEventListener(type, listener) {
      if (listeners.get(type) === listener) {
        listeners.delete(type)
      }
    },
    dispatch(type) {
      listeners.get(type)?.()
    },
    hasListener(type) {
      return listeners.has(type)
    }
  }
}

test('notification auto refresh should react to focus, visible tab, and interval', () => {
  const windowTarget = createEventTarget()
  const documentTarget = createEventTarget()
  documentTarget.visibilityState = 'hidden'

  let refreshCount = 0
  let scheduledHandler = null
  let scheduledDelay = null
  let clearedIntervalId = null

  const cleanup = setupNotificationAutoRefresh({
    onRefresh: () => {
      refreshCount += 1
    },
    intervalMs: 15000,
    windowTarget,
    documentTarget,
    setIntervalFn: (handler, delay) => {
      scheduledHandler = handler
      scheduledDelay = delay
      return 42
    },
    clearIntervalFn: (intervalId) => {
      clearedIntervalId = intervalId
    }
  })

  assert.equal(scheduledDelay, 15000)
  assert.equal(refreshCount, 0)

  windowTarget.dispatch('focus')
  assert.equal(refreshCount, 1)

  documentTarget.dispatch('visibilitychange')
  assert.equal(refreshCount, 1)

  documentTarget.visibilityState = 'visible'
  documentTarget.dispatch('visibilitychange')
  assert.equal(refreshCount, 2)

  scheduledHandler()
  assert.equal(refreshCount, 3)

  cleanup()

  assert.equal(clearedIntervalId, 42)
  assert.equal(windowTarget.hasListener('focus'), false)
  assert.equal(documentTarget.hasListener('visibilitychange'), false)
})
