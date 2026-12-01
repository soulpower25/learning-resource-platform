<script setup>
defineProps({
  open: { type: Boolean, default: false },
  width: { type: String, default: '' }
})
defineEmits(['close'])
</script>

<template>
  <div class="modal-mask" :class="{ open }" @click.self="$emit('close')">
    <div class="modal" :style="width ? { width } : null">
      <slot />
    </div>
  </div>
</template>
