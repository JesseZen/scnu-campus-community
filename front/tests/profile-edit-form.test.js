import assert from 'node:assert/strict'
import test from 'node:test'

import { buildProfileUpdatePayload } from '../src/components/profileEditForm.js'

test('profile form payload only includes editable fields', () => {
  const payload = buildProfileUpdatePayload({
    name: 'Alice',
    phone: '13800000000',
    avatar: 'https://example.com/a.png',
    ignored: 'x'
  })

  assert.deepEqual(payload, {
    name: 'Alice',
    phone: '13800000000',
    avatar: 'https://example.com/a.png'
  })
})
