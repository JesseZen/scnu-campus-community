<template>
  <div class="category-page">
    <div class="page-container">
      <div class="page-header">
        <h1 class="page-title">{{ categoryName }}</h1>
        <button class="create-btn" @click="showCreateDialog = true">
          <span class="btn-icon">+</span>
          发布帖子
        </button>
      </div>

      <SearchBar v-model="searchText" :placeholder="`搜索${categoryName}的帖子...`" @search="handleSearch" />

      <div v-if="loading && posts.length === 0" class="loading-container">
        <el-icon class="is-loading" size="32"><Loading /></el-icon>
      </div>

      <div v-else-if="error && posts.length === 0" class="error-container">
        <div class="error-icon">⚠️</div>
        <div class="error-text">{{ error }}</div>
        <button class="retry-btn" @click="loadPosts">重试</button>
      </div>

      <div v-else-if="posts.length === 0" class="empty-container">
        <div class="empty-icon">📭</div>
        <div class="empty-text">暂无帖子，快来发布第一篇吧！</div>
      </div>

      <div v-else ref="postListRef" class="post-list">
        <PostCard v-for="post in posts" :key="post.id" :post="post" class="fade-in" />
      </div>

      <div v-if="loading && posts.length > 0" class="loading-more">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <div v-if="noMore && posts.length > 0" class="no-more">
        <span>— 已经到底了 —</span>
      </div>
    </div>

    <CreatePostDialog
      v-model="showCreateDialog"
      :category="category"
      @submit="handleCreateSubmit"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import PostCard from '@/components/PostCard.vue'
import SearchBar from '@/components/SearchBar.vue'
import CreatePostDialog from '@/components/CreatePostDialog.vue'
import { getPostsByCategory, createPost, searchPosts } from '@/api'
import { submitCreatedPost } from '@/views/categoryPostCreation'
import { throttle } from '@/utils/common'

const route = useRoute()

const categoryMap = {
  competition: '比赛专区',
  qa: '学科答疑',
  social: '交友活动'
}

const category = computed(() => route.meta.category || 'competition')
const categoryName = computed(() => categoryMap[category.value] || '专区')

const posts = ref([])
const loading = ref(false)
const error = ref('')
const searchText = ref('')
const page = ref(1)
const pageSize = ref(5)
const noMore = ref(false)
const postListRef = ref(null)
const showCreateDialog = ref(false)

const hasMore = computed(() => !noMore.value && !loading.value)

const loadPosts = async (reset = false) => {
  if (loading.value && !reset) return
  if (reset) {
    page.value = 1
    noMore.value = false
  }

  loading.value = true
  error.value = ''

  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }

    let res
    if (searchText.value) {
      params.keyword = searchText.value
      res = await searchPosts({ ...params, category: category.value })
    } else {
      res = await getPostsByCategory(category.value, params)
    }

    const newPosts = Array.isArray(res?.data?.records) ? res.data.records : Array.isArray(res?.data) ? res.data : []

    if (reset) {
      posts.value = newPosts
    } else {
      posts.value = [...posts.value, ...newPosts]
    }

    if (newPosts.length < pageSize.value) {
      noMore.value = true
    } else {
      page.value++
    }
  } catch (err) {
    error.value = '加载失败，请重试'
    console.error('Load posts error:', err)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadPosts(true)
}

const handleCreateSubmit = async (formData, onSuccess, onError) => {
  try {
    await submitCreatedPost({ createPost, loadPosts }, formData)
    onSuccess?.()
  } catch (err) {
    console.error('Create post error:', err)
    onError?.(err)
  }
}

const handleScroll = throttle(() => {
  if (!hasMore.value) return

  const scrollTop = window.scrollY
  const windowHeight = window.innerHeight
  const docHeight = document.documentElement.scrollHeight

  if (scrollTop + windowHeight >= docHeight - 200) {
    loadPosts()
  }
}, 200)

watch(category, () => {
  searchText.value = ''
  loadPosts(true)
})

onMounted(() => {
  loadPosts(true)
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style lang="scss" scoped>
.category-page {
  min-height: calc(100vh - 120px);
  padding-top: var(--app-header-height);
  background-color: #f5f5f5;
}

.page-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #333;
  }

  .create-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 20px;
    background: linear-gradient(135deg, #E63946 0%, #C8102E 100%);
    color: white;
    border-radius: 20px;
    font-size: 14px;
    font-weight: 500;
    transition: opacity 0.3s;

    &:hover {
      opacity: 0.9;
    }

    .btn-icon {
      font-size: 18px;
      font-weight: 600;
    }
  }
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.no-more {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}
</style>
