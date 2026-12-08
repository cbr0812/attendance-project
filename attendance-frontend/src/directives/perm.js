/**
 * 权限指令：v-perm="'attendance:check'"
 * 当前用户无该权限时，从 DOM 中移除元素。
 */
export default {
  mounted(el, binding) {
    const perm = binding.value
    if (!perm) return
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    const perms = user?.permissions || []
    if (!perms.includes(perm)) {
      el.remove()
    }
  },
}
