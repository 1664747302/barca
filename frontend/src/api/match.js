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

function withUserData(data = {}) {
  const user = getCurrentUser()
  return {
    ...data,
    userId: user?.id,
    role: user?.role
  }
}

function withUserParams(params = {}) {
  const user = getCurrentUser()
  return {
    ...params,
    userId: user?.id,
    role: user?.role
  }
}

export function getMatches(params) {
  const { page, ...rest } = params || {}
  return request.get('/matches', {
    params: {
      ...rest,
      ...(page ? { pageNum: page } : {})
    }
  })
}

export function getMatchDetail(id) {
  return request.get(`/matches/${id}`, {
    params: withUserParams()
  })
}

export function createAdminMatch(data) {
  return request.post('/admin/matches', withAdminData(data))
}

export function updateAdminMatch(id, data) {
  return request.put(`/admin/matches/${id}`, withAdminData(data))
}

export function deleteAdminMatch(id) {
  return request.delete(`/admin/matches/${id}`, {
    params: withAdminParams()
  })
}

export function getMatchComments(matchId) {
  return request.get(`/matches/${matchId}/comments`)
}

export function createMatchComment(matchId, data) {
  return request.post(`/matches/${matchId}/comments`, withUserData(data))
}

export function deleteMatchComment(commentId) {
  return request.delete(`/matches/comments/${commentId}`, {
    params: withUserParams()
  })
}

export function savePlayerRating(matchId, data) {
  return request.post(`/matches/${matchId}/players/${data.playerId}/rating`, withUserData({
    rating: data.rating
  }))
}

export function getMatchRatings(matchId) {
  return request.get(`/matches/${matchId}/ratings`, {
    params: withUserParams()
  })
}
