<script setup>
import { useToast } from '@/composables/useToast'
const { toasts, dismiss } = useToast()
</script>

<template>
  <div class="fixed bottom-4 right-4 z-50 flex flex-col gap-2">
    <div
      v-for="t in toasts"
      :key="t.id"
      class="flex items-center gap-3 rounded-md px-4 py-3 text-sm text-white shadow-lg"
      :class="t.type === 'error' ? 'bg-rose-600' : 'bg-emerald-600'"
      @click="dismiss(t.id)"
    >
      <span>{{ t.message }}</span>
    </div>
  </div>
</template>
