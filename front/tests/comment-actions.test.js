import assert from 'node:assert/strict'
import test from 'node:test'

import { buildCommentFormData, buildReplyFormData } from '../src/views/postDetailActions.js'

test('comment composer should send images and reply payloads', () => {
  const commentFormData = buildCommentFormData({
    content: 'hi',
    anonymous: true,
    images: ['image-a', 'image-b']
  })
  const replyFormData = buildReplyFormData({
    content: 'reply',
    anonymous: false,
    images: []
  })

  assert.equal(commentFormData.get('content'), 'hi')
  assert.equal(commentFormData.get('anonymous'), 'true')
  assert.deepEqual(commentFormData.getAll('images'), ['image-a', 'image-b'])
  assert.equal(replyFormData.get('content'), 'reply')
  assert.equal(replyFormData.get('anonymous'), 'false')
})
