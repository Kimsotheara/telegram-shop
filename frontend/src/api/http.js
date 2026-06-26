import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api/v1'

export const http = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
})

// The shop API wraps responses in { resultCode, result, resultMessage, data }.
// Unwrap `data` on success; turn business/HTTP errors into Error(message).
http.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload && typeof payload === 'object' && 'result' in payload && 'data' in payload) {
      if (payload.result === false) {
        const err = new Error(payload.resultMessage || 'Request failed')
        err.resultCode = payload.resultCode
        return Promise.reject(err)
      }
      return payload.data
    }
    return payload
  },
  (error) => {
    const payload = error.response?.data
    const message =
      payload?.resultMessage || payload?.message || error.message || 'Network error'
    const err = new Error(message)
    err.status = error.response?.status
    return Promise.reject(err)
  },
)

/** Absolute (proxied) URL for a product image, with cache-busting. */
export function productImageUrl(id, version) {
  const v = version ? `?v=${version}` : ''
  return `${baseURL}/products/${id}/image${v}`
}
