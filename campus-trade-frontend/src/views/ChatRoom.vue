<template>
  <div class="page-shell page-shell--compact">
    <div class="container page-container--narrow">
      <div class="chat-container list-card">
        <div class="chat-header">
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <span class="chat-title">{{ otherUser?.nickname || '聊天室' }}</span>
          <el-button text @click="showOrderDialog = true">
            <el-icon><Document /></el-icon>
            创建订单
          </el-button>
        </div>

        <div v-if="isAdmin" class="chat-debug">
          <div class="debug-row">
            <span class="debug-label">连接状态</span>
            <el-tag :type="wsConnected ? 'success' : 'warning'" size="small">
              {{ wsConnected ? 'WebSocket 已连接' : 'WebSocket 未连接' }}
            </el-tag>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近发送</span>
            <pre class="debug-value">{{ debugState.lastSent || '暂无' }}</pre>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近接收</span>
            <pre class="debug-value">{{ debugState.lastReceived || '暂无' }}</pre>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近拉取</span>
            <pre class="debug-value">{{ debugState.lastFetch || '暂无' }}</pre>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近回执</span>
            <pre class="debug-value">{{ debugState.lastAck || '暂无' }}</pre>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近服务端调试事件</span>
            <pre class="debug-value">{{ debugState.lastServerDebug || '暂无' }}</pre>
          </div>
          <div class="debug-row" v-if="debugState.serverDebugHistory">
            <span class="debug-label">服务端调试历史</span>
            <pre class="debug-value">{{ debugState.serverDebugHistory }}</pre>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近 STOMP 调试</span>
            <pre class="debug-value">{{ debugState.lastStompTrace || '暂无' }}</pre>
          </div>
          <div class="debug-row" v-if="debugState.stompTraceHistory">
            <span class="debug-label">STOMP 调试历史</span>
            <pre class="debug-value">{{ debugState.stompTraceHistory }}</pre>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近错误</span>
            <pre class="debug-value debug-value--error">{{ debugState.lastError || '暂无' }}</pre>
          </div>
          <div class="debug-row" v-if="debugState.errorHistory">
            <span class="debug-label">错误历史</span>
            <pre class="debug-value debug-value--error">{{ debugState.errorHistory }}</pre>
          </div>
          <div class="debug-row">
            <span class="debug-label">最近 WebSocket 事件</span>
            <pre class="debug-value">{{ debugState.lastWsEvent || '暂无' }}</pre>
          </div>
        </div>

        <div ref="messageContainer" class="message-list">
          <div
            v-for="message in messages"
            :key="message.id"
            class="message-item"
            :class="{ 'message-self': message.senderId === currentUserId }"
          >
            <el-avatar :size="36" :src="message.sender?.avatar">
              {{ message.sender?.nickname?.charAt(0) }}
            </el-avatar>
            <div class="message-content">
              <div class="message-text">{{ message.content }}</div>
              <div class="message-time">{{ formatTime(message.createTime) }}</div>
            </div>
          </div>
        </div>

        <div class="message-input">
          <el-input
            v-model="inputMessage"
            placeholder="输入消息..."
            @keyup.enter="handleSendMessage"
          >
            <template #append>
              <el-button :loading="sending" @click="handleSendMessage">发送</el-button>
            </template>
          </el-input>
        </div>
      </div>

      <el-dialog v-model="showOrderDialog" title="创建订单" width="500px">
        <el-form :model="orderForm" label-width="100px">
          <el-form-item label="成交价格">
            <el-input-number v-model="orderForm.price" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item v-if="resolvedSourcePath" label="来源链接">
            <el-link type="primary" @click="router.push(resolvedSourcePath)">
              {{ resolvedSourcePath }}
            </el-link>
          </el-form-item>
          <el-form-item label="交易地点">
            <el-input v-model="orderForm.tradeLocation" placeholder="请输入交易地点" />
          </el-form-item>
          <el-form-item label="约定时间">
            <el-date-picker
              v-model="orderForm.tradeTime"
              type="datetime"
              placeholder="选择日期时间"
              style="width: 100%"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showOrderDialog = false">取消</el-button>
          <el-button type="primary" @click="handleCreateOrder">创建</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore, getStoredToken } from '@/store/user'
import { getMessages, markAsRead, createOrder, sendMessage as sendMessageByHttp } from '@/api/chat'
import { getProductDetail } from '@/api/product'
import { ElMessage } from 'element-plus'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'
import { formatRelativeTime } from '@/utils/time'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const messageContainer = ref()
const messages = ref([])
const inputMessage = ref('')
const otherUser = ref(null)
const showOrderDialog = ref(false)
const sending = ref(false)
const wsConnected = ref(false)
const stompClient = ref(null)
let pollTimer = null
let lastReceivedKey = ''

const currentUserId = computed(() => userStore.userInfo?.id)
const isAdmin = computed(() => userStore.userInfo?.role === 'ADMIN')
const productId = computed(() => route.query.productId ? Number(route.query.productId) : null)
const requestId = computed(() => route.query.requestId ? Number(route.query.requestId) : null)
const resolvedSourcePath = computed(() => {
  const sourcePath = typeof route.query.sourcePath === 'string' ? route.query.sourcePath.trim() : ''
  if (sourcePath) {
    return sourcePath
  }
  if (productId.value) {
    return `/product/${productId.value}`
  }
  if (requestId.value) {
    return `/request/${requestId.value}`
  }
  return ''
})

const orderForm = reactive({
  price: null,
  tradeLocation: '',
  tradeTime: null
})

const debugState = reactive({
  lastSent: '',
  lastReceived: '',
  lastFetch: '',
  lastAck: '',
  lastServerDebug: '',
  serverDebugHistory: '',
  lastStompTrace: '',
  stompTraceHistory: '',
  lastError: '',
  errorHistory: '',
  lastWsEvent: ''
})

const appendDebugError = (source, error) => {
  const message = `${new Date().toLocaleTimeString('zh-CN')} [${source}] ${error}`
  debugState.lastError = message
  debugState.errorHistory = debugState.errorHistory
    ? `${message}\n\n${debugState.errorHistory}`
    : message
}

const appendServerDebug = (payload) => {
  const message = formatPayload(payload)
  debugState.lastServerDebug = message
  debugState.serverDebugHistory = debugState.serverDebugHistory
    ? `${message}\n\n${debugState.serverDebugHistory}`
    : message
}

const appendStompTrace = (entry) => {
  const message = `${new Date().toLocaleTimeString('zh-CN')} ${entry}`
  debugState.lastStompTrace = message
  debugState.stompTraceHistory = debugState.stompTraceHistory
    ? `${message}\n\n${debugState.stompTraceHistory}`
    : message
}

const formatTime = (time) => formatRelativeTime(time, { sameDay: 'time' })

const formatPayload = (payload) => JSON.stringify(payload, null, 2)

const getMessageKey = (message) => {
  if (!message) return ''
  return `${message.id || 'no-id'}-${message.createTime || ''}-${message.senderId || ''}-${message.content || ''}`
}

const markLatestReceived = (message, source) => {
  const key = getMessageKey(message)
  if (!key || key === lastReceivedKey) return

  lastReceivedKey = key
  debugState.lastReceived = formatPayload({
    source,
    message
  })
}

const updateOtherUser = () => {
  if (messages.value.length === 0) {
    otherUser.value = null
    return
  }

  const firstOtherMessage = messages.value.find(message => message.senderId !== currentUserId.value)
  const referenceMessage = firstOtherMessage || messages.value[0]
  otherUser.value = referenceMessage?.sender || null
}

const scrollToBottom = () => {
  if (messageContainer.value) {
    messageContainer.value.scrollTop = messageContainer.value.scrollHeight
  }
}

const upsertMessage = async (message) => {
  const index = messages.value.findIndex(item => item.id === message.id)
  if (index >= 0) {
    messages.value[index] = message
  } else {
    messages.value.push(message)
  }

  updateOtherUser()
  await nextTick()
  scrollToBottom()
}

const fetchMessages = async (source = 'HTTP_FETCH') => {
  try {
    const res = await getMessages(route.params.roomId, { page: 1, size: 100 })
    if (res.code === 200) {
      const records = res.data.records.reverse()
      messages.value = records
      debugState.lastFetch = formatPayload({
        source,
        count: records.length,
        latestMessageId: records[records.length - 1]?.id || null
      })
      markLatestReceived(records[records.length - 1], source)
      updateOtherUser()
      await nextTick()
      scrollToBottom()
    }
  } catch (error) {
    console.error('获取消息失败', error)
    appendDebugError('FETCH_MESSAGES', error?.response?.data?.message || error?.message || '未知错误')
  }
}

const syncReadStatus = async (silent = false) => {
  try {
    await markAsRead(route.params.roomId)
  } catch (error) {
    console.error('标记消息已读失败', error?.response?.data || error)
    appendDebugError('MARK_AS_READ', error?.response?.data?.message || error?.message || '未知错误')
    if (!silent) {
      ElMessage.warning('消息已读同步失败，不影响继续聊天')
    }
  }
}

const sendByHttpFallback = async (content) => {
  const payload = {
    roomId: Number(route.params.roomId),
    type: 'TEXT',
    content,
    transport: 'HTTP_FALLBACK'
  }

  debugState.lastSent = formatPayload(payload)
  const res = await sendMessageByHttp(route.params.roomId, {
    content,
    type: 'TEXT'
  })

  if (res.code === 200) {
    await fetchMessages()
    await syncReadStatus(true)
  }
}

const connectWebSocket = () => {
  if (stompClient.value?.active) {
    stompClient.value.deactivate()
  }

  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }

  const token = getStoredToken()
  const wsEndpoint = '/ws'

  const client = new Client({
    webSocketFactory: () => new SockJS(wsEndpoint),
    connectHeaders: token ? { Authorization: `Bearer ${token}` } : {},
    reconnectDelay: 5000,
    debug: (message) => {
      appendStompTrace(message)
    },
    onUnhandledReceipt: (frame) => {
      appendStompTrace(`RECEIPT ${formatPayload(frame.headers)}`)
      debugState.lastAck = formatPayload({
        source: 'STOMP_RECEIPT',
        headers: frame.headers
      })
    },
    onConnect: () => {
      appendStompTrace('CONNECTED 回调触发')
      wsConnected.value = true
      debugState.lastError = ''
      debugState.lastWsEvent = formatPayload({
        event: 'CONNECTED',
        roomId: Number(route.params.roomId),
        endpoint: wsEndpoint,
        subscribeTopic: `/topic/room/${route.params.roomId}`,
        debugTopic: '/topic/ws-debug'
      })

      client.subscribe(`/topic/room/${route.params.roomId}`, async (frame) => {
        try {
          appendStompTrace(`MESSAGE /topic/room/${route.params.roomId} ${frame.body}`)
          debugState.lastWsEvent = formatPayload({
            event: 'SUBSCRIBE_MESSAGE',
            headers: frame.headers,
            body: frame.body
          })
          const message = JSON.parse(frame.body)
          markLatestReceived(message, 'WS_SUBSCRIBE')
          await upsertMessage(message)
          await syncReadStatus(true)
        } catch (error) {
          console.error('解析消息失败', error)
          appendDebugError('WS_SUBSCRIBE_PARSE', error?.message || '未知错误')
        }
      })

      client.subscribe('/user/queue/chat-acks', (frame) => {
        appendStompTrace(`MESSAGE /user/queue/chat-acks ${frame.body}`)
        debugState.lastWsEvent = formatPayload({
          event: 'USER_ACK',
          headers: frame.headers,
          body: frame.body
        })
        debugState.lastAck = frame.body
      })

      client.subscribe('/user/queue/ws-debug', (frame) => {
        appendStompTrace(`MESSAGE /user/queue/ws-debug ${frame.body}`)
        debugState.lastWsEvent = formatPayload({
          event: 'USER_SERVER_DEBUG',
          headers: frame.headers,
          body: frame.body
        })

        try {
          appendServerDebug(JSON.parse(frame.body))
        } catch {
          appendServerDebug({ raw: frame.body })
        }
      })

      client.subscribe('/topic/ws-debug', (frame) => {
        appendStompTrace(`MESSAGE /topic/ws-debug ${frame.body}`)
        debugState.lastWsEvent = formatPayload({
          event: 'TOPIC_SERVER_DEBUG',
          headers: frame.headers,
          body: frame.body
        })

        try {
          appendServerDebug(JSON.parse(frame.body))
        } catch {
          appendServerDebug({ raw: frame.body })
        }
      })

      client.subscribe('/user/queue/errors', (frame) => {
        appendStompTrace(`MESSAGE /user/queue/errors ${frame.body}`)
        debugState.lastWsEvent = formatPayload({
          event: 'USER_ERROR',
          headers: frame.headers,
          body: frame.body
        })
        appendDebugError('WS_USER_ERROR', frame.body)
      })
    },
    onStompError: (frame) => {
      appendStompTrace(`STOMP_ERROR ${frame.headers?.message || frame.body || '未知错误'}`)
      wsConnected.value = false
      debugState.lastWsEvent = formatPayload({
        event: 'STOMP_ERROR',
        headers: frame.headers,
        body: frame.body
      })
      appendDebugError('STOMP_ERROR', frame.headers?.message || frame.body || '未知错误')
      console.error('STOMP错误', frame)
    },
    onWebSocketError: (error) => {
      appendStompTrace(`WS_ERROR ${error?.message || '未知错误'}`)
      wsConnected.value = false
      debugState.lastWsEvent = formatPayload({
        event: 'WS_ERROR',
        endpoint: wsEndpoint,
        message: error?.message || '未知错误'
      })
      appendDebugError('WS_ERROR', error?.message || '未知错误')
      console.error('WebSocket错误', error)
    },
    onWebSocketClose: () => {
      appendStompTrace('WS_CLOSED 连接已关闭')
      wsConnected.value = false
      debugState.lastWsEvent = formatPayload({
        event: 'WS_CLOSED',
        endpoint: wsEndpoint
      })
      appendDebugError('WS_CLOSED', '连接已关闭')
    }
  })

  stompClient.value = client
  client.activate()

  pollTimer = window.setInterval(async () => {
    if (!wsConnected.value) return
    await fetchMessages('POLL_AFTER_WS')
  }, 1500)
}

const prefillProductPrice = async () => {
  if (!productId.value || orderForm.price !== null) {
    return
  }

  try {
    const res = await getProductDetail(productId.value)
    if (res.code === 200 && res.data?.price != null && orderForm.price === null) {
      orderForm.price = Number(res.data.price)
    }
  } catch (error) {
    console.error('获取商品默认价格失败', error)
  }
}

const handleSendMessage = async () => {
  const content = inputMessage.value.trim()
  if (!content || sending.value) return

  sending.value = true
  inputMessage.value = ''

  const payload = {
    destination: `/app/chat.send/${route.params.roomId}`,
    headers: {
      'content-type': 'application/json',
      receipt: `send-${Date.now()}`
    },
    body: {
      content,
      type: 'TEXT'
    }
  }

  try {
    debugState.lastSent = formatPayload(payload)
    debugState.lastWsEvent = formatPayload({
      event: 'PUBLISH',
      payload
    })

    if (!stompClient.value?.connected || !wsConnected.value) {
      await sendByHttpFallback(content)
      ElMessage.warning('WebSocket未连接，已自动改为HTTP发送')
      return
    }

    stompClient.value.publish({
      destination: payload.destination,
      headers: payload.headers,
      body: JSON.stringify(payload.body)
    })
  } catch (error) {
    console.error('发送失败', error)
    appendDebugError('SEND_MESSAGE', error?.response?.data?.message || error?.message || '未知错误')
    ElMessage.error('发送失败，请稍后重试')
    inputMessage.value = content
  } finally {
    sending.value = false
  }
}

const handleCreateOrder = async () => {
  if (!productId.value && !requestId.value) {
    ElMessage.warning('当前聊天缺少订单关联信息，请从商品或求购详情页进入')
    return
  }

  if (requestId.value && !orderForm.price) {
    ElMessage.warning('请输入成交价格')
    return
  }

  try {
    const res = await createOrder({
      productId: productId.value,
      requestId: requestId.value,
      price: orderForm.price,
      tradeLocation: orderForm.tradeLocation,
      tradeTime: orderForm.tradeTime,
      sourcePath: resolvedSourcePath.value || undefined
    })

    if (res.code === 200) {
      ElMessage.success('订单创建成功')
      showOrderDialog.value = false
      router.push('/my-orders')
    }
  } catch (error) {
    console.error('创建订单失败', error)
    ElMessage.error('创建订单失败，请稍后重试')
  }
}

onMounted(async () => {
  await prefillProductPrice()
  await fetchMessages()
  await syncReadStatus()
  connectWebSocket()
})

onBeforeUnmount(() => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }

  if (stompClient.value?.active) {
    stompClient.value.deactivate()
  }
})
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 215px);
  min-height: 560px;
  overflow: hidden;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-bottom: 1px solid var(--border-soft);
  background: var(--surface-card);
}

.chat-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
}

.chat-debug {
  padding: 12px 18px;
  border-bottom: 1px solid var(--border-soft);
  background: rgba(255, 90, 31, 0.04);
  max-height: 220px;
  overflow-y: auto;
  flex-shrink: 0;
}

.debug-row + .debug-row {
  margin-top: 10px;
}

.debug-label {
  display: block;
  margin-bottom: 4px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
}

.debug-value {
  margin: 0;
  padding: 10px 12px;
  border-radius: var(--radius-sm);
  background: var(--surface-card);
  border: 1px solid var(--border-soft);
  color: var(--text-main);
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
}

.debug-value--error {
  color: #c2410c;
}

.message-list {
  flex: 1;
  min-height: 140px;
  overflow-y: auto;
  padding: 20px;
  background: var(--surface-soft);
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message-item.message-self {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 66%;
}

.message-text {
  background: var(--surface-card);
  border: 1px solid var(--border-soft);
  border-radius: var(--radius-md);
  padding: 10px 14px;
  color: var(--text-main);
  word-break: break-word;
}

.message-self .message-text {
  background: var(--brand-primary);
  border-color: var(--brand-primary);
  color: #ffffff;
}

.message-time {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 4px;
  text-align: right;
}

.message-self .message-time {
  text-align: left;
}

.message-input {
  padding: 14px 18px;
  border-top: 1px solid var(--border-soft);
  background: var(--surface-card);
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .chat-container {
    min-height: 500px;
    height: calc(100vh - 180px);
  }

  .chat-header,
  .chat-debug,
  .message-input {
    padding-left: 12px;
    padding-right: 12px;
  }

  .chat-debug {
    max-height: 160px;
  }

  .message-list {
    padding: 12px;
  }

  .message-content {
    max-width: 78%;
  }
}
</style>

