import request from './request'

export function getIngredientList(params) {
  return request.get('/ingredients', { params })
}

export function createIngredient(data) {
  return request.post('/ingredients', data)
}

export function updateIngredient(id, data) {
  return request.put(`/ingredients/${id}`, data)
}

export function deleteIngredient(id) {
  return request.delete(`/ingredients/${id}`)
}
