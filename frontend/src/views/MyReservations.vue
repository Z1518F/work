<template>
  <div>
    <el-card class="page-card" shadow="never">
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="load(1)">
          <el-option v-for="(v, k) in STATUS_MAP" :key="k" :label="v.text" :value="k" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="活动名称 / 预约单号" clearable @keyup.enter="load(1)" />
        <el-button type="primary" @click="load(1)">查询</el-button>
        <el-button @click="router.push('/venues')">去预约场地</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="reservationNo" label="预约单号" width="180" />
        <el-table-column prop="venueName" label="场地" min-width="130" />
        <el-table-column prop="title" label="活动名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewRemark" label="审批意见" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showLogs(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" link type="primary" @click="openEdit(row)">修改</el-button>
            <el-button v-if="row.status === 'PENDING' || row.status === 'APPROVED'" link type="danger" @click="handleCancel(row)">取消</el-button>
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

    <el-dialog v-model="editVisible" title="修改预约申请" width="520px">
      <el-form ref="editRef" :model="editForm" :rules="editRules" label-width="90px">
        <el-form-item label="预约场地" prop="venueId">
          <el-select v-model="editForm.venueId" placeholder="请选择场地" style="width: 100%">
            <el-option v-for="v in venues" :key="v.id" :label="v.name + '（' + v.location + '）'" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="editForm.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="活动说明" prop="purpose">
          <el-input v-model="editForm.purpose" type="textarea" :rows="2" maxlength="500" />
        </el-form-item>
        <el-form-item label="起止时间" prop="range">
          <el-date-picker
            v-model="editForm.range"
            type="datetimerange"
            value-format="YYYY-MM-DD HH:mm:ss"
            format="YYYY-MM-DD HH:mm:ss"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="logsVisible" title="预约详情与状态流转日志" width="600px">
      <el-descriptions v-if="currentRow" :column="2" border size="small" style="margin-bottom: 16px">
        <el-descriptions-item label="预约单号">{{ currentRow.reservationNo }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="statusType(currentRow.status)">{{ statusText(currentRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="场地">{{ currentRow.venueName }}</el-descriptions-item>
        <el-descriptions-item label="活动名称">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentRow.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentRow.endTime }}</el-descriptions-item>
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listReservations, updateReservation, cancelReservation, listReservationLogs } from '@/api/reservation'
import { listVenues } from '@/api/venue'
import { STATUS_MAP, statusText, statusType } from '@/utils/status'

const router = useRouter()
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })
const venues = ref([])

const editVisible = ref(false)
const editRef = ref()
const submitting = ref(false)
const editingId = ref(null)
const editForm = reactive({ venueId: null, title: '', purpose: '', range: [] })
const editRules = {
  venueId: [{ required: true, message: '请选择场地', trigger: 'change' }],
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  range: [{ required: true, type: 'array', message: '请选择起止时间', trigger: 'change' }]
}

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

async function openEdit(row) {
  editingId.value = row.id
  editForm.venueId = row.venueId
  editForm.title = row.title
  editForm.purpose = row.purpose || ''
  editForm.range = [row.startTime, row.endTime]
  editVisible.value = true
  if (!venues.value.length) {
    const data = await listVenues({ page: 1, size: 100 })
    venues.value = data.records.filter((v) => v.status === 1)
  }
}

async function submitEdit() {
  const valid = await editRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await updateReservation(editingId.value, {
      venueId: editForm.venueId,
      title: editForm.title,
      purpose: editForm.purpose,
      startTime: editForm.range[0],
      endTime: editForm.range[1]
    })
    ElMessage.success('预约已修改')
    editVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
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
