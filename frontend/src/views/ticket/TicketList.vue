<template>
  <div>
    <h2>票务管理</h2>

    <div class="toolbar">
      <button class="btn-sm btn-success" v-permission="'ticket:add'" @click="openAdd">新增票种</button>
    </div>

    <table class="data-table">
      <thead>
        <tr>
          <th>ID</th><th>票种名称</th><th>描述</th><th>价格</th>
          <th>总库存</th><th>剩余</th><th>售卖时间</th>
          <th>状态</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="t in list" :key="t.id">
          <td>{{ t.id }}</td>
          <td>{{ t.ticketName }}</td>
          <td>{{ t.description || '-' }}</td>
          <td>¥{{ t.price }}</td>
          <td>{{ t.totalStock }}</td>
          <td :class="t.remainingStock === 0 ? 'tag-error' : ''">{{ t.remainingStock }}</td>
          <td>{{ fmtTime(t.startTime) }} ~ {{ fmtTime(t.endTime) }}</td>
          <td>
            <span :class="t.status === 1 ? 'tag-success' : 'tag-error'">
              {{ t.status === 1 ? '上架' : '下架' }}
            </span>
          </td>
          <td class="actions">
            <button class="btn-xs" @click="toggleStatus(t.id)">
              {{ t.status === 1 ? '下架' : '上架' }}
            </button>
            <button class="btn-xs" @click="openEdit(t)">编辑</button>
            <button class="btn-xs btn-danger-text" @click="handleDelete(t.id)">删除</button>
          </td>
        </tr>
        <tr v-if="list.length === 0">
          <td colspan="9" style="text-align:center;color:#999;padding:40px">暂无票种</td>
        </tr>
      </tbody>
    </table>

    <!-- 弹窗 -->
    <div v-if="dialog.visible" class="modal-overlay" @click.self="dialog.visible = false">
      <div class="modal">
        <h3>{{ dialog.isEdit ? '编辑票种' : '新增票种' }}</h3>
        <div v-if="dialog.error" class="msg msg-error">{{ dialog.error }}</div>
        <form @submit.prevent="handleSave">
          <div class="form-group">
            <label>票种名称</label>
            <input v-model="dialog.form.ticketName" required />
          </div>
          <div class="form-group">
            <label>描述</label>
            <input v-model="dialog.form.description" />
          </div>
          <div class="form-group">
            <label>价格 (元)</label>
            <input v-model="dialog.form.price" type="number" step="0.01" required />
          </div>
          <div class="form-group">
            <label>总库存</label>
            <input v-model="dialog.form.totalStock" type="number" required />
          </div>
          <div class="form-group">
            <label>售卖开始时间</label>
            <input v-model="dialog.form.startTime" placeholder="yyyy-MM-dd HH:mm:ss" />
          </div>
          <div class="form-group">
            <label>售卖结束时间</label>
            <input v-model="dialog.form.endTime" placeholder="yyyy-MM-dd HH:mm:ss" />
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="dialog.form.status">
              <option :value="1">上架</option>
              <option :value="0">下架</option>
            </select>
          </div>
          <div class="modal-btns">
            <button type="button" class="btn-sm" @click="dialog.visible = false">取消</button>
            <button type="submit" class="btn-sm btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getTicketList, addTicket, updateTicket, deleteTicket, toggleTicketStatus } from '../../api/index.js'

const list = ref([])

async function fetchList() {
  try { const res = await getTicketList(); list.value = res.data || [] } catch (e) { alert(e.message) }
}

const dialog = reactive({
  visible: false, isEdit: false, error: '',
  form: { id: null, ticketName: '', description: '', price: 0, totalStock: 0, startTime: '', endTime: '', status: 1 }
})

function openAdd() {
  dialog.visible = true; dialog.isEdit = false; dialog.error = ''
  dialog.form = { id: null, ticketName: '', description: '', price: 0, totalStock: 0, startTime: '', endTime: '', status: 1 }
}

function openEdit(t) {
  dialog.visible = true; dialog.isEdit = true; dialog.error = ''
  dialog.form = {
    id: t.id, ticketName: t.ticketName, description: t.description || '',
    price: t.price, totalStock: t.totalStock,
    startTime: t.startTime ? t.startTime.replace('T', ' ').substring(0, 19) : '',
    endTime: t.endTime ? t.endTime.replace('T', ' ').substring(0, 19) : '',
    status: t.status
  }
}

async function handleSave() {
  try {
    if (dialog.isEdit) {
      await updateTicket(dialog.form.id, dialog.form)
    } else {
      await addTicket(dialog.form)
    }
    dialog.visible = false
    fetchList()
  } catch (e) { dialog.error = e.message }
}

async function handleDelete(id) {
  if (!confirm('确定删除？')) return
  try { await deleteTicket(id); fetchList() } catch (e) { alert(e.message) }
}

async function toggleStatus(id) {
  try { await toggleTicketStatus(id); fetchList() } catch (e) { alert(e.message) }
}

function fmtTime(t) {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 16)
}

onMounted(fetchList)
</script>
