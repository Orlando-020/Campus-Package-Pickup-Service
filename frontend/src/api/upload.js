import request from '@/utils/request'

/**
 * 上传图片（multipart/form-data，字段名 file）。
 * @param {File} file 浏览器选择的图片文件
 * @returns {Promise<{ code: number, message: string, data: { url: string, fullUrl: string, fileName: string, originalName: string, size: number, contentType: string } }>}
 */
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/upload/image', formData, { timeout: 30000 })
}
