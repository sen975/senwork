<template>
  <div class="page-shell">
    <div class="container page-container--narrow">
      <div class="profile-card section-card">
        <div class="profile-header">
          <el-avatar :size="80" :src="userStore.userInfo?.avatar">
            {{ userStore.userInfo?.nickname?.charAt(0) }}
          </el-avatar>
          <div class="profile-info">
            <h1>{{ userStore.userInfo?.nickname || '用户' }}</h1>
            <div class="profile-id">ID：{{ userStore.userInfo?.id ?? '--' }}</div>
            <div class="profile-meta">
              <span>信用分：{{ userStore.userInfo?.creditScore ?? '--' }}</span>
              <el-tag v-if="userStore.userInfo?.verified" type="success">已认证</el-tag>
              <el-tag v-else-if="hasSubmittedVerification" type="warning">审核中</el-tag>
              <el-tag v-else type="info">未认证</el-tag>
            </div>
          </div>
        </div>

        <div class="quick-actions">
          <el-button type="primary" @click="$router.push('/my-products')">我的发布</el-button>
          <el-button @click="$router.push('/my-requests')">我的求购</el-button>
          <el-button @click="$router.push('/my-orders')">我的订单</el-button>
          <el-button @click="$router.push('/my-reports')">我的投诉</el-button>
          <el-button @click="$router.push('/chat')">我的消息</el-button>
        </div>

        <div class="profile-summary">
          <div class="summary-row">
            <span class="summary-label">用户ID</span>
            <span class="summary-value">{{ userStore.userInfo?.id ?? '--' }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">学校</span>
            <span class="summary-value">{{ verificationSchool }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">校园认证</span>
            <span class="summary-value">{{ verificationText }}</span>
          </div>
        </div>

        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="基本信息" name="info">
            <el-form :model="form" label-width="100px" class="profile-form">
              <el-form-item label="用户ID">
                <el-input :model-value="String(userStore.userInfo?.id ?? '')" disabled />
              </el-form-item>
              <el-form-item label="用户名">
                <el-input :model-value="userStore.userInfo?.username || ''" disabled />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="form.nickname" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="form.email" />
              </el-form-item>
              <el-form-item label="宿舍楼">
                <el-input v-model="form.dormitory" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleUpdate">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="收藏夹" name="favorites">
            <div class="favorites-section">
              <div v-loading="favoritesLoading" class="favorites-content">
                <div v-if="wantedProducts.length" class="product-grid">
                  <ProductCard
                    v-for="product in wantedProducts"
                    :key="product.id"
                    :product="product"
                  />
                </div>
                <el-empty
                  v-else-if="!favoritesLoading"
                  description="你还没有收藏商品，去逛逛吧"
                />
              </div>

              <div v-if="wantedTotal > wantedPageSize" class="favorites-pagination">
                <el-pagination
                  v-model:current-page="wantedPage"
                  v-model:page-size="wantedPageSize"
                  :total="wantedTotal"
                  :page-sizes="[12, 24, 36]"
                  layout="total, sizes, prev, pager, next"
                  @current-change="fetchWantedProducts"
                  @size-change="handleWantedSizeChange"
                />
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="校园认证" name="verify">
            <div class="verify-section">
              <el-alert
                v-if="userStore.userInfo?.verified"
                title="您已完成校园认证"
                type="success"
                :closable="false"
                show-icon
              />
              <div v-else>
                <el-alert
                  :title="hasSubmittedVerification ? '认证资料已提交，正在等待管理员审核' : '完成校园认证可获得更多信任'"
                  :type="hasSubmittedVerification ? 'warning' : 'info'"
                  :closable="false"
                  show-icon
                  style="margin-bottom: 20px"
                />
                <el-form :model="verifyForm" label-width="100px">
                  <el-form-item label="学号">
                    <el-input v-model="verifyForm.studentId" placeholder="请输入学号" />
                  </el-form-item>
                  <el-form-item label="学校">
                    <el-input v-model="verifyForm.school" placeholder="请输入学校名称" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="verifySubmitting" @click="handleVerify">
                      {{ hasSubmittedVerification ? '重新提交认证' : '提交认证' }}
                    </el-button>
                  </el-form-item>
                </el-form>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { submitVerification } from '@/api/auth'
import { getMyWantedProducts } from '@/api/product'
import { ElMessage } from 'element-plus'
import ProductCard from '@/components/ProductCard.vue'

const userStore = useUserStore()
const activeTab = ref('info')
const verifySubmitting = ref(false)
const favoritesLoading = ref(false)
const wantedProducts = ref([])
const wantedTotal = ref(0)
const wantedPage = ref(1)
const wantedPageSize = ref(12)
const favoritesLoaded = ref(false)

const form = reactive({
  nickname: '',
  phone: '',
  email: '',
  dormitory: ''
})

const verifyForm = reactive({
  studentId: '',
  school: ''
})

const hasSubmittedVerification = computed(() => {
  return Boolean(userStore.userInfo?.studentId && userStore.userInfo?.school && !userStore.userInfo?.verified)
})

const verificationSchool = computed(() => userStore.userInfo?.school || '暂未填写')

const verificationText = computed(() => {
  if (userStore.userInfo?.verified) {
    return '已完成校园认证'
  }
  if (hasSubmittedVerification.value) {
    return '认证审核中'
  }
  return '未认证'
})

watch(
  () => userStore.userInfo,
  (user) => {
    form.nickname = user?.nickname || ''
    form.phone = user?.phone || ''
    form.email = user?.email || ''
    form.dormitory = user?.dormitory || ''
    verifyForm.studentId = user?.studentId || ''
    verifyForm.school = user?.school || ''
  },
  { immediate: true }
)

const fetchWantedProducts = async () => {
  favoritesLoading.value = true
  try {
    const res = await getMyWantedProducts({
      page: wantedPage.value,
      size: wantedPageSize.value
    })
    if (res.code === 200) {
      wantedProducts.value = res.data.records || []
      wantedTotal.value = res.data.total || 0
      favoritesLoaded.value = true
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取收藏夹失败')
  } finally {
    favoritesLoading.value = false
  }
}

const handleTabChange = (tabName) => {
  if (tabName === 'favorites' && !favoritesLoaded.value) {
    fetchWantedProducts()
  }
}

const handleWantedSizeChange = () => {
  wantedPage.value = 1
  fetchWantedProducts()
}

const handleUpdate = () => {
  userStore.updateUserInfo(form)
  ElMessage.success('保存成功')
}

const handleVerify = async () => {
  if (!verifyForm.studentId || !verifyForm.school) {
    ElMessage.warning('请填写完整信息')
    return
  }

  verifySubmitting.value = true
  try {
    const res = await submitVerification({
      studentId: verifyForm.studentId,
      school: verifyForm.school
    })
    if (res.code === 200) {
      await userStore.fetchCurrentUser()
      ElMessage.success(res.message || '认证申请已提交，请等待审核')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '提交认证失败')
  } finally {
    verifySubmitting.value = false
  }
}
</script>

<style scoped>
.profile-card {
  padding: 26px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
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

.quick-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.profile-summary {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 24px;
}

.summary-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--border-soft);
}

.summary-label {
  color: var(--text-secondary);
}

.summary-value {
  color: var(--text-main);
  text-align: right;
}

.profile-form,
.verify-section {
  max-width: 500px;
}

.favorites-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.favorites-content {
  min-height: 220px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.favorites-pagination {
  display: flex;
  justify-content: center;
}

@media (max-width: 1024px) {
  .product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .profile-card {
    padding: 18px;
  }

  .profile-header {
    gap: 14px;
    margin-bottom: 20px;
  }

  .summary-row {
    align-items: flex-start;
    flex-direction: column;
  }

  .summary-value {
    text-align: left;
  }

  .product-grid {
    grid-template-columns: 1fr;
  }
}
</style>