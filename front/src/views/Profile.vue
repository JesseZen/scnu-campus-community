<template>
  <div class="profile-page">
    <div class="page-container">
      <div class="profile-header">
        <div class="avatar-section">
          <img :src="isOwn ? userInfo?.avatar || fallbackAvatar : profileUser?.avatar || fallbackAvatar" :alt="profileUser?.name || '用户'" class="avatar" />
          <h2 class="username">{{ isOwn ? userInfo?.name : profileUser?.name || '匿名用户' }}</h2>
          <p class="user-id">ID: {{ isOwn ? userInfo?.id : profileUser?.id || '未知' }}</p>
          <button v-if="isOwn" class="edit-profile-btn" @click="editing = !editing">
            {{ editing ? '收起编辑' : '编辑资料' }}
          </button>
        </div>

        <div v-if="isOwn" class="user-stats">
          <div class="stat-item">
            <span class="stat-value">{{ userInfo?.postCount || 0 }}</span>
            <span class="stat-label">发帖数</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ userInfo?.commentCount || 0 }}</span>
            <span class="stat-label">评论数</span>
          </div>
        </div>
      </div>

      <div v-if="isOwn" class="profile-info">
        <h3 class="info-title">个人信息</h3>
        <ProfileEditForm
          v-if="editing"
          :model-value="userInfo"
          :saving="profileSaving"
          @cancel="editing = false"
          @save="handleProfileSave"
        />
        <div v-else class="info-grid">
          <div class="info-item">
            <span class="info-label">学号/工号</span>
            <span class="info-value">{{ userInfo?.studentId }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">姓名</span>
            <span class="info-value">{{ userInfo?.name }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ userInfo?.phone }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">身份</span>
            <span class="info-value">{{ userInfo?.identity === 'student' ? '学生' : '教师' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">注册时间</span>
            <span class="info-value">{{ formatFullDate(userInfo?.createTime) || '-' }}</span>
          </div>
        </div>
      </div>

      <div class="posts-section">
        <h3 class="section-title">{{ isOwn ? '我的发帖' : '发帖记录' }}</h3>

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
          <div class="empty-text">暂无发帖记录</div>
        </div>

        <div v-else ref="postListRef" class="post-list">
          <div v-for="post in posts" :key="post.id" class="post-item">
            <PostCard :post="post" />
            <div v-if="isOwn" class="post-actions">
              <button class="action-btn delete-btn" @click="handleDelete(post.id)">删除</button>
            </div>
          </div>
        </div>

        <div v-if="loadingMore && posts.length > 0" class="loading-more">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>加载中...</span>
        </div>

        <div v-if="noMore && posts.length > 0" class="no-more">
          <span>— 已经到底了 —</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import PostCard from '@/components/PostCard.vue'
import ProfileEditForm from '@/components/ProfileEditForm.vue'
import { deletePost, getCurrentUserInfo, getPosts, getUserInfo, updateUserInfo } from '@/api'
import { useUserStore } from '@/stores/user'
import { buildDefaultAvatarUrl, formatFullDate, throttle } from '@/utils/common'

const route = useRoute()
const userStore = useUserStore()

const profileUser = ref(null)
const loading = ref(false)
const error = ref('')
const posts = ref([])
const postsLoading = ref(false)
const loadingMore = ref(false)
const page = ref(1)
const pageSize = ref(5)
const noMore = ref(false)
const postListRef = ref(null)
const editing = ref(false)
const profileSaving = ref(false)
const fallbackAvatar = computed(() => {
  if (isOwn.value) {
    return buildDefaultAvatarUrl(
      userStore.userInfo?.studentId || userStore.userInfo?.id || 'default',
      userStore.userInfo?.name || '用户'
    )
  }

  return buildDefaultAvatarUrl(
    profileUser.value?.id || 'default',
    profileUser.value?.name || '用户'
  )
})

const isOwn = computed(() => {
  return !route.params.id || route.params.id === userStore.userInfo?.id?.toString()
})

const userInfo = computed(() => userStore.userInfo)

const loadUserProfile = async () => {
  loading.value = true
  error.value = ''

  try {
    let res
    if (isOwn.value) {
      res = await getCurrentUserInfo()
      userStore.setUserInfo(res.data)
    } else {
      res = await getUserInfo(route.params.id)
      profileUser.value = res.data
    }
  } catch (err) {
    error.value = '加载失败，请重试'
    console.error('Load profile error:', err)
  } finally {
    loading.value = false
  }
}

const loadPosts = async (reset = false) => {
  if (reset) {
    page.value = 1
    noMore.value = false
    postsLoading.value = true
  } else {
    loadingMore.value = true
  }

  try {
    const userId = isOwn.value ? userStore.userInfo?.id : route.params.id
    const res = await getPosts({
      userId,
      page: page.value,
      pageSize: pageSize.value
    })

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
    console.error('Load posts error:', err)
  } finally {
    postsLoading.value = false
    loadingMore.value = false
  }
}

const handleDelete = async (postId) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇帖子吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deletePost(postId)
    ElMessage.success('删除成功')
    loadPosts(true)
  } catch (err) {
    if (err !== 'cancel') {
      console.error('Delete error:', err)
    }
  }
}

const handleProfileSave = async (payload) => {
  profileSaving.value = true
  try {
    const updateResponse = await updateUserInfo(payload)
    userStore.setUserInfo(updateResponse.data)
    editing.value = false
    ElMessage.success('资料已更新')
  } catch (err) {
    console.error('Update profile error:', err)
    ElMessage.error('资料更新失败')
  } finally {
    profileSaving.value = false
  }
}

const handleScroll = throttle(() => {
  if (noMore.value || loadingMore.value) return

  const scrollTop = window.scrollY
  const windowHeight = window.innerHeight
  const docHeight = document.documentElement.scrollHeight

  if (scrollTop + windowHeight >= docHeight - 200) {
    loadPosts()
  }
}, 200)

watch(() => route.params.id, () => {
  loadUserProfile()
  loadPosts(true)
})

onMounted(() => {
  loadUserProfile()
  loadPosts(true)
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: calc(100vh - 120px);
  padding-top: var(--app-header-height);
  background: transparent;
}

.page-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 20px;
}

.profile-header {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 20px;
  border: 1px solid #E5E5E5;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;

  .avatar {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    object-fit: cover;
    border: 3px solid #E5E5E5;
    margin-bottom: 12px;
  }

  .username {
    font-size: 20px;
    font-weight: 600;
    color: #333;
    margin-bottom: 4px;
  }

  .user-id {
    font-size: 13px;
    color: #999;
  }

  .edit-profile-btn {
    margin-top: 12px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 96px;
    height: 34px;
    padding: 0 14px;
    border-radius: 999px;
    background: #C8102E;
    color: white;
    font-size: 13px;
    cursor: pointer;
    transition: opacity 0.2s;

    &:hover {
      opacity: 0.9;
    }

  }
}

.user-stats {
  display: flex;
  gap: 30px;

  .stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #C8102E;
    }

    .stat-label {
      font-size: 13px;
      color: #666;
      margin-top: 4px;
    }
  }
}

.profile-info {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid #E5E5E5;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);

  .info-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
  }

  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;

    .info-item {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .info-label {
        font-size: 13px;
        color: #999;
      }

      .info-value {
        font-size: 15px;
        color: #333;
      }
    }
  }
}

.posts-section {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 24px;
  border: 1px solid #E5E5E5;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.post-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;

  :deep(.post-card) {
    flex: 1 1 auto;
    min-width: 0;
    margin-bottom: 0;
  }

  .post-actions {
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    padding-top: 16px;
  }

  .action-btn {
    padding: 4px 12px;
    font-size: 12px;
    border-radius: 4px;
    transition: all 0.3s;

    &.delete-btn {
      background: rgba(200, 16, 46, 0.1);
      color: #C8102E;

      &:hover {
        background: #C8102E;
        color: white;
      }
    }
  }
}

.loading-more, .no-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  color: #999;
  font-size: 14px;
}

@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }

  .profile-header {
    flex-direction: column;
    gap: 20px;
  }

  .user-stats {
    width: 100%;
    justify-content: space-around;
  }

  .profile-info .info-grid {
    grid-template-columns: 1fr;
  }

  .post-item {
    flex-direction: column;
  }
}
</style>
