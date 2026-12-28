import request from '@/utils/request'

export function listCategories() {
  return request.get('/venue-categories')
}

export function createCategory(data) {
  return request.post('/venue-categories', data)
}

export function updateCategory(id, data) {
  return request.put(`/venue-categories/${id}`, data)
}

export function deleteCategory(id) {
  return request.delete(`/venue-categories/${id}`)
}

export function listVenues(params) {
  return request.get('/venues', { params })
}

export function getVenue(id) {
  return request.get(`/venues/${id}`)
}

export function createVenue(data) {
  return request.post('/venues', data)
}

export function updateVenue(id, data) {
  return request.put(`/venues/${id}`, data)
}

export function deleteVenue(id) {
  return request.delete(`/venues/${id}`)
}
