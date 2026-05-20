import request from '@/utils/request'

export function getRequests(params) {
  return request({
    url: '/requests',
    method: 'get',
    params
  })
}

export function getRequestDetail(id) {
  return request({
    url: `/requests/${id}`,
    method: 'get'
  })
}

export function getMyRequests(params) {
  return request({
    url: '/requests/my',
    method: 'get',
    params
  })
}

export function publishRequest(data) {
  return request({
    url: '/requests',
    method: 'post',
    data
  })
}

export function updateRequest(id, data) {
  return request({
    url: `/requests/${id}`,
    method: 'put',
    data
  })
}

export function deleteRequest(id) {
  return request({
    url: `/requests/${id}`,
    method: 'delete'
  })
}

export function closeRequest(id) {
  return request({
    url: `/requests/${id}/close`,
    method: 'put'
  })
}
