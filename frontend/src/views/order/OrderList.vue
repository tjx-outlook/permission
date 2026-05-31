<template>
  <div>
    <h2>订单管理</h2>

    <!-- 统计卡片 -->
    <div class="stat-row">
      <div class="stat-card">
        <div class="stat-num">{{ totalOrders }}</div>
        <div class="stat-label">总订单数</div>
      </div>
      <div class="stat-card">
        <div class="stat-num">¥{{ totalAmount }}</div>
        <div class="stat-label">总销售额</div>
      </div>
      <div class="stat-card">
        <div class="stat-num">{{ uniqueTickets }}</div>
        <div class="stat-label">已售票种</div>
      </div>
      <div class="stat-card">
        <div class="stat-num">{{ uniqueUsers }}</div>
        <div class="stat-label">购票用户</div>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="toolbar">
      <input v-model="queryUsername" placeholder="搜索用户名" class="input-sm" />
      <button class="btn-sm btn-primary" @click="fetchList">搜索</button>
    </div>

    <!-- 表格 -->
    <table class="data-table">
      <thead>
        <tr>
          <th>ID</th><th>用户</th><th>票种</th><th>价格</th>
          <th>状态</th><th>时间</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="o in list" :key="o.id">
          <td>{{ o.id }}</td>
          <td>{{ o.username }}</td>
          <td>{{ o.ticketName }}</td>
          <td>¥{{ o.price }}</td>
          <td><span class="tag-success">{{ o.status }}</span></td>
          <td>{{ fmtTime(o.createTime) }}</td>
        </tr>
        <tr v-if="list.length === 0">
          <td colspan="6" style="text-align:center;color:#999;padding:40px">暂无订单</td>
        </tr>
      </tbody>
    </table>

    <!-- 分页 -->
    <div class="pagination">
      <button :disabled="page === 1" @click="page--; fetchList()">上一页</button>
      <span>第 {{ page }} / {{ totalPages }} 页（共 {{ total }} 条）</span>
      <button :disabled="page >= totalPages" @click="page++; fetchList()">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAllOrders } from '../../api/index.js'

const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const totalPages = ref(0)
const queryUsername = ref('')

// 统计（从全部数据计算）
const totalOrders = computed(() => total.value)
const totalAmount = computed(() => list.value.reduce((s, o) => s + Number(o.price || 0), 0).toFixed(2))

const uniqueTickets = computed(() => new Set(list.value.map(o => o.ticketId)).size)
const uniqueUsers = computed(() => new Set(list.value.map(o => o.username)).size)

async function fetchList() {
  try {
    const res = await getAllOrders({ page: page.value, size: size.value, username: queryUsername.value })
    list.value = res.data.records || []
    total.value = res.data.total || 0
    totalPages.value = res.data.pages || 0
  } catch (e) { alert(e.message) }
}

function fmtTime(t) {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 19)
}

onMounted(fetchList)
</script>
