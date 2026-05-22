import request from './request'

export function getComments(params) {
  return request.get(`/comments/post/${params.postId}`)
}

export function createComment(data) {
  return request.post('/comments', data)
}

export function deleteComment(id, params) {
  return request.delete(`/comments/${id}`, { params })
}
