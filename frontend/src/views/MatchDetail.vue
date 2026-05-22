<template>
  <section class="page-section">
    <el-card>
      <el-skeleton :loading="loading" animated :rows="8">
        <template v-if="match">
          <div class="detail-header">
            <h2>巴塞罗那 vs {{ match.opponent }}</h2>
            <p>
              <el-tag size="small" type="primary">{{ match.competition || '比赛' }}</el-tag>
              <span>{{ formatTime(match.matchTime) }}</span>
              <strong>{{ match.barcaScore ?? '-' }} : {{ match.opponentScore ?? '-' }}</strong>
            </p>
          </div>
          <div class="post-content">{{ match.description || '暂无比赛简介' }}</div>
        </template>
        <el-empty v-else description="比赛记录不存在" />
      </el-skeleton>
    </el-card>

    <el-card class="mt-16">
      <template #header>登场球员与评分</template>
      <el-empty v-if="players.length === 0" description="暂无登场球员" />
      <el-row v-else :gutter="16" class="player-rating-grid">
        <el-col v-for="player in players" :key="player.id" :xs="24" :sm="12" :md="8" :lg="6">
          <div class="player-rating-card">
            <el-image class="player-photo" :src="playerPhoto(player)" fit="contain">
              <template #error>
                <div class="player-photo-placeholder">
                  <span>{{ player.name?.slice(0, 1) || '球' }}</span>
                </div>
              </template>
            </el-image>
            <div class="player-card-body">
              <div class="player-card-title">
                <strong>{{ player.name }}</strong>
                <el-tag size="small" effect="plain">{{ player.number ?? '-' }}号</el-tag>
              </div>
              <div class="player-card-meta">
                <span>{{ player.position || '位置未填' }}</span>
                <span v-if="player.age">{{ player.age }}岁</span>
              </div>
              <div class="player-card-score">
                <span>球迷评分</span>
                <strong>{{ formatAvgRating(player) }}</strong>
                <small>{{ ratingCountText(player) }}</small>
              </div>
              <el-rate
                v-model="player.myRating"
                :max="5"
                :disabled="player.hasRated || !!player.myRating"
                @change="value => submitRating(player, value)"
              />
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="mt-16">
      <template #header>比赛评论</template>
      <div class="comment-editor">
        <el-input
          v-model.trim="commentContent"
          type="textarea"
          :rows="3"
          placeholder="写下你的比赛看法"
          @focus="guardLogin"
        />
        <el-button type="primary" :loading="commentSubmitting" @click="submitComment">发表评论</el-button>
      </div>

      <el-divider />

      <el-empty v-if="comments.length === 0" description="暂无评论" />
      <div v-else class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-meta">
            <strong>{{ comment.userNickname || '论坛用户' }}</strong>
            <span>{{ formatTime(comment.createTime) }}</span>
            <el-button v-if="canDeleteComment(comment)" link type="danger" @click="removeComment(comment)">删除</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createMatchComment,
  deleteMatchComment,
  getMatchComments,
  getMatchDetail,
  getMatchRatings,
  savePlayerRating
} from '../api/match'
import { getCurrentUser } from '../utils/auth'
import { pickData, pickList } from '../utils/response'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const commentSubmitting = ref(false)
const match = ref(null)
const comments = ref([])
const ratings = ref([])
const commentContent = ref('')
const user = computed(() => getCurrentUser())
const players = computed(() => match.value?.players || [])
const ratingMap = computed(() => {
  const map = {}
  ratings.value.forEach(item => {
    map[item.playerId] = item
  })
  return map
})

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

function playerPhoto(player) {
  return player.photo || ''
}

function formatAvgRating(player) {
  const rating = player.avgScore
  return rating == null ? '暂无' : `${Number(rating).toFixed(1)} 分`
}

function ratingCountText(player) {
  const count = player.ratingCount || 0
  return count > 0 ? `${count}人评分` : '暂无评分'
}

function guardLogin() {
  if (!user.value) {
    ElMessage.warning('请先登录')
  }
}

async function loadDetail() {
  loading.value = true
  try {
    const result = await getMatchDetail(route.params.id)
    match.value = pickData(result)
    comments.value = match.value?.comments || []
    ratings.value = match.value?.ratings || []
    applyRatingsToPlayers()
  } finally {
    loading.value = false
  }
}

async function refreshComments() {
  comments.value = pickList(await getMatchComments(route.params.id))
}

async function refreshRatings() {
  ratings.value = pickList(await getMatchRatings(route.params.id))
  applyRatingsToPlayers()
}

function applyRatingsToPlayers() {
  const list = match.value?.players || []
  list.forEach(player => {
    const rating = ratingMap.value[player.id] || {}
    player.avgScore = rating.avgScore ?? null
    player.ratingCount = rating.ratingCount || 0
    player.myRating = rating.myRating ?? 0
    player.hasRated = !!(rating.hasRated || rating.myRating)
    player.photo = player.photo || rating.photo || ''
    player.position = player.position || rating.position || ''
  })
}

async function submitRating(player, value) {
  const previousRating = ratingMap.value[player.id]?.myRating ?? (player.hasRated ? player.myRating : 0)
  if (player.hasRated) {
    return
  }
  if (!user.value) {
    player.myRating = 0
    ElMessage.warning('请先登录后再评分')
    return
  }
  if (!value) return
  try {
    await savePlayerRating(route.params.id, {
      playerId: player.id,
      rating: value
    })
    player.myRating = value
    player.hasRated = true
    ElMessage.success('评分成功')
    await refreshRatings()
  } catch (error) {
    player.myRating = previousRating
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
    await createMatchComment(route.params.id, {
      content: commentContent.value
    })
    commentContent.value = ''
    ElMessage.success('评论已发表')
    await refreshComments()
  } finally {
    commentSubmitting.value = false
  }
}

function canDeleteComment(comment) {
  return user.value?.role === 'admin' || user.value?.id === comment.userId
}

async function removeComment(comment) {
  await ElMessageBox.confirm('确定删除这条评论吗？', '操作确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteMatchComment(comment.id)
  ElMessage.success('评论已删除')
  await refreshComments()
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

.player-rating-grid {
  row-gap: 16px;
}

.player-rating-card {
  height: 100%;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  background: #fff;
}

.player-photo {
  width: 100%;
  height: 260px;
  border-radius: 6px;
  display: block;
  overflow: hidden;
  background: #f5f7fa;
}

.player-photo :deep(img) {
  object-position: center top;
}

.player-photo-placeholder {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  color: #909399;
  background: #f5f7fa;
  font-size: 42px;
  font-weight: 700;
}

.player-card-body {
  display: grid;
  gap: 10px;
  margin-top: 12px;
}

.player-card-title,
.player-card-meta,
.player-card-score {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.player-card-title strong {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.player-card-meta {
  color: #606266;
  font-size: 13px;
}

.player-card-score {
  padding: 10px 0;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
}

.player-card-score strong {
  color: #c41230;
}

.player-card-score small {
  color: #909399;
}
</style>
