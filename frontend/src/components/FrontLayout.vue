<template>
  <div class="app-shell">
    <header class="front-header">
      <router-link class="brand" to="/">
        <span class="brand-mark">FCB</span>
        <span>巴塞罗那球迷论坛</span>
      </router-link>
      <nav class="front-nav">
        <router-link to="/">首页</router-link>
        <router-link to="/posts">帖子列表</router-link>
        <router-link to="/players">球员</router-link>
        <router-link to="/matches">比赛记录</router-link>
        <router-link to="/post/create">发帖</router-link>
        <router-link to="/profile">个人中心</router-link>
        <router-link v-if="user?.role === 'admin'" to="/admin">后台管理</router-link>
        <router-link v-if="!user" to="/login">登录</router-link>
        <button v-else class="text-button" @click="logout">退出</button>
      </nav>
    </header>
    <main class="front-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearCurrentUser, getCurrentUser } from '../utils/auth'

const router = useRouter()
const route = useRoute()
const user = ref(getCurrentUser())

watch(
  () => route.fullPath,
  () => {
    user.value = getCurrentUser()
  }
)

function logout() {
  clearCurrentUser()
  user.value = null
  router.push('/login')
}
</script>
