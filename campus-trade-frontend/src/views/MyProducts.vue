<template>
  <div class="page-shell">
    <div class="container page-container--medium">
      <div class="page-header">
        <h1 class="page-title">我的发布</h1>
      </div>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待审核" name="PENDING" />
        <el-tab-pane label="审核通过" name="APPROVED" />
        <el-tab-pane label="审核驳回" name="REJECTED" />
        <el-tab-pane label="已售出" name="SOLD" />
      </el-tabs>

      <div v-loading="loading" class="product-list list-card">
        <div v-for="product in products" :key="product.id" class="product-item">
          <div class="product-image">
            <img :src="getMainImage(product.images)" :alt="product.title" />
          </div>
          <div class="product-info">
            <div class="product-title-row">
              <h3>{{ product.title }}</h3>
              <div class="status-tags">
                <el-tag :type="getAuditStatusType(product.auditStatus)" effect="plain">
                  {{ getAuditStatusText(product.auditStatus) }}
                </el-tag>
                <el-tag :type="getSaleStatusType(product.status)" effect="plain">
                  {{ getSaleStatusText(product.status) }}
                </el-tag>
              </div>
            </div>

            <div class="product-price">￥{{ product.price }}</div>

            <div class="product-meta">
              <span>浏览：{{ product.viewCount }}</span>
              <span>想要：{{ product.wantCount }}</span>
              <span v-if="product.auditTime">审核时间：{{ formatTime(product.auditTime) }}</span>
            </div>

            <div v-if="product.auditComment" class="audit-comment">
              审核备注：{{ product.auditComment }}
            </div>
          </div>

          <div class="product-actions">
            <el-button v-if="canEdit(product)" size="small" @click="handleEdit(product)">
              编辑
            </el-button>
            <el-button v-if="canOffShelf(product)" size="small" type="warning" @click="handleOffShelf(product.id)">
              下架
            </el-button>
            <el-button v-if="canOnShelf(product)" size="small" type="primary" @click="handleOnShelf(product.id)">
              上架
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(product.id)">
              删除
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteProduct, getMyProducts, offShelfProduct, onShelfProduct } from '@/api/product'
import { formatDateTime } from '@/utils/time'
import {
  getProductAuditStatusType as getAuditStatusType,
  getProductAuditStatusText,
  getProductSaleStatusType as getSaleStatusType,
  getProductSaleStatusText as getSaleStatusText
} from '@/utils/status'
import { getProductMainImage as getMainImage } from '@/utils/product'

const router = useRouter()
const loading = ref(false)
const products = ref([])
const activeTab = ref('PENDING')

const getAuditStatusText = (status) => getProductAuditStatusText(status, 'mine')
const formatTime = (time) => formatDateTime(time)

const canEdit = (product) => product.status !== 'SOLD'
const canOffShelf = (product) => product.auditStatus === 'APPROVED' && product.status === 'ON_SALE'
const canOnShelf = (product) => product.auditStatus === 'APPROVED' && product.status === 'OFF_SHELF'

const fetchProducts = async () => {
  loading.value = true
  try {
    const res = await getMyProducts({ page: 1, size: 100, status: activeTab.value })
    if (res.code === 200) {
      products.value = res.data.records || []
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  fetchProducts()
}

const handleEdit = (product) => {
  router.push(`/publish?id=${product.id}`)
}

const handleOffShelf = async (id) => {
  try {
    await ElMessageBox.confirm('确定要下架该商品吗？', '提示', {
      type: 'warning'
    })
    const res = await offShelfProduct(id)
    if (res.code === 200) {
      ElMessage.success('下架成功')
      fetchProducts()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '下架失败')
    }
  }
}

const handleOnShelf = async (id) => {
  try {
    const res = await onShelfProduct(id)
    if (res.code === 200) {
      ElMessage.success('上架成功')
      fetchProducts()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '上架失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？删除后无法恢复。', '提示', {
      type: 'warning'
    })
    const res = await deleteProduct(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchProducts()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
.product-list {
  padding: 18px 20px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-soft);
}

.product-item:last-child {
  border-bottom: none;
}

.product-image {
  width: 100px;
  height: 100px;
  border-radius: var(--radius-md);
  overflow: hidden;
  flex-shrink: 0;
  border: 1px solid var(--border-soft);
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.product-info h3 {
  font-size: 16px;
  color: var(--text-main);
  margin: 0;
}

.status-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.product-price {
  font-size: 20px;
  font-weight: 700;
  color: var(--brand-accent);
  margin-bottom: 8px;
}

.product-meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  font-size: 14px;
  color: var(--text-secondary);
}

.audit-comment {
  margin-top: 10px;
  color: var(--text-secondary);
  line-height: 1.6;
  white-space: pre-wrap;
}

.product-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

@media (max-width: 768px) {
  .product-list {
    padding: 14px;
  }

  .product-item {
    align-items: flex-start;
    flex-wrap: wrap;
    gap: 12px;
  }

  .product-title-row {
    flex-direction: column;
    align-items: flex-start;
  }

  .product-actions {
    flex-direction: row;
    width: 100%;
    flex-wrap: wrap;
  }
}
</style>
