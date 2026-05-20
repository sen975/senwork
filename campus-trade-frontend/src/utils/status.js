const ORDER_STATUS_TYPES = {
  PENDING: 'warning',
  CONFIRMED: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'info'
}

const ORDER_STATUS_TEXTS = {
  PENDING: '待交易',
  CONFIRMED: '已确认',
  COMPLETED: '已完成',
  CANCELLED: '已拒绝'
}

const PAYMENT_STATUS_TYPES = {
  UNPAID: 'info',
  PAID: 'success',
  REFUNDED: 'warning'
}

const PAYMENT_STATUS_TEXTS = {
  UNPAID: '未付款',
  PAID: '已付款',
  REFUNDED: '已退款'
}

const REFUND_STATUS_TYPES = {
  APPLYING: 'warning',
  APPROVED: 'success',
  REJECTED: 'danger'
}

const REFUND_STATUS_TEXTS = {
  NONE: '无退款',
  APPLYING: '退款申请中',
  APPROVED: '退款已同意',
  REJECTED: '退款已拒绝'
}

const REPORT_STATUS_TYPES = {
  PENDING: 'warning',
  PROCESSING: 'primary',
  RESOLVED: 'success',
  REJECTED: 'info'
}

const REPORT_STATUS_TEXTS = {
  PENDING: '待处理',
  PROCESSING: '处理中',
  RESOLVED: '已解决',
  REJECTED: '已拒绝'
}

const REPORT_DECISION_SOURCE_TYPES = {
  AI: 'warning',
  ADMIN: 'success'
}

const REPORT_DECISION_SOURCE_TEXTS = {
  AI: 'AI首审',
  ADMIN: '管理员处理'
}

const PRODUCT_AUDIT_STATUS_TYPES = {
  PENDING: 'warning',
  APPROVED: 'success',
  REJECTED: 'danger'
}

const PRODUCT_AUDIT_STATUS_TEXTS = {
  admin: {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  },
  mine: {
    PENDING: '待审核',
    APPROVED: '审核通过',
    REJECTED: '审核驳回'
  }
}

const PRODUCT_AUDIT_SOURCE_TYPES = {
  AI: 'warning',
  ADMIN: 'success'
}

const PRODUCT_AUDIT_SOURCE_TEXTS = {
  AI: 'AI直审',
  ADMIN: '人工复核'
}

const PRODUCT_SALE_STATUS_TYPES = {
  ON_SALE: 'success',
  OFF_SHELF: 'info',
  SOLD: 'danger'
}

const PRODUCT_SALE_STATUS_TEXTS = {
  ON_SALE: '在售中',
  OFF_SHELF: '已下架',
  SOLD: '已售出'
}

const getType = (map, status, fallback = 'info') => map[status] || fallback
const getText = (map, status, fallback = status) => map[status] || fallback

export const getOrderStatusType = (status) => getType(ORDER_STATUS_TYPES, status)
export const getOrderStatusText = (status) => getText(ORDER_STATUS_TEXTS, status, status)

export const getPaymentStatusType = (status) => getType(PAYMENT_STATUS_TYPES, status)
export const getPaymentStatusText = (status) => getText(PAYMENT_STATUS_TEXTS, status, '未付款')

export const getRefundStatusType = (status) => getType(REFUND_STATUS_TYPES, status)
export const getRefundStatusText = (status) => getText(REFUND_STATUS_TEXTS, status, status)

export const getReportStatusType = (status) => getType(REPORT_STATUS_TYPES, status)
export const getReportStatusText = (status) => getText(REPORT_STATUS_TEXTS, status, status)
export const getReportDecisionSourceType = (source) => getType(REPORT_DECISION_SOURCE_TYPES, source)
export const getReportDecisionSourceText = (source) => getText(REPORT_DECISION_SOURCE_TEXTS, source, source || '--')
export const getReportAppealLevelText = (level) => (level === 2 ? '二次投诉' : '首次投诉')

export const getProductAuditStatusType = (status) => getType(PRODUCT_AUDIT_STATUS_TYPES, status)
export const getProductAuditStatusText = (status, variant = 'admin') => {
  const texts = PRODUCT_AUDIT_STATUS_TEXTS[variant] || PRODUCT_AUDIT_STATUS_TEXTS.admin
  return getText(texts, status, texts.APPROVED)
}
export const getProductAuditSourceType = (source) => getType(PRODUCT_AUDIT_SOURCE_TYPES, source)
export const getProductAuditSourceText = (source) => getText(PRODUCT_AUDIT_SOURCE_TEXTS, source, source || '--')

export const getProductSaleStatusType = (status) => getType(PRODUCT_SALE_STATUS_TYPES, status)
export const getProductSaleStatusText = (status) => getText(PRODUCT_SALE_STATUS_TEXTS, status, status)
