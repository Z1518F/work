<template>
  <div>
    <el-card class="page-card" shadow="never">
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="load(1)">
          <el-option v-for="(v, k) in STATUS_MAP" :key="k" :label="v.text" :value="k" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="活动名称 / 预约单号" clearable @keyup.enter="load(1)" />
        <el-button type="primary" @click="load(1)">查询</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="reservationNo" label="预约单号" width="180" />
        <el-table-column prop="applicantName" label="申请人" width="90" />
        <el-table-column prop="venueName" label="场地" min-width="130" />
        <el-table-column prop="title" label="活动名称" min-width="130" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="270" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showLogs(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" v-perm="'reservation:approve'" link type="success" @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.status === 'PENDING'" v-perm="'reservation:reject'" link type="danger" @click="handleReject(row)">驳回</el-button>
            <el-button v-if="row.status === 'APPROVED'" v-perm="'reservation:complete'" link type="primary" @click="handleComplete(row)">完成</el-button>
            <el-button v-if="row.status === 'PENDING' || row.status === 'APPROVED'" v-perm="'reservation:cancel'" link type="warning" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="query.size"
          :current-page="query.page"
          @current-change="load"
        />
      </div>
    </el-card>

    <el-dialog v-model="logsVisible" title="预约详情与状态流转日志" width="620px">
      <el-descriptions v-if="currentRow" :column="2" border size="small" style="margin-bottom: 16px">
        <el-descriptions-item label="预约单号">{{ currentRow.reservationNo }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="statusType(currentRow.status)">{{ statusText(currentRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentRow.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="场地">{{ currentRow.venueName }}</el-descriptions-item>
        <el-descriptions-item label="活动名称">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="起止时间">{{ currentRow.startTime }} ~ {{ currentRow.endTime }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ currentRow.reviewerName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ currentRow.reviewRemark || '—' }}</el-descriptions-item>
      </el-descriptions>
      <el-timeline v-loading="logsLoading">
        <el-timeline-item v-for="log in logs" :key="log.id" :timestamp="log.createdAt" placement="top">
          {{ log.fromStatus ? statusText(log.fromStatus) : '提交申请' }} → {{ statusText(log.toStatus) }}
          <span v-if="log.operatorName">，操作人：{{ log.operatorName }}</span>
          <span v-if="log.remark">，备注：{{ log.remark }}</span>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listReservations,
  approveReservation,
  rejectReservation,
  completeReservation,
  cancelReservation,
  listReservationLogs
} from '@/api/reservation'
import { STATUS_MAP, statusText, statusType } from '@/utils/status'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })

const logsVisible = ref(false)
const logsLoading = ref(false)
const logs = ref([])
const currentRow = ref(null)

async function load(page) {
  if (typeof page === 'number') query.page = page
  loading.value = true
  try {
    const data = await listReservations(query)
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function handleApprove(row) {
  try {
    await ElMessageBox.confirm(`确认审批通过「${row.title}」的预约申请吗？`, '审批通过', { type: 'warning' })
  } catch (e) {
    return
  }
  await approveReservation(row.id)
  ElMessage.success('已审批通过')
  load()
}

async function handleReject(row) {
  let remark = ''
  try {
    const res = await ElMessageBox.prompt('请填写驳回原因', '审批驳回', {
      inputPattern: /\S+/,
      inputErrorMessage: '驳回原因不能为空',
      confirmButtonText: '确定驳回',
      cancelButtonText: '返回'
    })
    remark = res.value.trim()
  } catch (e) {
    return
  }
  await rejectReservation(row.id, { remark })
  ElMessage.success('已驳回该预约')
  load()
}

async function handleComplete(row) {
  try {
    await ElMessageBox.confirm(`确认将「${row.title}」标记为已完成吗？`, '完成预约', { type: 'warning' })
  } catch (e) {
    return
  }
  await completeReservation(row.id)
  ElMessage.success('预约已完成')
  load()
}

async function handleCancel(row) {
  let remark = ''
  try {
    const res = await ElMessageBox.prompt('请输入取消原因（可选）', '取消预约', {
      inputValue: '',
      inputValidator: () => true,
      confirmButtonText: '确定取消',
      cancelButtonText: '返回'
    })
    remark = (res.value || '').trim()
  } catch (e) {
    return
  }
  await cancelReservation(row.id, remark ? { remark } : {})
  ElMessage.success('预约已取消')
  load()
}

async function showLogs(row) {
  currentRow.value = row
  logs.value = []
  logsVisible.value = true
  logsLoading.value = true
  try {
    logs.value = await listReservationLogs(row.id)
  } finally {
    logsLoading.value = false
  }
}

onMounted(() => load(1))
</script>
