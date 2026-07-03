import assert from 'node:assert/strict'
import test from 'node:test'

import { flattenReplyTarget } from '../src/utils/commentTree.js'

test('flattenReplyTarget should display anonymous reply target correctly', () => {
  assert.equal(
    flattenReplyTarget({
      anonymous: true,
      anonymousName: '匿名用户'
    }),
    '回复 匿名用户'
  )
})

test('flattenReplyTarget should display author name for normal users', () => {
  assert.equal(
    flattenReplyTarget({
      anonymous: false,
      authorName: '张三'
    }),
    '回复 张三'
  )
})
