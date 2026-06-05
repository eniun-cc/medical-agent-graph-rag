<template>
  <div class="chat-container">
    <!-- 侧边栏 -->
    <el-drawer
      v-model="drawerVisible"
      title="历史对话"
      direction="ltr"
      size="300px"
    >
      <el-empty v-if="historyList.length === 0" description="暂无历史对话" />
      <div v-else>
        <el-card
          v-for="(item, index) in historyList"
          :key="index"
          shadow="hover"
          class="history-item"
          @click="loadHistory(item)"
        >
          <div class="history-title">{{ item.title }}</div>
          <div class="history-time">{{ item.time }}</div>
        </el-card>
      </div>
    </el-drawer>

    <!-- 主聊天区域 -->
    <div class="chat-main">
      <!-- 顶部导航 -->
      <header class="chat-header">
        <el-button text @click="drawerVisible = true">
          <el-icon><Menu /></el-icon>
        </el-button>
        <h1 class="chat-title">医疗知识图谱问答</h1>
        <el-button
          text
          @click="clearMessages"
          :disabled="messages.length === 0"
          title="清空对话"
        >
          <el-icon><Delete /></el-icon>
        </el-button>
      </header>

      <!-- 消息列表 -->
      <div class="message-list" ref="messageListRef">
        <!-- 空状态 -->
        <div v-if="messages.length === 0" class="empty-state">
          <el-icon class="empty-icon" :size="48"><ChatLineRound /></el-icon>
          <h2>医疗知识图谱问答系统</h2>
          <p class="empty-tip">
            输入疾病、症状、药品、食物等问题<br/>
            系统将从医学知识图谱中为您查询解答
          </p>
          <div class="quick-questions">
            <el-tag
              v-for="(q, i) in quickQuestions"
              :key="i"
              class="quick-tag"
              @click="sendQuickQuestion(q)"
              effect="plain"
            >
              {{ q }}
            </el-tag>
          </div>
        </div>

        <!-- 消息气泡 -->
        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message-wrapper', msg.role === 'user' ? 'user-message' : 'assistant-message']"
        >
          <div class="message-avatar">
            <el-avatar :size="36" v-if="msg.role === 'user'">
              <el-icon><User /></el-icon>
            </el-avatar>
            <el-avatar :size="36" v-else style="background: var(--el-color-primary)">
              <el-icon><Monitor /></el-icon>
            </el-avatar>
          </div>
          <div class="message-content-wrapper">
            <div class="message-role">{{ msg.role === 'user' ? '你' : '医疗助手' }}</div>
            <div class="message-bubble" v-if="msg.content">
              <div v-if="msg.source === 'graph'" class="source-tag">
                <el-tag size="small" type="success">知识图谱</el-tag>
              </div>
              <div v-else-if="msg.source === 'llm'" class="source-tag">
                <el-tag size="small" type="warning">AI 回答</el-tag>
              </div>
              <div class="message-text" v-html="renderMarkdown(msg.content)"></div>
            </div>
            <div v-if="msg.loading" class="message-loading">
              <el-icon class="is-loading"><Loading /></el-icon> 正在查询...
            </div>
          </div>
        </div>

        <!-- 滚动锚点 -->
        <div ref="scrollAnchor"></div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area">
        <div class="input-wrapper">
          <el-input
            v-model="inputText"
            type="textarea"
            :rows="2"
            placeholder="请输入您的问题，例如：感冒有哪些症状？"
            @keydown.enter.prevent="handleSend"
            :disabled="isLoading"
            resize="none"
            class="chat-input"
          />
          <el-button
            type="primary"
            :icon="Promotion"
            :loading="isLoading"
            :disabled="!inputText.trim()"
            @click="handleSend"
            class="send-btn"
            circle
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { sendMessage } from '../api/chat.js'
import { Menu, Delete, User, Monitor, ChatLineRound, Loading, Promotion } from '@element-plus/icons-vue'

// 状态
const messages = ref([])
const inputText = ref('')
const isLoading = ref(false)
const messageListRef = ref(null)
const scrollAnchor = ref(null)
const drawerVisible = ref(false)
const historyList = ref([])

// 快捷问题
const quickQuestions = [
  '感冒有哪些症状？',
  '感冒应该吃什么药？',
  '发烧的病因是什么？',
  '如何预防高血压？'
]

// 发送消息
async function handleSend() {
  const text = inputText.value.trim()
  if (!text || isLoading.value) return

  inputText.value = ''
  messages.value.push({
    role: 'user',
    content: text,
    source: null,
    loading: false
  })

  // 添加加载状态
  const loadingIndex = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: '',
    source: null,
    loading: true
  })

  isLoading.value = true
  scrollToBottom()

  try {
    const res = await sendMessage(text)
    messages.value[loadingIndex] = {
      role: 'assistant',
      content: res.answer || '未获取到回答',
      source: res.source || 'unknown',
      loading: false
    }
  } catch (err) {
    messages.value[loadingIndex] = {
      role: 'assistant',
      content: '抱歉，请求失败，请检查后端服务是否正常运行。',
      source: 'error',
      loading: false
    }
  } finally {
    isLoading.value = false
    scrollToBottom()
  }
}

// 快捷提问
function sendQuickQuestion(q) {
  inputText.value = q
  handleSend()
}

// 渲染 Markdown（简易版——换行处理）
function renderMarkdown(text) {
  if (!text) return ''
  return text
    .replace(/\n/g, '<br>')
    .replace(/(\d+)\. /g, '<br>$1. ')
}

// 清空对话
function clearMessages() {
  messages.value = []
  inputText.value = ''
}

// 加载历史（占位）
function loadHistory(item) {
  drawerVisible.value = false
  // 当前为简化版本，历史功能留待扩展
}

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    if (scrollAnchor.value) {
      scrollAnchor.value.scrollIntoView({ behavior: 'smooth' })
    }
  })
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style scoped>
.chat-container {
  display: flex;
  height: 100vh;
  background: #f5f7fa;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100vh;
  max-width: 900px;
  margin: 0 auto;
  width: 100%;
}

/* 顶部 */
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  flex-shrink: 0;
}

.chat-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 消息列表 */
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 12px;
  color: #909399;
}

.empty-icon {
  color: var(--el-color-primary);
}

.empty-tip {
  text-align: center;
  color: #909399;
  font-size: 14px;
  line-height: 1.6;
}

.quick-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
  margin-top: 16px;
}

.quick-tag {
  cursor: pointer;
  font-size: 13px;
  padding: 4px 12px;
}

/* 消息气泡 */
.message-wrapper {
  display: flex;
  gap: 12px;
  max-width: 80%;
}

.user-message {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.assistant-message {
  align-self: flex-start;
}

.message-content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-role {
  font-size: 12px;
  color: #909399;
  padding: 0 4px;
}

.user-message .message-role {
  text-align: right;
}

.message-bubble {
  background: #fff;
  border-radius: 12px;
  padding: 12px 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  line-height: 1.6;
  font-size: 14px;
}

.user-message .message-bubble {
  background: var(--el-color-primary-light-9);
}

.source-tag {
  margin-bottom: 6px;
}

.message-text {
  word-break: break-word;
}

.message-loading {
  padding: 12px 16px;
  color: #909399;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 输入区域 */
.input-area {
  padding: 16px 20px 24px;
  flex-shrink: 0;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 10px 16px;
  font-size: 14px;
}

.send-btn {
  margin-bottom: 2px;
}

/* 侧边栏历史项 */
.history-item {
  margin-bottom: 8px;
  cursor: pointer;
}

.history-title {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
