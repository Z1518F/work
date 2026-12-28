<template>
  <div v-loading="loading">
    <el-row :gutter="16" style="margin-bottom: 16px">
      <el-col v-for="c in cards" :key="c.label" :span="4">
        <el-card class="stat-card" shadow="never">
          <div>{{ c.label }}</div>
          <div class="num">{{ c.value }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="10">
        <el-card shadow="never" style="margin-bottom: 16px">
          <template #header>预约状态分布</template>
          <el-table :data="data.statusDistribution || []" border size="small">
            <el-table-column label="状态">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="count" label="数量" align="center" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card shadow="never" style="margin-bottom: 16px">
          <template #header>场地使用情况（按预约数量）</template>
          <el-table :data="data.venueUsage || []" border size="small" max-height="330">
            <el-table-column prop="venueName" label="场地" min-width="140" />
            <el-table-column prop="totalCount" label="预约总数" align="center" />
            <el-table-column prop="approvedCount" label="已通过/已完成" align="center" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    <el-card shadow="never">
      <template #header>近期预约</template>
      <el-table :data="data.recentReservations || []" border size="small">
        <el-table-column prop="reservationNo" label="预约单号" width="180" />
        <el-table-column prop="applicantName" label="申请人" width="90" />
        <el-table-column prop="venueName" label="场地" min-width="130" />
        <el-table-column prop="title" label="活动名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getOverview } from '@/api/stats'
import { statusText, statusType } from '@/utils/status'

const loading = ref(false)
const data = ref({})

const cards = computed(() => [
  { label: '预约总数', value: data.value.totalReservations ?? 0 },
  { label: '待审批', value: data.value.pendingCount ?? 0 },
  { label: '已通过', value: data.value.approvedCount ?? 0 },
  { label: '已完成', value: data.value.completedCount ?? 0 },
  { label: '场地数', value: data.value.totalVenues ?? 0 },
  { label: '用户数', value: data.value.totalUsers ?? 0 }
])

onMounted(async () => {
  loading.value = true
  try {
    data.value = await getOverview()
  } finally {
    loading.value = false
  }
})
</script>
