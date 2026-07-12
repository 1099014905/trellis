import request from './request'

export function getTagList() {
  return request.get('/tags')
}

export function getTagById(id) {
  return request.get(`/tags/${id}`)
}

export function createTag(data) {
  return request.post('/tags', data)
}

export function deleteTag(id) {
  return request.delete(`/tags/${id}`)
}
