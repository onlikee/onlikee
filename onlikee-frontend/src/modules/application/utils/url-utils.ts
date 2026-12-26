// 对齐后端 UrlUtils.isUrl，直接检查原始输入，避免浏览器自动修正空格、域名或 IPv4。
function isWebsiteUrl(url: string) {
  if (/[\p{Cc}\p{Z}<>"{}`|\\^]|%(?![0-9a-fA-F]{2})/u.test(url)) {
    return false
  }

  // 方括号仅允许出现在查询参数或片段中。
  const [base] = url.split(/[?#]/, 1)
  if (base.includes('[') || base.includes(']') || url.indexOf('#') !== url.lastIndexOf('#')) {
    return false
  }

  const [authority] = base.replace(/^https?:\/\//i, '').split('/', 1)
  const match = /^([a-z0-9.-]+)(?::(\d*))?$/i.exec(authority)
  if (!match) return false

  const [, host, port] = match
  if (port && (Number(port) < 1 || Number(port) > 65535)) return false
  if (!host.includes('.') || host.length > 253) return false

  const labels = host.split('.')
  for (const label of labels) {
    if (!label || label.length > 63 || label.startsWith('-') || label.endsWith('-')) {
      return false
    }
  }

  const topLevelDomain = labels[labels.length - 1]
  if (/^[a-z]{2,}$/i.test(topLevelDomain)) return true

  return (
    labels.length === 4 && labels.every((label) => /^\d{1,3}$/.test(label) && Number(label) <= 255)
  )
}

export function getWebsiteUrlError(url: string) {
  if (!url.trim()) return '请输入网站地址。'
  return isWebsiteUrl(url) ? '' : '网站地址格式无效。'
}
