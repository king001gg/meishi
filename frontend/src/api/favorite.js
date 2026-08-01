import request from './request'

export function toggleFavorite(recipeId) {
  return request.post(`/favorites/${recipeId}`)
}

export function getMyFavorites(params) {
  return request.get('/favorites', { params })
}
