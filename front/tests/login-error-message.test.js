import assert from 'node:assert/strict'
import test from 'node:test'

import { resolveLoginErrorMessage } from '../src/utils/loginErrorMessage.js'

test('login errors should prefer backend user tip for invalid credentials', () => {
  const error = {
    config: { url: '/auth/login' },
    response: {
      status: 401,
      data: {
        userTip: '账号不存在'
      }
    }
  }

  assert.equal(resolveLoginErrorMessage(error, (value) => value?.response?.data?.userTip || ''), '账号不存在')
})

test('login errors should fall back to generic credential message', () => {
  const error = {
    config: { url: '/auth/login' },
    response: {
      status: 401,
      data: {}
    }
  }

  assert.equal(resolveLoginErrorMessage(error, () => ''), '账号或密码错误')
})

test('login errors should not expose generic request parameter messages', () => {
  const error = {
    config: { url: '/auth/login' },
    response: {
      status: 400,
      data: {
        userTip: '请求参数错误'
      }
    }
  }

  assert.equal(resolveLoginErrorMessage(error, (value) => value?.response?.data?.userTip || ''), '账号或密码错误')
})

test('non-auth login errors should fall back to retry message', () => {
  const error = {
    config: { url: '/auth/login' }
  }

  assert.equal(resolveLoginErrorMessage(error, () => ''), '登录失败，请重试')
})
