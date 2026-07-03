import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { decideAuthRedirect } from './authGuard'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/competition',
    name: 'Competition',
    component: () => import('@/views/Category.vue'),
    meta: { requiresAuth: true, category: 'competition' }
  },
  {
    path: '/qa',
    name: 'QA',
    component: () => import('@/views/Category.vue'),
    meta: { requiresAuth: true, category: 'qa' }
  },
  {
    path: '/social',
    name: 'Social',
    component: () => import('@/views/Category.vue'),
    meta: { requiresAuth: true, category: 'social' }
  },
  {
    path: '/post/:id',
    name: 'PostDetail',
    component: () => import('@/views/PostDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile/:id?',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('@/views/Notifications.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const redirect = decideAuthRedirect(to, userStore.isLoggedIn)

  if (redirect) {
    next(redirect)
    return
  }

  next()
})

export default router
