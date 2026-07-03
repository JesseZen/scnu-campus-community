import assert from 'node:assert/strict'
import test from 'node:test'

import { formatFullDate, parseApiDate } from '../src/utils/common.js'
import { buildCommentTree } from '../src/utils/commentTree.js'

test('parseApiDate parses backend zoned datetime strings consistently', () => {
  const date = parseApiDate('2026-06-27T20:30:45+08:00')

  assert.equal(date instanceof Date, true)
  assert.equal(Number.isNaN(date.getTime()), false)
  assert.equal(date.toISOString(), '2026-06-27T12:30:45.000Z')
})

test('formatFullDate preserves same local wall-clock time for local timezone strings', () => {
  const formatted = formatFullDate('2026-06-27T20:30:45+08:00', 'Asia/Shanghai')

  assert.equal(formatted, '2026-06-27 20:30')
})

test('buildCommentTree nests replies beneath their parent comments', () => {
  const tree = buildCommentTree([
    { id: '1', parentId: '0', createTime: '2026-06-27T08:00:00+08:00', content: 'root' },
    { id: '2', parentId: '1', createTime: '2026-06-27T08:01:00+08:00', content: 'reply' },
    { id: '3', parentId: '2', createTime: '2026-06-27T08:02:00+08:00', content: 'nested' }
  ])

  assert.equal(tree.length, 1)
  assert.equal(tree[0].children.length, 1)
  assert.equal(tree[0].children[0].children.length, 1)
  assert.equal(tree[0].children[0].children[0].content, 'nested')
})
