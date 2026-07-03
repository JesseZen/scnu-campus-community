<template>
  <div class="comment-item">
    <div class="comment-header">
      <div class="author-info" @click.stop="goToProfile">
        <img :src="comment.anonymous ? comment.anonymousAvatar : comment.authorAvatar" :alt="comment.anonymous ? '匿名用户' : comment.authorName" class="avatar" />
        <div class="author-copy">
          <span class="author-name">{{ comment.anonymous ? comment.anonymousName : comment.authorName }}</span>
          <span v-if="comment.replyToName" class="reply-to">回复 {{ comment.replyToName }}</span>
        </div>
      </div>
      <div class="comment-meta">
        <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
        <div class="comment-actions">
          <button class="text-btn" @click="$emit('reply', comment)">回复</button>
          <button v-if="canDelete" class="text-btn danger" @click="$emit('delete', comment)">删除</button>
        </div>
      </div>
    </div>
    <div class="comment-content">
      <p class="comment-text">{{ comment.content }}</p>
      <div v-if="comment.images && comment.images.length > 0" class="comment-images">
        <img
          v-for="(img, index) in comment.images"
          :key="index"
          :src="img"
          :alt="'图片' + (index + 1)"
          class="comment-image"
          @click="previewImage(img)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { formatDate } from '@/utils/common'

const props = defineProps({
  comment: {
    type: Object,
    required: true
  },
  canDelete: {
    type: Boolean,
    default: false
  }
})

defineEmits(['reply', 'delete'])

const router = useRouter()

const goToProfile = () => {
  if (!props.comment.anonymous) {
    router.push(`/profile/${props.comment.authorId}`)
  }
}

const previewImage = (img) => {
  window.open(img, '_blank')
}
</script>

<style lang="scss" scoped>
.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;

  .author-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;

    &:hover .avatar {
      border-color: #C8102E;
    }

    .avatar {
      width: 28px;
      height: 28px;
      border-radius: 50%;
      object-fit: cover;
      border: 2px solid #E5E5E5;
      transition: border-color 0.3s;
    }

    .author-copy {
      display: flex;
      flex-direction: column;
      gap: 2px;
      min-width: 0;

      .author-name {
        font-size: 13px;
        color: #333;
        font-weight: 500;
      }

      .reply-to {
        font-size: 12px;
        color: #999;
      }
    }
  }

  .comment-meta {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 6px;
  }

  .comment-time {
    font-size: 12px;
    color: #999;
  }

  .comment-actions {
    display: flex;
    gap: 12px;
  }

  .text-btn {
    padding: 0;
    background: transparent;
    color: #666;
    font-size: 13px;

    &:hover {
      color: #C8102E;
    }
  }

  .danger:hover {
    color: #d64545;
  }
}

  .comment-content {
    .comment-text {
      font-size: 14px;
      color: #333;
      line-height: 1.6;
      margin-bottom: 8px;
      white-space: pre-wrap;
      word-break: break-word;
    }

    .comment-images {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;

    .comment-image {
      width: 80px;
      height: 80px;
      object-fit: cover;
      border-radius: 6px;
      cursor: pointer;
      transition: opacity 0.3s;

      &:hover {
        opacity: 0.8;
      }
    }
  }
}
</style>
