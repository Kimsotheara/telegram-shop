import { reactive } from 'vue'

const state = reactive({ items: [] })
let seq = 0

export function useToast() {
  function push(message, type = 'success') {
    const id = ++seq
    state.items.push({ id, message, type })
    setTimeout(() => dismiss(id), 3500)
  }
  function dismiss(id) {
    const i = state.items.findIndex((t) => t.id === id)
    if (i !== -1) state.items.splice(i, 1)
  }
  return {
    toasts: state.items,
    success: (m) => push(m, 'success'),
    error: (m) => push(m, 'error'),
    dismiss,
  }
}
