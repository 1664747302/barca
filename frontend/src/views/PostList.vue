<template>
  <section class="page-section">
    <div class="section-toolbar">
      <h2>帖子列表</h2>
      <el-button type="primary" @click="$router.push('/post/create')">发布帖子</el-button>
    </div>

    <el-card shadow="hover">
      <div class="filter-row">
        <el-select v-model="query.categoryId" clearable placeholder="全部分类" @change="handleCategoryChange">
          <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
        </el-select>
      </div>

      <el-skeleton :loading="loading" animated :rows="6">
        <el-empty v-if="posts.length === 0" description="暂无帖子" />
        <div v-else class="post-list">
          <router-link v-for="post in posts" :key="post.id" class="post-item" :to="`/posts/${post.id}`">
            <div class="post-main">
              <el-avatar :size="42">{{ getAvatarText(post) }}</el-avatar>
              <div class="post-body">
                <h3>{{ post.title }}</h3>
                <p class="post-meta">
                  <span>{{ getAuthorName(post) }}</span>
                  <el-tag size="small" type="primary">{{ getCategoryName(post) }}</el-tag>
                  <span>{{ formatTime(post.createTime || post.create_time) }}</span>
                </p>
              </div>
            </div>
            <span class="post-views">
              {{ post.viewCount ?? post.view_count ?? 0 }} 浏览
              · {{ post.likeCount ?? post.like_count ?? 0 }} 点赞
              · {{ post.commentCount ?? post.comment_count ?? 0 }} 评论
            </span>
          </router-link>
        </div>
      </el-skeleton>

      <div class="pagination-row">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :current-page="query.page"
          :page-size="query.pageSize"
          :total="total"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCategories } from '../api/category'
import { getPosts } from '../api/post'
import { pickList, pickTotal } from '../utils/response'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const categories = ref([])
const posts = ref([])
const total = ref(0)
const query = reactive({
  page: Number(route.query.page || 1),
  pageSize: 10,
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : ''
})

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : ''
}

function getAuthorName(post) {
  return post.authorNickname || post.nickname || post.authorName || '论坛用户'
}

function getCategoryName(post) {
  return post.categoryName || post.category_name || '未分类'
}

function getAvatarText(post) {
  return getAuthorName(post).slice(0, 1).toUpperCase()
}

async function loadPosts() {
  loading.value = true
  try {
    const params = {
      page: query.page,
      pageSize: query.pageSize
    }
    if (query.categoryId) params.categoryId = query.categoryId
    const result = await getPosts(params)
    posts.value = pickList(result)
    total.value = pickTotal(result, posts.value.length)
  } finally {
    loading.value = false
  }
}

function syncRoute() {
  router.replace({
    path: '/posts',
    query: {
      page: query.page,
      ...(query.categoryId ? { categoryId: query.categoryId } : {})
    }
  })
}

function handleCategoryChange() {
  query.page = 1
  syncRoute()
  loadPosts()
}

function handlePageChange(page) {
  query.page = page
  syncRoute()
  loadPosts()
}

watch(
  () => route.query.categoryId,
  value => {
    query.categoryId = value ? Number(value) : ''
    query.page = 1
    loadPosts()
  }
)

onMounted(async () => {
  const categoryResult = await getCategories()
  categories.value = pickList(categoryResult)
  await loadPosts()
})
</script>
