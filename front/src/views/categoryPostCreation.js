export async function submitCreatedPost({ createPost, loadPosts }, formData) {
  const response = await createPost(formData)
  await loadPosts(true)
  return response
}
