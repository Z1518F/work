import request from '@/utils/request'

export function listReservations(params) {
  return request.get('/reservations', { params })
}

export function getReservation(id) {
  return request.get(`/reservations/${id}`)
}

export function createReservation(data) {
  return request.post('/reservations', data)
}

export function updateReservation(id, data) {
  return request.put(`/reservations/${id}`, data)
}

export function cancelReservation(id, data) {
  return request.post(`/reservations/${id}/cancel`, data || {})
}

export function approveReservation(id) {
  return request.post(`/reservations/${id}/approve`)
}

export function rejectReservation(id, data) {
  return request.post(`/reservations/${id}/reject`, data)
}

export function completeReservation(id) {
  return request.post(`/reservations/${id}/complete`)
}

export function listReservationLogs(id) {
  return request.get(`/reservations/${id}/logs`)
}
