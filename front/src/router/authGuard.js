export function decideAuthRedirect(to, isLoggedIn) {
  const requiresAuth = to.meta?.requiresAuth !== false

  if (requiresAuth && !isLoggedIn) {
    return {
      path: '/login',
      query: { redirect: to.fullPath || to.path || '/home' }
    }
  }

  if ((to.path === '/login' || to.path === '/register') && isLoggedIn) {
    return { path: '/home' }
  }

  return null
}
