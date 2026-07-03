export function setupNotificationAutoRefresh({
  onRefresh,
  intervalMs = 30000,
  windowTarget = window,
  documentTarget = document,
  setIntervalFn = setInterval,
  clearIntervalFn = clearInterval
}) {
  if (typeof onRefresh !== 'function') {
    return () => {}
  }

  const handleFocus = () => {
    onRefresh()
  }

  const handleVisibilityChange = () => {
    if (documentTarget?.visibilityState === 'visible') {
      onRefresh()
    }
  }

  const intervalId = setIntervalFn(() => {
    onRefresh()
  }, intervalMs)

  windowTarget?.addEventListener?.('focus', handleFocus)
  documentTarget?.addEventListener?.('visibilitychange', handleVisibilityChange)

  return () => {
    clearIntervalFn(intervalId)
    windowTarget?.removeEventListener?.('focus', handleFocus)
    documentTarget?.removeEventListener?.('visibilitychange', handleVisibilityChange)
  }
}
