import request from '@/utils/request'

export function getPricingSuggestion(data) {
  return request({
    url: '/ai/customer-service/pricing',
    method: 'post',
    timeout: 25000,
    data
  })
}

export function getProductRecommendations(data) {
  return request({
    url: '/ai/customer-service/chat',
    method: 'post',
    timeout: 25000,
    data
  })
}
