<template>
  <div class="app-container">
    <Header v-if="showHeaderFooter" />
    <main class="main-content" :class="{ 'full-height': !showHeaderFooter }">
      <router-view />
    </main>
    <Footer v-if="showHeaderFooter" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Header from './components/Header.vue'
import Footer from './components/Footer.vue'

const route = useRoute()

const showHeaderFooter = computed(() => {
  const noHeaderRoutes = ['/login', '/register']
  return !noHeaderRoutes.includes(route.path)
})
</script>

<style lang="scss">
.app-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
  width: 100%;
  overflow-y: auto;
  background-color: #ffffff;

  &.full-height {
    height: 100vh;
  }
}
</style>