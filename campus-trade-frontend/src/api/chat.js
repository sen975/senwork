import request from '@/utils/request'

export function getOrCreateRoom(data) {
  return request({
    url: '/chat/room',
    method: 'post',
    params: data
  })
}

export function getMyRooms() {
  return request({
    url: '/chat/rooms',
    method: 'get'
  })
}

export function getMessages(roomId, params) {
  return request({
    url: `/chat/room/${roomId}/messages`,
    method: 'get',
    params
  })
}

export function markAsRead(roomId) {
  return request({
    url: `/chat/room/${roomId}/read`,
    method: 'put'
  })
}

export function deleteChatRoom(roomId) {
  return request({
    url: `/chat/room/${roomId}`,
    method: 'delete'
  })
}

export function sendMessage(roomId, data) {
  return request({
    url: `/chat/room/${roomId}/message`,
    method: 'post',
    data
  })
}

export function createOrder(data) {
  return request({
    url: '/chat/order',
    method: 'post',
    data
  })
}

export function payOrder(orderId, amount) {
  return request({
    url: `/chat/order/${orderId}/pay`,
    method: 'put',
    params: { amount }
  })
}

export function applyRefund(orderId, amount) {
  return request({
    url: `/chat/order/${orderId}/refund/apply`,
    method: 'put',
    params: { amount }
  })
}

export function approveRefund(orderId) {
  return request({
    url: `/chat/order/${orderId}/refund/approve`,
    method: 'put'
  })
}

export function rejectRefund(orderId) {
  return request({
    url: `/chat/order/${orderId}/refund/reject`,
    method: 'put'
  })
}

export function submitOrderReview(orderId, data) {
  return request({
    url: `/chat/order/${orderId}/review`,
    method: 'post',
    data
  })
}

export function confirmOrder(orderId) {
  return request({
    url: `/chat/order/${orderId}/confirm`,
    method: 'put'
  })
}

export function cancelOrder(orderId) {
  return request({
    url: `/chat/order/${orderId}/cancel`,
    method: 'put'
  })
}

export function getMyOrders(params) {
  return request({
    url: '/chat/orders',
    method: 'get',
    params
  })
}
