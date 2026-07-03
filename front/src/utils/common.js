const DEFAULT_API_OFFSET = '+08:00'
const DEFAULT_TIME_ZONE = 'Asia/Shanghai'

function toDateParts(date, timeZone) {
  const formatter = new Intl.DateTimeFormat('zh-CN', {
    timeZone,
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  })

  return formatter.formatToParts(date).reduce((result, part) => {
    if (part.type !== 'literal') {
      result[part.type] = part.value
    }
    return result
  }, {})
}

function formatCalendarDate(date, timeZone) {
  const parts = toDateParts(date, timeZone)
  return `${parts.year}-${parts.month}-${parts.day}`
}

export function parseApiDate(dateString) {
  if (!dateString) return null

  const normalized = dateString.trim()
    .replace(/^(\d{4}-\d{2}-\d{2}) (\d{2}:\d{2}:\d{2})$/, '$1T$2')
    .replace(/^(\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2})$/, `$1${DEFAULT_API_OFFSET}`)

  const date = new Date(normalized)
  return Number.isNaN(date.getTime()) ? null : date
}

export function formatDate(dateString, timeZone) {
  const date = parseApiDate(dateString)
  if (!date) return ''
  const resolvedTimeZone = timeZone || DEFAULT_TIME_ZONE
  const now = new Date()
  const diff = now - date
  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (days > 7) {
    return formatCalendarDate(date, resolvedTimeZone)
  } else if (days > 0) {
    return `${days}天前`
  } else if (hours > 0) {
    return `${hours}小时前`
  } else if (minutes > 0) {
    return `${minutes}分钟前`
  } else {
    return '刚刚'
  }
}

export function formatFullDate(dateString, timeZone) {
  const date = parseApiDate(dateString)
  if (!date) return ''
  const resolvedTimeZone = timeZone || DEFAULT_TIME_ZONE

  const parts = toDateParts(date, resolvedTimeZone)
  return `${parts.year}-${parts.month}-${parts.day} ${parts.hour}:${parts.minute}`
}

export function buildDefaultAvatarUrl(seed = 'default', name = '用户') {
  return `/api/default-avatar?seed=${encodeURIComponent(seed)}&name=${encodeURIComponent(name)}`
}

export function getRandomNickname() {
  const adjectives = ['快乐', '勇敢', '聪明', '可爱', '热情', '冷静', '自信', '温柔']
  const nouns = ['小华', '小师', '小红', '小明', '小花', '小草', '小鸟', '小鱼']
  const adj = adjectives[Math.floor(Math.random() * adjectives.length)]
  const noun = nouns[Math.floor(Math.random() * nouns.length)]
  return adj + noun
}

export function debounce(fn, delay = 300) {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

export function throttle(fn, delay = 300) {
  let lastTime = 0
  return function (...args) {
    const now = Date.now()
    if (now - lastTime >= delay) {
      lastTime = now
      fn.apply(this, args)
    }
  }
}
