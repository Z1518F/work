<template>
  <div>
    <el-card class="page-card" shadow="never">
      <div class="toolbar">
        <el-button v-perm="'role:manage'" type="success" @click="openDialog()">新增角色</el-button>
        <span style="color: #909399; font-size: 13px">修改角色权限后，该角色用户无需重新登录，下一次请求即按新权限鉴权。</span>
      </div>
      <el-table v-loading="loading" :data="roles" border stripe>
        <el-table-column prop="code" label="角色编码" width="150" />
        <el-table-column prop="name" label="角色名称" width="130" />
        <el-table-column prop="description" label="描述" min-width="220" />
        <el-table-column label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="权限数" width="85" align="center">
          <template #default="{ row }">{{ (row.permissionIds || []).length }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button v-perm="'role:manage'" link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button v-perm="'role:assign-perm'" link type="primary" :disabled="row.code === 'SUPER_ADMIN'" @click="openPerm(row)">分配权限</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '新增角色'" width="440px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色编码" prop="code"><el-input v-model="form.code" maxlength="32" placeholder="如 EVENT_AUDITOR" /></el-form-item>
        <el-form-item label="角色名称" prop="name"><el-input v-model="form.name" maxlength="32" /></el-form-item>
        <el-form-item label="描述" prop="description"><el-input v-model="form.description" type="textarea" :rows="2" maxlength="255" /></el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permVisible" :title="'为「' + permForm.roleName + '」分配权限'" width="640px">
      <div class="perm-box" v-loading="permLoading">
        <el-checkbox-group v-model="permForm.permissionIds">
          <el-checkbox v-for="p in permissions" :key="p.id" :value="p.id">
            {{ p.name }}（{{ p.code }}）
          </el-checkbox>
        </el-checkbox-group>
      </div>
      <template #footer>
        <el-button @click="permVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitPerm">保存并立即生效</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listRoles, createRole, updateRole, assignRolePermissions, listPermissions } from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const roles = ref([])
const permissions = ref([])

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, code: '', name: '', description: '', status: 1 })
const rules = {
  code: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    { pattern: /^[A-Za-z][A-Za-z0-9_]{1,31}$/, message: '须以字母开头，由字母、数字或下划线组成', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const permVisible = ref(false)
const permLoading = ref(false)
const permForm = reactive({ id: null, roleName: '', permissionIds: [] })

async function load() {
  loading.value = true
  try {
    roles.value = await listRoles()
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    Object.assign(form, { id: row.id, code: row.code, name: row.name, description: row.description || '', status: row.status })
  } else {
    Object.assign(form, { id: null, code: '', name: '', description: '', status: 1 })
  }
  dialogVisible.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = { code: form.code, name: form.name, description: form.description, status: form.status }
    if (form.id) {
      await updateRole(form.id, payload)
    } else {
      await createRole(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function openPerm(row) {
  permVisible.value = true
  permLoading.value = true
  try {
    if (!permissions.value.length) {
      permissions.value = await listPermissions()
    }
    permForm.id = row.id
    permForm.roleName = row.name
    permForm.permissionIds = [...(row.permissionIds || [])]
  } finally {
    permLoading.value = false
  }
}

async function submitPerm() {
  submitting.value = true
  try {
    await assignRolePermissions(permForm.id, { permissionIds: permForm.permissionIds })
    ElMessage.success('权限已更新，下一次请求立即生效')
    permVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.perm-box {
  max-height: 420px;
  overflow-y: auto;
  padding: 4px 8px;
}

.perm-box .el-checkbox {
  display: block;
  margin-bottom: 8px;
  height: auto;
}
</style>
