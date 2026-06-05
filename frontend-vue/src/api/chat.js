import axios from 'axios'

const api = axios.create({
  baseURL: '/api/kg',
  timeout: 60000, // 1分钟超时（LLM响应可能较慢）
  headers: {
    'Content-Type': 'application/json'
  }
})

/**
 * 发送聊天消息
 * @param {string} message - 用户输入的问题
 * @returns {Promise<{reply: string, success: boolean, source: string}>}
 */
export function sendMessage(message) {
  return api.post('/chat', { question: message })
    .then(res => res.data)
}

/**
 * 健康检查
 */
export function healthCheck() {
  return api.get('/health')
    .then(res => res.data)
}
