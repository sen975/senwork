import request from '@/utils/request'

export function createReport(data) {
  return request({
    url: '/reports',
    method: 'post',
    data,
    timeout: 30000,
    hideErrorMessage: true
  })
}

export function createReportAppeal(reportId, data) {
  return request({
    url: `/reports/${reportId}/appeal`,
    method: 'post',
    data,
    timeout: 30000,
    hideErrorMessage: true
  })
}

export function getMyReports(params) {
  return request({
    url: '/reports/my',
    method: 'get',
    params
  })
}
