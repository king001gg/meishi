/**
 * 格式化日期
 */
export function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${min}`
}

/**
 * 难度映射
 */
export function difficultyLabel(level) {
  const map = { 1: '简单', 2: '中等', 3: '困难' }
  return map[level] || '未知'
}

export function difficultyType(level) {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

/**
 * 获取图片完整 URL
 */
export function getImageUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url
}
