<template>
  <div class="auth-container">
    <h1>SaaS 权限系统</h1>
    <p class="subtitle">用户注册</p>

    <div v-if="error" class="msg msg-error">{{ error }}</div>
    <div v-if="success" class="msg msg-success">{{ success }}</div>

    <form @submit.prevent="handleRegister">
      <div class="form-group">
        <label>用户名</label>
        <input v-model="form.username" placeholder="请输入用户名" required />
      </div>
      <div class="form-group">
        <label>密码</label>
        <input v-model="form.password" type="password" placeholder="请输入密码" required />
      </div>
      <div class="form-group">
        <label>角色</label>
        <select v-model="form.role">
          <option value="user">普通用户</option>
          <option value="admin">管理员</option>
        </select>
      </div>
      <button type="submit" class="btn btn-primary" :disabled="loading">
        {{ loading ? '注册中...' : '注 册' }}
      </button>
    </form>

    <p class="link">
      已有账号？<router-link to="/login">去登录</router-link>
    </p>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { register } from '../api/index.js'

const loading = ref(false)
const error = ref('')
const success = ref('')

const form = reactive({
  username: '',
  password: '',
  role: 'user'
})

async function handleRegister() {
  error.value = ''
  success.value = ''
  loading.value = true
  try {
    await register(form)
    success.value = '注册成功！请前往登录'
    form.username = ''
    form.password = ''
    form.role = 'user'
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>
