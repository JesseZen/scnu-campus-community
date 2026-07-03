export function validatePhone(phone) {
  const reg = /^1[3-9]\d{9}$/
  return reg.test(phone)
}

export function validatePassword(password) {
  return password.length >= 6 && password.length <= 20
}

export function validateStudentId(studentId) {
  const reg = /^[0-9]{10,12}$/
  return reg.test(studentId)
}

export function validateTitle(title) {
  return title.length >= 5 && title.length <= 31
}

export function validateContent(content) {
  return content.length >= 5 && content.length <= 2000
}

export function checkSensitiveWords(text) {
  const sensitiveWords = ['测试', '敏感词']
  for (const word of sensitiveWords) {
    if (text.includes(word)) {
      return word
    }
  }
  return null
}