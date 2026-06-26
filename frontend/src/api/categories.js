import { http } from './http'

export const categoriesApi = {
  list: () => http.get('/categories'),
  get: (id) => http.get(`/categories/${id}`),
  create: (body) => http.post('/categories', body),
  update: (id, body) => http.put(`/categories/${id}`, body),
  remove: (id) => http.delete(`/categories/${id}`),
}
