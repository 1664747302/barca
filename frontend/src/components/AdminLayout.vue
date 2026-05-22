<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="admin-title">后台管理</div>
      <router-link to="/admin" :class="{ 'admin-nav-active': isActive('/admin') }">管理首页</router-link>
      <router-link :to="{ path: '/admin', hash: '#users' }" :class="{ 'admin-nav-active': isActive('/admin', '#users') }">用户管理</router-link>
      <router-link :to="{ path: '/admin', hash: '#posts' }" :class="{ 'admin-nav-active': isActive('/admin', '#posts') }">帖子管理</router-link>
      <router-link :to="{ path: '/admin', hash: '#comments' }" :class="{ 'admin-nav-active': isActive('/admin', '#comments') }">评论管理</router-link>
      <router-link :to="{ path: '/admin', hash: '#notices' }" :class="{ 'admin-nav-active': isActive('/admin', '#notices') }">公告管理</router-link>
      <router-link to="/admin/players" :class="{ 'admin-nav-active': isActive('/admin/players') }">球员管理</router-link>
      <router-link to="/admin/matches" :class="{ 'admin-nav-active': isActive('/admin/matches') }">比赛管理</router-link>
      <router-link to="/">返回前台</router-link>
    </aside>
    <section class="admin-content">
      <router-view />
    </section>
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'

const route = useRoute()

function isActive(path, hash = '') {
  return route.path === path && route.hash === hash
}
</script>
