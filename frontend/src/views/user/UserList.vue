<template>
  <div>
    <h2>用户管理</h2>

    <!-- 搜索栏 -->
    <div class="toolbar">
      <input v-model="query.username" placeholder="用户名" class="input-sm" />
      <input v-model="query.phone" placeholder="手机号" class="input-sm" />
      <select v-model="query.status" class="input-sm">
        <option :value="null">全部状态</option>
        <option :value="1">启用</option>
        <option :value="0">禁用</option>
      </select>
      <button class="btn-sm btn-primary" @click="fetchList">搜索</button>
      <button class="btn-sm btn-success" v-permission="'user:add'" @click="openAdd">新增用户</button>
    </div>

    <!-- 表格 -->
    <table class="data-table">
      <thead>
        <tr>
          <th>ID</th><th>用户名</th><th>姓名</th><th>手机号</th><th>角色</th>
          <th>状态</th><th>创建时间</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="u in list" :key="u.id">
          <td>{{ u.id }}</td>
          <td>{{ u.username }}</td>
          <td>{{ u.realName || '-' }}</td>
          <td>{{ u.phone || '-' }}</td>
          <td>{{ u.role }}</td>
          <td>
            <span :class="u.status === 1 ? 'tag-success' : 'tag-error'">
              {{ u.status === 1 ? '启用' : '禁用' }}
            </span>
          </td>
          <td>{{ u.createTime?.substring(0,10) }}</td>
          <td class="actions">
            <button v-permission="'user:edit'" class="btn-xs" @click="openEdit(u)">编辑</button>
            <button class="btn-xs" @click="toggleStatus(u.id)">
              {{ u.status === 1 ? '禁用' : '启用' }}
            </button>
            <button class="btn-xs" @click="openPassword(u.id)">密码</button>
            <button v-permission="'user:edit'" class="btn-xs" @click="openAssignRole(u)">角色</button>
            <button v-permission="'user:delete'" class="btn-xs btn-danger-text" @click="handleDelete(u.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 分页 -->
    <div class="pagination">
      <button :disabled="page === 1" @click="page--; fetchList()">上一页</button>
      <span>第 {{ page }} / {{ totalPages }} 页（共 {{ total }} 条）</span>
      <button :disabled="page >= totalPages" @click="page++; fetchList()">下一页</button>
    </div>

    <!-- ===== 弹窗：新增/编辑用户 ===== -->
    <div v-if="dialog.visible" class="modal-overlay" @click.self="dialog.visible = false">
      <div class="modal">
        <h3>{{ dialog.isEdit ? '编辑用户' : '新增用户' }}</h3>
        <div v-if="dialog.error" class="msg msg-error">{{ dialog.error }}</div>
        <form @submit.prevent="handleSave">
          <div class="form-group">
            <label>用户名</label>
            <input v-model="dialog.form.username" required />
          </div>
          <div class="form-group" v-if="!dialog.isEdit">
            <label>密码</label>
            <input v-model="dialog.form.password" type="password" />
          </div>
          <div class="form-group">
            <label>姓名</label>
            <input v-model="dialog.form.realName" />
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input v-model="dialog.form.phone" />
          </div>
          <div class="form-group">
            <label>角色</label>
            <select v-model="dialog.form.role">
              <option value="user">普通用户</option>
              <option value="admin">管理员</option>
            </select>
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="dialog.form.status">
              <option :value="1">启用</option>
              <option :value="0">禁用</option>
            </select>
          </div>
          <div class="modal-btns">
            <button type="button" class="btn-sm" @click="dialog.visible = false">取消</button>
            <button type="submit" class="btn-sm btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- ===== 弹窗：重置密码 ===== -->
    <div v-if="pwdDialog.visible" class="modal-overlay" @click.self="pwdDialog.visible = false">
      <div class="modal modal-sm">
        <h3>重置密码</h3>
        <div class="form-group">
          <label>新密码</label>
          <input v-model="pwdDialog.password" type="password" />
        </div>
        <div class="modal-btns">
          <button class="btn-sm" @click="pwdDialog.visible = false">取消</button>
          <button class="btn-sm btn-primary" @click="handleResetPwd">确认</button>
        </div>
      </div>
    </div>

    <!-- ===== 弹窗：分配角色 ===== -->
    <div v-if="roleDialog.visible" class="modal-overlay" @click.self="roleDialog.visible = false">
      <div class="modal modal-sm">
        <h3>分配角色</h3>
        <div v-for="r in allRoles" :key="r.id" class="checkbox-item">
          <input type="checkbox" :value="r.id" v-model="roleDialog.checked" />
          <span>{{ r.roleName }} ({{ r.roleCode }})</span>
        </div>
        <div class="modal-btns">
          <button class="btn-sm" @click="roleDialog.visible = false">取消</button>
          <button class="btn-sm btn-primary" @click="handleAssignRole">确认</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  getUserList, addUser, updateUser, deleteUser,
  resetPassword, toggleUserStatus,
  getUserRoles, assignUserRoles,
  getRoleList
} from '../../api/index.js'

const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const totalPages = ref(0)

const query = reactive({ username: '', phone: '', status: null })

async function fetchList() {
  try {
    const res = await getUserList({ page: page.value, size: size.value, ...query })
    list.value = res.data.records || []
    total.value = res.data.total || 0
    totalPages.value = res.data.pages || 0
  } catch (e) { alert(e.message) }
}

// --- 新增/编辑 ---
const dialog = reactive({
  visible: false, isEdit: false, error: '',
  form: { id: null, username: '', password: '', realName: '', phone: '', role: 'user', status: 1 }
})

function openAdd() {
  dialog.visible = true; dialog.isEdit = false; dialog.error = ''
  dialog.form = { id: null, username: '', password: '', realName: '', phone: '', role: 'user', status: 1 }
}

function openEdit(u) {
  dialog.visible = true; dialog.isEdit = true; dialog.error = ''
  dialog.form = { id: u.id, username: u.username, password: '', realName: u.realName || '', phone: u.phone || '', role: u.role, status: u.status }
}

async function handleSave() {
  try {
    if (dialog.isEdit) {
      await updateUser(dialog.form.id, dialog.form)
    } else {
      await addUser(dialog.form)
    }
    dialog.visible = false
    fetchList()
  } catch (e) { dialog.error = e.message }
}

// --- 删除 ---
async function handleDelete(id) {
  if (!confirm('确定删除？')) return
  try { await deleteUser(id); fetchList() } catch (e) { alert(e.message) }
}

// --- 状态切换 ---
async function toggleStatus(id) {
  try { await toggleUserStatus(id); fetchList() } catch (e) { alert(e.message) }
}

// --- 密码 ---
const pwdDialog = reactive({ visible: false, userId: null, password: '' })
function openPassword(uid) {
  pwdDialog.visible = true; pwdDialog.userId = uid; pwdDialog.password = ''
}
async function handleResetPwd() {
  try {
    await resetPassword(pwdDialog.userId, { password: pwdDialog.password })
    pwdDialog.visible = false
    alert('密码已重置')
  } catch (e) { alert(e.message) }
}

// --- 角色分配 ---
const allRoles = ref([])
const roleDialog = reactive({ visible: false, userId: null, checked: [] })
async function openAssignRole(u) {
  allRoles.value = (await getRoleList()).data || []
  const res = await getUserRoles(u.id)
  roleDialog.visible = true
  roleDialog.userId = u.id
  roleDialog.checked = res.data || []
}
async function handleAssignRole() {
  try {
    await assignUserRoles({ userId: roleDialog.userId, roleIds: roleDialog.checked })
    roleDialog.visible = false
    alert('角色已更新')
    fetchList()
  } catch (e) { alert(e.message) }
}

onMounted(fetchList)
</script>
