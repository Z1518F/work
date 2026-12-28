import request from '@/utils/request'

export function listUsers(params) {
  return request.get('/users', { params })
}

export function createUser(data) {
  return request.post('/users', data)
}

export function updateUser(id, data) {
  return request.put(`/users/${id}`, data)
}

export function assignUserRoles(id, data) {
  return request.put(`/users/${id}/roles`, data)
}

export function listRoles() {
  return request.get('/roles')
}

export function createRole(data) {
  return request.post('/roles', data)
}

export function updateRole(id, data) {
  return request.put(`/roles/${id}`, data)
}

export function assignRolePermissions(id, data) {
  return request.put(`/roles/${id}/permissions`, data)
}

export function listPermissions() {
  return request.get('/permissions')
}
