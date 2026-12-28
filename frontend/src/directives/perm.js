import { useUserStore } from '@/store/user'

// 按钮级权限指令：v-perm="'reservation:approve'" 或 v-perm="['a', 'b']"
// 当前用户不具备任一权限时移除元素；真正的权限校验始终在后端完成。
export default {
  mounted(el, binding) {
    const store = useUserStore()
    const need = binding.value
    const ok = Array.isArray(need) ? store.hasAny(need) : store.hasPerm(need)
    if (!ok && el.parentNode) {
      el.parentNode.removeChild(el)
    }
  }
}
