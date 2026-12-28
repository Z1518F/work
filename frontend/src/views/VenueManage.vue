<template>
  <div>
    <el-card class="page-card" shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="场地管理" name="venue">
          <div class="toolbar">
            <el-select v-model="vQuery.categoryId" placeholder="全部分类" clearable style="width: 140px" @change="loadVenues(1)">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-input v-model="vQuery.keyword" placeholder="名称 / 编号 / 位置" clearable @keyup.enter="loadVenues(1)" />
            <el-select v-model="vQuery.status" placeholder="全部状态" clearable style="width: 120px" @change="loadVenues(1)">
              <el-option label="可预约" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
            <el-button type="primary" @click="loadVenues(1)">查询</el-button>
            <el-button v-perm="'venue:manage'" type="success" @click="openVenueDialog()">新增场地</el-button>
          </div>
          <el-table v-loading="vLoading" :data="venues" border stripe>
            <el-table-column prop="name" label="场地名称" min-width="140" />
            <el-table-column prop="code" label="编号" width="100" />
            <el-table-column prop="categoryName" label="分类" width="90" />
            <el-table-column prop="capacity" label="容纳人数" width="90" align="center" />
            <el-table-column prop="location" label="位置" min-width="140" />
            <el-table-column prop="description" label="说明" min-width="180" show-overflow-tooltip />
            <el-table-column label="状态" width="85" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '可预约' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" align="center" fixed="right">
              <template #default="{ row }">
                <el-button v-perm="'venue:manage'" link type="primary" @click="openVenueDialog(row)">编辑</el-button>
                <el-button v-perm="'venue:manage'" link type="danger" @click="removeVenue(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pager">
            <el-pagination
              background
              layout="total, prev, pager, next"
              :total="vTotal"
              :page-size="vQuery.size"
              :current-page="vQuery.page"
              @current-change="loadVenues"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="分类管理" name="category">
          <div class="toolbar">
            <el-button v-perm="'venue_category:manage'" type="success" @click="openCategoryDialog()">新增分类</el-button>
          </div>
          <el-table :data="categories" border stripe>
            <el-table-column prop="name" label="分类名称" min-width="140" />
            <el-table-column prop="code" label="分类编码" min-width="140" />
            <el-table-column prop="sort" label="排序" width="80" align="center" />
            <el-table-column prop="createdAt" label="创建时间" width="170" />
            <el-table-column label="操作" width="140" align="center">
              <template #default="{ row }">
                <el-button v-perm="'venue_category:manage'" link type="primary" @click="openCategoryDialog(row)">编辑</el-button>
                <el-button v-perm="'venue_category:manage'" link type="danger" @click="removeCategory(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="venueVisible" :title="venueForm.id ? '编辑场地' : '新增场地'" width="520px">
      <el-form ref="venueRef" :model="venueForm" :rules="venueRules" label-width="90px">
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="venueForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="场地名称" prop="name"><el-input v-model="venueForm.name" maxlength="64" /></el-form-item>
        <el-form-item label="场地编号" prop="code"><el-input v-model="venueForm.code" maxlength="32" /></el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="venueForm.capacity" :min="1" :max="100000" />
        </el-form-item>
        <el-form-item label="位置" prop="location"><el-input v-model="venueForm.location" maxlength="128" /></el-form-item>
        <el-form-item label="说明" prop="description">
          <el-input v-model="venueForm.description" type="textarea" :rows="2" maxlength="500" />
        </el-form-item>
        <el-form-item label="可预约">
          <el-switch v-model="venueForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="venueVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitVenue">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="categoryVisible" :title="categoryForm.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form ref="categoryRef" :model="categoryForm" :rules="categoryRules" label-width="90px">
        <el-form-item label="分类名称" prop="name"><el-input v-model="categoryForm.name" maxlength="32" /></el-form-item>
        <el-form-item label="分类编码" prop="code"><el-input v-model="categoryForm.code" maxlength="32" placeholder="小写字母、数字或下划线" /></el-form-item>
        <el-form-item label="排序" prop="sort"><el-input-number v-model="categoryForm.sort" :min="0" :max="9999" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listCategories, createCategory, updateCategory, deleteCategory,
  listVenues, createVenue, updateVenue, deleteVenue
} from '@/api/venue'

const activeTab = ref('venue')
const categories = ref([])
const venues = ref([])
const vTotal = ref(0)
const vLoading = ref(false)
const vQuery = reactive({ page: 1, size: 10, categoryId: null, keyword: '', status: null })

const venueVisible = ref(false)
const venueRef = ref()
const venueForm = reactive({ id: null, categoryId: null, name: '', code: '', capacity: 30, location: '', description: '', status: 1 })
const venueRules = {
  categoryId: [{ required: true, message: '请选择所属分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入场地名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入场地编号', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'change' }],
  location: [{ required: true, message: '请输入场地位置', trigger: 'blur' }]
}

const categoryVisible = ref(false)
const categoryRef = ref()
const categoryForm = reactive({ id: null, name: '', code: '', sort: 0 })
const categoryRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  code: [
    { required: true, message: '请输入分类编码', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]{1,31}$/, message: '须以小写字母开头，由小写字母、数字或下划线组成', trigger: 'blur' }
  ]
}
const submitting = ref(false)

async function loadCategories() {
  categories.value = await listCategories()
}

async function loadVenues(page) {
  if (typeof page === 'number') vQuery.page = page
  vLoading.value = true
  try {
    const data = await listVenues(vQuery)
    venues.value = data.records
    vTotal.value = data.total
  } finally {
    vLoading.value = false
  }
}

function openVenueDialog(row) {
  if (row) {
    Object.assign(venueForm, {
      id: row.id, categoryId: row.categoryId, name: row.name, code: row.code,
      capacity: row.capacity, location: row.location, description: row.description || '', status: row.status
    })
  } else {
    Object.assign(venueForm, { id: null, categoryId: null, name: '', code: '', capacity: 30, location: '', description: '', status: 1 })
  }
  venueVisible.value = true
}

async function submitVenue() {
  const valid = await venueRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      categoryId: venueForm.categoryId, name: venueForm.name, code: venueForm.code,
      capacity: venueForm.capacity, location: venueForm.location,
      description: venueForm.description, status: venueForm.status
    }
    if (venueForm.id) {
      await updateVenue(venueForm.id, payload)
    } else {
      await createVenue(payload)
    }
    ElMessage.success('保存成功')
    venueVisible.value = false
    loadVenues()
  } finally {
    submitting.value = false
  }
}

async function removeVenue(row) {
  try {
    await ElMessageBox.confirm(`确认删除场地「${row.name}」吗？`, '删除场地', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteVenue(row.id)
  ElMessage.success('已删除')
  loadVenues()
}

function openCategoryDialog(row) {
  if (row) {
    Object.assign(categoryForm, { id: row.id, name: row.name, code: row.code, sort: row.sort })
  } else {
    Object.assign(categoryForm, { id: null, name: '', code: '', sort: 0 })
  }
  categoryVisible.value = true
}

async function submitCategory() {
  const valid = await categoryRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = { name: categoryForm.name, code: categoryForm.code, sort: categoryForm.sort }
    if (categoryForm.id) {
      await updateCategory(categoryForm.id, payload)
    } else {
      await createCategory(payload)
    }
    ElMessage.success('保存成功')
    categoryVisible.value = false
    loadCategories()
  } finally {
    submitting.value = false
  }
}

async function removeCategory(row) {
  try {
    await ElMessageBox.confirm(`确认删除分类「${row.name}」吗？`, '删除分类', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteCategory(row.id)
  ElMessage.success('已删除')
  loadCategories()
}

onMounted(() => {
  loadCategories()
  loadVenues(1)
})
</script>
