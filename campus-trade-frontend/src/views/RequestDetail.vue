<template>
  <div class="page-shell">
    <div class="container page-container--narrow" v-loading="loading">
      <div class="request-card section-card">
        <div class="request-header" @click="goToUserProfile(request.userId)">
          <el-avatar :size="48" :src="request.user?.avatar">
            {{ request.user?.nickname?.charAt(0) }}
          </el-avatar>
          <div class="requester-info">
            <div class="requester-name">{{ request.user?.nickname || '求购用户' }}</div>
            <div class="request-time">{{ formatTime(request.createTime) }}</div>
          </div>
        </div>

        <h1 class="request-title">{{ request.title }}</h1>

        <div class="request-budget">
          预算：
          <span v-if="request.budgetMin || request.budgetMax" class="budget-value">
            ￥{{ request.budgetMin || 0 }} - ￥{{ request.budgetMax || '不限' }}
          </span>
          <span v-else class="budget-value">面议</span>
        </div>

        <div class="request-meta">
          <el-tag>{{ request.category || '其他' }}</el-tag>
          <span class="views">
            <el-icon><View /></el-icon>
            {{ request.viewCount }} 浏览
          </span>
        </div>

        <div class="request-description">
          <h2>需求描述</h2>
          <p>{{ request.description || '暂无描述' }}</p>
        </div>

        <div v-if="request.tradeLocation" class="trade-location">
          <h2>期望交易地点</h2>
          <p>{{ request.tradeLocation }}</p>
        </div>

        <div class="action-buttons">
          <el-button type="primary" @click="handleChat">
            <el-icon><ChatDotRound /></el-icon>
            联系买家
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getRequestDetail } from '@/api/request'
import { getOrCreateRoom } from '@/api/chat'
import { useRequireLogin } from '@/composables/useRequireLogin'
import { useUserProfileNavigation } from '@/composables/useUserProfileNavigation'
import { formatDateTime } from '@/utils/time'
import { ChatDotRound, View } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { requireLogin } = useRequireLogin()
const { goToUserProfile } = useUserProfileNavigation()
const loading = ref(false)
const request = ref({})

const formatTime = (time) => formatDateTime(time, '')

const fetchRequest = async () => {
  loading.value = true
  try {
    const res = await getRequestDetail(route.params.id)
    if (res.code === 200) {
      request.value = res.data || {}
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取求购详情失败')
  } finally {
    loading.value = false
  }
}

const handleChat = async () => {
  if (!requireLogin()) {
    return
  }

  if (request.value.userId === userStore.userInfo?.id) {
    ElMessage.warning('不能和自己聊天')
    return
  }

  try {
    const res = await getOrCreateRoom({
      requestId: request.value.id,
      otherUserId: request.value.userId
    })

    if (res.code === 200) {
      router.push({
        path: `/chat/${res.data.id}`,
        query: {
          requestId: request.value.id,
          sourcePath: `/request/${request.value.id}`
        }
      })
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '创建聊天失败')
  }
}

onMounted(() => {
  fetchRequest()
})
</script>

<style scoped>
.request-card {
  padding: 24px;
}

.request-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  cursor: pointer;
}

.requester-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
}

.request-time {
  font-size: 13px;
  color: var(--text-muted);
}

.request-title {
  font-size: 28px;
  color: var(--text-main);
  margin-bottom: 16px;
}

.request-budget {
  font-size: 18px;
  margin-bottom: 16px;
  color: var(--text-main);
}

.budget-value {
  color: var(--brand-accent);
  font-weight: 700;
}

.request-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-soft);
}

.views {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--text-secondary);
}

.request-description h2,
.trade-location h2 {
  font-size: 16px;
  color: var(--text-main);
  margin-bottom: 12px;
}

.request-description p,
.trade-location p {
  color: var(--text-secondary);
  line-height: 1.8;
}

.trade-location {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--border-soft);
}

.action-buttons {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid var(--border-soft);
}

@media (max-width: 768px) {
  .request-card {
    padding: 14px;
  }

  .request-title {
    font-size: 24px;
  }
}
</style>
