// 预约状态在前端的展示文案与标签颜色
export const STATUS_MAP = {
  PENDING: { text: '待审批', type: 'warning' },
  APPROVED: { text: '已通过', type: 'success' },
  REJECTED: { text: '已驳回', type: 'danger' },
  CANCELLED: { text: '已取消', type: 'info' },
  COMPLETED: { text: '已完成', type: 'primary' }
}

export function statusText(status) {
  return (STATUS_MAP[status] || {}).text || status
}

export function statusType(status) {
  return (STATUS_MAP[status] || {}).type || 'info'
}
