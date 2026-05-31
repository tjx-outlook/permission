/**
 * v-permission 指令：根据权限标识控制元素显示
 *
 * 用法:
 *   <button v-permission="'user:add'">新增</button>
 *   <button v-permission="['user:add','user:edit']">需要任一权限</button>
 */

// 用户拥有的权限列表（登录后从后端获取）
let userPerms = []

export function setUserPerms(perms) {
  userPerms = perms || []
}

export function hasPermission(perm) {
  if (!perm) return true
  if (Array.isArray(perm)) {
    return perm.some(p => userPerms.includes(p))
  }
  return userPerms.includes(perm)
}

export default {
  mounted(el, binding) {
    const perm = binding.value
    if (!hasPermission(perm)) {
      el.parentNode?.removeChild(el)
    }
  }
}
