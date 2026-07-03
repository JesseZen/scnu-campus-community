const GENERIC_LOGIN_ERROR_MESSAGES = new Set([
  '请求参数错误',
  '请求参数格式不正确',
  '账号密码校验失败',
  '未找到匹配账号'
])

export function resolveLoginErrorMessage(error, parseApiError) {
  if (
    error?.config?.url?.includes('/auth/login') &&
    error?.response?.status &&
    [400, 401].includes(error.response.status)
  ) {
    const userTip = error?.response?.data?.userTip?.trim()
    if (userTip) {
      return GENERIC_LOGIN_ERROR_MESSAGES.has(userTip) ? '账号或密码错误' : userTip
    }

    const parsedMessage = parseApiError(error)?.trim()
    if (!parsedMessage || GENERIC_LOGIN_ERROR_MESSAGES.has(parsedMessage)) {
      return '账号或密码错误'
    }

    return parsedMessage
  }

  return parseApiError(error) || '登录失败，请重试'
}
