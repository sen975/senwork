<template>
  <div class="requests-page">
    <div class="container">
      <div class="page-header">
        <div class="header-text">
          <h1>求购专区</h1>
          <p>买家实时发布需求，校内同学快速响应，交易更省心</p>
        </div>
        <el-button type="primary" @click="$router.push('/publish-request')">
          <el-icon><Plus /></el-icon>
          发布求购
        </el-button>
      </div>

      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索求购"
          style="width: 300px"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>

        <el-select v-model="filters.category" placeholder="分类" clearable @change="handleFilter">
          <el-option label="全部" value="" />
          <el-option label="数码产品" value="数码产品" />
          <el-option label="图书教材" value="图书教材" />
          <el-option label="生活用品" value="生活用品" />
          <el-option label="服装配饰" value="服装配饰" />
          <el-option label="运动户外" value="运动户外" />
          <el-option label="其他" value="其他" />
        </el-select>
      </div>

      <div v-loading="loading" class="request-grid">
        <RequestCard
          v-for="request in requests"
          :key="request.id"
          :request="request"
        />
      </div>

      <div v-if="total > 0" class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 30, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>

      <el-empty v-if="!loading && requests.length === 0" description="暂无求购信息" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import RequestCard from '@/components/RequestCard.vue'
import { getRequests } from '@/api/request'
import { Plus, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const requests = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')

const filters = reactive({
  category: ''
})

const fetchRequests = async () => {
  loading.value = true
  try {
    const res = await getRequests({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value,
      ...filters
    })

    if (res.code === 200) {
      requests.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取求购列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchRequests()
}

const handleFilter = () => {
  currentPage.value = 1
  fetchRequests()
}

const handleSizeChange = () => {
  currentPage.value = 1
  fetchRequests()
}

const handlePageChange = () => {
  fetchRequests()
}

onMounted(() => {
  fetchRequests()
})
</script>

<style scoped>
.requests-page {
  min-height: calc(100vh - 120px);
  background: var(--surface-bg);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 40px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
  background: linear-gradient(120deg, #fff4ed 0%, #ffe7dc 100%);
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  padding: 18px 20px;
}

.header-text h1 {
  font-size: 30px;
  color: var(--text-main);
  margin-bottom: 4px;
}

.header-text p {
  color: var(--text-secondary);
  font-size: 14px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  background: var(--surface-card);
  border: 1px solid var(--border-soft);
  border-radius: 12px;
  padding: 14px;
  box-shadow: 0 8px 20px rgba(255, 90, 31, 0.06);
}

.request-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
  min-height: 400px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .header-text h1 {
    font-size: 26px;
  }

  .filter-bar {
    padding: 12px;
  }

  .request-grid {
    grid-template-columns: 1fr;
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
