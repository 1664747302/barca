<template>
  <section class="page-section home-page">
    <div class="page-title">
      <p>Barcelona Fan Forum</p>
      <h1>巴塞罗那球迷论坛</h1>
    </div>

    <el-card class="official-news-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>巴萨官方新闻</span>
          <span class="official-source">FC Barcelona 中文官网</span>
        </div>
      </template>
      <el-skeleton :loading="officialNewsLoading" animated :rows="3">
        <el-empty v-if="officialNews.length === 0" description="暂无官方新闻" />
        <div v-else class="official-news-list">
          <router-link
            v-for="news in officialNews"
            :key="news.url"
            class="official-news-item"
            :to="getOfficialNewsRoute(news)"
          >
            <img
              class="official-news-cover"
              :src="getNewsImage(news.coverImageUrl)"
              :alt="news.title || 'Official news cover'"
              @error="handleImageError"
            />
            <div class="official-news-meta">
              <el-tag size="small" type="danger" effect="dark">{{ displayNewsCategory(news.category) }}</el-tag>
              <span>{{ news.publishTimeText }}</span>
            </div>
            <h3>{{ news.title }}</h3>
            <p>来源：{{ news.source || 'FC Barcelona 中文官网' }}</p>
          </router-link>
        </div>
      </el-skeleton>
    </el-card>

    <el-row :gutter="16">
      <el-col :md="16" :sm="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新帖子</span>
              <router-link to="/posts">查看更多</router-link>
            </div>
          </template>
          <el-skeleton :loading="loading" animated :rows="4">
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
                </span>
              </router-link>
            </div>
          </el-skeleton>
        </el-card>
      </el-col>

      <el-col :md="8" :sm="24">
        <el-card shadow="hover">
          <template #header>热帖排行</template>
          <el-skeleton :loading="loading" animated :rows="4">
            <el-empty v-if="hotPosts.length === 0" description="暂无热帖" />
            <div v-else class="hot-list">
              <router-link v-for="(post, index) in hotPosts" :key="post.id" class="hot-item" :to="`/posts/${post.id}`">
                <strong>{{ index + 1 }}</strong>
                <div>
                  <h4>{{ post.title }}</h4>
                  <p>
                    {{ getAuthorName(post) }}
                    · {{ post.viewCount ?? post.view_count ?? 0 }} 浏览
                    · {{ post.likeCount ?? post.like_count ?? 0 }} 点赞
                    · {{ post.commentCount ?? post.comment_count ?? 0 }} 评论
                  </p>
                </div>
              </router-link>
            </div>
          </el-skeleton>
        </el-card>

        <el-card class="mt-16" shadow="hover">
          <template #header>系统公告</template>
          <el-skeleton :loading="loading" animated :rows="3">
            <el-empty v-if="notices.length === 0" description="暂无公告" />
            <div v-else class="notice-list">
              <div v-for="notice in notices" :key="notice.id" class="notice-item">
                <h3>{{ notice.title }}</h3>
                <p>{{ notice.content }}</p>
              </div>
            </div>
          </el-skeleton>
        </el-card>

        <el-card class="mt-16" shadow="hover">
          <template #header>帖子分类</template>
          <el-empty v-if="categories.length === 0" description="暂无分类" />
          <div v-else class="category-list">
            <router-link v-for="category in categories" :key="category.id" :to="{ path: '/posts', query: { categoryId: category.id } }">
              {{ category.name }}
            </router-link>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getHotPosts, getPosts } from '../api/post'
import { getNotices } from '../api/notice'
import { getCategories } from '../api/category'
import { getOfficialNews } from '../api/news'
import { pickList } from '../utils/response'

const loading = ref(false)
const officialNewsLoading = ref(false)
const posts = ref([])
const hotPosts = ref([])
const notices = ref([])
const categories = ref([])
const officialNews = ref([])
const DEFAULT_NEWS_IMAGE = '/background-images/camp%20nuo.png'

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

function getOfficialNewsRoute(news) {
  const params = new URLSearchParams()
  params.set('url', news.url || '')
  params.set('title', news.title || '')
  params.set('category', displayNewsCategory(news.category))
  params.set('publishTimeText', news.publishTimeText || '')
  params.set('source', news.source || 'FC Barcelona 中文官网')
  params.set('coverImageUrl', news.coverImageUrl || '')
  return `/official-news?${params.toString()}`
}

function isGarbledText(value) {
  return /[瀹鏂伴椈绔涓骞鏈圽鏃澶灏鍓峾]/.test(String(value || ''))
}

function displayNewsCategory(value) {
  return value && !isGarbledText(value) ? value : '官方新闻'
}

function getNewsImage(value) {
  return value || DEFAULT_NEWS_IMAGE
}

function handleImageError(event) {
  if (event?.target && !event.target.src.endsWith(DEFAULT_NEWS_IMAGE)) {
    event.target.src = DEFAULT_NEWS_IMAGE
  }
}

onMounted(async () => {
  loading.value = true
  officialNewsLoading.value = true
  try {
    const [postResult, hotResult, noticeResult, categoryResult, officialNewsResult] = await Promise.allSettled([
      getPosts({ page: 1, pageSize: 5 }),
      getHotPosts(5),
      getNotices(),
      getCategories(),
      getOfficialNews()
    ])
    posts.value = postResult.status === 'fulfilled' ? pickList(postResult.value).slice(0, 5) : []
    hotPosts.value = hotResult.status === 'fulfilled' ? pickList(hotResult.value).slice(0, 5) : []
    notices.value = noticeResult.status === 'fulfilled' ? pickList(noticeResult.value).slice(0, 3) : []
    categories.value = categoryResult.status === 'fulfilled' ? pickList(categoryResult.value) : []
    officialNews.value = officialNewsResult.status === 'fulfilled' ? pickList(officialNewsResult.value).slice(0, 4) : []
  } finally {
    loading.value = false
    officialNewsLoading.value = false
  }
})
</script>

<style scoped>
.home-page {
  position: relative;
  isolation: isolate;
  min-height: calc(100vh - 140px);
  padding-bottom: 24px;
}

.home-page::before {
  position: fixed;
  inset: 64px 0 0;
  z-index: -2;
  content: "";
  background: url("/background-images/camp nuo.png") center / cover no-repeat;
  filter: blur(2px);
  transform: scale(1.01);
}

.home-page::after {
  position: fixed;
  inset: 64px 0 0;
  z-index: -1;
  content: "";
  background: rgba(245, 247, 251, 0.38);
}

.home-page :deep(.el-card) {
  border-color: rgba(255, 255, 255, 0.58);
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 16px 38px rgba(0, 29, 61, 0.16);
  backdrop-filter: blur(6px);
}

.home-page :deep(.el-card__header),
.home-page :deep(.el-card__body) {
  background: transparent;
}

.official-news-card {
  margin-bottom: 16px;
}

.official-source {
  color: var(--barca-red);
  font-size: 13px;
  font-weight: 700;
}

.official-news-list {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.official-news-item {
  display: flex;
  flex-direction: column;
  min-height: 292px;
  overflow: hidden;
  border: 1px solid rgba(0, 77, 152, 0.16);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 10px 22px rgba(0, 29, 61, 0.12);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.official-news-item:hover {
  border-color: var(--barca-red);
  box-shadow: 0 18px 34px rgba(0, 29, 61, 0.2);
  transform: translateY(-4px);
}

.official-news-cover {
  width: 100%;
  aspect-ratio: 16 / 9;
  object-fit: cover;
  background: rgba(0, 77, 152, 0.08);
}

.official-news-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  padding: 14px 14px 0;
  color: var(--text-muted);
  font-size: 12px;
}

.official-news-meta :deep(.el-tag) {
  border-color: #e40046;
  background: #e40046;
  font-weight: 700;
}

.official-news-item h3 {
  margin: 10px 14px 12px;
  color: var(--barca-blue);
  font-size: 18px;
  font-weight: 800;
  line-height: 1.45;
}

.official-news-item p {
  margin: auto 14px 14px;
  color: var(--text-muted);
  font-size: 13px;
}

@media (max-width: 1100px) {
  .official-news-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .official-news-list {
    grid-template-columns: 1fr;
  }
}

.hot-list {
  display: grid;
  gap: 10px;
}

.hot-item {
  display: grid;
  grid-template-columns: 28px 1fr;
  gap: 10px;
  color: inherit;
  text-decoration: none;
}

.hot-item strong {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  color: #fff;
  background: #b10f2e;
  border-radius: 4px;
}

.hot-item h4 {
  margin: 0 0 4px;
  font-size: 14px;
}

.hot-item p {
  margin: 0;
  color: #64748b;
  font-size: 12px;
  line-height: 1.5;
}
</style>
