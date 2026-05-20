<template>
  <div class="page-shell">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">商品审核</h1>
        <p class="page-subtitle">审核卖家发布的闲置商品，决定是否允许上线展示。</p>
      </div>

      <div class="filter-bar">
        <el-select v-model="auditStatusFilter" placeholder="审核状态" clearable style="width: 180px">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已驳回" value="REJECTED" />
        </el-select>
        <el-input
          v-model="keyword"
          placeholder="搜索商品标题或描述"
          clearable
          style="width: 260px"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button :disabled="loading || !products.length" @click="selectAllCurrentPage">当前页全选</el-button>
        <el-button :disabled="!selectedProducts.length" @click="clearSelection">清空勾选</el-button>
        <el-button
          type="success"
          :loading="batchApproving"
          :disabled="batchApproving || batchAiReviewing || aiReviewingId !== null || !selectedProducts.length"
          @click="handleBatchApprove"
        >
          批量通过
        </el-button>
        <el-button
          type="warning"
          :loading="batchAiReviewing"
          :disabled="batchAiReviewing || batchApproving || aiReviewingId !== null || !selectedProducts.length"
          @click="handleBatchAiReview"
        >
          批量AI审核
        </el-button>
      </div>

      <div class="list-card table-card">
        <el-table
          ref="tableRef"
          v-loading="loading"
          :data="products"
          stripe
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="48" />
          <el-table-column label="商品" min-width="240">
            <template #default="{ row }">
              <div class="product-cell">
                <el-image
                  :src="getMainImage(row.images)"
                  fit="cover"
                  class="product-thumb"
                  :preview-src-list="getPreviewImages(row.images)"
                  preview-teleported
                />
                <div class="product-text">
                  <div class="product-title">{{ row.title || '--' }}</div>
                  <div class="product-desc">{{ row.description || '暂无描述' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="卖家" min-width="140">
            <template #default="{ row }">
              {{ row.user?.nickname || row.user?.username || '--' }}
            </template>
          </el-table-column>
          <el-table-column label="价格" width="110">
            <template #default="{ row }">￥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="120" />
          <el-table-column label="审核状态" width="110">
            <template #default="{ row }">
              <el-tag :type="getAuditStatusType(row.auditStatus)">{{ getAuditStatusText(row.auditStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="审核来源" width="120">
            <template #default="{ row }">
              <el-tag :type="getAuditSourceType(row.auditSource)" effect="plain">
                {{ getAuditSourceText(row.auditSource) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="复核建议" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.manualReviewRecommended" type="warning" effect="plain">建议复核</el-tag>
              <span v-else>--</span>
            </template>
          </el-table-column>
          <el-table-column label="当前上架状态" width="120">
            <template #default="{ row }">
              <el-tag :type="getSaleStatusType(row.status)" effect="plain">{{ getSaleStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="AI审核理由" min-width="220" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.aiAuditReason || row.auditComment || '--' }}
            </template>
          </el-table-column>
          <el-table-column label="提交时间" min-width="170">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="审核时间" min-width="170">
            <template #default="{ row }">
              {{ formatTime(row.auditTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <div class="table-actions">
                <el-button
                  link
                  type="warning"
                  :loading="aiReviewingId === row.id"
                  :disabled="batchAiReviewing || batchApproving"
                  @click="handleAiReview(row)"
                >AI审核</el-button>
                <el-button link type="primary" @click="openDetail(row)">详情</el-button>
                <el-button link type="success" @click="openAudit(row, 'approve')">通过</el-button>
                <el-button link type="danger" @click="openAudit(row, 'reject')">驳回</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="total > 0" class="pagination">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="size"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @current-change="fetchProducts"
            @size-change="handleSizeChange"
          />
        </div>
      </div>

      <el-dialog v-model="detailVisible" title="商品详情" width="820px">
        <div v-if="currentProduct" class="detail-panel">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="商品标题">{{ currentProduct.title || '--' }}</el-descriptions-item>
            <el-descriptions-item label="卖家">{{ currentProduct.user?.nickname || currentProduct.user?.username || '--' }}</el-descriptions-item>
            <el-descriptions-item label="价格">￥{{ currentProduct.price }}</el-descriptions-item>
            <el-descriptions-item label="原价">{{ currentProduct.originalPrice ? `￥${currentProduct.originalPrice}` : '--' }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ currentProduct.category || '--' }}</el-descriptions-item>
            <el-descriptions-item label="新旧程度">{{ currentProduct.conditionLevel || '--' }}</el-descriptions-item>
            <el-descriptions-item label="交易地点">{{ currentProduct.tradeLocation || '--' }}</el-descriptions-item>
            <el-descriptions-item label="审核状态">{{ getAuditStatusText(currentProduct.auditStatus) }}</el-descriptions-item>
            <el-descriptions-item label="审核来源">
              <el-tag :type="getAuditSourceType(currentProduct.auditSource)">
                {{ getAuditSourceText(currentProduct.auditSource) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="人工复核建议">
              {{ currentProduct.manualReviewRecommended ? '建议人工复核' : '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="上架状态">{{ getSaleStatusText(currentProduct.status) }}</el-descriptions-item>
            <el-descriptions-item label="审核备注">{{ currentProduct.auditComment || '--' }}</el-descriptions-item>
            <el-descriptions-item label="AI审核理由" :span="2">{{ currentProduct.aiAuditReason || '--' }}</el-descriptions-item>
          </el-descriptions>

          <div class="detail-block">
            <div class="detail-label">商品描述</div>
            <div class="detail-content">{{ currentProduct.description || '暂无描述' }}</div>
          </div>
        </div>
      </el-dialog>

      <el-dialog v-model="auditVisible" :title="auditMode === 'approve' ? '通过审核' : '驳回审核'" width="560px">
        <el-form label-width="90px">
          <el-form-item label="商品标题">
            <div>{{ currentProduct?.title || '--' }}</div>
          </el-form-item>
          <el-form-item label="AI结论">
            <div>{{ currentProduct?.aiAuditReason || currentProduct?.auditComment || '--' }}</div>
          </el-form-item>
          <el-form-item label="审核备注">
            <el-input
              v-model="auditComment"
              type="textarea"
              :rows="4"
              maxlength="300"
              show-word-limit
              :placeholder="auditMode === 'approve' ? '可选，填写通过说明' : '请填写驳回原因'"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="auditVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="submitAudit">
            {{ auditMode === 'approve' ? '确认通过' : '确认驳回' }}
          </el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminProducts, approveAdminProduct, rejectAdminProduct, aiReviewAdminProduct } from '@/api/admin'
import { formatDateTime } from '@/utils/time'
import {
  getProductAuditStatusType as getAuditStatusType,
  getProductAuditStatusText,
  getProductAuditSourceType as getAuditSourceType,
  getProductAuditSourceText as getAuditSourceText,
  getProductSaleStatusType as getSaleStatusType,
  getProductSaleStatusText as getSaleStatusText
} from '@/utils/status'
import {
  getProductMainImage as getMainImage,
  getProductPreviewImages as getPreviewImages
} from '@/utils/product'

const loading = ref(false)
const submitting = ref(false)
const aiReviewingId = ref(null)
const batchAiReviewing = ref(false)
const batchApproving = ref(false)
const tableRef = ref(null)
const products = ref([])
const selectedProducts = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const auditStatusFilter = ref('PENDING')
const keyword = ref('')
const detailVisible = ref(false)
const auditVisible = ref(false)
const currentProduct = ref(null)
const auditMode = ref('approve')
const auditComment = ref('')

const getAuditStatusText = (status) => getProductAuditStatusText(status, 'admin')
const formatTime = (time) => formatDateTime(time)

const buildBatchMessage = (successCount, failures, successText, failureText) => {
  if (!failures.length) {
    return `${successText}${successCount}条`
  }

  const failureSummary = failures
    .slice(0, 3)
    .map(({ title, message }) => `${title}：${message}`)
    .join('；')

  return `${successText}${successCount}条，${failureText}${failures.length}条${failureSummary ? `（${failureSummary}）` : ''}`
}

const handleSelectionChange = (selection) => {
  selectedProducts.value = selection
}

const selectAllCurrentPage = async () => {
  if (!products.value.length) return
  await nextTick()
  tableRef.value?.clearSelection()
  products.value.forEach((product) => {
    tableRef.value?.toggleRowSelection(product, true)
  })
}

const clearSelection = () => {
  tableRef.value?.clearSelection()
  selectedProducts.value = []
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const res = await getAdminProducts({
      page: page.value,
      size: size.value,
      auditStatus: auditStatusFilter.value || undefined,
      keyword: keyword.value || undefined
    })
    if (res.code === 200) {
      products.value = res.data.records || []
      clearSelection()
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchProducts()
}

const handleReset = () => {
  auditStatusFilter.value = 'PENDING'
  keyword.value = ''
  page.value = 1
  fetchProducts()
}

const handleSizeChange = () => {
  page.value = 1
  fetchProducts()
}

const openDetail = (product) => {
  currentProduct.value = product
  detailVisible.value = true
}

const openAudit = (product, mode) => {
  currentProduct.value = product
  auditMode.value = mode
  auditComment.value = mode === 'reject' ? (product.auditComment || '') : ''
  auditVisible.value = true
}

const handleAiReview = async (product) => {
  if (!product?.id || aiReviewingId.value || batchApproving.value) return
  aiReviewingId.value = product.id
  try {
    const res = await aiReviewAdminProduct(product.id)
    if (res.code === 200) {
      ElMessage.success('AI审核完成')
      if (currentProduct.value?.id === product.id) {
        currentProduct.value = res.data
      }
      fetchProducts()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || 'AI审核失败')
  } finally {
    aiReviewingId.value = null
  }
}

const handleBatchApprove = async () => {
  if (batchApproving.value || batchAiReviewing.value || aiReviewingId.value !== null) return
  if (!selectedProducts.value.length) {
    ElMessage.warning('请先勾选商品')
    return
  }

  const approvableProducts = selectedProducts.value.filter(product => product?.id && product.auditStatus !== 'APPROVED')
  const skippedCount = selectedProducts.value.length - approvableProducts.length

  if (!approvableProducts.length) {
    ElMessage.warning('所选商品无需再次通过')
    return
  }

  batchApproving.value = true
  const failures = []
  let successCount = 0

  try {
    for (const product of approvableProducts) {
      try {
        const res = await approveAdminProduct(product.id)
        if (res.code === 200) {
          successCount += 1
        } else {
          failures.push({
            title: product.title || `商品#${product.id}`,
            message: res.message || '审核通过失败'
          })
        }
      } catch (error) {
        failures.push({
          title: product.title || `商品#${product.id}`,
          message: error.response?.data?.message || '审核通过失败'
        })
      }
    }

    if (successCount > 0 || failures.length > 0) {
      const baseMessage = buildBatchMessage(successCount, failures, '已通过', '失败')
      const finalMessage = skippedCount > 0 ? `${baseMessage}，跳过${skippedCount}条` : baseMessage
      ElMessage[failures.length ? 'warning' : 'success'](finalMessage)
    }

    fetchProducts()
  } finally {
    batchApproving.value = false
  }
}

const handleBatchAiReview = async () => {
  if (batchAiReviewing.value || batchApproving.value || aiReviewingId.value !== null) return
  if (!selectedProducts.value.length) {
    ElMessage.warning('请先勾选商品')
    return
  }

  batchAiReviewing.value = true
  const failures = []
  let successCount = 0

  try {
    for (const product of selectedProducts.value) {
      if (!product?.id) {
        failures.push({
          title: product?.title || `商品#${product?.id || '--'}`,
          message: '缺少商品ID'
        })
        continue
      }

      try {
        const res = await aiReviewAdminProduct(product.id)
        if (res.code === 200) {
          successCount += 1
          if (currentProduct.value?.id === product.id) {
            currentProduct.value = res.data
          }
        } else {
          failures.push({
            title: product.title || `商品#${product.id}`,
            message: res.message || 'AI审核失败'
          })
        }
      } catch (error) {
        failures.push({
          title: product.title || `商品#${product.id}`,
          message: error.response?.data?.message || 'AI审核失败'
        })
      }
    }

    if (successCount > 0 || failures.length > 0) {
      ElMessage[failures.length ? 'warning' : 'success'](
        buildBatchMessage(successCount, failures, '已完成AI审核', '失败')
      )
    }

    fetchProducts()
  } finally {
    batchAiReviewing.value = false
  }
}

const submitAudit = async () => {
  if (!currentProduct.value) return
  if (auditMode.value === 'reject' && !auditComment.value.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }

  submitting.value = true
  try {
    const request = auditMode.value === 'approve'
      ? approveAdminProduct(currentProduct.value.id, auditComment.value.trim() || undefined)
      : rejectAdminProduct(currentProduct.value.id, auditComment.value.trim())

    const res = await request
    if (res.code === 200) {
      ElMessage.success(auditMode.value === 'approve' ? '审核通过' : '已驳回')
      auditVisible.value = false
      fetchProducts()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '审核操作失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
.table-card {
  padding: 14px;
}

.product-cell {
  display: flex;
  gap: 12px;
  align-items: center;
}

.product-thumb {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  flex-shrink: 0;
}

.product-text {
  min-width: 0;
}

.product-title {
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 6px;
}

.product-desc {
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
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

.detail-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-block {
  border: 1px solid var(--border-soft);
  border-radius: var(--radius-md);
  padding: 14px;
  background: var(--surface-soft);
}

.detail-label {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

.detail-content {
  color: var(--text-secondary);
  white-space: pre-wrap;
  line-height: 1.6;
}
</style>
