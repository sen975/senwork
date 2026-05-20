<template>
  <div class="page-shell">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">校园认证审核</h1>
        <p class="page-subtitle">查看已提交认证资料的用户，并执行通过或撤销。</p>
      </div>

      <div class="filter-bar">
        <el-input v-model="filters.keyword" placeholder="搜索用户名/昵称/学号/学校" clearable style="width: 280px" @keyup.enter="handleSearch" />
        <el-select v-model="filters.verified" placeholder="认证状态" clearable style="width: 160px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <div class="list-card table-card">
        <el-table v-loading="loading" :data="users" stripe>
          <el-table-column prop="username" label="用户名" min-width="120" />
          <el-table-column prop="nickname" label="昵称" min-width="120" />
          <el-table-column prop="studentId" label="学号" min-width="140" />
          <el-table-column prop="school" label="学校" min-width="180" />
          <el-table-column prop="phone" label="手机号" min-width="140" />
          <el-table-column label="认证状态" width="120">
            <template #default="{ row }">
              <el-tag :type="row.verified ? 'success' : 'warning'">{{ row.verified ? '已通过' : '待审核' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="账号状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'warning'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="提交时间" min-width="170">
            <template #default="{ row }">
              {{ formatTime(row.updateTime || row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <div class="table-actions">
                <el-button link type="primary" @click="openDetail(row.id)">查看</el-button>
                <el-button link type="success" v-if="!row.verified" @click="handleUpdateVerification(row, 1)">通过</el-button>
                <el-button link type="warning" v-else @click="handleUpdateVerification(row, 0)">撤销</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="size"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @current-change="fetchUsers"
            @size-change="handleSizeChange"
          />
        </div>
      </div>

      <el-dialog v-model="detailVisible" title="认证资料详情" width="720px">
        <el-descriptions v-if="detailUser" :column="2" border>
          <el-descriptions-item label="用户名">{{ detailUser.username || '--' }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detailUser.nickname || '--' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detailUser.phone || '--' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detailUser.email || '--' }}</el-descriptions-item>
          <el-descriptions-item label="学校">{{ detailUser.school || '--' }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ detailUser.studentId || '--' }}</el-descriptions-item>
          <el-descriptions-item label="宿舍">{{ detailUser.dormitory || '--' }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ detailUser.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
          <el-descriptions-item label="认证状态">{{ detailUser.verified ? '已通过' : '待审核' }}</el-descriptions-item>
          <el-descriptions-item label="最近更新时间">{{ formatTime(detailUser.updateTime) }}</el-descriptions-item>
        </el-descriptions>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminVerifications,
  getAdminUserDetail,
  updateAdminVerification
} from '@/api/admin'
import { formatDateTime } from '@/utils/time'

const loading = ref(false)
const users = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const detailVisible = ref(false)
const detailUser = ref(null)

const filters = reactive({
  keyword: '',
  verified: null
})

const buildParams = () => ({
  page: page.value,
  size: size.value,
  keyword: filters.keyword || undefined,
  verified: filters.verified
})

const formatTime = (time) => formatDateTime(time)

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await getAdminVerifications(buildParams())
    if (res.code === 200) {
      users.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取认证列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchUsers()
}

const handleReset = () => {
  filters.keyword = ''
  filters.verified = null
  page.value = 1
  fetchUsers()
}

const handleSizeChange = () => {
  page.value = 1
  fetchUsers()
}

const openDetail = async (userId) => {
  try {
    const res = await getAdminUserDetail(userId)
    if (res.code === 200) {
      detailUser.value = res.data
      detailVisible.value = true
    }
  } catch (error) {
    console.error('获取认证详情失败', error)
  }
}

const handleUpdateVerification = async (user, verified) => {
  const actionText = verified === 1 ? '通过' : '撤销'
  try {
    await ElMessageBox.confirm(`确定要${actionText}该用户的校园认证吗？`, '提示', { type: 'warning' })
    const res = await updateAdminVerification(user.id, verified)
    if (res.code === 200) {
      ElMessage.success(`${actionText}成功`)
      fetchUsers()
      if (detailVisible.value && detailUser.value?.id === user.id) {
        detailUser.value = res.data
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新认证状态失败', error)
    }
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.table-card {
  padding: 14px;
}

.table-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
