const MINUTE = 60 * 1000
const HOUR = 60 * MINUTE
const DAY = 24 * HOUR

export function formatDateTime(time, fallback = '--') {
  if (!time) {
    return fallback
  }

  const date = new Date(time)
  if (Number.isNaN(date.getTime())) {
    return fallback
  }

  return date.toLocaleString('zh-CN')
}

export function formatRelativeTime(time, options = {}) {
  const { fallback = '', sameDay = 'relative' } = options

  if (!time) {
    return fallback
  }

  const date = new Date(time)
  if (Number.isNaN(date.getTime())) {
    return fallback
  }

  const diff = Date.now() - date.getTime()
  const days = Math.floor(diff / DAY)

  if (days === 0) {
    if (sameDay === 'time') {
      return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    }

    const hours = Math.floor(diff / HOUR)
    if (hours === 0) {
      const minutes = Math.floor(diff / MINUTE)
      return minutes <= 1 ? '刚刚' : `${minutes}分钟前`
    }
    return `${hours}小时前`
  }

  if (days === 1) {
    return '昨天'
  }

  if (days < 7) {
    return `${days}天前`
  }

  return date.toLocaleDateString('zh-CN')
}
