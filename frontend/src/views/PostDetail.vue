<template>
  <section class="page-section">
    <el-card>
      <el-skeleton :loading="loading" animated :rows="8">
        <template v-if="post">
          <div class="detail-header">
            <h2>{{ post.title }}</h2>
            <p>
              <el-tag size="small" type="primary">{{ post.categoryName || post.category_name || '未分类' }}</el-tag>
              <span>{{ getAuthorName(post) }}</span>
              <span>{{ formatTime(post.createTime || post.create_time) }}</span>
              <span>{{ post.viewCount ?? post.view_count ?? 0 }} 浏览</span>
              <span>{{ comments.length }} 评论</span>
            </p>
            <el-button :type="liked ? 'primary' : 'default'" :loading="likeSubmitting" @click="handleLike">
              {{ liked ? '已点赞' : '点赞' }} {{ likeCount }}
            </el-button>
          </div>
          <div class="post-content">{{ post.content }}</div>
        </template>
        <el-empty v-else description="帖子不存在" />
      </el-skeleton>
    </el-card>

    <el-card class="mt-16">
      <template #header>评论列表</template>
      <div class="comment-editor">
        <el-input
          v-model.trim="commentContent"
          type="textarea"
          :rows="3"
          placeholder="写下你的评论"
          @focus="guardLogin"
        />
        <el-button type="primary" :loading="commentSubmitting" @click="submitComment">发表评论</el-button>
      </div>

      <el-divider />

      <el-empty v-if="comments.length === 0" description="暂无评论" />
      <div v-else class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-meta">
            <strong>{{ comment.userNickname || comment.nickname || comment.authorNickname || comment.authorName || '论坛用户' }}</strong>
            <span>{{ formatTime(comment.createTime || comment.create_time) }}</span>
          </div>
          <p>{{ comment.content }}</p>
        </div>
      </div>
    </el-card>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPostDetail, getPostLikes, togglePostLike } from '../api/post'
import { createComment, getComments } from '../api/comment'
import { getCurrentUser } from '../utils/auth'
import { pickData, pickList } from '../utils/response'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const commentSubmitting = ref(false)
const likeSubmitting = ref(false)
const post = ref(null)
const comments = ref([])
const commentContent = ref('')
const liked = ref(false)
const likeCount = ref(0)
const user = computed(() => getCurrentUser())

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : ''
}

function getAuthorName(value) {
  return value.authorNickname || value.nickname || value.authorName || '论坛用户'
}

function guardLogin() {
  if (!user.value) {
    ElMessage.warning('请先登录')
  }
}

async function refreshComments() {
  comments.value = pickList(await getComments({ postId: route.params.id }))
}

async function refreshLikes() {
  const result = await getPostLikes(route.params.id, user.value?.id)
  const data = pickData(result) || {}
  likeCount.value = data.likeCount ?? post.value?.likeCount ?? post.value?.like_count ?? 0
  liked.value = Boolean(data.liked)
}

async function loadDetail() {
  loading.value = true
  try {
    const [postResult, commentResult] = await Promise.all([
      getPostDetail(route.params.id),
      getComments({ postId: route.params.id })
    ])
    post.value = pickData(postResult)
    comments.value = pickList(commentResult)
    likeCount.value = post.value?.likeCount ?? post.value?.like_count ?? 0
    await refreshLikes()
  } finally {
    loading.value = false
  }
}

async function handleLike() {
  if (!user.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  likeSubmitting.value = true
  try {
    const result = await togglePostLike(route.params.id, user.value.id)
    const data = pickData(result) || {}
    liked.value = Boolean(data.liked)
    likeCount.value = data.likeCount ?? likeCount.value
  } finally {
    likeSubmitting.value = false
  }
}

async function submitComment() {
  if (!user.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (!commentContent.value) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentSubmitting.value = true
  try {
    await createComment({
      postId: Number(route.params.id),
      userId: user.value.id,
      role: user.value.role,
      content: commentContent.value
    })
    commentContent.value = ''
    ElMessage.success('评论已发表')
    await refreshComments()
  } finally {
    commentSubmitting.value = false
  }
}

onMounted(loadDetail)
</script>

<style scoped>
.comment-editor {
  display: grid;
  gap: 12px;
}

.comment-editor .el-button {
  justify-self: start;
}

.detail-header {
  display: grid;
  gap: 12px;
}

.detail-header .el-button {
  justify-self: start;
}
</style>
