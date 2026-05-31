<template>
  <div>
    <h2>菜单管理</h2>

    <div class="toolbar">
      <button class="btn-sm btn-success" v-permission="'menu:add'" @click="openAdd(0)">新增顶级菜单</button>
    </div>

    <!-- 树形表格 -->
    <table class="data-table">
      <thead>
        <tr>
          <th>菜单名称</th><th>类型</th><th>路径</th><th>权限标识</th>
          <th>图标</th><th>排序</th><th>状态</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <template v-for="node in tree" :key="node.id">
          <TreeNodeRow :node="node" :depth="0"
            @edit="openEdit" @add="openAdd" @delete="handleDelete" />
        </template>
      </tbody>
    </table>

    <!-- ===== 弹窗 ===== -->
    <div v-if="dialog.visible" class="modal-overlay" @click.self="dialog.visible = false">
      <div class="modal">
        <h3>{{ dialog.isEdit ? '编辑菜单' : '新增菜单' }}</h3>
        <div v-if="dialog.error" class="msg msg-error">{{ dialog.error }}</div>
        <form @submit.prevent="handleSave">
          <div class="form-group">
            <label>父级</label>
            <span>{{ dialog.parentName }}</span>
          </div>
          <div class="form-group">
            <label>菜单名称</label>
            <input v-model="dialog.form.menuName" required />
          </div>
          <div class="form-group">
            <label>类型</label>
            <select v-model="dialog.form.type">
              <option value="M">目录</option>
              <option value="C">菜单</option>
              <option value="B">按钮</option>
            </select>
          </div>
          <div class="form-group" v-if="dialog.form.type !== 'B'">
            <label>路由路径</label>
            <input v-model="dialog.form.path" />
          </div>
          <div class="form-group" v-if="dialog.form.type === 'C'">
            <label>组件路径</label>
            <input v-model="dialog.form.component" />
          </div>
          <div class="form-group">
            <label>权限标识</label>
            <input v-model="dialog.form.perms" />
          </div>
          <div class="form-group" v-if="dialog.form.type !== 'B'">
            <label>图标</label>
            <input v-model="dialog.form.icon" />
          </div>
          <div class="form-group">
            <label>排序</label>
            <input v-model="dialog.form.sortOrder" type="number" />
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
  </div>
</template>

<script setup>
import { ref, reactive, h, onMounted } from 'vue'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '../../api/index.js'

const tree = ref([])

async function fetchTree() {
  try { const res = await getMenuTree(); tree.value = res.data || [] } catch (e) { alert(e.message) }
}

const typeMap = { M: '目录', C: '菜单', B: '按钮' }

// --- 新增/编辑 ---
const dialog = reactive({
  visible: false, isEdit: false, error: '', parentName: '顶级',
  form: { id: null, parentId: 0, menuName: '', type: 'M', path: '', component: '', perms: '', icon: '', sortOrder: 0, status: 1 }
})

function openAdd(parentId) {
  dialog.visible = true; dialog.isEdit = false; dialog.error = ''
  dialog.form = { id: null, parentId: parentId, menuName: '', type: 'M', path: '', component: '', perms: '', icon: '', sortOrder: 0, status: 1 }
}

function openEdit(node) {
  dialog.visible = true; dialog.isEdit = true; dialog.error = ''
  dialog.form = {
    id: node.id, parentId: node.parentId, menuName: node.menuName,
    type: node.type, path: node.path || '', component: node.component || '',
    perms: node.perms || '', icon: node.icon || '', sortOrder: node.sortOrder || 0,
    status: node.status
  }
}

async function handleSave() {
  try {
    if (dialog.isEdit) {
      await updateMenu(dialog.form.id, dialog.form)
    } else {
      await addMenu(dialog.form)
    }
    dialog.visible = false
    fetchTree()
  } catch (e) { dialog.error = e.message }
}

async function handleDelete(id) {
  if (!confirm('确定删除？（会同时删除子菜单）')) return
  try { await deleteMenu(id); fetchTree() } catch (e) { alert(e.message) }
}

// --- 树节点行组件 ---
const TreeNodeRow = {
  props: ['node', 'depth'],
  emits: ['edit', 'add', 'delete'],
  setup(props, { emit }) {
    const indent = props.depth * 24
    const prefix = props.depth > 0 ? '├─ ' : ''

    return () => [
      h('tr', { key: props.node.id }, [
        h('td', { style: { paddingLeft: indent + 16 + 'px' } }, prefix + props.node.menuName),
        h('td', typeMap[props.node.type] || props.node.type),
        h('td', props.node.path || '-'),
        h('td', props.node.perms || '-'),
        h('td', props.node.icon || '-'),
        h('td', props.node.sortOrder),
        h('td', h('span', { class: props.node.status === 1 ? 'tag-success' : 'tag-error' },
          props.node.status === 1 ? '启用' : '禁用')),
        h('td', { class: 'actions' }, [
          props.node.type !== 'B' ? h('button', {
            class: 'btn-xs', onClick: () => emit('add', props.node.id)
          }, '新增子级') : null,
          h('button', { class: 'btn-xs', onClick: () => emit('edit', props.node) }, '编辑'),
          h('button', { class: 'btn-xs btn-danger-text', onClick: () => emit('delete', props.node.id) }, '删除')
        ])
      ]),
      ...(props.node.children || []).map(child =>
        h(TreeNodeRow, {
          node: child, depth: props.depth + 1,
          onEdit: (n) => emit('edit', n),
          onAdd: (pid) => emit('add', pid),
          onDelete: (id) => emit('delete', id)
        })
      )
    ]
  }
}

onMounted(fetchTree)
</script>
