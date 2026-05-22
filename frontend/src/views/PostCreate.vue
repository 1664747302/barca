<template>
  <section class="page-section">
    <el-card>
      <template #header>发布帖子</template>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="帖子标题" prop="title">
          <el-input v-model.trim="form.title" maxlength="100" show-word-limit placeholder="请输入帖子标题" />
        </el-form-item>
        <el-form-item label="帖子分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" class="full-width">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="帖子正文" prop="content">
          <el-input v-model.trim="form.content" type="textarea" :rows="8" placeholder="请输入帖子正文" />
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="submit">提交发布</el-button>
      </el-form>
    </el-card>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories } from '../api/category'
import { createPost } from '../api/post'
import { getCurrentUser } from '../utils/auth'
import { pickData, pickList } from '../utils/response'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const categories = ref([])
const user = getCurrentUser()

const form = reactive({
  title: '',
  categoryId: '',
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入帖子标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择帖子分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入帖子正文', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const result = await createPost({
      ...form,
      userId: user.id,
      role: user.role
    })
    const data = pickData(result)
    ElMessage.success('发布成功')
    router.push(data?.id ? `/posts/${data.id}` : '/posts')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const result = await getCategories()
  categories.value = pickList(result)
})
</script>
