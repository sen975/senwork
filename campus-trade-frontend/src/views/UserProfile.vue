<template>
  <div class="page-shell">
    <div class="container page-container--narrow" v-loading="loading">
      <div class="profile-card section-card">
        <div class="profile-header">
          <el-avatar :size="80" :src="profile.avatar">
            {{ profile.nickname?.charAt(0) }}
          </el-avatar>
          <div class="profile-info">
            <h1>{{ profile.nickname || '用户' }}</h1>
            <div class="profile-id">ID：{{ displayUserId }}</div>
            <div class="profile-meta">
              <span>信用分：{{ profile.creditScore ?? '--' }}</span>
              <el-tag v-if="profile.verified" type="success">已认证</el-tag>
              <el-tag v-else-if="hasSubmittedVerification" type="warning">审核中</el-tag>
              <el-tag v-else type="info">未认证</el-tag>
            </div>
          </div>
        </div>

        <div class="profile-section">
          <div class="info-row">
            <span class="label">用户ID</span>
            <span class="value">{{ displayUserId }}</span>
          </div>
          <div class="info-row">
            <span class="label">学校</span>
            <span class="value">{{ profile.school || '暂未公开' }}</span>
          </div>
          <div class="info-row">
            <span class="label">校园认证</span>
            <span class="value">{{ verificationText }}</span>
          </div>
          <div class="info-row">
            <span class="label">加入时间</span>
            <span class="value">{{ joinTime }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getUserProfile } from '@/api/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const profile = ref({})

const hasSubmittedVerification = computed(() => {
  return Boolean(profile.value.school && !profile.value.verified)
})

const displayUserId = computed(() => {
  return profile.value.id ?? route.params.id ?? '--'
})

const verificationText = computed(() => {
  if (profile.value.verified) {
    return profile.value.school ? `已完成校园认证（${profile.value.school}）` : '已完成校园认证'
  }
  if (hasSubmittedVerification.value) {
    return profile.value.school ? `认证审核中（${profile.value.school}）` : '认证审核中'
  }
  return '未认证'
})

const joinTime = computed(() => {
  if (!profile.value.createTime) {
    return '未知'
  }
  return new Date(profile.value.createTime).toLocaleDateString('zh-CN')
})

const fetchProfile = async () => {
  loading.value = true
  try {
    const res = await getUserProfile(route.params.id)
    if (res.code === 200) {
      profile.value = res.data || {}
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取用户主页失败')
  } finally {
    loading.value = false
  }
}

watch(
  () => route.params.id,
  () => {
    fetchProfile()
  }
)

onMounted(() => {
  fetchProfile()
})
</script>

<style scoped>
.profile-card {
  padding: 26px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-soft);
}

.profile-info h1 {
  font-size: 24px;
  color: var(--text-main);
  margin-bottom: 8px;
}

.profile-id {
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 8px;
}

.profile-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--text-secondary);
}

.profile-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 0;
  border-bottom: 1px solid var(--border-soft);
}

.info-row:last-child {
  border-bottom: none;
}

.label {
  color: var(--text-secondary);
}

.value {
  color: var(--text-main);
  text-align: right;
}

@media (max-width: 768px) {
  .profile-card {
    padding: 18px;
  }

  .profile-header {
    gap: 14px;
    margin-bottom: 20px;
  }

  .info-row {
    align-items: flex-start;
    flex-direction: column;
  }

  .value {
    text-align: left;
  }
}
</style>
