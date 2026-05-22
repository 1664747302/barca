<template>
  <section class="page-section profile-page">
    <el-row :gutter="16">
      <el-col :md="8" :sm="24">
        <el-card>
          <template #header>个人资料</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
            <el-descriptions-item label="昵称">{{ user.nickname }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ user.role === 'admin' ? '管理员' : '普通用户' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :md="16" :sm="24">
        <el-card>
          <template #header>我的帖子</template>
          <el-skeleton :loading="loading" animated :rows="5">
            <el-empty v-if="posts.length === 0" description="暂无帖子" />
            <div v-else class="post-list">
              <router-link v-for="post in posts" :key="post.id" class="post-item" :to="`/posts/${post.id}`">
                <div>
                  <h3>{{ post.title }}</h3>
                  <p>{{ post.categoryName || post.category_name || '未分类' }} · {{ formatTime(post.createTime || post.create_time) }}</p>
                </div>
                <span>{{ post.viewCount ?? post.view_count ?? 0 }} 浏览</span>
              </router-link>
            </div>
          </el-skeleton>
        </el-card>
      </el-col>
    </el-row>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getPosts } from '../api/post'
import { getCurrentUser } from '../utils/auth'
import { pickList } from '../utils/response'

const user = getCurrentUser()
const loading = ref(false)
const posts = ref([])

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : ''
}

onMounted(async () => {
  loading.value = true
  try {
    const result = await getPosts({ userId: user.id, page: 1, pageSize: 20 })
    posts.value = pickList(result)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.profile-page {
  position: relative;
  isolation: isolate;
  min-height: calc(100vh - 140px);
  padding: 28px 0 24px;
}

.profile-page::before {
  position: fixed;
  inset: 64px 0 0;
  z-index: -2;
  content: "";
  background: url("/background-images/fans.png") center / cover no-repeat;
  filter: blur(2px);
  transform: scale(1.01);
}

.profile-page::after {
  position: fixed;
  inset: 64px 0 0;
  z-index: -1;
  content: "";
  background: rgba(245, 247, 251, 0.4);
}

.profile-page :deep(.el-card) {
  border-color: rgba(255, 255, 255, 0.58);
  background: rgba(255, 255, 255, 0.87);
  box-shadow: 0 16px 38px rgba(0, 29, 61, 0.16);
  backdrop-filter: blur(6px);
}

.profile-page :deep(.el-card__header),
.profile-page :deep(.el-card__body) {
  background: transparent;
}
</style>
