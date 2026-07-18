<template>
  <div class="post-detail-page">
    <div class="page-container">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" size="32"><Loading /></el-icon>
      </div>

      <div v-else-if="error" class="error-container">
        <div class="error-icon">⚠️</div>
        <div class="error-text">{{ error }}</div>
        <button class="retry-btn" @click="loadPost">重试</button>
      </div>

      <template v-else-if="post">
        <div class="post-card">
          <div class="post-header">
            <div class="author-info" @click="goToProfile">
              <img :src="post.anonymous ? post.anonymousAvatar : post.authorAvatar" :alt="post.anonymous ? '匿名用户' : post.authorName" class="avatar" />
              <div class="author-detail">
                <span class="author-name">{{ post.anonymous ? post.anonymousName : post.authorName }}</span>
                <span class="post-time">{{ formatFullDate(post.createTime) }}</span>
              </div>
            </div>
            <div class="post-header-actions">
              <span class="category-tag">{{ getCategoryName(post.category) }}</span>
              <el-dropdown v-if="isModerator" trigger="click" @command="handleModerationCommand">
                <button class="moderation-trigger" type="button">管理</button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="top">
                      {{ post.isTop ? '取消置顶' : '设为置顶' }}
                    </el-dropdown-item>
                    <el-dropdown-item command="essence">
                      {{ post.isEssence ? '取消精华' : '设为精华' }}
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>

          <div class="post-content">
            <h1 class="post-title">
              <span v-if="post.isTop" class="top-tag">置顶</span>
              <span v-if="post.isEssence" class="essence-tag">精华</span>
              {{ post.title }}
            </h1>
            <div class="post-body">{{ post.content }}</div>
            <div v-if="post.images && post.images.length > 0" class="post-images">
              <img
                v-for="(img, index) in post.images"
                :key="index"
                :src="img"
                :alt="'图片' + (index + 1)"
                class="post-image"
                @click="previewImage(img)"
              />
            </div>
          </div>
        </div>

        <div class="comments-section">
          <h2 class="comments-title">评论 ({{ totalCommentCount }})</h2>

          <div v-if="commentsLoading" class="loading-container">
            <el-icon class="is-loading"><Loading /></el-icon>
          </div>

          <div v-else-if="comments.length === 0" class="empty-comments">
            <span>暂无评论，快来抢沙发吧~</span>
          </div>

          <div v-else ref="commentsListRef" class="comments-list">
            <CommentThread
              :comments="commentTree"
              :can-delete="canDeleteComment"
              class="fade-in"
              @reply="startReply"
              @delete="handleDeleteComment"
            />
          </div>

          <div v-if="commentsLoadingMore" class="loading-more">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>加载中...</span>
          </div>

          <div v-if="noMoreComments && comments.length > 0" class="no-more">
            <span>— 已经到底了 —</span>
          </div>
        </div>

        <div class="comment-input-section">
          <div class="comment-input-wrapper">
            <div v-if="replyTarget" class="reply-banner">
              <span>正在回复 {{ replyTargetDisplayName }}</span>
              <button class="cancel-reply-btn" @click="clearReplyTarget">取消</button>
            </div>
            <textarea
              v-model="commentText"
              class="comment-input"
              :placeholder="replyTarget ? `回复 ${replyTargetDisplayName}...` : '写下你的评论...'"
              rows="3"
              maxlength="500"
            ></textarea>
            <div class="upload-preview" v-if="commentImages.length > 0">
              <div v-for="(img, index) in commentImages" :key="index" class="preview-item">
                <img :src="img" alt="预览" />
                <span class="remove-btn" @click="removeCommentImage(index)">×</span>
              </div>
            </div>
            <div class="comment-actions">
              <div class="action-left">
                <label class="upload-btn">
                  <span>📷</span>
                  <input type="file" accept="image/*" multiple @change="handleCommentImageUpload" style="display: none" />
                </label>
                <el-checkbox v-model="commentAnonymous">匿名评论</el-checkbox>
              </div>
              <button class="submit-btn" @click="submitComment" :disabled="!commentText.trim()">
                {{ replyTarget ? '发布回复' : '发布评论' }}
              </button>
            </div>
          </div>
        </div>
      </template>

      <div v-else class="error-container">
        <div class="error-icon">📭</div>
        <div class="error-text">帖子不存在或已被删除</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import CommentThread from '@/components/CommentThread.vue'
import {
  createComment,
  deleteComment,
  getComments,
  getPostDetail,
  replyComment,
  updatePostEssence,
  updatePostTop
} from '@/api'
import { useUserStore } from '@/stores/user'
import { formatFullDate, throttle } from '@/utils/common'
import { buildCommentFormData, buildReplyFormData } from './postDetailActions'
import { buildCommentTree } from '@/utils/commentTree'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const post = ref(null)
const loading = ref(false)
const error = ref('')
const comments = ref([])
const commentsLoading = ref(false)
const commentsLoadingMore = ref(false)
const commentText = ref('')
const commentImages = ref([])
const commentImageFiles = ref([])
const commentAnonymous = ref(false)
const replyTarget = ref(null)
const page = ref(1)
const pageSize = ref(10)
const noMoreComments = ref(false)
const commentsListRef = ref(null)
const isModerator = computed(() => userStore.userInfo?.identity === 'teacher')
const commentTree = computed(() => buildCommentTree(comments.value))
const totalCommentCount = ref(0)
const replyTargetDisplayName = computed(() => {
  if (!replyTarget.value) return ''
  return replyTarget.value.anonymous ? replyTarget.value.anonymousName : replyTarget.value.authorName
})

const getCategoryName = (category) => {
  const map = {
    competition: '比赛专区',
    qa: '学科答疑',
    social: '交友活动'
  }
  return map[category] || '其他'
}

const loadPost = async () => {
  loading.value = true
  error.value = ''

  try {
    const res = await getPostDetail(route.params.id)
    post.value = res.data
  } catch (err) {
    error.value = '加载失败，请重试'
    console.error('Load post error:', err)
  } finally {
    loading.value = false
  }
}

const handleModerationCommand = async (command) => {
  if (!post.value) return

  const isTopAction = command === 'top'
  const currentValue = isTopAction ? post.value.isTop : post.value.isEssence
  const actionLabel = isTopAction ? (currentValue ? '取消置顶' : '设为置顶') : (currentValue ? '取消精华' : '设为精华')

  try {
    await ElMessageBox.confirm(`确定要${actionLabel}吗？`, '帖子管理', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = isTopAction
      ? await updatePostTop(post.value.id, !currentValue)
      : await updatePostEssence(post.value.id, !currentValue)
    post.value = response.data
    ElMessage.success(`${actionLabel}成功`)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error('操作失败，请重试')
    }
  }
}

const loadComments = async (reset = false) => {
  if (reset) {
    page.value = 1
    noMoreComments.value = false
  }

  if (reset) {
    commentsLoading.value = true
  } else {
    commentsLoadingMore.value = true
  }

  try {
    const res = await getComments(route.params.id, {
      page: page.value,
      pageSize: pageSize.value
    })

    const newComments = Array.isArray(res?.data?.records) ? res.data.records : Array.isArray(res?.data) ? res.data : []
    if (reset && typeof res?.data?.total === 'number') {
      totalCommentCount.value = res.data.total
    }

    comments.value = reset ? newComments : [...comments.value, ...newComments]

    if (newComments.length < pageSize.value) {
      noMoreComments.value = true
    } else {
      page.value++
    }
  } catch (err) {
    console.error('Load comments error:', err)
  } finally {
    commentsLoading.value = false
    commentsLoadingMore.value = false
  }
}

const goToProfile = () => {
  if (post.value && !post.value.anonymous) {
    router.push(`/profile/${post.value.authorId}`)
  }
}

const previewImage = (img) => {
  window.open(img, '_blank')
}

const handleCommentImageUpload = (e) => {
  const files = Array.from(e.target.files)
  if (commentImages.value.length + files.length > 3) {
    ElMessage.warning('最多只能上传3张图片')
    return
  }
  files.forEach(file => {
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.warning('单张图片大小不能超过5MB')
      return
    }
    const reader = new FileReader()
    reader.onload = (e) => {
      commentImages.value.push(e.target.result)
      commentImageFiles.value.push(file)
    }
    reader.readAsDataURL(file)
  })
  e.target.value = ''
}

const removeCommentImage = (index) => {
  commentImages.value.splice(index, 1)
  commentImageFiles.value.splice(index, 1)
}

const clearReplyTarget = () => {
  replyTarget.value = null
}

const startReply = (comment) => {
  replyTarget.value = comment
}

const canDeleteComment = (comment) => {
  const currentUserId = userStore.userInfo?.id?.toString()
  return Boolean(currentUserId && (currentUserId === String(comment.authorId) || isModerator.value))
}

const resetComposer = () => {
  commentText.value = ''
  commentImages.value = []
  commentImageFiles.value = []
  commentAnonymous.value = false
  clearReplyTarget()
}

const submitComment = async () => {
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  try {
    const payload = {
      content: commentText.value,
      anonymous: commentAnonymous.value,
      images: commentImageFiles.value
    }

    if (replyTarget.value) {
      await replyComment(route.params.id, replyTarget.value.id, buildReplyFormData(payload))
      ElMessage.success('回复成功')
    } else {
      await createComment(route.params.id, buildCommentFormData(payload))
      ElMessage.success('评论成功')
    }

    resetComposer()
    await loadComments(true)
  } catch (err) {
    console.error('Submit comment error:', err)
  }
}

const handleDeleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteComment(route.params.id, comment.id)
    ElMessage.success('评论已删除')
    if (replyTarget.value?.id === comment.id) {
      clearReplyTarget()
    }
    await loadComments(true)
  } catch (err) {
    if (err !== 'cancel') {
      console.error('Delete comment error:', err)
    }
  }
}

const handleCommentsScroll = throttle(() => {
  if (noMoreComments.value || commentsLoadingMore.value || commentsLoading.value) return

  const scrollTop = window.scrollY
  const windowHeight = window.innerHeight
  const docHeight = document.documentElement.scrollHeight

  if (scrollTop + windowHeight >= docHeight - 200) {
    loadComments()
  }
}, 200)

onMounted(() => {
  loadPost()
  loadComments(true)
  window.addEventListener('scroll', handleCommentsScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleCommentsScroll)
})
</script>

<style lang="scss" scoped>
.post-detail-page {
  min-height: calc(100vh - 120px);
  padding-top: var(--app-header-height);
  background: transparent;
}

.page-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 20px;
}

.post-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 28px;
  margin-bottom: 20px;
  border: 1px solid #E5E5E5;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;

  .author-info {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;

    &:hover .avatar {
      border-color: #C8102E;
    }

    .avatar {
      width: 48px;
      height: 48px;
      border-radius: 50%;
      object-fit: cover;
      border: 2px solid #E5E5E5;
      transition: border-color 0.3s;
    }

    .author-detail {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .author-name {
        font-size: 15px;
        font-weight: 500;
        color: #333;
      }

      .post-time {
        font-size: 12px;
        color: #999;
      }
    }
  }

  .category-tag {
    font-size: 12px;
    color: #C8102E;
    background: rgba(200, 16, 46, 0.1);
    padding: 4px 12px;
    border-radius: 12px;
  }
}

.post-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.moderation-trigger {
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  background: #fff;
  color: #666;
  cursor: pointer;
  font-size: 12px;
  padding: 4px 8px;

  &:hover {
    border-color: #c8102e;
    color: #c8102e;
  }
}

.post-content {
  .post-title {
    font-size: 22px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
    line-height: 1.4;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;

    .top-tag {
      background: #C8102E;
      color: white;
      font-size: 12px;
      padding: 3px 8px;
      border-radius: 4px;
      font-weight: normal;
    }

    .essence-tag {
      background: #FFD700;
      color: #333;
      font-size: 12px;
      padding: 3px 8px;
      border-radius: 4px;
      font-weight: normal;
    }
  }

  .post-body {
    font-size: 15px;
    color: #333;
    line-height: 1.8;
    margin-bottom: 20px;
    white-space: pre-wrap;
    word-break: break-word;
  }

  .post-images {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 12px;

    .post-image {
      width: 100%;
      height: 150px;
      object-fit: cover;
      border-radius: 8px;
      cursor: pointer;
      transition: opacity 0.3s;

      &:hover {
        opacity: 0.8;
      }
    }
  }
}

.comments-section {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid #E5E5E5;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);

  .comments-title {
    font-size: 18px;
    font-weight: 600;
    color: #333;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.empty-comments {
  text-align: center;
  padding: 40px 0;
  color: #999;
  font-size: 14px;
}

.comments-list {
  display: flex;
  flex-direction: column;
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

.comment-input-section {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 20px;
  padding: 20px;
  border: 1px solid #E5E5E5;
  position: sticky;
  bottom: 20px;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.06);
}

.comment-input-wrapper {
  .reply-banner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 10px;
    padding: 10px 12px;
    background: rgba(200, 16, 46, 0.06);
    border-radius: 8px;
    color: #C8102E;
    font-size: 13px;
  }

  .cancel-reply-btn {
    padding: 0;
    background: transparent;
    color: #666;
    font-size: 13px;
  }

  .comment-input {
    width: 100%;
    padding: 12px;
    border: 1px solid #E5E5E5;
    border-radius: 8px;
    font-size: 14px;
    resize: none;
    transition: border-color 0.3s;

    &:focus {
      border-color: #C8102E;
    }

    &::placeholder {
      color: #999;
    }
  }
}

.upload-preview {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  flex-wrap: wrap;

  .preview-item {
    position: relative;
    width: 60px;
    height: 60px;
    border-radius: 6px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .remove-btn {
      position: absolute;
      top: 0;
      right: 0;
      width: 18px;
      height: 18px;
      background: rgba(0, 0, 0, 0.6);
      color: white;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      font-size: 12px;
    }
  }
}

.comment-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;

  .action-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .upload-btn {
      cursor: pointer;
      font-size: 20px;
      transition: opacity 0.3s;

      &:hover {
        opacity: 0.7;
      }
    }
  }

  .submit-btn {
    padding: 10px 24px;
    background: linear-gradient(135deg, #E63946 0%, #C8102E 100%);
    color: white;
    border-radius: 20px;
    font-size: 14px;
    font-weight: 500;
    transition: opacity 0.3s;

    &:hover:not(:disabled) {
      opacity: 0.9;
    }

    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  }
}

@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }

  .post-card,
  .comments-section,
  .comment-input-section {
    border-radius: 16px;
    padding: 18px;
  }

  .post-header,
  .comment-actions {
    flex-direction: column;
    align-items: flex-start;
  }

  .comment-actions {
    gap: 12px;
  }
}
</style>
