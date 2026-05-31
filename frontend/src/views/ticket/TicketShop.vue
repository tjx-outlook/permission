<template>
  <div>
    <h2>票务商城</h2>

    <!-- 在售票种 -->
    <div v-if="tickets.length === 0" style="padding:40px;text-align:center;color:#999">
      暂无可售票种
    </div>

    <div class="ticket-grid">
      <div v-for="t in tickets" :key="t.id" class="ticket-card">
        <h3>{{ t.ticketName }}</h3>
        <p class="desc">{{ t.description || '暂无描述' }}</p>
        <div class="meta">
          <span>价格：<b>¥{{ t.price }}</b></span>
          <span :class="t.remainingStock < t.totalStock * 0.2 ? 'tag-error' : ''">
            剩余：<b>{{ t.remainingStock }}</b> / {{ t.totalStock }}
          </span>
        </div>
        <div class="meta">
          <span>时间：{{ fmtTime(t.startTime) }} ~ {{ fmtTime(t.endTime) }}</span>
        </div>
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: soldPercent(t) + '%' }"></div>
        </div>
        <button
          class="btn btn-primary"
          :disabled="buyingId === t.id"
          @click="handleBuy(t)"
        >
          {{ buyingId === t.id ? '抢购中...' : '立即抢购' }}
        </button>
      </div>
    </div>

    <!-- 结果弹窗 -->
    <div v-if="result.visible" class="modal-overlay" @click.self="result.visible = false">
      <div class="modal modal-sm" style="text-align:center">
        <h3 :class="result.success ? 'tag-success' : 'tag-error'">
          {{ result.success ? '🎉' : '😞' }} {{ result.msg }}
        </h3>
        <button class="btn-sm btn-primary" style="margin-top:16px" @click="result.visible = false">确定</button>
      </div>
    </div>

    <!-- 我的订单 -->
    <h3 style="margin-top:40px">我的订单</h3>
    <table class="data-table">
      <thead>
        <tr><th>ID</th><th>票种</th><th>价格</th><th>状态</th><th>时间</th></tr>
      </thead>
      <tbody>
        <tr v-for="o in orders" :key="o.id">
          <td>{{ o.id }}</td>
          <td>{{ o.ticketName }}</td>
          <td>¥{{ o.price }}</td>
          <td><span class="tag-success">{{ o.status }}</span></td>
          <td>{{ fmtTime(o.createTime) }}</td>
        </tr>
        <tr v-if="orders.length === 0">
          <td colspan="5" style="text-align:center;color:#999;padding:20px">暂无订单</td>
        </tr>
      </tbody>
    </table>
    <div class="pagination" v-if="orderTotal > orderSize">
      <button :disabled="orderPage === 1" @click="orderPage--; fetchOrders()">上一页</button>
      <span>第 {{ orderPage }} 页</span>
      <button :disabled="orderPage * orderSize >= orderTotal" @click="orderPage++; fetchOrders()">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOnSaleTickets, buyTicket, getMyOrders } from '../../api/index.js'

const tickets = ref([])
const buyingId = ref(null)
const result = ref({ visible: false, success: false, msg: '' })

const orders = ref([])
const orderPage = ref(1)
const orderSize = ref(10)
const orderTotal = ref(0)

async function fetchTickets() {
  try { const res = await getOnSaleTickets(); tickets.value = res.data || [] } catch (e) {}
}

async function fetchOrders() {
  try {
    const res = await getMyOrders({ page: orderPage.value, size: orderSize.value })
    orders.value = res.data.records || []
    orderTotal.value = res.data.total || 0
  } catch (e) {}
}

async function handleBuy(ticket) {
  buyingId.value = ticket.id
  try {
    const res = await buyTicket(ticket.id)
    result.value = { visible: true, success: true, msg: res.data || '抢票成功' }
    fetchTickets()
    fetchOrders()
  } catch (e) {
    result.value = { visible: true, success: false, msg: e.message }
  } finally {
    buyingId.value = null
  }
}

function soldPercent(t) {
  if (t.totalStock === 0) return 100
  return Math.round((t.totalStock - t.remainingStock) / t.totalStock * 100)
}

function fmtTime(t) {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 16)
}

onMounted(() => { fetchTickets(); fetchOrders() })
</script>
