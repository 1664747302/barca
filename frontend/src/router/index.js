import { createRouter, createWebHistory } from 'vue-router'
import FrontLayout from '../components/FrontLayout.vue'
import AdminLayout from '../components/AdminLayout.vue'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import PostList from '../views/PostList.vue'
import PostDetail from '../views/PostDetail.vue'
import PostCreate from '../views/PostCreate.vue'
import Profile from '../views/Profile.vue'
import AdminDashboard from '../views/AdminDashboard.vue'
import PlayerList from '../views/PlayerList.vue'
import MatchList from '../views/MatchList.vue'
import MatchDetail from '../views/MatchDetail.vue'
import AdminPlayerManage from '../views/AdminPlayerManage.vue'
import AdminMatchManage from '../views/AdminMatchManage.vue'
import { getCurrentUser, isAdmin } from '../utils/auth'

const routes = [
  {
    path: '/',
    component: FrontLayout,
    children: [
      { path: '', name: 'home', component: Home },
      { path: 'login', name: 'login', component: Login },
      { path: 'register', name: 'register', component: Register },
      { path: 'posts', name: 'posts', component: PostList },
      { path: 'posts/:id', name: 'postDetail', component: PostDetail },
      { path: 'players', name: 'players', component: PlayerList },
      { path: 'matches', name: 'matches', component: MatchList },
      { path: 'matches/:id', name: 'matchDetail', component: MatchDetail },
      {
        path: '/official-news',
        name: 'OfficialNewsDetail',
        component: () => import('@/views/OfficialNewsDetail.vue')
      },
      { path: 'post/create', name: 'postCreate', component: PostCreate, meta: { requiresAuth: true } },
      { path: 'profile', name: 'profile', component: Profile, meta: { requiresAuth: true } }
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    children: [
      { path: '', name: 'adminDashboard', component: AdminDashboard },
      { path: 'players', name: 'adminPlayers', component: AdminPlayerManage },
      { path: 'matches', name: 'adminMatches', component: AdminMatchManage }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to) {
    if (to.hash) {
      return {
        el: to.hash,
        top: 12
      }
    }
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  const user = getCurrentUser()
  if (to.meta.requiresAuth && !user) {
    next('/login')
    return
  }
  if (to.path.startsWith('/admin')) {
    if (!isAdmin()) {
      next('/')
      return
    }
  }
  next()
})

export default router
