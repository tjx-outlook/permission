<template>
  <div>
    <h2>欢迎回来 👋</h2>
    <div class="info-card" style="margin-top:24px">
      <p>用户名：<span>{{ username }}</span></p>
      <p>角　色：<span>{{ role }}</span></p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

function decodeJWT(token) {
  try { return JSON.parse(atob(token.split('.')[1])) } catch { return {} }
}

const token = localStorage.getItem('token') || ''
const payload = decodeJWT(token)
const username = ref(payload.sub || '')
const role = ref(payload.role || localStorage.getItem('role') || '')
</script>
