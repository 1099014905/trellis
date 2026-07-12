import request from './request'

export function getComments(articleId, params) {
  return request.get(`/articles/${articleId}/comments`, { params })
}

export function createComment(articleId, data) {
  return request.post(`/articles/${articleId}/comments`, data)
}

export function getAdminComments(params) {
  return request.get('/admin/comments', { params })
}

export function approveComment(id) {
  return request.put(`/admin/comments/${id}/approve`)
}

export function deleteComment(id) {
  return request.delete(`/admin/comments/${id}`)
}
