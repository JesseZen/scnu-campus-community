<template>
  <div class="comment-thread" :style="threadStyle">
    <div v-for="comment in comments" :key="comment.id" class="comment-node">
      <CommentItem
        :comment="comment"
        :can-delete="canDelete(comment)"
        @reply="(target) => emit('reply', target)"
        @delete="(target) => emit('delete', target)"
      />
      <CommentThread
        v-if="comment.children && comment.children.length > 0"
        :comments="comment.children"
        :can-delete="canDelete"
        :depth="depth + 1"
        @reply="(target) => emit('reply', target)"
        @delete="(target) => emit('delete', target)"
      />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import CommentItem from '@/components/CommentItem.vue'

defineOptions({
  name: 'CommentThread'
})

const props = defineProps({
  comments: {
    type: Array,
    default: () => []
  },
  canDelete: {
    type: Function,
    default: () => false
  },
  depth: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['reply', 'delete'])

const threadStyle = computed(() => ({
  '--comment-thread-depth': props.depth
}))
</script>

<style scoped lang="scss">
.comment-thread {
  margin-left: calc(var(--comment-thread-depth) * 18px);
}

.comment-node + .comment-node {
  margin-top: 8px;
}
</style>
