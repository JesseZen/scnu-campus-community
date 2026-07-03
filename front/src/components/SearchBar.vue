<template>
  <div class="search-bar">
    <div class="search-input-wrapper">
      <input
        v-model="searchText"
        type="text"
        class="search-input"
        :placeholder="placeholder"
        @keyup.enter="handleSearch"
      />
      <button class="search-btn" @click="handleSearch">搜索</button>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { debounce } from '@/utils/common'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '搜索帖子标题或内容...'
  }
})

const emit = defineEmits(['update:modelValue', 'search'])

const searchText = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  searchText.value = val
})

const handleSearch = debounce(() => {
  emit('update:modelValue', searchText.value)
  emit('search', searchText.value)
}, 300)
</script>

<style lang="scss" scoped>
.search-bar {
  width: 100%;
  margin-bottom: 20px;
}

.search-input-wrapper {
  display: flex;
  gap: 10px;
}

.search-input {
  flex: 1;
  height: 40px;
  padding: 0 16px;
  border: 2px solid #E5E5E5;
  border-radius: 20px;
  font-size: 14px;
  transition: border-color 0.3s;
  background: rgba(255, 255, 255, 0.9);

  &:focus {
    border-color: #C8102E;
  }

  &::placeholder {
    color: #999;
  }
}

.search-btn {
  padding: 0 24px;
  height: 40px;
  background: linear-gradient(135deg, #E63946 0%, #C8102E 100%);
  color: white;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  transition: opacity 0.3s;

  &:hover {
    opacity: 0.9;
  }
}

@media (max-width: 640px) {
  .search-input-wrapper {
    flex-direction: column;
  }

  .search-btn {
    width: 100%;
  }
}
</style>
