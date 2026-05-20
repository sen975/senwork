import request from '@/utils/request'

export function getProducts(params) {
  return request({
    url: '/products',
    method: 'get',
    params
  })
}

export function getMyProducts(params) {
  return request({
    url: '/products/my',
    method: 'get',
    params
  })
}

export function getMyWantedProducts(params) {
  return request({
    url: '/products/wants',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/products/${id}`,
    method: 'get'
  })
}

export function publishProduct(data) {
  return request({
    url: '/products',
    method: 'post',
    data
  })
}

export function updateProduct(id, data) {
  return request({
    url: `/products/${id}`,
    method: 'put',
    data
  })
}

export function deleteProduct(id) {
  return request({
    url: `/products/${id}`,
    method: 'delete'
  })
}

export function offShelfProduct(id) {
  return request({
    url: `/products/${id}/off-shelf`,
    method: 'put'
  })
}

export function onShelfProduct(id) {
  return request({
    url: `/products/${id}/on-shelf`,
    method: 'put'
  })
}

export function wantProduct(id) {
  return request({
    url: `/products/${id}/want`,
    method: 'post'
  })
}

export function unWantProduct(id) {
  return request({
    url: `/products/${id}/want`,
    method: 'delete'
  })
}
