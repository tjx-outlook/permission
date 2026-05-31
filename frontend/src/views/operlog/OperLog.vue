<template>
  <div>
    <h2>操作日志</h2>

    <!-- 搜索栏 -->
    <div class="toolbar">
      <input v-model="query.username" placeholder="用户名" class="input-sm" />
      <select v-model="query.module" class="input-sm">
        <option value="">全部模块</option>
        <option value="用户管理">用户管理</option>
        <option value="角色管理">角色管理</option>
        <option value="菜单管理">菜单管理</option>
      </select>
      <select v-model="query.operation" class="input-sm">
        <option value="">全部操作</option>
        <option value="新增用户">新增用户</option>
        <option value="编辑用户">编辑用户</option>
        <option value="删除用户">删除用户</option>
        <option value="重置密码">重置密码</option>
        <option value="启用/禁用">启用/禁用</option>
        <option value="分配角色">分配角色</option>
        <option value="新增角色">新增角色</option>
        <option value="编辑角色">编辑角色</option>
        <option value="删除角色">删除角色</option>
        <option value="分配菜单权限">分配菜单权限</option>
        <option value="新增菜单">新增菜单</option>
        <option value="编辑菜单">编辑菜单</option>
        <option value="删除菜单">删除菜单</option>
      </select>
      <button class="btn-sm btn-primary" @click="fetchList">搜索</button>
      <button class="btn-sm btn-danger-outline" @click="handleClear">清空日志</button>
    </div>

    <!-- 表格 -->
    <table class="data-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>操作用户</th>
          <th>模块</th>
          <th>操作</th>
          <th>请求方法</th>
          <th>参数</th>
          <th>耗时</th>
          <th>IP</th>
          <th>状态</th>
          <th>错误信息</th>
          <th>时间</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="log in list" :key="log.id">
          <td>{{ log.id }}</td>
          <td>{{ log.username || '-' }}</td>
          <td>{{ log.module || '-' }}</td>
          <td>{{ log.operation || '-' }}</td>
          <td class="mono-td">{{ log.method || '-' }}</td>
          <td>
            <span class="param-text" :title="log.params">{{ truncate(log.params, 50) }}</span>
          </td>
          <td>{{ log.timeCost != null ? log.timeCost + 'ms' : '-' }}</td>
          <td>{{ log.ip || '-' }}</td>
          <td>
            <span :class="log.status === 'SUCCESS' ? 'tag-success' : 'tag-error'">
              {{ log.status === 'SUCCESS' ? '成功' : '失败' }}
            </span>
          </td>
          <td class="mono-td">
            <span v-if="log.errorMsg" class="error-text" :title="log.errorMsg">
              {{ truncate(log.errorMsg, 40) }}
            </span>
            <span v-else>-</span>
          </td>
          <td>{{ formatTime(log.createTime) }}</td>
        </tr>
        <tr v-if="list.length === 0">
          <td colspan="11" style="text-align:center;color:#999;padding:40px">暂无数据</td>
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
import { ref, reactive, onMounted } from 'vue'
import { getLogList, clearLogs } from '../../api/index.js'

const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const totalPages = ref(0)

const query = reactive({ username: '', module: '', operation: '' })

async function fetchList() {
  try {
    const res = await getLogList({ page: page.value, size: size.value, ...query })
    list.value = res.data.records || []
    total.value = res.data.total || 0
    totalPages.value = res.data.pages || 0
  } catch (e) { alert(e.message) }
}

async function handleClear() {
  if (!confirm('确定清空所有操作日志？此操作不可恢复！')) return
  try {
    await clearLogs()
    alert('日志已清空')
    page.value = 1
    fetchList()
  } catch (e) { alert(e.message) }
}

function truncate(str, max) {
  if (!str) return '-'
  return str.length > max ? str.substring(0, max) + '...' : str
}

function formatTime(t) {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 19)
}

onMounted(fetchList)
</script>
