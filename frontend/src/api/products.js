import { http } from './http'

export const productsApi = {
  listByCategory: (categoryId, page = 0, size = 50) =>
    http.get('/products', { params: { categoryId, page, size } }),
  get: (id) => http.get(`/products/${id}`),
  create: (body) => http.post('/products', body),
  update: (id, body) => http.put(`/products/${id}`, body),
  remove: (id) => http.delete(`/products/${id}`),

  uploadImage: (id, file) => {
    const form = new FormData()
    form.append('file', file)
    return http.post(`/products/${id}/image`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
  removeImage: (id) => http.delete(`/products/${id}/image`),
}
