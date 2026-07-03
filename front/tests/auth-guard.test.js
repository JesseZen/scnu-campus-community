import assert from 'node:assert/strict'
import test from 'node:test'

import { decideAuthRedirect } from '../src/router/authGuard.js'

test('auth guard should redirect anonymous users to login and authenticated users away from login', () => {
  const toProtected = { path: '/home', meta: { requiresAuth: true }, fullPath: '/home' }
  const toLogin = { path: '/login', meta: { requiresAuth: false }, fullPath: '/login' }

  assert.deepEqual(decideAuthRedirect(toProtected, false), {
    path: '/login',
    query: { redirect: '/home' }
  })
  assert.deepEqual(decideAuthRedirect(toLogin, true), {
    path: '/home'
  })
})

test('auth guard should allow public routes and authenticated protected routes', () => {
  const toRegister = { path: '/register', meta: { requiresAuth: false }, fullPath: '/register' }
  const toProfile = { path: '/profile', meta: { requiresAuth: true }, fullPath: '/profile' }

  assert.equal(decideAuthRedirect(toRegister, false), null)
  assert.equal(decideAuthRedirect(toProfile, true), null)
})
