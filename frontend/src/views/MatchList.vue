<template>
  <section class="page-section">
    <div class="section-toolbar">
      <h2>比赛记录</h2>
    </div>

    <el-card>
      <el-skeleton :loading="loading" animated :rows="6">
        <el-empty v-if="matches.length === 0" description="暂无比赛记录" />
        <div v-else class="match-list">
          <router-link v-for="match in matches" :key="match.id" class="match-item" :to="`/matches/${match.id}`">
            <div>
              <h3>{{ match.competition || '比赛' }} · 巴塞罗那 vs {{ match.opponent }}</h3>
              <p>{{ formatTime(match.matchTime) }}</p>
            </div>
            <strong>{{ scoreText(match) }}</strong>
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
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMatches } from '../api/match'
import { pickList, pickTotal } from '../utils/response'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const matches = ref([])
const total = ref(0)
const query = reactive({
  page: Number(route.query.page || 1),
  pageSize: 10
})

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '时间待定'
}

function scoreText(match) {
  const barca = match.barcaScore ?? '-'
  const opponent = match.opponentScore ?? '-'
  return `${barca} : ${opponent}`
}

async function loadMatches() {
  loading.value = true
  try {
    const result = await getMatches(query)
    matches.value = pickList(result)
    total.value = pickTotal(result, matches.value.length)
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  query.page = page
  router.replace({ path: '/matches', query: { page } })
  loadMatches()
}

onMounted(loadMatches)
</script>

<style scoped>
.match-list {
  display: grid;
  gap: 12px;
}

.match-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  color: inherit;
  text-decoration: none;
}

.match-item h3 {
  margin: 0 0 8px;
}

.match-item p {
  margin: 0;
  color: #909399;
}

.match-item strong {
  min-width: 84px;
  text-align: right;
  font-size: 24px;
}
</style>
