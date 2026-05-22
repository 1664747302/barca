import axios from 'axios'
import { ElMessage } from 'element-plus'

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000
})

const healthRequest = axios.create({
  baseURL: API_BASE_URL,
  timeout: 3000
})

let lastErrorMessage = ''
let lastErrorTime = 0

function showError(message) {
  const now = Date.now()
  if (message === lastErrorMessage && now - lastErrorTime < 1500) return
  lastErrorMessage = message
  lastErrorTime = now
  ElMessage.error(message)
}

async function getNetworkErrorMessage(error) {
  const shouldCheckHealth = !error.response || error.response.status >= 500
  if (!shouldCheckHealth) {
    return error.response.data?.message || `接口请求失败：${error.response.status}`
  }

  try {
    const response = await healthRequest.get('/health')
    const database = response.data?.data?.database
    if (database === 'DOWN') {
      return '后端已启动，但数据库连接失败，请检查 MySQL 和数据库配置'
    }
    return '接口请求失败，请检查接口路径或后端日志'
  } catch (healthError) {
    return '后端服务未连接，请先启动后端并确认 /api/health 可访问'
  }
}

request.interceptors.response.use(
  response => {
    const result = response.data
    if (result && typeof result === 'object' && 'code' in result && result.code !== 200) {
      showError(result.message || '请求失败，请稍后重试')
      return Promise.reject(result)
    }
    return result
  },
  async error => {
    const message = await getNetworkErrorMessage(error)
    showError(message)
    return Promise.reject(error)
  }
)

export default request
