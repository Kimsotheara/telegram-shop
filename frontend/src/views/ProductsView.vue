<script setup>
import { onMounted, ref } from 'vue'
import { categoriesApi } from '@/api/categories'
import { productsApi } from '@/api/products'
import { productImageUrl } from '@/api/http'
import { useToast } from '@/composables/useToast'
import BaseModal from '@/components/BaseModal.vue'

const toast = useToast()
const categories = ref([])
const selectedCategory = ref(null)
const products = ref([])
const loading = ref(false)
const bust = ref(Date.now()) // cache-buster for image thumbnails

const showModal = ref(false)
const saving = ref(false)
const uploading = ref(false)
const form = ref(blank())
const fileInput = ref(null)

function blank() {
  return { id: null, categoryId: null, name: '', description: '', imageUrl: '', price: 0, stockQty: 0, isActive: true, hasImage: false }
}

async function loadCategories() {
  categories.value = await categoriesApi.list()
  if (categories.value.length && selectedCategory.value == null) {
    selectedCategory.value = categories.value[0].id
  }
}

async function loadProducts() {
  if (selectedCategory.value == null) {
    products.value = []
    return
  }
  loading.value = true
  try {
    const page = await productsApi.listByCategory(selectedCategory.value)
    products.value = page.content ?? []
  } catch (e) {
    toast.error(e.message)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.value = { ...blank(), categoryId: selectedCategory.value }
  showModal.value = true
}
function openEdit(p) {
  form.value = { ...p }
  showModal.value = true
}

async function save() {
  saving.value = true
  try {
    const body = {
      categoryId: form.value.categoryId,
      name: form.value.name,
      description: form.value.description || null,
      imageUrl: form.value.imageUrl || null,
      price: Number(form.value.price),
      stockQty: Number(form.value.stockQty) || 0,
      isActive: form.value.isActive,
    }
    const saved = form.value.id
      ? await productsApi.update(form.value.id, body)
      : await productsApi.create(body)
    form.value.id = saved.id
    form.value.hasImage = saved.hasImage
    toast.success('Product saved')
    await loadProducts()
    if (!showModalKeepOpen) showModal.value = false
  } catch (e) {
    toast.error(e.message)
  } finally {
    saving.value = false
  }
}
// when uploading an image we keep the modal open after saving
let showModalKeepOpen = false

function pickFile() {
  fileInput.value?.click()
}

async function onFileChosen(event) {
  const file = event.target.files?.[0]
  event.target.value = '' // allow re-selecting the same file
  if (!file) return
  // ensure the product exists first
  if (!form.value.id) {
    showModalKeepOpen = true
    await save()
    showModalKeepOpen = false
    if (!form.value.id) return // save failed
  }
  uploading.value = true
  try {
    const updated = await productsApi.uploadImage(form.value.id, file)
    form.value.hasImage = updated.hasImage
    bust.value = Date.now()
    toast.success('Image uploaded')
    await loadProducts()
  } catch (e) {
    toast.error(e.message)
  } finally {
    uploading.value = false
  }
}

async function removeImage() {
  if (!form.value.id) return
  try {
    await productsApi.removeImage(form.value.id)
    form.value.hasImage = false
    bust.value = Date.now()
    toast.success('Image removed')
    await loadProducts()
  } catch (e) {
    toast.error(e.message)
  }
}

async function remove(p) {
  if (!confirm(`Delete product "${p.name}"?`)) return
  try {
    await productsApi.remove(p.id)
    toast.success('Product deleted')
    await loadProducts()
  } catch (e) {
    toast.error(e.message)
  }
}

function imgSrc(id) {
  return productImageUrl(id, bust.value)
}

onMounted(async () => {
  try {
    await loadCategories()
    await loadProducts()
  } catch (e) {
    toast.error(e.message)
  }
})
</script>

<template>
  <div class="flex flex-wrap items-center justify-between gap-3">
    <h1 class="text-xl font-semibold">Products</h1>
    <div class="flex items-center gap-3">
      <select v-model="selectedCategory" class="input w-48" @change="loadProducts">
        <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.icon }} {{ c.name }}</option>
      </select>
      <button class="btn-primary" :disabled="selectedCategory == null" @click="openCreate">+ New product</button>
    </div>
  </div>

  <div class="card mt-5 overflow-hidden">
    <table class="w-full text-sm">
      <thead class="bg-slate-50 text-left text-slate-500">
        <tr>
          <th class="px-4 py-3 font-medium">Image</th>
          <th class="px-4 py-3 font-medium">Name</th>
          <th class="px-4 py-3 font-medium">Price</th>
          <th class="px-4 py-3 font-medium">Stock</th>
          <th class="px-4 py-3 font-medium">Status</th>
          <th class="px-4 py-3"></th>
        </tr>
      </thead>
      <tbody class="divide-y divide-slate-100">
        <tr v-if="loading"><td colspan="6" class="px-4 py-6 text-center text-slate-400">Loading…</td></tr>
        <tr v-else-if="!products.length"><td colspan="6" class="px-4 py-6 text-center text-slate-400">No products in this category.</td></tr>
        <tr v-for="p in products" :key="p.id" class="hover:bg-slate-50">
          <td class="px-4 py-2">
            <img v-if="p.hasImage" :src="imgSrc(p.id)" class="h-10 w-10 rounded object-cover" alt="" />
            <div v-else class="flex h-10 w-10 items-center justify-center rounded bg-slate-100 text-slate-400">—</div>
          </td>
          <td class="px-4 py-3 font-medium">{{ p.name }}</td>
          <td class="px-4 py-3">${{ p.price }}</td>
          <td class="px-4 py-3 text-slate-500">{{ p.stockQty }}</td>
          <td class="px-4 py-3">
            <span class="badge" :class="p.isActive ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-500'">
              {{ p.isActive ? 'Active' : 'Hidden' }}
            </span>
          </td>
          <td class="px-4 py-3 text-right">
            <button class="btn-ghost mr-2" @click="openEdit(p)">Edit</button>
            <button class="btn-danger" @click="remove(p)">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>

  <BaseModal v-if="showModal" :title="form.id ? 'Edit product' : 'New product'" @close="showModal = false">
    <form class="space-y-4" @submit.prevent="save">
      <div class="flex gap-4">
        <div class="shrink-0">
          <label class="label">Image</label>
          <img
            v-if="form.id && form.hasImage"
            :src="imgSrc(form.id)"
            class="h-24 w-24 rounded-md border border-slate-200 object-cover"
            alt=""
          />
          <div v-else class="flex h-24 w-24 items-center justify-center rounded-md border border-dashed border-slate-300 text-slate-400">
            No image
          </div>
          <div class="mt-2 flex flex-col gap-1">
            <input ref="fileInput" type="file" accept="image/*" class="hidden" @change="onFileChosen" />
            <button type="button" class="btn-ghost text-xs" :disabled="uploading" @click="pickFile">
              {{ uploading ? 'Uploading…' : 'Upload' }}
            </button>
            <button v-if="form.id && form.hasImage" type="button" class="btn-danger text-xs" @click="removeImage">
              Remove
            </button>
          </div>
        </div>
        <div class="flex-1 space-y-4">
          <div>
            <label class="label">Name</label>
            <input v-model="form.name" class="input" required placeholder="e.g. Cappuccino" />
          </div>
          <div>
            <label class="label">Category</label>
            <select v-model="form.categoryId" class="input">
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.icon }} {{ c.name }}</option>
            </select>
          </div>
        </div>
      </div>
      <div>
        <label class="label">Description</label>
        <textarea v-model="form.description" class="input" rows="2" />
      </div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="label">Price</label>
          <input v-model.number="form.price" type="number" step="0.01" min="0" class="input" />
        </div>
        <div>
          <label class="label">Stock</label>
          <input v-model.number="form.stockQty" type="number" min="0" class="input" />
        </div>
      </div>
      <label class="flex items-center gap-2 text-sm">
        <input v-model="form.isActive" type="checkbox" /> Active (visible in the bot)
      </label>
      <p v-if="!form.id" class="text-xs text-slate-400">Tip: save the product first, then upload an image.</p>
    </form>
    <template #footer>
      <button class="btn-ghost" @click="showModal = false">Close</button>
      <button class="btn-primary" :disabled="saving || !form.name" @click="save">
        {{ saving ? 'Saving…' : 'Save' }}
      </button>
    </template>
  </BaseModal>
</template>
