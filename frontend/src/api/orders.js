import { http } from './http'

export const ordersApi = {
  list: (page = 0, size = 20) => http.get('/orders', { params: { page, size } }),
  get: (id) => http.get(`/orders/${id}`),
  updateStatus: (id, status) => http.patch(`/orders/${id}/status`, null, { params: { status } }),
}

export const ORDER_STATUSES = ['PENDING', 'CONFIRMED', 'PAID', 'FULFILLED', 'CANCELLED']
