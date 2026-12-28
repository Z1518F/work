<template>
  <div>
    <el-card class="page-card" shadow="never">
      <div class="toolbar">
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 160px" @change="load(1)">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="名称 / 编号 / 位置" clearable @keyup.enter="load(1)" />
        <el-input-number v-model="query.minCapacity" :min="1" :max="10000" controls-position="right" style="width: 140px" />
        <el-button type="primary" @click="load(1)">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="name" label="场地名称" min-width="150" />
        <el-table-column prop="code" label="编号" width="110" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="capacity" label="容纳人数" width="90" align="center" />
        <el-table-column prop="location" label="位置" min-width="150" />
        <el-table-column prop="description" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '可预约' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button type="primary" link :disabled="row.status !== 1" @click="openReserve(row)">预约</el-button>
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

    <el-dialog v-model="dialogVisible" title="提交预约申请" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="预约场地">
          <el-input :model-value="currentVenue ? currentVenue.name + '（' + currentVenue.location + '）' : ''" disabled />
        </el-form-item>
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="活动说明" prop="purpose">
          <el-input v-model="form.purpose" type="textarea" :rows="2" maxlength="500" />
        </el-form-item>
        <el-form-item label="起止时间" prop="range">
          <el-date-picker
            v-model="form.range"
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
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listCategories, listVenues } from '@/api/venue'
import { createReservation } from '@/api/reservation'
import { useUserStore } from '@/store/user'

const router = useRouter()
const store = useUserStore()

const categories = ref([])
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, categoryId: null, keyword: '', minCapacity: null })

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const currentVenue = ref(null)
const form = reactive({ title: '', purpose: '', range: [] })
const rules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  range: [{ required: true, type: 'array', message: '请选择起止时间', trigger: 'change' }]
}

async function load(page) {
  if (typeof page === 'number') query.page = page
  loading.value = true
  try {
    const data = await listVenues(query)
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.categoryId = null
  query.keyword = ''
  query.minCapacity = null
  load(1)
}

function openReserve(row) {
  if (!store.isLogin) {
    ElMessage.warning('请先登录后再预约')
    router.push({ path: '/login', query: { redirect: '/venues' } })
    return
  }
  currentVenue.value = row
  form.title = ''
  form.purpose = ''
  form.range = []
  dialogVisible.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createReservation({
      venueId: currentVenue.value.id,
      title: form.title,
      purpose: form.purpose,
      startTime: form.range[0],
      endTime: form.range[1]
    })
    ElMessage.success('预约申请已提交，等待场地管理员审批')
    dialogVisible.value = false
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  load(1)
  categories.value = await listCategories()
})
</script>
