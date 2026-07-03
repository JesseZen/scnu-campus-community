import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import test from 'node:test'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))
const projectRoot = resolve(currentDir, '..')

test('main entry should register Element Plus service styles', () => {
  const mainSource = readFileSync(resolve(projectRoot, 'src/main.js'), 'utf8')
  const serviceStyleSource = readFileSync(resolve(projectRoot, 'src/plugins/elementPlusServices.js'), 'utf8')

  assert.match(mainSource, /import '\.\/plugins\/elementPlusServices\.js'/)
  assert.match(serviceStyleSource, /element-plus\/es\/components\/message\/style\/css/)
  assert.match(serviceStyleSource, /element-plus\/es\/components\/message-box\/style\/css/)
  assert.match(serviceStyleSource, /element-plus\/es\/components\/notification\/style\/css/)
})
