<template>
  <div class="page-shell">
    <div class="container page-container--narrow">
      <div class="page-header">
        <h1 class="page-title">我的订单</h1>
      </div>

      <div class="toolbar section-card">
        <el-select
          v-model="statusFilter"
          clearable
          placeholder="全部状态"
          @change="handleFilterChange"
        >
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </div>

      <div v-loading="loading" class="order-list list-card">
        <div
          v-for="order in orders"
          :key="order.id"
          class="order-item"
        >
          <div class="order-main">
            <div class="order-top">
              <div class="order-title-wrap">
                <div class="order-title">{{ order.productTitle || '未命名订单' }}</div>
                <div class="order-no">订单号：{{ order.orderNo }}</div>
              </div>

              <div class="order-tags">
                <el-tag :type="getDisplayOrderStatusType(order)" effect="light">
                  {{ getDisplayOrderStatusText(order) }}
                </el-tag>
                <el-tag :type="getPaymentStatusType(order.paymentStatus)" effect="light">
                  {{ getPaymentStatusText(order.paymentStatus) }}
                </el-tag>
                <el-tag
                  v-if="order.refundStatus && order.refundStatus !== 'NONE'"
                  :type="getDisplayRefundStatusType(order)"
                  effect="light"
                >
                  {{ getDisplayRefundStatusText(order) }}
                </el-tag>
              </div>
            </div>

            <div class="order-meta">
              <span>角色：{{ getRoleText(order) }}</span>
              <span>对方：{{ getCounterpartyName(order) }}</span>
              <span>金额：￥{{ formatMoney(order.price) }}</span>
              <span>地点：{{ order.tradeLocation || '--' }}</span>
              <span>时间：{{ formatDateTime(order.tradeTime) }}</span>
            </div>

            <div class="order-meta">
              <span>创建时间：{{ formatDateTime(order.createTime) }}</span>
              <span v-if="order.paidTime">支付时间：{{ formatDateTime(order.paidTime) }}</span>
              <span v-if="order.refundTime">退款时间：{{ formatDateTime(order.refundTime) }}</span>
              <span v-if="order.refundAmount">退款金额：￥{{ formatMoney(order.refundAmount) }}</span>
            </div>

            <div v-if="isForcedRefund(order)" class="refund-box">
              <div class="refund-title">平台处理结果</div>
              <div class="refund-content">
                <span>该订单已由管理员强制退款，当前交易已终止。</span>
                <span v-if="order.refundAmount">退款金额：￥{{ formatMoney(order.refundAmount) }}</span>
                <span v-if="order.refundTime">退款时间：{{ formatDateTime(order.refundTime) }}</span>
              </div>
            </div>

            <div v-if="order.review" class="review-box">
              <div class="review-title">我的评价</div>
              <div class="review-content">
                <span>评分：{{ order.review.rating }}/5</span>
                <span v-if="order.review.content">内容：{{ order.review.content }}</span>
              </div>
            </div>
          </div>

          <div class="order-actions">
            <el-button
              v-if="canPay(order)"
              size="small"
              type="primary"
              :loading="actionLoadingMap[`pay-${order.id}`] === true"
              @click="handlePay(order)"
            >
              立即支付
            </el-button>

            <el-button
              v-if="canConfirm(order)"
              size="small"
              :loading="actionLoadingMap[`confirm-${order.id}`] === true"
              @click="handleConfirm(order)"
            >
              确认交易
            </el-button>

            <el-button
              v-if="canCancel(order)"
              size="small"
              type="danger"
              plain
              :loading="actionLoadingMap[`cancel-${order.id}`] === true"
              @click="handleCancel(order)"
            >
              取消订单
            </el-button>

            <el-button
              v-if="canReview(order)"
              size="small"
              plain
              @click="openReviewDialog(order)"
            >
              去评价
            </el-button>

            <el-button
              v-if="canReport(order)"
              size="small"
              type="danger"
              plain
              @click="openReportDialog(order)"
            >
              投诉
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />

      <div v-if="total > pageSize" class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchOrders"
        />
      </div>
    </div>

    <el-dialog v-model="reviewDialogVisible" title="订单评价" width="460px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" :max="5" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            placeholder="请输入评价内容"
          />
        </el-form-item>
        <el-form-item label="标签">
          <el-input
            v-model="reviewForm.tags"
            placeholder="可填写逗号分隔的标签，如：沟通顺畅,发货及时"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="handleSubmitReview">
          提交评价
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportDialogVisible" title="发起投诉" width="500px">
      <el-form :model="reportForm" label-width="88px">
        <el-form-item label="订单编号">
          <div>{{ currentReportOrder?.orderNo || '--' }}</div>
        </el-form-item>
        <el-form-item label="投诉原因" required>
          <el-select v-model="reportForm.reason" placeholder="请选择投诉原因" style="width: 100%">
            <el-option label="商品与描述不符" value="商品与描述不符" />
            <el-option label="卖家失联/沟通异常" value="卖家失联/沟通异常" />
            <el-option label="交易未按约定进行" value="交易未按约定进行" />
            <el-option label="退款纠纷" value="退款纠纷" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input
            v-model="reportForm.description"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请说明投诉情况，便于平台核对处理"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="reportDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="reportSubmitting" @click="handleSubmitReport">
          提交投诉
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { createReport } from '@/api/report'
import {
    cancelOrder,
  confirmOrder,
  getMyOrders,
  payOrder,
    submitOrderReview
} from '@/api/chat'

const userStore = useUserStore()

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const statusFilter = ref('')
const actionLoadingMap = reactive({})

const reviewDialogVisible = ref(false)
const reviewSubmitting = ref(false)
const currentReviewOrderId = ref(null)
const reviewForm = reactive({
  rating: 5,
  content: '',
  tags: ''
})

const reportDialogVisible = ref(false)
const reportSubmitting = ref(false)
const currentReportOrder = ref(null)
const reportForm = reactive({
  reason: '',
  description: ''
})

const currentUserId = computed(() => userStore.userInfo?.id)

const statusOptions = [
  { label: '待处理', value: 'PENDING' },
  { label: '已确认', value: 'CONFIRMED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

const ORDER_STATUS_TEXT = {
  PENDING: '待处理',
  CONFIRMED: '已确认',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  REFUNDED: '退款完成'
}

const ORDER_STATUS_TYPE = {
  PENDING: 'warning',
  CONFIRMED: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'info',
  REFUNDED: 'success'
}

const PAYMENT_STATUS_TEXT = {
  UNPAID: '未支付',
  PAID: '已支付',
  REFUNDED: '已退款'
}

const PAYMENT_STATUS_TYPE = {
  UNPAID: 'info',
  PAID: 'success',
  REFUNDED: 'warning'
}

const REFUND_STATUS_TEXT = {
  NONE: '无退款',
  APPLYING: '退款申请中',
  APPROVED: '退款已同意',
  REJECTED: '退款已拒绝'
}

const REFUND_STATUS_TYPE = {
  NONE: 'info',
  APPLYING: 'warning',
  APPROVED: 'success',
  REJECTED: 'danger'
}

const isRefundedOrder = (order) =>
  order?.paymentStatus === 'REFUNDED' || order?.refundStatus === 'APPROVED'

const isForcedRefund = (order) =>
  isRefundedOrder(order) && !!order?.rejectedBy

const getOrderStatusText = (status) => ORDER_STATUS_TEXT[status] || status || '--'
const getOrderStatusType = (status) => ORDER_STATUS_TYPE[status] || 'info'
const getPaymentStatusText = (status) => PAYMENT_STATUS_TEXT[status] || status || '--'
const getPaymentStatusType = (status) => PAYMENT_STATUS_TYPE[status] || 'info'
const getRefundStatusText = (status) => REFUND_STATUS_TEXT[status] || status || '--'
const getRefundStatusType = (status) => REFUND_STATUS_TYPE[status] || 'info'

const getDisplayOrderStatusText = (order) => {
  if (isForcedRefund(order)) {
    return '已强制退款'
  }
  if (isRefundedOrder(order)) {
    return '已退款'
  }
  return getOrderStatusText(order?.status)
}

const getDisplayOrderStatusType = (order) =>
  isRefundedOrder(order) ? 'success' : getOrderStatusType(order?.status)

const getDisplayRefundStatusText = (order) =>
  isForcedRefund(order) ? '管理员已退款' : getRefundStatusText(order?.refundStatus)

const getDisplayRefundStatusType = (order) =>
  isForcedRefund(order) ? 'danger' : getRefundStatusType(order?.refundStatus)

const formatMoney = (value) => {
  if (value === null || value === undefined || value === '') {
    return '0.00'
  }
  return Number(value).toFixed(2)
}

const formatDateTime = (value) => {
  if (!value) {
    return '--'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const hh = String(date.getHours()).padStart(2, '0')
  const mm = String(date.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${d} ${hh}:${mm}`
}

const isBuyer = (order) => order?.buyerId === currentUserId.value
const isSeller = (order) => order?.sellerId === currentUserId.value

const getRoleText = (order) => {
  if (isBuyer(order)) {
    return '买家'
  }
  if (isSeller(order)) {
    return '卖家'
  }
  return '--'
}

const getCounterpartyName = (order) => {
  if (isBuyer(order)) {
    return order?.seller?.nickname || order?.seller?.username || '--'
  }
  if (isSeller(order)) {
    return order?.buyer?.nickname || order?.buyer?.username || '--'
  }
  return '--'
}

const canPay = (order) =>
  isBuyer(order) &&
  order.paymentStatus === 'UNPAID' &&
  order.status !== 'CANCELLED' &&
  order.status !== 'COMPLETED'

const canConfirm = (order) =>
  order.paymentStatus === 'PAID' &&
  order.status !== 'COMPLETED' &&
  order.status !== 'CANCELLED' &&
  order.refundStatus !== 'APPLYING' &&
  order.refundStatus !== 'APPROVED' &&
  ((isBuyer(order) && order.buyerConfirmed !== 1) || (isSeller(order) && order.sellerConfirmed !== 1))

const canCancel = (order) =>
  order.status !== 'COMPLETED' &&
  order.status !== 'CANCELLED' &&
  order.paymentStatus !== 'PAID' &&
  order.refundStatus !== 'APPLYING'

const canReview = (order) =>
  isBuyer(order) && order.status === 'COMPLETED' && !order.review

const canReport = (order) =>
  isBuyer(order) &&
  !!order?.id &&
  order.status === 'COMPLETED' &&
  order.paymentStatus === 'PAID' &&
  order.refundStatus !== 'APPROVED'

const setActionLoading = (key, value) => {
  actionLoadingMap[key] = value
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getMyOrders({
      page: page.value,
      size: pageSize.value,
      status: statusFilter.value || undefined
    })
    if (res.code === 200) {
      orders.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  page.value = 1
  fetchOrders()
}

const handlePay = async (order) => {
  const key = `pay-${order.id}`
  setActionLoading(key, true)
  try {
    const res = await payOrder(order.id, order.price)
    if (res.code === 200) {
      ElMessage.success(res.message || '支付成功')
      fetchOrders()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '支付失败')
  } finally {
    setActionLoading(key, false)
  }
}

const handleConfirm = async (order) => {
  const key = `confirm-${order.id}`
  setActionLoading(key, true)
  try {
    const res = await confirmOrder(order.id)
    if (res.code === 200) {
      ElMessage.success(res.message || '确认成功')
      fetchOrders()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '确认交易失败')
  } finally {
    setActionLoading(key, false)
  }
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('取消后订单将不可恢复，是否继续？', '取消订单', {
      type: 'warning',
      confirmButtonText: '确认取消',
      cancelButtonText: '返回'
    })
  } catch {
    return
  }

  const key = `cancel-${order.id}`
  setActionLoading(key, true)
  try {
    const res = await cancelOrder(order.id)
    if (res.code === 200) {
      ElMessage.success(res.message || '订单已取消')
      fetchOrders()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '取消订单失败')
  } finally {
    setActionLoading(key, false)
  }
}

const openReviewDialog = (order) => {
  currentReviewOrderId.value = order.id
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewForm.tags = ''
  reviewDialogVisible.value = true
}

const openReportDialog = (order) => {
  currentReportOrder.value = order
  reportForm.reason = ''
  reportForm.description = ''
  reportDialogVisible.value = true
}

const handleSubmitReview = async () => {
  if (!currentReviewOrderId.value) {
    return
  }
  if (!reviewForm.rating) {
    ElMessage.warning('请选择评分')
    return
  }

  reviewSubmitting.value = true
  try {
    const res = await submitOrderReview(currentReviewOrderId.value, {
      orderId: currentReviewOrderId.value,
      rating: reviewForm.rating,
      content: reviewForm.content,
      tags: reviewForm.tags
    })
    if (res.code === 200) {
      ElMessage.success(res.message || '评价成功')
      reviewDialogVisible.value = false
      fetchOrders()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '提交评价失败')
  } finally {
    reviewSubmitting.value = false
  }
}

const handleSubmitReport = async () => {
  if (!currentReportOrder.value?.id) {
    ElMessage.warning('缺少订单信息，无法发起投诉')
    return
  }
  if (!reportForm.reason) {
    ElMessage.warning('请选择投诉原因')
    return
  }

  reportSubmitting.value = true
  try {
    const res = await createReport({
      orderId: currentReportOrder.value.id,
      reason: reportForm.reason,
      description: reportForm.description
    })
    if (res.code === 200) {
      ElMessage.success(res.message || '投诉提交成功')
      reportDialogVisible.value = false
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '投诉提交失败')
  } finally {
    reportSubmitting.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.toolbar {
  padding: 16px;
  margin-bottom: 16px;
}

.order-list {
  overflow: hidden;
}

.order-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 20px;
  border-bottom: 1px solid var(--border-soft);
}

.order-item:last-child {
  border-bottom: none;
}

.order-main {
  flex: 1;
  min-width: 0;
}

.order-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 10px;
}

.order-title-wrap {
  min-width: 0;
}

.order-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 4px;
}

.order-no {
  font-size: 12px;
  color: var(--text-muted);
}

.order-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.order-meta {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.order-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

.refund-box,
.review-box {
  margin-top: 12px;
  padding: 12px 14px;
  border: 1px solid var(--border-soft);
  border-radius: 12px;
}

.refund-box {
  background: #fff3f0;
}

.review-box {
  background: #fff8f4;
}

.refund-title,
.review-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 6px;
}

.refund-content,
.review-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: var(--text-secondary);
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .order-item {
    flex-direction: column;
  }

  .order-top {
    flex-direction: column;
  }

  .order-tags {
    justify-content: flex-start;
  }

  .order-actions {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
  }
}
</style>
