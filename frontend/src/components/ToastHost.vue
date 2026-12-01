<script setup>
import { toastState } from '../toast'
import { icon } from '../utils'
</script>

<template>
  <div class="toast" :class="{ show: toastState.show }">
    <span v-html="icon('check')"></span>
    <span>{{ toastState.msg }}</span>
  </div>
</template>
