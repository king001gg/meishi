import request from './request'

export function toggleLike(recipeId) {
  return request.post(`/likes/${recipeId}`)
}

export function getMyLikes(params) {
  return request.get('/likes', { params })
}
