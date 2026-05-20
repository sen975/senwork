<template>
  <div class="page-shell">
    <div class="container page-container--narrow">
      <div class="page-header">
        <h1 class="page-title">我的投诉</h1>
        <p class="page-subtitle">查看订单投诉处理结果，并在 AI 驳回后发起二次申诉。</p>
      </div>

      <div class="toolbar section-card">
        <el-input
          v-model="orderIdKeyword"
          placeholder="按订单ID筛选"
          clearable
          style="width: 220px"
        />
        <el-button type="primary" @click="handleFilter">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <div v-loading="loading" class="report-list list-card">
        <div
          v-for="report in reports"
          :key="report.id"
          class="report-item"
        >
          <div class="report-main">
            <div class="report-top">
              <div class="report-title-wrap">
                <div class="report-title">{{ report.reason || '未命名投诉' }}</div>
                <div class="report-no">投诉ID：{{ report.id }}　订单ID：{{ report.orderId || '--' }}</div>
              </div>

              <div class="report-tags">
                <el-tag :type="getReportAppealTagType(report.appealLevel)">
                  {{ getReportAppealLevelText(report.appealLevel) }}
                </el-tag>
                <el-tag :type="getReportStatusType(report.status)">
                  {{ getReportStatusText(report.status) }}
                </el-tag>
                <el-tag :type="getReportDecisionSourceType(report.decisionSource)">
                  {{ getReportDecisionSourceText(report.decisionSource) }}
                </el-tag>
              </div>
            </div>

            <div class="report-meta">
              <span>被投诉对象：{{ report.reportedUser?.nickname || report.reportedUser?.username || '--' }}</span>
              <span>创建时间：{{ formatTime(report.createTime) }}</span>
              <span v-if="report.relatedOrder">订单状态：{{ report.relatedOrder.status || '--' }}</span>
            </div>

            <div class="report-detail-box">
              <div class="detail-label">投诉说明</div>
              <div class="detail-content">{{ report.description || '暂无补充说明' }}</div>
            </div>

            <div class="report-detail-box">
              <div class="detail-label">当前处理结果</div>
              <div class="detail-content">
                {{ report.handleResult || report.aiDecisionReason || '暂无处理结果' }}
              </div>
            </div>

            <div v-if="report.parentReport" class="report-detail-box">
              <div class="detail-label">首次投诉结论</div>
              <div class="detail-content">
                {{ report.parentReport.handleResult || report.parentReport.aiDecisionReason || '--' }}
              </div>
            </div>
          </div>

          <div class="report-actions">
            <el-button
              v-if="report.canAppeal"
              size="small"
              type="warning"
              @click="openAppealDialog(report)"
            >
              发起二次申诉
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && reports.length === 0" description="暂无投诉记录" />

      <div v-if="total > pageSize" class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchReports"
        />
      </div>
    </div>

    <el-dialog v-model="appealVisible" title="发起二次申诉" width="520px">
      <el-form :model="appealForm" label-width="88px">
        <el-form-item label="首次投诉">
          <div>{{ currentReport?.reason || '--' }}</div>
        </el-form-item>
        <el-form-item label="申诉原因" required>
          <el-input v-model="appealForm.reason" placeholder="请输入二次申诉原因" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input
            v-model="appealForm.description"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请补充更完整的证据或说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="appealVisible = false">取消</el-button>
        <el-button type="primary" :loading="appealSubmitting" @click="submitAppeal">
          提交申诉
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createReportAppeal, getMyReports } from '@/api/report'
import { formatDateTime } from '@/utils/time'
import {
  getReportStatusType,
  getReportStatusText,
  getReportDecisionSourceType,
  getReportDecisionSourceText,
  getReportAppealLevelText
} from '@/utils/status'

const loading = ref(false)
const reports = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const orderIdKeyword = ref('')

const appealVisible = ref(false)
const appealSubmitting = ref(false)
const currentReport = ref(null)
const appealForm = reactive({
  reason: '',
  description: ''
})

const formatTime = (time) => formatDateTime(time)

const getReportAppealTagType = (level) => (level === 2 ? 'danger' : 'warning')

const fetchReports = async () => {
  loading.value = true
  try {
    const orderId = orderIdKeyword.value ? Number(orderIdKeyword.value) : undefined
    const res = await getMyReports({
      page: page.value,
      size: pageSize.value,
      orderId: Number.isNaN(orderId) ? undefined : orderId
    })
    if (res.code === 200) {
      reports.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取投诉记录失败')
  } finally {
    loading.value = false
  }
}

const handleFilter = () => {
  page.value = 1
  fetchReports()
}

const handleReset = () => {
  orderIdKeyword.value = ''
  page.value = 1
  fetchReports()
}

const openAppealDialog = (report) => {
  currentReport.value = report
  appealForm.reason = ''
  appealForm.description = ''
  appealVisible.value = true
}

const submitAppeal = async () => {
  if (!currentReport.value?.id) return
  if (!appealForm.reason) {
    ElMessage.warning('请输入申诉原因')
    return
  }
  appealSubmitting.value = true
  try {
    const res = await createReportAppeal(currentReport.value.id, {
      reason: appealForm.reason,
      description: appealForm.description
    })
    if (res.code === 200) {
      ElMessage.success(res.message || '二次申诉提交成功')
      appealVisible.value = false
      await fetchReports()
    } else {
      ElMessage.error(res.message || '二次申诉提交失败')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '二次申诉提交失败')
  } finally {
    appealSubmitting.value = false
  }
}

onMounted(() => {
  fetchReports()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 16px;
  margin-bottom: 16px;
}

.report-list {
  overflow: hidden;
}

.report-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 20px;
  border-bottom: 1px solid var(--border-soft);
}

.report-item:last-child {
  border-bottom: none;
}

.report-main {
  flex: 1;
  min-width: 0;
}

.report-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 10px;
}

.report-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 4px;
}

.report-no {
  font-size: 12px;
  color: var(--text-muted);
}

.report-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.report-meta {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.report-detail-box {
  margin-top: 10px;
  padding: 12px 14px;
  background: #fff8f4;
  border: 1px solid var(--border-soft);
  border-radius: 12px;
}

.detail-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 6px;
}

.detail-content {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.7;
}

.report-actions {
  flex-shrink: 0;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .toolbar {
    flex-wrap: wrap;
  }

  .report-item,
  .report-top {
    flex-direction: column;
  }
}
</style>
