<script setup>
import { computed, onMounted, ref } from 'vue'
import { ordersApi, ORDER_STATUSES } from '@/api/orders'
import { useToast } from '@/composables/useToast'
import BaseModal from '@/components/BaseModal.vue'

const toast = useToast()
const orders = ref([])
const page = ref(0)
const totalPages = ref(0)
const loading = ref(false)
const statuses = ORDER_STATUSES

const detail = ref(null)
const updating = ref(false)

const statusClass = {
  PENDING: 'bg-amber-100 text-amber-700',
  CONFIRMED: 'bg-sky-100 text-sky-700',
  PAID: 'bg-indigo-100 text-indigo-700',
  FULFILLED: 'bg-emerald-100 text-emerald-700',
  CANCELLED: 'bg-rose-100 text-rose-700',
}

async function load() {
  loading.value = true
  try {
    const p = await ordersApi.list(page.value, 20)
    orders.value = p.content ?? []
    totalPages.value = p.totalPages ?? 0
  } catch (e) {
    toast.error(e.message)
  } finally {
    loading.value = false
  }
}

function changePage(delta) {
  const next = page.value + delta
  if (next < 0 || next >= totalPages.value) return
  page.value = next
  load()
}

async function open(order) {
  try {
    detail.value = await ordersApi.get(order.id)
  } catch (e) {
    toast.error(e.message)
  }
}

async function setStatus(status) {
  if (!detail.value) return
  updating.value = true
  try {
    const updated = await ordersApi.updateStatus(detail.value.id, status)
    detail.value.status = updated.status
    toast.success(`Order #${detail.value.id} → ${status}`)
    await load()
  } catch (e) {
    toast.error(e.message)
  } finally {
    updating.value = false
  }
}

const fmt = (d) => (d ? new Date(d).toLocaleString() : '')

onMounted(load)
</script>

<template>
  <h1 class="text-xl font-semibold">Orders</h1>

  <div class="card mt-5 overflow-hidden">
    <table class="w-full text-sm">
      <thead class="bg-slate-50 text-left text-slate-500">
        <tr>
          <th class="px-4 py-3 font-medium">#</th>
          <th class="px-4 py-3 font-medium">Status</th>
          <th class="px-4 py-3 font-medium">Total</th>
          <th class="px-4 py-3 font-medium">Phone</th>
          <th class="px-4 py-3 font-medium">Placed</th>
          <th class="px-4 py-3"></th>
        </tr>
      </thead>
      <tbody class="divide-y divide-slate-100">
        <tr v-if="loading"><td colspan="6" class="px-4 py-6 text-center text-slate-400">Loading…</td></tr>
        <tr v-else-if="!orders.length"><td colspan="6" class="px-4 py-6 text-center text-slate-400">No orders yet.</td></tr>
        <tr v-for="o in orders" :key="o.id" class="cursor-pointer hover:bg-slate-50" @click="open(o)">
          <td class="px-4 py-3 font-medium">#{{ o.id }}</td>
          <td class="px-4 py-3"><span class="badge" :class="statusClass[o.status]">{{ o.status }}</span></td>
          <td class="px-4 py-3">${{ o.totalAmount }}</td>
          <td class="px-4 py-3 text-slate-500">{{ o.phone || '—' }}</td>
          <td class="px-4 py-3 text-slate-500">{{ fmt(o.createdAt) }}</td>
          <td class="px-4 py-3 text-right text-brand">View →</td>
        </tr>
      </tbody>
    </table>
    <div v-if="totalPages > 1" class="flex items-center justify-end gap-3 border-t border-slate-100 px-4 py-3 text-sm">
      <button class="btn-ghost" :disabled="page === 0" @click="changePage(-1)">Prev</button>
      <span class="text-slate-500">Page {{ page + 1 }} / {{ totalPages }}</span>
      <button class="btn-ghost" :disabled="page >= totalPages - 1" @click="changePage(1)">Next</button>
    </div>
  </div>

  <BaseModal v-if="detail" :title="`Order #${detail.id}`" @close="detail = null">
    <div class="space-y-4">
      <div class="flex items-center justify-between">
        <span class="badge" :class="statusClass[detail.status]">{{ detail.status }}</span>
        <span class="text-lg font-semibold">${{ detail.totalAmount }}</span>
      </div>

      <div class="rounded-md bg-slate-50 p-3 text-sm">
        <div><span class="text-slate-500">Deliver to:</span> {{ detail.deliveryAddress || '—' }}</div>
        <div><span class="text-slate-500">Phone:</span> {{ detail.phone || '—' }}</div>
        <div v-if="detail.note"><span class="text-slate-500">Note:</span> {{ detail.note }}</div>
      </div>

      <table class="w-full text-sm">
        <thead class="text-left text-slate-500">
          <tr><th class="py-1 font-medium">Item</th><th class="py-1 font-medium">Qty</th><th class="py-1 text-right font-medium">Line</th></tr>
        </thead>
        <tbody>
          <tr v-for="(it, i) in detail.items" :key="i" class="border-t border-slate-100">
            <td class="py-2">{{ it.productName }} <span class="text-slate-400">(${{ it.unitPrice }})</span></td>
            <td class="py-2">×{{ it.quantity }}</td>
            <td class="py-2 text-right">${{ it.lineTotal }}</td>
          </tr>
        </tbody>
      </table>

      <div>
        <label class="label">Update status</label>
        <div class="flex flex-wrap gap-2">
          <button
            v-for="s in statuses"
            :key="s"
            class="btn-ghost text-xs"
            :class="{ 'ring-2 ring-brand': s === detail.status }"
            :disabled="updating"
            @click="setStatus(s)"
          >
            {{ s }}
          </button>
        </div>
      </div>
    </div>
  </BaseModal>
</template>
