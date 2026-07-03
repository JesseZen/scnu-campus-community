import assert from 'node:assert/strict'
import test from 'node:test'

import { submitCreatedPost } from '../src/views/categoryPostCreation.js'

test('creates the post before reloading the list', async () => {
  const formData = { title: 'test-post' }
  const calls = []

  const createPost = async (payload) => {
    calls.push(['createPost', payload])
    return { data: { id: 1 } }
  }

  const loadPosts = async (reset) => {
    calls.push(['loadPosts', reset])
  }

  const response = await submitCreatedPost({ createPost, loadPosts }, formData)

  assert.deepEqual(calls, [
    ['createPost', formData],
    ['loadPosts', true]
  ])
  assert.deepEqual(response, { data: { id: 1 } })
})

test('does not reload the list when creation fails', async () => {
  const expectedError = new Error('create failed')
  const createPost = async () => {
    throw expectedError
  }
  let reloaded = false

  const loadPosts = async () => {
    reloaded = true
  }

  await assert.rejects(
    () => submitCreatedPost({ createPost, loadPosts }, { title: 'bad-post' }),
    expectedError
  )
  assert.equal(reloaded, false)
})
