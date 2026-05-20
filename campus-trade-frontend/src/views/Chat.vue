<template>
  <div class="page-shell">
    <div class="container page-container--narrow">
      <div class="page-header">
        <h1 class="page-title">我的消息</h1>
      </div>

      <div v-loading="loading" class="chat-list list-card">
        <div
          v-for="room in rooms"
          :key="room.id"
          class="chat-item"
        >
          <div class="chat-user-entry" @click="goToChat(room)">
            <div class="chat-avatar" @click.stop="goToUserProfile(getOtherUserId(room))">
              <el-badge :value="room.unreadCount" :hidden="!room.unreadCount">
                <el-avatar :size="50" :src="getOtherUser(room)?.avatar">
                  {{ getOtherUser(room)?.nickname?.charAt(0) }}
                </el-avatar>
              </el-badge>
            </div>
            <div class="chat-info">
              <div class="chat-user">{{ getOtherUser(room)?.nickname || '用户' }}</div>
              <div class="last-message">{{ room.lastMessage || '暂无消息' }}</div>
            </div>
          </div>

          <div class="chat-meta">
            <div class="chat-time">{{ formatTime(room.lastMessageTime) }}</div>
            <el-button
              type="danger"
              text
              size="small"
              :loading="deletingRoomId === room.id"
              @click.stop="handleDeleteRoom(room)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && rooms.length === 0" description="暂无消息" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { deleteChatRoom, getMyRooms } from '@/api/chat'
import { useUserProfileNavigation } from '@/composables/useUserProfileNavigation'
import { formatRelativeTime } from '@/utils/time'

const router = useRouter()
const userStore = useUserStore()
const { goToUserProfile } = useUserProfileNavigation()

const loading = ref(false)
const rooms = ref([])
const deletingRoomId = ref(null)

const getOtherUser = (room) => {
  const currentUserId = userStore.userInfo?.id
  return room.user1Id === currentUserId ? room.user2 : room.user1
}

const getOtherUserId = (room) => {
  const currentUserId = userStore.userInfo?.id
  return room.user1Id === currentUserId ? room.user2Id : room.user1Id
}

const formatTime = (time) => formatRelativeTime(time, { sameDay: 'time' })

const fetchRooms = async () => {
  loading.value = true
  try {
    const res = await getMyRooms()
    if (res.code === 200) {
      rooms.value = res.data || []
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取聊天列表失败')
  } finally {
    loading.value = false
  }
}

const goToChat = (room) => {
  const query = {}
  if (room.productId) {
    query.productId = room.productId
    query.sourcePath = `/product/${room.productId}`
  }
  if (room.requestId) {
    query.requestId = room.requestId
    query.sourcePath = `/request/${room.requestId}`
  }

  router.push({
    path: `/chat/${room.id}`,
    query
  })
}

const handleDeleteRoom = async (room) => {
  try {
    await ElMessageBox.confirm(
      '删除后该聊天记录将不可恢复，是否继续？',
      '删除聊天',
      {
        type: 'warning',
        confirmButtonText: '确认删除',
        cancelButtonText: '取消'
      }
    )
  } catch {
    return
  }

  deletingRoomId.value = room.id
  try {
    const res = await deleteChatRoom(room.id)
    if (res.code === 200) {
      ElMessage.success('聊天删除成功')
      rooms.value = rooms.value.filter(item => item.id !== room.id)
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '删除聊天失败')
  } finally {
    deletingRoomId.value = null
  }
}

onMounted(() => {
  fetchRooms()
})
</script>

<style scoped>
.chat-list {
  overflow: hidden;
}

.chat-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-soft);
}

.chat-item:last-child {
  border-bottom: none;
}

.chat-user-entry {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.chat-info {
  flex: 1;
  min-width: 0;
}

.chat-avatar {
  cursor: pointer;
}

.chat-user {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 4px;
}

.last-message {
  font-size: 14px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  flex-shrink: 0;
}

.chat-time {
  font-size: 12px;
  color: var(--text-muted);
}

@media (max-width: 768px) {
  .chat-item {
    padding: 14px;
  }
}
</style>
