import request from '@/utils/request'

export function getUserProfile(id) {
  return request({
    url: `/users/${id}/profile`,
    method: 'get'
  })
}
