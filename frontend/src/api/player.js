import request from './request'

function getCurrentUser() {
  return JSON.parse(sessionStorage.getItem('userInfo') || 'null')
}

function withAdminData(data = {}) {
  const user = getCurrentUser()
  return {
    ...data,
    userId: user?.id,
    role: user?.role
  }
}

function withAdminParams(params = {}) {
  const user = getCurrentUser()
  return {
    ...params,
    userId: user?.id,
    role: user?.role
  }
}

export function getPlayers() {
  return request.get('/players')
}

export function getPlayerDetail(id) {
  return request.get(`/players/${id}`)
}

export function createAdminPlayer(data) {
  return request.post('/admin/players', withAdminData(data))
}

export function updateAdminPlayer(id, data) {
  return request.put(`/admin/players/${id}`, withAdminData(data))
}

export function deleteAdminPlayer(id) {
  return request.delete(`/admin/players/${id}`, {
    params: withAdminParams()
  })
}
