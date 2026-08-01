import request from './request'

export function getRecipeList(params) {
  return request.get('/recipes', { params })
}

export function getRecipeDetail(id) {
  return request.get(`/recipes/${id}`)
}

export function createRecipe(data) {
  return request.post('/recipes', data)
}

export function updateRecipe(id, data) {
  return request.put(`/recipes/${id}`, data)
}

export function deleteRecipe(id) {
  return request.delete(`/recipes/${id}`)
}
