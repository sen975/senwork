<template>
  <div class="products-page">
    <div class="container">
      <div class="page-header">
        <div class="header-text">
          <h1>闲置市场</h1>
          <p>学生真实发布，每天都有高性价比好物上新</p>
        </div>
        <el-button type="primary" @click="$router.push('/publish')">
          <el-icon><Plus /></el-icon>
          发布闲置
        </el-button>
      </div>

      <div class="market-tips">
        <span class="tip-item">同校交易更放心</span>
        <span class="tip-item">热门数码低至五折</span>
        <span class="tip-item">先聊再买不踩坑</span>
      </div>

      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品"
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

        <el-select v-model="filters.conditionLevel" placeholder="新旧程度" clearable @change="handleFilter">
          <el-option label="全部" value="" />
          <el-option label="全新" value="全新" />
          <el-option label="几乎全新" value="几乎全新" />
          <el-option label="轻微使用痕迹" value="轻微使用痕迹" />
          <el-option label="明显使用痕迹" value="明显使用痕迹" />
        </el-select>

        <el-select v-model="filters.sortBy" placeholder="排序" @change="handleFilter">
          <el-option label="推荐排序" value="recommend" />
          <el-option label="最新发布" value="create_time" />
          <el-option label="价格从低到高" value="price_asc" />
          <el-option label="价格从高到低" value="price_desc" />
          <el-option label="最多想要" value="want_count" />
        </el-select>
      </div>

      <div v-loading="loading" class="product-grid">
        <ProductCard
          v-for="product in products"
          :key="product.id"
          :product="product"
        />
      </div>

      <div v-if="total > 0" class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 36, 48]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>

      <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import ProductCard from '@/components/ProductCard.vue'
import { getProducts } from '@/api/product'
import { Plus, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const products = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const searchKeyword = ref('')

const filters = reactive({
  category: '',
  conditionLevel: '',
  sortBy: 'recommend'
})

const fetchProducts = async () => {
  loading.value = true
  try {
    const res = await getProducts({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value,
      ...filters
    })

    if (res.code === 200) {
      products.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取商品列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchProducts()
}

const handleFilter = () => {
  currentPage.value = 1
  fetchProducts()
}

const handleSizeChange = () => {
  currentPage.value = 1
  fetchProducts()
}

const handlePageChange = () => {
  fetchProducts()
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
.products-page {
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

.market-tips {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}

.tip-item {
  padding: 7px 12px;
  border-radius: 999px;
  background: #fff3ec;
  border: 1px solid #ffd9c6;
  color: var(--brand-primary-dark);
  font-size: 13px;
  font-weight: 600;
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

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  min-height: 400px;
}

@media (max-width: 1024px) {
  .product-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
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

  .product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 520px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
