/**
 * 与后端 PasswordSecurityVO 保持一致：长度至少 8 位，同时包含大写字母、小写字母、数字和特殊字符才是强密码。
 */
export function evaluatePasswordSecurity(password) {
  const value = password || ''
  const suggestions = []
  if (value.length < 8) suggestions.push('长度至少 8 位')
  if (!/[A-Z]/.test(value)) suggestions.push('包含大写字母')
  if (!/[a-z]/.test(value)) suggestions.push('包含小写字母')
  if (!/\d/.test(value)) suggestions.push('包含数字')
  if (!/[^A-Za-z0-9\s]/.test(value)) suggestions.push('包含特殊字符')
  return {
    weak: suggestions.length > 0,
    suggestions,
  }
}
