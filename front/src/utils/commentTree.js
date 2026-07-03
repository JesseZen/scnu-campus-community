function getCommentDepth(comment, commentMap) {
  let depth = 0
  let currentParentId = comment.parentId

  while (currentParentId && currentParentId !== '0' && commentMap.has(currentParentId)) {
    depth += 1
    currentParentId = commentMap.get(currentParentId).parentId
  }

  return depth
}

export function buildCommentTree(records = []) {
  const normalizedRecords = records.map((record) => ({
    ...record,
    children: []
  }))

  const commentMap = new Map(normalizedRecords.map((record) => [record.id, record]))
  const roots = []

  normalizedRecords.forEach((comment) => {
    const parentId = comment.parentId
    const parentComment = parentId && parentId !== '0' ? commentMap.get(parentId) : null

    if (parentComment) {
      parentComment.children.push(comment)
      parentComment.children.sort((a, b) => new Date(a.createTime) - new Date(b.createTime))
      comment.depth = getCommentDepth(comment, commentMap)
      return
    }

    comment.depth = 0
    roots.push(comment)
  })

  roots.sort((a, b) => new Date(a.createTime) - new Date(b.createTime))
  return roots
}

export function flattenReplyTarget(comment) {
  if (!comment) return ''
  const displayName = comment.anonymous ? comment.anonymousName : comment.authorName
  return displayName ? `回复 ${displayName}` : '回复'
}
