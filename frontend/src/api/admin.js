import request from './request'

function withAdminParams(params = {}) {
  const user = JSON.parse(sessionStorage.getItem('userInfo') || 'null')
  return {
    ...params,
    userId: user?.id,
    role: user?.role
  }
}

export function getAdminStatistics() {
  return request.get('/admin/statistics', {
    params: withAdminParams()
  })
}

export function getAdminUsers(params) {
  return request.get('/admin/users', {
    params: withAdminParams(params)
  })
}

export function updateAdminUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, null, {
    params: withAdminParams({ status })
  })
}

export function getAdminPosts(params) {
  return request.get('/admin/posts', {
    params: withAdminParams(params)
  })
}

export function deleteAdminPost(id) {
  return request.delete(`/admin/posts/${id}`, {
    params: withAdminParams()
  })
}

export function getAdminComments(params) {
  return request.get('/admin/comments', {
    params: withAdminParams(params)
  })
}

export function deleteAdminComment(id) {
  return request.delete(`/admin/comments/${id}`, {
    params: withAdminParams()
  })
}

export function createAdminNotice(data) {
  const user = JSON.parse(sessionStorage.getItem('userInfo') || 'null')
  return request.post('/admin/notices', {
    ...data,
    userId: user?.id,
    role: user?.role
  })
}

export function deleteAdminNotice(id) {
  return request.delete(`/admin/notices/${id}`, {
    params: withAdminParams()
  })
}
