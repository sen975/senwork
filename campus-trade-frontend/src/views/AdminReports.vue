<template>
  <div class="page-shell">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">投诉处理</h1>
        <p class="page-subtitle">查看用户投诉，记录处理结果，并对被投诉账号执行人工干预。</p>
      </div>

      <div class="filter-bar">
        <el-select v-model="statusFilter" placeholder="处理状态" clearable style="width: 180px">
          <el-option label="待处理" value="PENDING" />
          <el-option label="处理中" value="PROCESSING" />
          <el-option label="已解决" value="RESOLVED" />
          <el-option label="已拒绝" value="REJECTED" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button :disabled="loading || !reports.length" @click="selectAllCurrentPage">当前页全选</el-button>
        <el-button :disabled="!selectedReports.length" @click="clearSelection">清空勾选</el-button>
        <el-button
          type="warning"
          :loading="batchAiReviewing"
          :disabled="batchAiReviewing || aiReviewingId !== null || !selectedReports.length"
          @click="handleBatchAiReview"
        >
          批量AI核对
        </el-button>
      </div>

      <div class="list-card table-card">
        <el-table
          ref="tableRef"
          v-loading="loading"
          :data="reports"
          stripe
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="48" />
          <el-table-column label="订单号" min-width="170">
            <template #default="{ row }">
              {{ row.relatedOrder?.orderNo || '--' }}
            </template>
          </el-table-column>
          <el-table-column label="投诉层级" width="110">
            <template #default="{ row }">
              {{ getReportAppealLevelText(row.appealLevel) }}
            </template>
          </el-table-column>
          <el-table-column label="处理来源" width="120">
            <template #default="{ row }">
              <el-tag :type="getDecisionSourceType(row.decisionSource)" effect="plain">
                {{ getDecisionSourceText(row.decisionSource) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="举报人" min-width="120">
            <template #default="{ row }">
              {{ row.reporter?.nickname || row.reporter?.username || '--' }}
            </template>
          </el-table-column>
          <el-table-column label="被投诉用户" min-width="140">
            <template #default="{ row }">
              {{ row.reportedUser?.nickname || row.reportedUser?.username || '--' }}
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="投诉原因" min-width="160" show-overflow-tooltip />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="AI首审说明" min-width="220" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.aiDecisionReason || row.parentReport?.aiDecisionReason || '--' }}
            </template>
          </el-table-column>
          <el-table-column label="处理人" min-width="120">
            <template #default="{ row }">
              {{ row.handler?.nickname || row.handler?.username || '--' }}
            </template>
          </el-table-column>
          <el-table-column label="提交时间" min-width="170">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <div class="table-actions">
                <el-button
                  v-if="canAiReview(row)"
                  link
                  type="warning"
                  :loading="aiReviewingId === row.id"
                  :disabled="batchAiReviewing"
                  @click="handleAiReview(row)"
                >AI核对</el-button>
                <el-button link type="primary" @click="openDetail(row)">详情</el-button>
                <el-button link type="danger" @click="openHandle(row)">处理</el-button>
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
            @current-change="fetchReports"
            @size-change="handleSizeChange"
          />
        </div>
      </div>

      <el-dialog v-model="detailVisible" title="投诉详情" width="820px">
        <div v-if="currentReport" class="report-detail">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">{{ currentReport.relatedOrder?.orderNo || '--' }}</el-descriptions-item>
            <el-descriptions-item label="商品">{{ currentReport.relatedOrder?.productTitle || '--' }}</el-descriptions-item>
            <el-descriptions-item label="举报人">{{ currentReport.reporter?.nickname || currentReport.reporter?.username || '--' }}</el-descriptions-item>
            <el-descriptions-item label="被投诉用户">{{ currentReport.reportedUser?.nickname || currentReport.reportedUser?.username || '--' }}</el-descriptions-item>
            <el-descriptions-item label="投诉层级">{{ getReportAppealLevelText(currentReport.appealLevel) }}</el-descriptions-item>
            <el-descriptions-item label="处理来源">
              <el-tag :type="getDecisionSourceType(currentReport.decisionSource)">
                {{ getDecisionSourceText(currentReport.decisionSource) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="投诉原因">{{ currentReport.reason || '--' }}</el-descriptions-item>
            <el-descriptions-item label="当前状态">{{ getStatusText(currentReport.status) }}</el-descriptions-item>
            <el-descriptions-item label="处理人">{{ currentReport.handler?.nickname || currentReport.handler?.username || '--' }}</el-descriptions-item>
            <el-descriptions-item label="处理结果">{{ currentReport.handleResult || '--' }}</el-descriptions-item>
            <el-descriptions-item label="AI首审说明" :span="2">{{ currentReport.aiDecisionReason || '--' }}</el-descriptions-item>
            <el-descriptions-item v-if="currentReport.parentReport" label="首次投诉原因" :span="2">
              {{ currentReport.parentReport.reason || '--' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="currentReport.parentReport" label="首次处理结论" :span="2">
              {{ currentReport.parentReport.handleResult || currentReport.parentReport.aiDecisionReason || '--' }}
            </el-descriptions-item>
            <el-descriptions-item label="是否终局">{{ currentReport.finalized ? '是' : '否' }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatTime(currentReport.updateTime) }}</el-descriptions-item>
          </el-descriptions>
          <div class="detail-block">
            <div class="detail-label">详细描述</div>
            <div class="detail-content">{{ currentReport.description || '暂无补充说明' }}</div>
          </div>
        </div>
      </el-dialog>

      <el-dialog v-model="handleVisible" title="处理投诉" width="560px">
        <el-form :model="handleForm" label-width="110px">
          <el-form-item label="投诉层级">
            <div>{{ getReportAppealLevelText(currentReport?.appealLevel) }}</div>
          </el-form-item>
          <el-form-item label="当前来源">
            <div>{{ getDecisionSourceText(currentReport?.decisionSource) }}</div>
          </el-form-item>
          <el-form-item v-if="currentReport?.parentReport" label="AI首审结论">
            <div>{{ currentReport.parentReport.handleResult || currentReport.parentReport.aiDecisionReason || '--' }}</div>
          </el-form-item>
          <el-form-item label="处理状态">
            <el-select v-model="handleForm.status">
              <el-option label="待处理" value="PENDING" />
              <el-option label="处理中" value="PROCESSING" />
              <el-option label="已解决" value="RESOLVED" />
              <el-option label="已拒绝" value="REJECTED" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理结果">
            <el-input
              v-model="handleForm.handleResult"
              type="textarea"
              :rows="4"
              maxlength="300"
              show-word-limit
              placeholder="记录管理员处理意见"
            />
          </el-form-item>
          <el-form-item label="信用分调整">
            <el-input-number v-model="handleForm.creditDelta" :min="-100" :max="100" :step="1" />
          </el-form-item>
          <el-form-item label="账号处理">
            <el-select v-model="handleForm.reportedUserStatus" clearable placeholder="不调整账号状态">
              <el-option label="恢复正常" :value="1" />
              <el-option label="禁用账号" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="handleForm.reportedUserStatus === 0" label="强制退款">
            <el-switch
              v-model="handleForm.forceRefund"
              active-text="封禁后强制退款"
              inactive-text="仅封禁账号"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="handleVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="submitHandle">保存处理结果</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminReports, handleAdminReport, aiReviewAdminReport } from '@/api/admin'
import { formatDateTime } from '@/utils/time'
import {
  getReportStatusType as getStatusType,
  getReportStatusText as getStatusText,
  getReportDecisionSourceType as getDecisionSourceType,
  getReportDecisionSourceText as getDecisionSourceText,
  getReportAppealLevelText
} from '@/utils/status'

const loading = ref(false)
const submitting = ref(false)
const aiReviewingId = ref(null)
const batchAiReviewing = ref(false)
const tableRef = ref(null)
const reports = ref([])
const selectedReports = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const statusFilter = ref('')
const detailVisible = ref(false)
const handleVisible = ref(false)
const currentReport = ref(null)
const handleForm = ref({
  status: 'PROCESSING',
  handleResult: '',
  creditDelta: 0,
  reportedUserStatus: null,
  forceRefund: false
})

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
  selectedReports.value = selection
}

const canAiReview = (report) => report
  && report.appealLevel === 1
  && !report.finalized
  && !!report.orderId
  && !(String(report.decisionSource || '').toUpperCase() === 'ADMIN' && report.handlerId != null)

const selectAllCurrentPage = async () => {
  if (!reports.value.length) return
  await nextTick()
  tableRef.value?.clearSelection()
  reports.value.forEach((report) => {
    tableRef.value?.toggleRowSelection(report, true)
  })
}

const clearSelection = () => {
  tableRef.value?.clearSelection()
  selectedReports.value = []
}

const fetchReports = async () => {
  loading.value = true
  try {
    const res = await getAdminReports({
      page: page.value,
      size: size.value,
      status: statusFilter.value || undefined
    })
    if (res.code === 200) {
      reports.value = res.data.records || []
      clearSelection()
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取投诉列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchReports()
}

const handleReset = () => {
  statusFilter.value = ''
  page.value = 1
  fetchReports()
}

const handleSizeChange = () => {
  page.value = 1
  fetchReports()
}

const openDetail = (report) => {
  currentReport.value = report
  detailVisible.value = true
}

const openHandle = (report) => {
  currentReport.value = report
  handleForm.value = {
    status: report.status || 'PROCESSING',
    handleResult: report.handleResult || '',
    creditDelta: 0,
    reportedUserStatus: null,
    forceRefund: false
  }
  handleVisible.value = true
}

const handleAiReview = async (report) => {
  if (!report?.id || aiReviewingId.value) return
  aiReviewingId.value = report.id
  try {
    const res = await aiReviewAdminReport(report.id)
    if (res.code === 200) {
      ElMessage.success('AI核对完成')
      if (currentReport.value?.id === report.id) {
        currentReport.value = res.data
      }
      fetchReports()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || 'AI核对失败')
  } finally {
    aiReviewingId.value = null
  }
}

const handleBatchAiReview = async () => {
  if (batchAiReviewing.value || aiReviewingId.value !== null) return
  if (!selectedReports.value.length) {
    ElMessage.warning('请先勾选投诉记录')
    return
  }

  const reviewableReports = selectedReports.value.filter(canAiReview)
  const invalidReports = selectedReports.value.filter(report => !canAiReview(report))

  if (!reviewableReports.length) {
    ElMessage.warning('所选投诉记录均不支持AI核对')
    return
  }

  batchAiReviewing.value = true
  const failures = invalidReports.map((report) => ({
    title: report.reason || `投诉#${report.id || '--'}`,
    message: '当前记录不支持AI核对'
  }))
  let successCount = 0

  try {
    for (const report of reviewableReports) {
      if (!report?.id) {
        failures.push({
          title: report?.reason || `投诉#${report?.id || '--'}`,
          message: '缺少投诉ID'
        })
        continue
      }

      try {
        const res = await aiReviewAdminReport(report.id)
        if (res.code === 200) {
          successCount += 1
          if (currentReport.value?.id === report.id) {
            currentReport.value = res.data
          }
        } else {
          failures.push({
            title: report.reason || `投诉#${report.id}`,
            message: res.message || 'AI核对失败'
          })
        }
      } catch (error) {
        failures.push({
          title: report.reason || `投诉#${report.id}`,
          message: error.response?.data?.message || 'AI核对失败'
        })
      }
    }

    if (successCount > 0 || failures.length > 0) {
      ElMessage[failures.length ? 'warning' : 'success'](
        buildBatchMessage(successCount, failures, '已完成AI核对', '失败')
      )
    }

    fetchReports()
  } finally {
    batchAiReviewing.value = false
  }
}

const submitHandle = async () => {
  if (!currentReport.value) return
  if (!handleForm.value.status) {
    ElMessage.warning('请选择处理状态')
    return
  }

  submitting.value = true
  try {
    const res = await handleAdminReport(currentReport.value.id, {
      status: handleForm.value.status,
      handleResult: handleForm.value.handleResult,
      creditDelta: handleForm.value.creditDelta || 0,
      reportedUserStatus: handleForm.value.reportedUserStatus,
      forceRefund: handleForm.value.forceRefund === true
    })
    if (res.code === 200) {
      ElMessage.success(res.message || '处理成功')
      handleVisible.value = false
      currentReport.value = res.data
      await fetchReports()
    } else {
      ElMessage.error(res.message || '保存处理结果失败')
    }
  } catch (error) {
    console.error('处理投诉失败', error)
    ElMessage.error(error.response?.data?.message || '保存处理结果失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchReports()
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

.report-detail {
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