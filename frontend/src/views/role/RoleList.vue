<template>
  <div>
    <h2>角色管理</h2>

    <div class="toolbar">
      <button class="btn-sm btn-success" v-permission="'role:add'" @click="openAdd">新增角色</button>
    </div>

    <table class="data-table">
      <thead>
        <tr>
          <th>ID</th><th>角色编码</th><th>角色名称</th><th>描述</th>
          <th>状态</th><th>创建时间</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="r in list" :key="r.id">
          <td>{{ r.id }}</td>
          <td>{{ r.roleCode }}</td>
          <td>{{ r.roleName }}</td>
          <td>{{ r.description || '-' }}</td>
          <td><span :class="r.status === 1 ? 'tag-success' : 'tag-error'">{{ r.status === 1 ? '启用' : '禁用' }}</span></td>
          <td>{{ r.createTime?.substring(0,10) }}</td>
          <td class="actions">
            <button v-permission="'role:edit'" class="btn-xs" @click="openEdit(r)">编辑</button>
            <button v-permission="'role:perm'" class="btn-xs" @click="openPerm(r)">权限</button>
            <button v-permission="'role:delete'" class="btn-xs btn-danger-text" @click="handleDelete(r.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- ===== 弹窗：新增/编辑 ===== -->
    <div v-if="dialog.visible" class="modal-overlay" @click.self="dialog.visible = false">
      <div class="modal">
        <h3>{{ dialog.isEdit ? '编辑角色' : '新增角色' }}</h3>
        <div v-if="dialog.error" class="msg msg-error">{{ dialog.error }}</div>
        <form @submit.prevent="handleSave">
          <div class="form-group">
            <label>角色编码</label>
            <input v-model="dialog.form.roleCode" required />
          </div>
          <div class="form-group">
            <label>角色名称</label>
            <input v-model="dialog.form.roleName" required />
          </div>
          <div class="form-group">
            <label>描述</label>
            <input v-model="dialog.form.description" />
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

    <!-- ===== 弹窗：分配权限 ===== -->
    <div v-if="permDialog.visible" class="modal-overlay" @click.self="permDialog.visible = false">
      <div class="modal">
        <h3>分配菜单权限</h3>
        <div class="tree-check">
          <div v-for="node in menuTree" :key="node.id">
            <TreeNode :node="node" :checked="permDialog.checked" @toggle="toggleCheck" />
          </div>
        </div>
        <div class="modal-btns">
          <button class="btn-sm" @click="permDialog.visible = false">取消</button>
          <button class="btn-sm btn-primary" @click="handleAssignPerm">确认</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, h } from 'vue'
import { getRoleList, addRole, updateRole, deleteRole, getRoleMenus, assignRoleMenus, getMenuTree } from '../../api/index.js'

const list = ref([])

async function fetchList() {
  try { const res = await getRoleList(); list.value = res.data || [] } catch (e) { alert(e.message) }
}

// --- 新增/编辑 ---
const dialog = reactive({
  visible: false, isEdit: false, error: '',
  form: { id: null, roleCode: '', roleName: '', description: '', status: 1 }
})

function openAdd() {
  dialog.visible = true; dialog.isEdit = false; dialog.error = ''
  dialog.form = { id: null, roleCode: '', roleName: '', description: '', status: 1 }
}
function openEdit(r) {
  dialog.visible = true; dialog.isEdit = true; dialog.error = ''
  dialog.form = { id: r.id, roleCode: r.roleCode, roleName: r.roleName, description: r.description || '', status: r.status }
}
async function handleSave() {
  try {
    if (dialog.isEdit) {
      await updateRole(dialog.form.id, dialog.form)
    } else {
      await addRole(dialog.form)
    }
    dialog.visible = false
    fetchList()
  } catch (e) { dialog.error = e.message }
}

async function handleDelete(id) {
  if (!confirm('确定删除？')) return
  try { await deleteRole(id); fetchList() } catch (e) { alert(e.message) }
}

// --- 权限分配 ---
const menuTree = ref([])
const permDialog = reactive({ visible: false, roleId: null, checked: [] })

async function openPerm(r) {
  permDialog.visible = true; permDialog.roleId = r.id
  const [menus, roleMenus] = await Promise.all([getMenuTree(), getRoleMenus(r.id)])
  menuTree.value = menus.data || []
  permDialog.checked = roleMenus.data || []
}

function toggleCheck(id) {
  const idx = permDialog.checked.indexOf(id)
  if (idx > -1) permDialog.checked.splice(idx, 1)
  else permDialog.checked.push(id)
}

async function handleAssignPerm() {
  try {
    await assignRoleMenus({ roleId: permDialog.roleId, menuIds: permDialog.checked })
    permDialog.visible = false
    alert('权限已更新')
  } catch (e) { alert(e.message) }
}

// 树节点组件
const TreeNode = {
  props: ['node', 'checked'],
  emits: ['toggle'],
  setup(props, { emit }) {
    return () => h('div', { style: { paddingLeft: (props.node.parentId ? 24 : 0) + 'px', margin: '4px 0' } }, [
      h('label', { style: { cursor: 'pointer' } }, [
        h('input', {
          type: 'checkbox',
          checked: props.checked.includes(props.node.id),
          onChange: () => emit('toggle', props.node.id)
        }),
        h('span', { style: { marginLeft: '6px', fontSize: '14px' } },
          (props.node.type === 'M' ? '📁 ' : props.node.type === 'C' ? '📄 ' : '🔘 ') + props.node.menuName
        )
      ]),
      props.node.children?.map(child =>
        h(TreeNode, { node: child, checked: props.checked, onToggle: (id) => emit('toggle', id) })
      )
    ])
  }
}

onMounted(fetchList)
</script>
