import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync, statSync } from 'node:fs'
import { resolve } from 'node:path'

const root = resolve(import.meta.dirname, '../../..')

function readProjectFile(path) {
  return readFileSync(resolve(root, path), 'utf8')
}

function assertFile(path) {
  assert.equal(statSync(resolve(root, path)).isFile(), true)
}

test('demo profile can run the backend without a local MySQL database', () => {
  assertFile('backend/src/main/resources/application-demo.yml')
  assertFile('backend/src/main/resources/sql/init-h2.sql')

  const demoConfig = readProjectFile('backend/src/main/resources/application-demo.yml')
  assert.match(demoConfig, /jdbc:h2:mem:baicaoyuan/)
  assert.match(demoConfig, /NON_KEYWORDS=VALUE/)
  assert.match(demoConfig, /sql\/init-h2\.sql/)
})

test('project has local startup scripts for demo development', () => {
  assertFile('scripts/start-demo.sh')
  assertFile('scripts/start-frontend.sh')

  const demoScript = readProjectFile('scripts/start-demo.sh')
  assert.match(demoScript, /spring-boot:run/)
  assert.match(demoScript, /spring-boot\.run\.profiles=demo/)
})

test('frontend has environment files and npm test scripts', () => {
  assertFile('frontend/.env.development')
  assertFile('frontend/.env.production')

  const packageJson = JSON.parse(readProjectFile('frontend/package.json'))
  assert.equal(packageJson.scripts.test, 'node --test "tests/**/*.test.js"')
  assert.equal(packageJson.scripts['test:watch'], 'node --test --watch "tests/**/*.test.js"')
})
