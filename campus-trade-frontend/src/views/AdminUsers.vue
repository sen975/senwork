<template>
  <div class="page-shell">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">用户管理</h1>
        <p class="page-subtitle">搜索用户、查看资料、启用禁用账号并重置密码。</p>
      </div>

      <div class="filter-bar">
        <el-input v-model="filters.keyword" placeholder="搜索用户名/昵称/手机号/学号" clearable style="width: 260px" @keyup.enter="handleSearch" />
        <el-input v-model="filters.school" placeholder="学校" clearable style="width: 180px" @keyup.enter="handleSearch" />
        <el-select v-model="filters.role" placeholder="角色" clearable style="width: 140px">
          <el-option label="普通用户" value="USER" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
        <el-select v-model="filters.status" placeholder="账号状态" clearable style="width: 140px">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-select v-model="filters.verified" placeholder="认证状态" clearable style="width: 140px">
          <el-option label="已认证" :value="1" />
          <el-option label="未认证" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <div class="list-card table-card">
        <el-table v-loading="loading" :data="users" stripe>
          <el-table-column prop="username" label="用户名" min-width="120" />
          <el-table-column prop="nickname" label="昵称" min-width="120" />
          <el-table-column prop="phone" label="手机号" min-width="140" />
          <el-table-column prop="school" label="学校" min-width="160" />
          <el-table-column prop="creditScore" label="信用分" width="90" />
          <el-table-column label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">{{ row.role }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="认证" width="100">
            <template #default="{ row }">
              <el-tag :type="row.verified ? 'success' : 'info'">{{ row.verified ? '已认证' : '未认证' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="账号状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'warning'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="注册时间" min-width="170">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="260" fixed="right">
            <template #default="{ row }">
              <div class="table-actions">
                <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
                <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
                  {{ row.status === 1 ? '禁用' : '启用' }}
                </el-button>
                <el-button link type="danger" @click="openResetPassword(row)">重置密码</el-button>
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

      <el-dialog v-model="detailVisible" title="用户详情" width="720px">
        <el-descriptions v-if="detailUser" :column="2" border>
          <el-descriptions-item label="用户名">{{ detailUser.username || '--' }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detailUser.nickname || '--' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detailUser.phone || '--' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detailUser.email || '--' }}</el-descriptions-item>
          <el-descriptions-item label="学校">{{ detailUser.school || '--' }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ detailUser.studentId || '--' }}</el-descriptions-item>
          <el-descriptions-item label="宿舍">{{ detailUser.dormitory || '--' }}</el-descriptions-item>
          <el-descriptions-item label="信用分">{{ detailUser.creditScore ?? '--' }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ detailUser.role || '--' }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ detailUser.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
          <el-descriptions-item label="认证状态">{{ detailUser.verified ? '已认证' : '未认证' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatTime(detailUser.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </el-dialog>

      <el-dialog v-model="passwordVisible" :title="`重置密码 - ${passwordTarget?.nickname || passwordTarget?.username || ''}`" width="460px">
        <el-form label-width="100px">
          <el-form-item label="新密码">
            <el-input v-model="newPassword" type="password" show-password placeholder="请输入6位以上新密码" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="passwordVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleResetPassword">确认重置</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminUsers,
  getAdminUserDetail,
  updateAdminUserStatus,
  resetAdminUserPassword
} from '@/api/admin'
import { formatDateTime } from '@/utils/time'

const loading = ref(false)
const submitting = ref(false)
const users = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const detailVisible = ref(false)
const detailUser = ref(null)
const passwordVisible = ref(false)
const passwordTarget = ref(null)
const newPassword = ref('')

const filters = reactive({
  keyword: '',
  school: '',
  role: '',
  status: null,
  verified: null
})

const buildParams = () => ({
  page: page.value,
  size: size.value,
  keyword: filters.keyword || undefined,
  school: filters.school || undefined,
  role: filters.role || undefined,
  status: filters.status,
  verified: filters.verified
})

const formatTime = (time) => formatDateTime(time)

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await getAdminUsers(buildParams())
    if (res.code === 200) {
      users.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取用户列表失败', error)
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
  filters.school = ''
  filters.role = ''
  filters.status = null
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
    console.error('获取用户详情失败', error)
  }
}

const handleToggleStatus = async (user) => {
  const nextStatus = user.status === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${actionText}该账号吗？`, '提示', { type: 'warning' })
    const res = await updateAdminUserStatus(user.id, nextStatus)
    if (res.code === 200) {
      ElMessage.success(`${actionText}成功`)
      fetchUsers()
      if (detailVisible.value && detailUser.value?.id === user.id) {
        detailUser.value = res.data
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新用户状态失败', error)
    }
  }
}

const openResetPassword = (user) => {
  passwordTarget.value = user
  newPassword.value = ''
  passwordVisible.value = true
}

const handleResetPassword = async () => {
  if (!passwordTarget.value) return
  if (!newPassword.value || newPassword.value.length < 6) {
    ElMessage.warning('请输入6位以上新密码')
    return
  }

  submitting.value = true
  try {
    const res = await resetAdminUserPassword(passwordTarget.value.id, newPassword.value)
    if (res.code === 200) {
      ElMessage.success('密码已重置')
      passwordVisible.value = false
    }
  } catch (error) {
    console.error('重置密码失败', error)
  } finally {
    submitting.value = false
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
