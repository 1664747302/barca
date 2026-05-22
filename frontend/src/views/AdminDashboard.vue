<template>
  <section class="admin-page">
    <div class="admin-page-title">
      <h2>后台首页</h2>
      <el-button :loading="loading" @click="loadAll">刷新数据</el-button>
    </div>

    <el-row :gutter="16" class="admin-stat-row">
      <el-col :lg="6" :sm="12" :xs="24">
        <el-card class="admin-stat-card">
          <div class="admin-stat-icon primary">
            <el-icon><User /></el-icon>
          </div>
          <div class="admin-stat-info">
            <span>用户总数</span>
            <strong>{{ statistics.userTotal || 0 }}</strong>
          </div>
        </el-card>
      </el-col>
      <el-col :lg="6" :sm="12" :xs="24">
        <el-card class="admin-stat-card">
          <div class="admin-stat-icon success">
            <el-icon><Document /></el-icon>
          </div>
          <div class="admin-stat-info">
            <span>帖子总数</span>
            <strong>{{ statistics.postTotal || 0 }}</strong>
          </div>
        </el-card>
      </el-col>
      <el-col :lg="6" :sm="12" :xs="24">
        <el-card class="admin-stat-card">
          <div class="admin-stat-icon warning">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <div class="admin-stat-info">
            <span>评论总数</span>
            <strong>{{ statistics.commentTotal || 0 }}</strong>
          </div>
        </el-card>
      </el-col>
      <el-col :lg="6" :sm="12" :xs="24">
        <el-card class="admin-stat-card">
          <div class="admin-stat-icon danger">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="admin-stat-info">
            <span>公告总数</span>
            <strong>{{ statistics.noticeTotal || 0 }}</strong>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card id="users" class="admin-section-card">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button size="small" @click="loadUsers">刷新</el-button>
        </div>
      </template>
      <el-table v-loading="loading" :data="users" border>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="username" label="账号" min-width="130" />
        <el-table-column prop="nickname" label="昵称" min-width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'info'">
              {{ row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              :type="row.status === 1 ? 'warning' : 'success'"
              @click="changeUserStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card id="posts" class="admin-section-card">
      <template #header>
        <div class="card-header">
          <span>帖子管理</span>
          <el-button size="small" @click="loadPosts">刷新</el-button>
        </div>
      </template>
      <el-table v-loading="loading" :data="posts" border>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="authorNickname" label="作者" width="120" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="viewCount" label="浏览数" width="90" />
        <el-table-column prop="createTime" label="发布时间" min-width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="removePost(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card id="comments" class="admin-section-card">
      <template #header>
        <div class="card-header">
          <span>评论管理</span>
          <el-button size="small" @click="loadComments">刷新</el-button>
        </div>
      </template>
      <el-table v-loading="loading" :data="comments" border>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="postId" label="帖子编号" width="100" />
        <el-table-column prop="userNickname" label="评论用户" width="130" />
        <el-table-column prop="content" label="评论内容" min-width="260" show-overflow-tooltip />
        <el-table-column prop="createTime" label="评论时间" min-width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="removeComment(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card id="notices" class="admin-section-card">
      <template #header>
        <div class="card-header">
          <span>公告管理</span>
          <el-button size="small" @click="loadNotices">刷新</el-button>
        </div>
      </template>

      <el-form
        ref="noticeFormRef"
        :model="noticeForm"
        :rules="noticeRules"
        label-width="80px"
        class="notice-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model.trim="noticeForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model.trim="noticeForm.content"
            type="textarea"
            :rows="3"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="noticeSubmitting" @click="submitNotice">
            发布公告
          </el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="notices" border>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="280" show-overflow-tooltip />
        <el-table-column prop="createTime" label="发布时间" min-width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="removeNotice(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, ChatDotRound, Document, User } from '@element-plus/icons-vue'
import {
  createAdminNotice,
  deleteAdminComment,
  deleteAdminNotice,
  deleteAdminPost,
  getAdminComments,
  getAdminPosts,
  getAdminStatistics,
  getAdminUsers,
  updateAdminUserStatus
} from '../api/admin'
import { getNotices } from '../api/notice'
import { pickData, pickList } from '../utils/response'

const loading = ref(false)
const noticeSubmitting = ref(false)
const noticeFormRef = ref()

const statistics = reactive({
  userTotal: 0,
  postTotal: 0,
  commentTotal: 0,
  noticeTotal: 0
})
const users = ref([])
const posts = ref([])
const comments = ref([])
const notices = ref([])

const noticeForm = reactive({
  title: '',
  content: ''
})

const noticeRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

onMounted(loadAll)

async function loadAll() {
  loading.value = true
  try {
    await Promise.all([
      loadStatistics(),
      loadUsers(),
      loadPosts(),
      loadComments(),
      loadNotices()
    ])
  } finally {
    loading.value = false
  }
}

async function loadStatistics() {
  const result = await getAdminStatistics()
  Object.assign(statistics, pickData(result) || {})
}

async function loadUsers() {
  users.value = pickList(await getAdminUsers())
}

async function loadPosts() {
  posts.value = pickList(await getAdminPosts())
}

async function loadComments() {
  comments.value = pickList(await getAdminComments())
}

async function loadNotices() {
  notices.value = pickList(await getNotices())
}

async function changeUserStatus(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await updateAdminUserStatus(row.id, nextStatus)
  ElMessage.success(nextStatus === 1 ? '用户已启用' : '用户已禁用')
  await Promise.all([loadUsers(), loadStatistics()])
}

async function removePost(row) {
  if (!(await confirmDelete(`确定删除帖子“${row.title}”吗？`))) return
  await deleteAdminPost(row.id)
  ElMessage.success('帖子已删除')
  await Promise.all([loadPosts(), loadStatistics()])
}

async function removeComment(row) {
  if (!(await confirmDelete('确定删除该评论吗？'))) return
  await deleteAdminComment(row.id)
  ElMessage.success('评论已删除')
  await Promise.all([loadComments(), loadStatistics()])
}

async function submitNotice() {
  await noticeFormRef.value.validate()
  noticeSubmitting.value = true
  try {
    await createAdminNotice({
      title: noticeForm.title,
      content: noticeForm.content
    })
    ElMessage.success('公告发布成功')
    noticeForm.title = ''
    noticeForm.content = ''
    noticeFormRef.value.clearValidate()
    await Promise.all([loadNotices(), loadStatistics()])
  } finally {
    noticeSubmitting.value = false
  }
}

async function removeNotice(row) {
  if (!(await confirmDelete(`确定删除公告“${row.title}”吗？`))) return
  await deleteAdminNotice(row.id)
  ElMessage.success('公告已删除')
  await Promise.all([loadNotices(), loadStatistics()])
}

function confirmDelete(message) {
  return ElMessageBox.confirm(message, '操作确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => true).catch(() => false)
}

function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}
</script>
