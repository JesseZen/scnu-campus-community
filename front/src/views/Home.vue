<template>
  <div class="home-page">
    <div class="page-container">
      <SearchBar v-model="searchText" placeholder="搜索帖子标题或内容..." @search="handleSearch" />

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
        <div class="empty-text">暂无帖子</div>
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
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import PostCard from '@/components/PostCard.vue'
import SearchBar from '@/components/SearchBar.vue'
import { getPosts, searchPosts } from '@/api'
import { throttle } from '@/utils/common'

const posts = ref([])
const loading = ref(false)
const error = ref('')
const searchText = ref('')
const page = ref(1)
const pageSize = ref(5)
const noMore = ref(false)
const postListRef = ref(null)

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
      res = await searchPosts(params)
    } else {
      res = await getPosts(params)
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

const handleScroll = throttle(() => {
  if (!hasMore.value) return

  const scrollTop = window.scrollY
  const windowHeight = window.innerHeight
  const docHeight = document.documentElement.scrollHeight

  if (scrollTop + windowHeight >= docHeight - 200) {
    loadPosts()
  }
}, 200)

onMounted(() => {
  loadPosts(true)
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style lang="scss" scoped>
.home-page {
  min-height: calc(100vh - 120px);
  padding-top: var(--app-header-height);
  background: transparent;
}

.page-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 20px;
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
