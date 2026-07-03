function buildMultipartPayload(payload) {
  const formData = new FormData()
  formData.append('content', payload.content)
  formData.append('anonymous', String(Boolean(payload.anonymous)))

  ;(payload.images || []).forEach((image) => {
    formData.append('images', image)
  })

  return formData
}

export function buildCommentFormData(payload) {
  return buildMultipartPayload(payload)
}

export function buildReplyFormData(payload) {
  return buildMultipartPayload(payload)
}
