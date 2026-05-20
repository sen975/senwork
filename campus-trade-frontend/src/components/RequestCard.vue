<template>
  <div class="request-card" @click="goToDetail">
    <div class="request-header" @click.stop="goToUserProfile(request.userId)">
      <el-avatar :size="40" :src="request.user?.avatar">
        {{ request.user?.nickname?.charAt(0) }}
      </el-avatar>
      <div class="request-info">
        <div class="requester-name">{{ request.user?.nickname || '求购用户' }}</div>
        <div class="request-time">{{ formatTime(request.createTime) }}</div>
      </div>
    </div>
    <h3 class="request-title">{{ request.title }}</h3>
    <p class="request-desc">{{ request.description || '暂无描述' }}</p>
    <div class="request-budget">
      预算：
      <span v-if="request.budgetMin || request.budgetMax">
        ￥{{ request.budgetMin || 0 }} - ￥{{ request.budgetMax || '不限' }}
      </span>
      <span v-else>面议</span>
    </div>
    <div class="request-meta">
      <el-tag size="small">{{ request.category || '其他' }}</el-tag>
      <span class="views">
        <el-icon><View /></el-icon>
        {{ request.viewCount }} 浏览
      </span>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserProfileNavigation } from '@/composables/useUserProfileNavigation'
import { formatRelativeTime } from '@/utils/time'
import { View } from '@element-plus/icons-vue'

const props = defineProps({
  request: {
    type: Object,
    required: true
  }
})

const router = useRouter()
const { goToUserProfile } = useUserProfileNavigation()

const formatTime = (time) => formatRelativeTime(time)

const goToDetail = () => {
  router.push(`/request/${props.request.id}`)
}
</script>

<style scoped>
.request-card {
  background: var(--surface-card);
  border-radius: 14px;
  padding: 14px;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  border: 1px solid var(--border-soft);
  box-shadow: 0 6px 20px rgba(255, 90, 31, 0.08);
}

.request-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(255, 90, 31, 0.16);
}

.request-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.requester-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-main);
}

.request-time {
  font-size: 12px;
  color: var(--text-muted);
}

.request-title {
  font-size: 16px;
  color: var(--text-main);
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.request-desc {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.5;
  margin-bottom: 10px;
  display: -webkit-box;
  line-clamp: 2;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.request-budget {
  font-size: 18px;
  font-weight: 700;
  color: var(--brand-primary);
  margin-bottom: 10px;
}

.request-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid #ffe9df;
}

.views {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-muted);
}
</style>
