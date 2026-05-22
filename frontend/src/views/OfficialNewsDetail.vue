<template>
  <section class="news-detail-page">
    <div class="official-style-wrapper">
      <template v-if="officialUrl">
        <el-skeleton :loading="loading" animated :rows="8">
          <article class="official-article-card">
            <div class="article-actions">
              <el-button type="primary" plain @click="openOriginal">打开官方原文</el-button>
            </div>

            <header class="article-header">
              <el-tag type="danger" effect="dark">{{ displayCategory }}</el-tag>
              <h1 class="article-title">{{ displayTitle }}</h1>
              <div class="article-meta">
                <span v-if="displayYear">{{ displayYear }}</span>
                <span v-if="displayPublishTime">{{ displayPublishTime }}</span>
                <span>{{ detail.source || source || 'FC Barcelona 中文官网' }}</span>
              </div>
            </header>

            <div v-if="displayCoverImage" class="article-image-wrapper">
              <img
                class="article-main-image"
                :src="displayCoverImage"
                alt="新闻主图"
                @error="handleMainImageError"
              />
            </div>

            <div v-if="contentParagraphs.length > 0" class="article-content">
              <p
                v-for="(paragraph, index) in contentParagraphs"
                :key="index"
                class="article-paragraph"
              >
                {{ paragraph }}
              </p>

              <div
                v-for="(imageUrl, index) in filteredImageUrls"
                :key="imageUrl"
                class="article-image-wrapper"
              >
                <img
                  class="article-extra-image"
                  :src="imageUrl"
                  alt="新闻图片"
                  @error="handleExtraImageError(index)"
                />
              </div>
            </div>

            <el-empty
              v-else
              description="暂时无法获取新闻正文，请点击下方按钮查看官方原文。"
            >
              <el-button type="primary" @click="openOriginal">打开官方原文</el-button>
            </el-empty>

            <footer class="article-source">
              <p>本文来源：{{ detail.source || source || 'FC Barcelona 中文官网' }}</p>
              <a :href="officialUrl" target="_blank" rel="noopener noreferrer">{{ officialUrl }}</a>
            </footer>

            <el-collapse v-model="previewPanels" class="preview-collapse" @change="handlePreviewChange">
              <el-collapse-item title="官方原文预览" name="preview">
                <div class="iframe-wrap">
                  <el-skeleton v-if="previewLoading && !previewFailed" animated :rows="8" class="iframe-skeleton" />
                  <iframe
                    v-if="previewPanels.includes('preview') && !previewFailed"
                    class="official-iframe"
                    :src="officialUrl"
                    title="FC Barcelona Official News Preview"
                    referrerpolicy="strict-origin-when-cross-origin"
                    @load="handleIframeLoad"
                    @error="handleIframeError"
                  ></iframe>
                  <el-empty
                    v-if="previewFailed"
                    description="由于官方网站限制，该新闻无法在站内预览，请点击按钮查看原文。"
                  >
                    <el-button type="primary" @click="openOriginal">打开官方原文</el-button>
                  </el-empty>
                </div>
              </el-collapse-item>
            </el-collapse>
          </article>
        </el-skeleton>
      </template>

      <el-empty v-else description="缺少官方新闻链接" />
    </div>
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getOfficialNewsDetail } from '../api/news'
import { pickData } from '../utils/response'

const route = useRoute()
const loading = ref(false)
const detail = ref({})
const previewLoading = ref(false)
const previewFailed = ref(false)
const previewPanels = ref([])
const mainImageFailed = ref(false)
const failedExtraImages = ref(new Set())
let previewTimer = null
const DEFAULT_NEWS_IMAGE = '/background-images/camp%20nuo.png'

const officialUrl = computed(() => safeDecode(route.query.url || ''))
const title = computed(() => safeDecode(route.query.title || ''))
const category = computed(() => safeDecode(route.query.category || ''))
const publishTimeText = computed(() => safeDecode(route.query.publishTimeText || ''))
const source = computed(() => safeDecode(route.query.source || ''))
const routeCoverImageUrl = computed(() => safeDecode(route.query.coverImageUrl || ''))

const displayTitle = computed(() => detail.value.title || title.value || '巴萨官方新闻')
const displayCategory = computed(() => safeCategory(detail.value.category || category.value))
const displayPublishTime = computed(() => detail.value.publishTimeText || detail.value.dateText || publishTimeText.value || '')
const displayYear = computed(() => {
  const match = String(displayPublishTime.value).match(/20\d{2}/)
  return match ? match[0] : ''
})
const contentParagraphs = computed(() => {
  return Array.isArray(detail.value.contentParagraphs)
    ? detail.value.contentParagraphs.filter(Boolean)
    : []
})
const coverImageUrl = computed(() => cleanImageUrl(detail.value.coverImageUrl || routeCoverImageUrl.value))
const displayCoverImage = computed(() => {
  if (mainImageFailed.value) return ''
  return coverImageUrl.value || DEFAULT_NEWS_IMAGE
})
const filteredImageUrls = computed(() => {
  if (!Array.isArray(detail.value.imageUrls)) return []
  const cover = coverImageUrl.value
  const failedImages = failedExtraImages.value
  return Array.from(new Set(detail.value.imageUrls.map(cleanImageUrl).filter(Boolean)))
    .filter(url => url !== cover)
    .filter(url => !failedImages.has(url))
})

function safeDecode(value) {
  try {
    return decodeURIComponent(String(value))
  } catch (error) {
    return String(value || '')
  }
}

function isGarbledText(value) {
  return /[瀹鏂伴椈绔涓骞鏈圽鏃澶灏鍓峾]/.test(String(value || ''))
}

function safeCategory(value) {
  return value && !isGarbledText(value) ? value : '官方新闻'
}

function cleanImageUrl(value) {
  const url = String(value || '').trim()
  if (!url || url.startsWith('data:')) return ''
  return url
}

async function loadDetail() {
  if (!officialUrl.value) return
  loading.value = true
  mainImageFailed.value = false
  failedExtraImages.value = new Set()
  try {
    detail.value = pickData(await getOfficialNewsDetail(officialUrl.value)) || {}
  } catch (error) {
    detail.value = {}
  } finally {
    loading.value = false
  }
}

function handlePreviewChange(names) {
  if (Array.isArray(names) && names.includes('preview')) {
    previewLoading.value = true
    previewFailed.value = false
    clearPreviewTimer()
    previewTimer = setTimeout(() => {
      if (previewLoading.value) {
        previewLoading.value = false
        previewFailed.value = true
      }
    }, 7000)
  } else {
    previewLoading.value = false
    clearPreviewTimer()
  }
}

function handleIframeLoad() {
  previewLoading.value = false
  clearPreviewTimer()
}

function handleIframeError() {
  previewLoading.value = false
  previewFailed.value = true
  clearPreviewTimer()
}

function handleMainImageError(event) {
  if (event?.target) {
    event.target.style.display = 'none'
  }
  mainImageFailed.value = true
}

function handleExtraImageError(index) {
  const imageUrl = filteredImageUrls.value[index]
  if (!imageUrl) return
  failedExtraImages.value = new Set([...failedExtraImages.value, imageUrl])
}

function openOriginal() {
  window.open(officialUrl.value, '_blank', 'noopener,noreferrer')
}

function clearPreviewTimer() {
  if (previewTimer) {
    clearTimeout(previewTimer)
    previewTimer = null
  }
}

onMounted(loadDetail)
onBeforeUnmount(clearPreviewTimer)
</script>

<style scoped>
.news-detail-page {
  min-height: calc(100vh - 76px);
  padding: 46px 18px 64px;
  background:
    radial-gradient(circle at 18% 0%, rgba(227, 0, 68, 0.22), transparent 28%),
    linear-gradient(135deg, #07133d 0%, #21104d 46%, #091a4b 100%);
}

.official-style-wrapper {
  width: min(1200px, 100%);
  margin: 0 auto;
}

.official-article-card {
  position: relative;
  padding: 42px 42px 52px;
  border-radius: 24px;
  background: #fff;
  box-shadow: 0 26px 70px rgba(0, 0, 0, 0.32);
}

.article-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.article-header {
  max-width: 920px;
  margin: 0 auto 34px;
  text-align: center;
}

.article-header :deep(.el-tag) {
  border-color: #e40046;
  background: #e40046;
  font-weight: 800;
}

.article-title {
  margin: 18px 0 16px;
  color: var(--barca-blue);
  font-size: clamp(32px, 5vw, 54px);
  font-weight: 900;
  line-height: 1.12;
}

.article-meta {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
  color: #64748b;
  font-size: 14px;
}

.article-meta span:not(:last-child)::after {
  margin-left: 12px;
  color: #cbd5e1;
  content: "/";
}

.article-main-image {
  display: block;
  width: 100%;
  max-width: 900px;
  height: auto;
  max-height: none;
  margin: 32px auto;
  object-fit: contain;
  border-radius: 8px;
  background: rgba(0, 77, 152, 0.08);
  box-shadow: 0 18px 38px rgba(15, 23, 42, 0.18);
}

.article-image-wrapper {
  width: 100%;
  text-align: center;
  overflow: visible;
}

.article-content {
  max-width: 820px;
  margin: 0 auto;
}

.article-paragraph {
  margin: 0 0 24px;
  color: #1f2937;
  font-size: 17px;
  line-height: 1.9;
}

.article-extra-image {
  display: block;
  width: 100%;
  max-width: 900px;
  height: auto;
  max-height: none;
  margin: 32px auto;
  object-fit: contain;
  border-radius: 8px;
  background: rgba(0, 77, 152, 0.08);
}

.article-source {
  max-width: 820px;
  margin: 34px auto 0;
  padding-top: 20px;
  border-top: 1px solid #e5e7eb;
  color: #64748b;
  font-size: 14px;
  line-height: 1.7;
  word-break: break-all;
}

.article-source p {
  margin: 0 0 6px;
}

.article-source a {
  color: var(--barca-blue);
  font-weight: 700;
}

.preview-collapse {
  max-width: 820px;
  margin: 24px auto 0;
}

.iframe-wrap {
  position: relative;
  min-height: 640px;
  overflow: hidden;
  border: 1px solid rgba(0, 77, 152, 0.18);
  border-radius: 8px;
  background: #fff;
}

.iframe-skeleton {
  padding: 24px;
}

.official-iframe {
  display: block;
  width: 100%;
  height: 640px;
  border: 0;
  background: #fff;
}

.iframe-wrap :deep(.el-empty) {
  min-height: 640px;
}

@media (max-width: 760px) {
  .news-detail-page {
    padding: 24px 10px 42px;
  }

  .official-article-card {
    padding: 24px 16px 34px;
    border-radius: 18px;
  }

  .article-actions {
    justify-content: stretch;
  }

  .article-actions .el-button {
    width: 100%;
  }

  .article-main-image,
  .article-extra-image {
    max-width: 100%;
    margin: 24px auto;
    border-radius: 6px;
  }

  .article-paragraph {
    font-size: 16px;
  }
}
</style>
