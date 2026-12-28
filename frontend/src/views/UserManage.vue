<template>
  <div>
    <el-card class="page-card" shadow="never">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="用户名 / 姓名 / 邮箱" clearable @keyup.enter="load(1)" />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px" @change="load(1)">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="load(1)">查询</el-button>
        <el-button v-perm="'user:create'" type="success" @click="openCreate">新增用户</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="110" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column label="角色" min-width="150">
          <template #default="{ row }">{{ (row.roleNames || []).join('、') }}</template>
        </el-table-column>
        <el-table-column label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'user:update'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'user:assign-role'" link type="primary" @click="openAssign(row)">分配角色</el-button>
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

    <el-dialog v-model="createVisible" title="新增用户" width="480px">
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-width="80px">
        <el-form-item label="用户名" prop="username"><el-input v-model="createForm.username" placeholder="4-20 位字母或数字" /></el-form-item>
        <el-form-item label="密码" prop="password"><el-input v-model="createForm.password" type="password" show-password placeholder="8-32 位，同时包含字母和数字" /></el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="createForm.realName" /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="createForm.email" /></el-form-item>
        <el-form-item label="电话" prop="phone"><el-input v-model="createForm.phone" /></el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-checkbox-group v-model="createForm.roleIds">
            <el-checkbox v-for="r in roles" :key="r.id" :value="r.id">{{ r.name }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editVisible" title="编辑用户" width="440px">
      <el-form ref="editRef" :model="editForm" :rules="editRules" label-width="80px">
        <el-form-item label="用户名"><el-input :model-value="editForm.username" disabled /></el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="editForm.realName" /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="editForm.email" /></el-form-item>
        <el-form-item label="电话" prop="phone"><el-input v-model="editForm.phone" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignVisible" title="分配角色" width="420px">
      <el-form label-width="80px">
        <el-form-item label="用户"><el-input :model-value="assignForm.username" disabled /></el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="assignForm.roleIds">
            <el-checkbox v-for="r in roles" :key="r.id" :value="r.id">{{ r.name }}（{{ r.code }}）</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAssign">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listUsers, createUser, updateUser, assignUserRoles, listRoles } from '@/api/system'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const roles = ref([])
const submitting = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })

const createVisible = ref(false)
const createRef = ref()
const createForm = reactive({ username: '', password: '', realName: '', email: '', phone: '', roleIds: [] })
const createRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9]{4,20}$/, message: '用户名必须为 4 到 20 位字母或数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&._-]{8,32}$/, message: '密码长度须为 8 到 32 位，且同时包含字母和数字', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  roleIds: [{ required: true, type: 'array', min: 1, message: '请至少选择一个角色', trigger: 'change' }]
}

const editVisible = ref(false)
const editRef = ref()
const editForm = reactive({ id: null, username: '', realName: '', email: '', phone: '', status: 1 })
const editRules = {
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const assignVisible = ref(false)
const assignForm = reactive({ id: null, username: '', roleIds: [] })

async function load(page) {
  if (typeof page === 'number') query.page = page
  loading.value = true
  try {
    const data = await listUsers(query)
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(createForm, { username: '', password: '', realName: '', email: '', phone: '', roleIds: [] })
  createVisible.value = true
}

async function submitCreate() {
  const valid = await createRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = { ...createForm }
    if (!payload.email) delete payload.email
    if (!payload.phone) delete payload.phone
    await createUser(payload)
    ElMessage.success('用户已创建')
    createVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

function openEdit(row) {
  Object.assign(editForm, { id: row.id, username: row.username, realName: row.realName || '', email: row.email || '', phone: row.phone || '', status: row.status })
  editVisible.value = true
}

async function submitEdit() {
  const valid = await editRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await updateUser(editForm.id, { realName: editForm.realName, email: editForm.email || null, phone: editForm.phone, status: editForm.status })
    ElMessage.success('保存成功')
    editVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

function openAssign(row) {
  Object.assign(assignForm, { id: row.id, username: row.username, roleIds: [...(row.roleIds || [])] })
  assignVisible.value = true
}

async function submitAssign() {
  if (!assignForm.roleIds.length) {
    ElMessage.warning('请至少选择一个角色')
    return
  }
  submitting.value = true
  try {
    await assignUserRoles(assignForm.id, { roleIds: assignForm.roleIds })
    ElMessage.success('角色已更新，该用户下一次请求即按新角色鉴权')
    assignVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  load(1)
  roles.value = await listRoles().catch(() => [])
})
</script>
