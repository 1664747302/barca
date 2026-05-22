<template>
  <section class="page-section">
    <div class="section-toolbar">
      <h2>球员列表</h2>
    </div>

    <el-card>
      <el-skeleton :loading="loading" animated :rows="6">
        <el-empty v-if="players.length === 0" description="暂无球员" />
        <el-table v-else :data="players" border>
          <el-table-column prop="number" label="号码" width="90">
            <template #default="{ row }">{{ row.number ?? '-' }}</template>
          </el-table-column>
          <el-table-column prop="name" label="姓名" min-width="160" />
          <el-table-column prop="age" label="年龄" width="100">
            <template #default="{ row }">{{ row.age ?? '-' }}</template>
          </el-table-column>
          <el-table-column prop="position" label="位置" min-width="140">
            <template #default="{ row }">{{ row.position || '-' }}</template>
          </el-table-column>
        </el-table>
      </el-skeleton>
    </el-card>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getPlayers } from '../api/player'
import { pickList } from '../utils/response'

const loading = ref(false)
const players = ref([])

onMounted(async () => {
  loading.value = true
  try {
    players.value = pickList(await getPlayers())
  } finally {
    loading.value = false
  }
})
</script>
