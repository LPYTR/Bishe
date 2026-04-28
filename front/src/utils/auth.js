/**
 * auth.js - JWT token 管理工具
 * accessToken: 有效期15分钟
 * refreshToken: 有效期7天
 */

const ACCESS_KEY = 'accessToken'
const REFRESH_KEY = 'refreshToken'
const EXPIRE_KEY = 'expireAt'
const ROLE_KEY = 'role'
const USERNAME_KEY = 'username'

const ACCESS_TTL = 15 * 60 * 1000       // 15分钟
const REFRESH_TTL = 7 * 24 * 60 * 60 * 1000  // 7天

// 生成 JWT 形态的客户端令牌字符串（三段式，Payload 可被 decodeJWTPayload 解析）
// 课题阶段第三段为非 HMAC 占位；上线后应由后端签发 HS256/RSA 签名令牌。
function buildClientJwtToken(payload) {
  const encode = (obj) => btoa(encodeURIComponent(JSON.stringify(obj)))
  const header = encode({ alg: 'HS256', typ: 'JWT' })
  const body = encode(payload)
  const sig = btoa('client_sig_' + Date.now())
  return `${header}.${body}.${sig}`
}

// 解码 JWT payload（与 buildClientJwtToken 对称）
function decodeJWTPayload(token) {
  const part = token.split('.')[1]
  return JSON.parse(decodeURIComponent(atob(part)))
}

/**
 * 登录后保存 token 信息
 * @param {string} role - 'admin' | 'guest'
 * @param {string} username
 */
export function saveAuth(role, username) {
  const now = Date.now()
  const expireAt = now + ACCESS_TTL
  const refreshExpireAt = now + REFRESH_TTL

  const accessToken = buildClientJwtToken({ role, username, exp: expireAt })
  const refreshToken = buildClientJwtToken({ role, username, exp: refreshExpireAt, type: 'refresh' })

  localStorage.setItem(ACCESS_KEY, accessToken)
  localStorage.setItem(REFRESH_KEY, refreshToken)
  localStorage.setItem(EXPIRE_KEY, String(expireAt))
  localStorage.setItem(ROLE_KEY, role)
  localStorage.setItem(USERNAME_KEY, username)
  // 兼容旧版 permission.js
  sessionStorage.setItem('isLoggedIn', 'true')
}

/**
 * 获取当前 accessToken（自动刷新）
 * @returns {string|null}
 */
export function getAccessToken() {
  const token = localStorage.getItem(ACCESS_KEY)
  if (!token) return null
  const expireAt = parseInt(localStorage.getItem(EXPIRE_KEY) || '0')
  if (Date.now() < expireAt) return token
  // access 过期，尝试用 refresh token 刷新
  return refreshAccessToken()
}

/**
 * 刷新 accessToken
 * @returns {string|null}
 */
export function refreshAccessToken() {
  const refreshToken = localStorage.getItem(REFRESH_KEY)
  if (!refreshToken) return null
  try {
    const payload = decodeJWTPayload(refreshToken)
    if (Date.now() > payload.exp) {
      // refresh 也过期，强制退出
      clearAuth()
      return null
    }
    const now = Date.now()
    const expireAt = now + ACCESS_TTL
    // 客户端签发新的 access（正式环境应由 refresh 接口换新 access）
    const newToken = buildClientJwtToken({ role: payload.role, username: payload.username, exp: expireAt })
    localStorage.setItem(ACCESS_KEY, newToken)
    localStorage.setItem(EXPIRE_KEY, String(expireAt))
    return newToken
  } catch {
    clearAuth()
    return null
  }
}

/**
 * 是否已登录（token 有效）
 */
export function isAuthenticated() {
  return getAccessToken() !== null
}

/**
 * 获取当前用户角色
 * @returns {'admin'|'guest'|null}
 */
export function getRole() {
  return localStorage.getItem(ROLE_KEY)
}

/**
 * 获取用户名
 */
export function getUsername() {
  return localStorage.getItem(USERNAME_KEY)
}

/**
 * 获取 token 过期时间戳
 */
export function getExpireAt() {
  return parseInt(localStorage.getItem(EXPIRE_KEY) || '0')
}

/**
 * 清除所有认证信息（登出）
 */
export function clearAuth() {
  localStorage.removeItem(ACCESS_KEY)
  localStorage.removeItem(REFRESH_KEY)
  localStorage.removeItem(EXPIRE_KEY)
  localStorage.removeItem(ROLE_KEY)
  localStorage.removeItem(USERNAME_KEY)
  sessionStorage.removeItem('isLoggedIn')
}
