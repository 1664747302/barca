const USER_KEY = 'userInfo'

export function getCurrentUser() {
  return JSON.parse(sessionStorage.getItem(USER_KEY) || 'null')
}

export function setCurrentUser(user) {
  sessionStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearCurrentUser() {
  sessionStorage.removeItem(USER_KEY)
}

export function isAdmin() {
  return getCurrentUser()?.role === 'admin'
}
