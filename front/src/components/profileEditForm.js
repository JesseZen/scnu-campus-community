export function buildProfileUpdatePayload(formState) {
  return {
    name: formState.name,
    phone: formState.phone,
    avatar: formState.avatar
  }
}
