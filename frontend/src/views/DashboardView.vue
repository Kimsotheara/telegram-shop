<script setup>
import { onMounted, ref } from 'vue'
import { categoriesApi } from '@/api/categories'
import { productsApi } from '@/api/products'
import { ordersApi } from '@/api/orders'
import { useToast } from '@/composables/useToast'

const toast = useToast()
const stats = ref({ categories: 0, products: 0, orders: 0 })
const recent = ref([])
const loading = ref(false)

const fmt = (d) => (d ? new Date(d).toLocaleString() : '')

onMounted(async () => {
  loading.value = true
  try {
    const categories = await categoriesApi.list()
    stats.value.categories = categories.length

    // sum products across categories (no "all products" endpoint by design)
    let total = 0
    for (const c of categories) {
      const page = await productsApi.listByCategory(c.id, 0, 1)
      total += page.totalElements ?? 0
    }
    stats.value.products = total

    const orders = await ordersApi.list(0, 5)
    stats.value.orders = orders.totalElements ?? 0
    recent.value = orders.content ?? []
  } catch (e) {
    toast.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <h1 class="text-xl font-semibold">Dashboard</h1>

  <div class="mt-5 grid grid-cols-1 gap-4 sm:grid-cols-3">
    <div class="card p-5">
      <div class="text-sm text-slate-500">Categories</div>
      <div class="mt-1 text-3xl font-bold">{{ stats.categories }}</div>
    </div>
    <div class="card p-5">
      <div class="text-sm text-slate-500">Products</div>
      <div class="mt-1 text-3xl font-bold">{{ stats.products }}</div>
    </div>
    <div class="card p-5">
      <div class="text-sm text-slate-500">Orders</div>
      <div class="mt-1 text-3xl font-bold">{{ stats.orders }}</div>
    </div>
  </div>

  <h2 class="mt-8 text-base font-semibold">Recent orders</h2>
  <div class="card mt-3 overflow-hidden">
    <table class="w-full text-sm">
      <thead class="bg-slate-50 text-left text-slate-500">
        <tr>
          <th class="px-4 py-3 font-medium">#</th>
          <th class="px-4 py-3 font-medium">Status</th>
          <th class="px-4 py-3 font-medium">Total</th>
          <th class="px-4 py-3 font-medium">Placed</th>
        </tr>
      </thead>
      <tbody class="divide-y divide-slate-100">
        <tr v-if="loading"><td colspan="4" class="px-4 py-6 text-center text-slate-400">Loading…</td></tr>
        <tr v-else-if="!recent.length"><td colspan="4" class="px-4 py-6 text-center text-slate-400">No orders yet.</td></tr>
        <tr v-for="o in recent" :key="o.id">
          <td class="px-4 py-3 font-medium">#{{ o.id }}</td>
          <td class="px-4 py-3 text-slate-600">{{ o.status }}</td>
          <td class="px-4 py-3">${{ o.totalAmount }}</td>
          <td class="px-4 py-3 text-slate-500">{{ fmt(o.createdAt) }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
