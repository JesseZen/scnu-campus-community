<template>
  <div class="post-card" @click="goToDetail">
    <div class="post-header">
      <div class="author-info" @click.stop="goToProfile">
        <img :src="post.anonymous ? post.anonymousAvatar : post.authorAvatar" :alt="post.anonymous ? '匿名用户' : post.authorName" class="avatar" />
        <span class="author-name">{{ post.anonymous ? post.anonymousName : post.authorName }}</span>
      </div>
      <span class="post-time">{{ formatDate(post.createTime) }}</span>
    </div>
    <div class="post-content">
      <h3 class="post-title">
        <span v-if="post.isTop" class="top-tag">置顶</span>
        <span v-if="post.isEssence" class="essence-tag">精华</span>
        {{ post.title }}
      </h3>
      <p class="post-body">{{ post.content }}</p>
      <div v-if="post.images && post.images.length > 0" class="post-images">
        <img
          v-for="(img, index) in post.images.slice(0, 2)"
          :key="index"
          :src="img"
          :alt="'图片' + (index + 1)"
          class="post-image"
        />
        <span v-if="post.images.length > 2" class="more-images">+{{ post.images.length - 2 }}</span>
      </div>
    </div>
    <div class="post-footer">
      <span class="comment-count">💬 {{ post.commentCount || 0 }}</span>
      <span class="category-tag">{{ getCategoryName(post.category) }}</span>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { formatDate } from '@/utils/common'

const props = defineProps({
  post: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const getCategoryName = (category) => {
  const map = {
    competition: '比赛专区',
    qa: '学科答疑',
    social: '交友活动'
  }
  return map[category] || '其他'
}

const goToDetail = () => {
  router.push(`/post/${props.post.id}`)
}

const goToProfile = () => {
  if (!props.post.anonymous) {
    router.push(`/profile/${props.post.authorId}`)
  }
}
</script>

<style lang="scss" scoped>
.post-card {
  background: white;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: box-shadow 0.3s, transform 0.2s;
  border: 1px solid #E5E5E5;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;

  .author-info {
    display: flex;
    align-items: center;
    gap: 8px;

    &:hover .avatar {
      border-color: #C8102E;
    }

    .avatar {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      object-fit: cover;
      border: 2px solid #E5E5E5;
      transition: border-color 0.3s;
    }

    .author-name {
      font-size: 14px;
      color: #333;
      font-weight: 500;
    }
  }

  .post-time {
    font-size: 12px;
    color: #999;
  }
}

.post-content {
  .post-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 8px;
    line-height: 1.4;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px;

    .top-tag {
      background: #C8102E;
      color: white;
      font-size: 11px;
      padding: 2px 6px;
      border-radius: 3px;
      font-weight: normal;
    }

    .essence-tag {
      background: #FFD700;
      color: #333;
      font-size: 11px;
      padding: 2px 6px;
      border-radius: 3px;
      font-weight: normal;
    }
  }

  .post-body {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    margin-bottom: 12px;
  }

  .post-images {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;

    .post-image {
      width: calc(50% - 4px);
      max-width: 150px;
      height: 100px;
      object-fit: cover;
      border-radius: 6px;
      cursor: pointer;
    }

    .more-images {
      width: calc(50% - 4px);
      max-width: 150px;
      height: 100px;
      background: #f0f0f0;
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #666;
      font-size: 14px;
    }
  }
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;

  .comment-count {
    font-size: 13px;
    color: #999;
  }

  .category-tag {
    font-size: 12px;
    color: #C8102E;
    background: rgba(200, 16, 46, 0.1);
    padding: 2px 8px;
    border-radius: 10px;
  }
}
</style>
