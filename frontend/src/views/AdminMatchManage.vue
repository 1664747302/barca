<template>
  <section class="admin-page">
    <div class="admin-page-title">
      <h2>比赛管理</h2>
      <el-button type="primary" @click="openCreate">新增比赛</el-button>
    </div>

    <el-card>
      <el-table v-loading="loading" :data="matches" border>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="matchTime" label="比赛时间" min-width="150">
          <template #default="{ row }">{{ formatTime(row.matchTime) }}</template>
        </el-table-column>
        <el-table-column prop="competition" label="赛事" width="130" />
        <el-table-column prop="opponent" label="对手" min-width="150" />
        <el-table-column label="比分" width="100">
          <template #default="{ row }">{{ row.barcaScore ?? '-' }} : {{ row.opponentScore ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="removeMatch(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑比赛' : '新增比赛'" width="680px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="对手" prop="opponent">
          <el-input v-model.trim="form.opponent" />
        </el-form-item>
        <el-form-item label="比赛时间">
          <el-date-picker
            v-model="form.matchTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择比赛时间"
          />
        </el-form-item>
        <el-form-item label="赛事">
          <el-input v-model.trim="form.competition" placeholder="西甲、欧冠、国王杯" />
        </el-form-item>
        <el-form-item label="比分">
          <div class="score-inputs">
            <el-input-number v-model="form.barcaScore" :min="0" controls-position="right" />
            <span>:</span>
            <el-input-number v-model="form.opponentScore" :min="0" controls-position="right" />
          </div>
        </el-form-item>
        <el-form-item label="登场球员">
          <el-select v-model="form.playerIds" multiple filterable placeholder="请选择球员" class="full-select">
            <el-option
              v-for="player in players"
              :key="player.id"
              :label="playerLabel(player)"
              :value="player.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model.trim="form.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPlayers } from '../api/player'
import { createAdminMatch, deleteAdminMatch, getMatchDetail, getMatches, updateAdminMatch } from '../api/match'
import { pickData, pickList, pickTotal } from '../utils/response'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const matches = ref([])
const players = ref([])
const total = ref(0)
const query = reactive({ page: 1, pageSize: 10 })
const form = reactive({
  id: null,
  opponent: '',
  matchTime: '',
  competition: '',
  barcaScore: null,
  opponentScore: null,
  description: '',
  playerIds: []
})
const rules = {
  opponent: [{ required: true, message: '请输入对手球队', trigger: 'blur' }]
}

onMounted(async () => {
  await Promise.all([loadMatches(), loadPlayers()])
})

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

function playerLabel(player) {
  return `${player.number ?? '-'}号 ${player.name}`
}

async function loadPlayers() {
  players.value = pickList(await getPlayers())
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

function resetForm() {
  Object.assign(form, {
    id: null,
    opponent: '',
    matchTime: '',
    competition: '',
    barcaScore: null,
    opponentScore: null,
    description: '',
    playerIds: []
  })
  formRef.value?.clearValidate()
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

async function openEdit(row) {
  resetForm()
  const detail = pickData(await getMatchDetail(row.id))
  Object.assign(form, {
    id: detail.id,
    opponent: detail.opponent,
    matchTime: detail.matchTime,
    competition: detail.competition,
    barcaScore: detail.barcaScore,
    opponentScore: detail.opponentScore,
    description: detail.description,
    playerIds: (detail.players || []).map(player => player.id)
  })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = {
      opponent: form.opponent,
      matchTime: form.matchTime || null,
      competition: form.competition,
      barcaScore: form.barcaScore,
      opponentScore: form.opponentScore,
      description: form.description,
      playerIds: form.playerIds
    }
    if (form.id) {
      await updateAdminMatch(form.id, data)
      ElMessage.success('比赛已更新')
    } else {
      await createAdminMatch(data)
      ElMessage.success('比赛已新增')
    }
    dialogVisible.value = false
    await loadMatches()
  } finally {
    submitting.value = false
  }
}

async function removeMatch(row) {
  await ElMessageBox.confirm(`确定删除与“${row.opponent}”的比赛记录吗？`, '操作确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteAdminMatch(row.id)
  ElMessage.success('比赛已删除')
  await loadMatches()
}

function handlePageChange(page) {
  query.page = page
  loadMatches()
}
</script>

<style scoped>
.score-inputs {
  display: flex;
  align-items: center;
  gap: 10px;
}

.full-select {
  width: 100%;
}
</style>
