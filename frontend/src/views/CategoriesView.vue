<script setup>
import { onMounted, ref } from 'vue'
import { categoriesApi } from '@/api/categories'
import { useToast } from '@/composables/useToast'
import BaseModal from '@/components/BaseModal.vue'

const toast = useToast()
const categories = ref([])
const loading = ref(false)
const showModal = ref(false)
const saving = ref(false)
const form = ref(blank())

function blank() {
  return { id: null, name: '', icon: '', sortOrder: 0, isActive: true }
}

async function load() {
  loading.value = true
  try {
    categories.value = await categoriesApi.list()
  } catch (e) {
    toast.error(e.message)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.value = blank()
  showModal.value = true
}
function openEdit(c) {
  form.value = { ...c }
  showModal.value = true
}

async function save() {
  saving.value = true
  try {
    const body = {
      name: form.value.name,
      icon: form.value.icon || null,
      sortOrder: Number(form.value.sortOrder) || 0,
      isActive: form.value.isActive,
    }
    if (form.value.id) await categoriesApi.update(form.value.id, body)
    else await categoriesApi.create(body)
    toast.success('Category saved')
    showModal.value = false
    await load()
  } catch (e) {
    toast.error(e.message)
  } finally {
    saving.value = false
  }
}

async function remove(c) {
  if (!confirm(`Delete category "${c.name}"?`)) return
  try {
    await categoriesApi.remove(c.id)
    toast.success('Category deleted')
    await load()
  } catch (e) {
    toast.error(e.message)
  }
}

onMounted(load)
</script>

<template>
  <div class="flex items-center justify-between">
    <h1 class="text-xl font-semibold">Categories</h1>
    <button class="btn-primary" @click="openCreate">+ New category</button>
  </div>

  <div class="card mt-5 overflow-hidden">
    <table class="w-full text-sm">
      <thead class="bg-slate-50 text-left text-slate-500">
        <tr>
          <th class="px-4 py-3 font-medium">Name</th>
          <th class="px-4 py-3 font-medium">Order</th>
          <th class="px-4 py-3 font-medium">Status</th>
          <th class="px-4 py-3"></th>
        </tr>
      </thead>
      <tbody class="divide-y divide-slate-100">
        <tr v-if="loading"><td colspan="4" class="px-4 py-6 text-center text-slate-400">Loading…</td></tr>
        <tr v-else-if="!categories.length"><td colspan="4" class="px-4 py-6 text-center text-slate-400">No categories yet.</td></tr>
        <tr v-for="c in categories" :key="c.id" class="hover:bg-slate-50">
          <td class="px-4 py-3"><span class="mr-1">{{ c.icon }}</span>{{ c.name }}</td>
          <td class="px-4 py-3 text-slate-500">{{ c.sortOrder }}</td>
          <td class="px-4 py-3">
            <span class="badge" :class="c.isActive ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-500'">
              {{ c.isActive ? 'Active' : 'Hidden' }}
            </span>
          </td>
          <td class="px-4 py-3 text-right">
            <button class="btn-ghost mr-2" @click="openEdit(c)">Edit</button>
            <button class="btn-danger" @click="remove(c)">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>

  <BaseModal v-if="showModal" :title="form.id ? 'Edit category' : 'New category'" @close="showModal = false">
    <form class="space-y-4" @submit.prevent="save">
      <div>
        <label class="label">Name</label>
        <input v-model="form.name" class="input" required placeholder="e.g. Coffee" />
      </div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="label">Icon (emoji)</label>
          <input v-model="form.icon" class="input" placeholder="☕" />
        </div>
        <div>
          <label class="label">Sort order</label>
          <input v-model.number="form.sortOrder" type="number" class="input" />
        </div>
      </div>
      <label class="flex items-center gap-2 text-sm">
        <input v-model="form.isActive" type="checkbox" /> Active (visible in the bot)
      </label>
    </form>
    <template #footer>
      <button class="btn-ghost" @click="showModal = false">Cancel</button>
      <button class="btn-primary" :disabled="saving || !form.name" @click="save">
        {{ saving ? 'Saving…' : 'Save' }}
      </button>
    </template>
  </BaseModal>
</template>
