<template>
  <div class="page-shell">
    <div class="container page-container--narrow">
      <div class="page-header">
        <h1 class="page-title">我的求购</h1>
      </div>

      <div class="toolbar section-card">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable @change="fetchRequests">
          <el-option label="ACTIVE" value="ACTIVE" />
          <el-option label="CLOSED" value="CLOSED" />
        </el-select>
      </div>

      <div v-loading="loading" class="request-list list-card">
        <div v-for="item in requests" :key="item.id" class="request-item">
          <div class="request-main" @click="goDetail(item.id)">
            <div class="request-title">{{ item.title }}</div>
            <div class="request-desc">{{ item.description || '暂无描述' }}</div>
            <div class="request-meta">
              <span>分类：{{ item.category || '其他' }}</span>
              <span>预算：{{ formatBudget(item) }}</span>
              <span>状态：{{ item.status }}</span>
            </div>
          </div>

          <div class="request-actions">
            <el-button v-if="item.status === 'ACTIVE'" size="small" @click="handleClose(item.id)">关闭</el-button>
            <el-button size="small" type="danger" @click="handleDelete(item.id)">删除</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && requests.length === 0" description="暂无求购信息" />

      <div v-if="total > pageSize" class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchRequests"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { closeRequest, deleteRequest, getMyRequests } from '@/api/request'

const router = useRouter()
const loading = ref(false)
const requests = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const statusFilter = ref('')

const formatBudget = (item) => {
  const min = item.budgetMin ?? '--'
  const max = item.budgetMax ?? '--'
  return `${min} - ${max}`
}

const fetchRequests = async () => {
  loading.value = true
  try {
    const res = await getMyRequests({
      page: page.value,
      size: pageSize.value,
      status: statusFilter.value || undefined
    })
    if (res.code === 200) {
      requests.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取我的求购失败')
  } finally {
    loading.value = false
  }
}

const goDetail = (id) => {
  router.push(`/request/${id}`)
}

const handleClose = async (id) => {
  try {
    await closeRequest(id)
    ElMessage.success('求购已关闭')
    fetchRequests()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '关闭失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('删除后不可恢复，是否继续？', '删除求购', {
      type: 'warning',
      confirmButtonText: '确认删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }

  try {
    await deleteRequest(id)
    ElMessage.success('删除成功')
    fetchRequests()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '删除失败')
  }
}

onMounted(() => {
  fetchRequests()
})
</script>

<style scoped>
.toolbar {
  padding: 16px;
  margin-bottom: 16px;
}

.request-list {
  overflow: hidden;
}

.request-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 20px;
  border-bottom: 1px solid var(--border-soft);
}

.request-item:last-child {
  border-bottom: none;
}

.request-main {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.request-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
  color: var(--text-main);
}

.request-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.request-meta {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
  font-size: 12px;
  color: var(--text-muted);
}

.request-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
