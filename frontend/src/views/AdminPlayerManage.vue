<template>
  <section class="admin-page">
    <div class="admin-page-title">
      <h2>球员管理</h2>
      <el-button type="primary" @click="openCreate">新增球员</el-button>
    </div>

    <el-card>
      <el-table v-loading="loading" :data="players" border>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column label="照片" width="100">
          <template #default="{ row }">
            <el-image class="player-thumb" :src="playerPhoto(row.photo)" fit="cover">
              <template #error>
                <div class="player-thumb-placeholder">暂无</div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="number" label="号码" width="90">
          <template #default="{ row }">{{ row.number ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" min-width="150" />
        <el-table-column prop="age" label="年龄" width="90">
          <template #default="{ row }">{{ row.age ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="position" label="位置" min-width="130" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="removePlayer(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑球员' : '新增球员'" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model.trim="form.name" />
        </el-form-item>
        <el-form-item label="号码">
          <el-input-number v-model="form.number" :min="0" :max="99" controls-position="right" />
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="form.age" :min="15" :max="50" controls-position="right" />
        </el-form-item>
        <el-form-item label="球员照片">
          <el-input v-model.trim="form.photo" placeholder="/player-images/08_Pedri.jpg 或图片 URL" />
          <el-image v-if="form.photo" class="form-photo-preview" :src="playerPhoto(form.photo)" fit="cover">
            <template #error>
              <div class="form-photo-placeholder">图片无法加载</div>
            </template>
          </el-image>
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model.trim="form.position" />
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
import { createAdminPlayer, deleteAdminPlayer, getPlayers, updateAdminPlayer } from '../api/player'
import { pickList } from '../utils/response'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const players = ref([])
const form = reactive({
  id: null,
  name: '',
  number: null,
  age: null,
  photo: '',
  position: ''
})
const rules = {
  name: [{ required: true, message: '请输入球员姓名', trigger: 'blur' }]
}

onMounted(loadPlayers)

async function loadPlayers() {
  loading.value = true
  try {
    players.value = pickList(await getPlayers())
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, { id: null, name: '', number: null, age: null, photo: '', position: '' })
  formRef.value?.clearValidate()
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    number: row.number,
    age: row.age,
    photo: row.photo || '',
    position: row.position
  })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = {
      name: form.name,
      number: form.number,
      age: form.age,
      photo: form.photo,
      position: form.position
    }
    if (form.id) {
      await updateAdminPlayer(form.id, data)
      ElMessage.success('球员已更新')
    } else {
      await createAdminPlayer(data)
      ElMessage.success('球员已新增')
    }
    dialogVisible.value = false
    await loadPlayers()
  } finally {
    submitting.value = false
  }
}

async function removePlayer(row) {
  await ElMessageBox.confirm(`确定删除球员“${row.name}”吗？`, '操作确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteAdminPlayer(row.id)
  ElMessage.success('球员已删除')
  await loadPlayers()
}

function playerPhoto(photo) {
  return photo || ''
}
</script>

<style scoped>
.player-thumb {
  width: 54px;
  height: 54px;
  border-radius: 6px;
  display: block;
  overflow: hidden;
}

.player-thumb-placeholder,
.form-photo-placeholder {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  color: #909399;
  background: #f5f7fa;
  font-size: 12px;
}

.form-photo-preview {
  width: 96px;
  height: 96px;
  margin-top: 10px;
  border-radius: 6px;
  display: block;
  overflow: hidden;
}
</style>
