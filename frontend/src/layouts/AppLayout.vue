<script setup>
const nav = [
  { label: 'Dashboard', to: '/', icon: '📊' },
  { label: 'Categories', to: '/categories', icon: '🗂' },
  { label: 'Products', to: '/products', icon: '📦' },
  { label: 'Orders', to: '/orders', icon: '🧾' },
]
</script>

<template>
  <div class="flex min-h-screen bg-slate-50 text-slate-800">
    <aside class="flex w-60 flex-col border-r border-slate-200 bg-white">
      <div class="flex items-center gap-2 px-5 py-4 text-lg font-bold">
        <span class="text-brand">🛍️</span> Shop Admin
      </div>
      <nav class="flex-1 space-y-1 px-3">
        <router-link
          v-for="item in nav"
          :key="item.to"
          :to="item.to"
          class="flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100"
          exact-active-class="bg-brand/10 text-brand"
        >
          <span>{{ item.icon }}</span> {{ item.label }}
        </router-link>
      </nav>
      <div class="px-5 py-4 text-xs text-slate-400">Telegram Shop · v1</div>
    </aside>

    <main class="flex-1 overflow-x-hidden">
      <div class="mx-auto max-w-6xl px-6 py-8">
        <router-view />
      </div>
    </main>
  </div>
</template>
