import request from '@/utils/request'

export function getAdminUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function getAdminUserDetail(userId) {
  return request({
    url: `/admin/users/${userId}`,
    method: 'get'
  })
}

export function updateAdminUserStatus(userId, status) {
  return request({
    url: `/admin/users/${userId}/status`,
    method: 'put',
    params: { status }
  })
}

export function resetAdminUserPassword(userId, newPassword) {
  return request({
    url: `/admin/users/${userId}/password-reset`,
    method: 'put',
    data: { newPassword }
  })
}

export function getAdminVerifications(params) {
  return request({
    url: '/admin/users/verifications',
    method: 'get',
    params
  })
}

export function updateAdminVerification(userId, verified) {
  return request({
    url: `/admin/users/${userId}/verification`,
    method: 'put',
    params: { verified }
  })
}

export function getAdminReports(params) {
  return request({
    url: '/admin/reports',
    method: 'get',
    params
  })
}

export function handleAdminReport(reportId, data) {
  return request({
    url: `/admin/reports/${reportId}/handle`,
    method: 'put',
    data,
    timeout: 30000,
    hideErrorMessage: true
  })
}

export function aiReviewAdminReport(reportId) {
  return request({
    url: `/admin/reports/${reportId}/ai-review`,
    method: 'put',
    timeout: 30000,
    hideErrorMessage: true
  })
}

export function getAdminProducts(params) {
  return request({
    url: '/admin/products',
    method: 'get',
    params
  })
}

export function approveAdminProduct(productId, auditComment) {
  return request({
    url: `/admin/products/${productId}/approve`,
    method: 'put',
    params: { auditComment }
  })
}

export function rejectAdminProduct(productId, auditComment) {
  return request({
    url: `/admin/products/${productId}/reject`,
    method: 'put',
    params: { auditComment }
  })
}

export function aiReviewAdminProduct(productId) {
  return request({
    url: `/admin/products/${productId}/ai-review`,
    method: 'put',
    timeout: 30000,
    hideErrorMessage: true
  })
}
