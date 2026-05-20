import request from '@/utils/request'

export function uploadImage(file, folder = 'common') {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('folder', folder)

  return request({
    url: '/files/images',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 30000
  })
}
