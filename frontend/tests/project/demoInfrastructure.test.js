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
  assertFile('backend/src/main/resources/db/migration/h2/V1__demo_schema_and_seed.sql')

  const demoConfig = readProjectFile('backend/src/main/resources/application-demo.yml')
  assert.match(demoConfig, /jdbc:h2:mem:baicaoyuan/)
  assert.match(demoConfig, /NON_KEYWORDS=VALUE/)
  assert.match(demoConfig, /db\/migration\/h2/)
  assert.match(demoConfig, /mode: never/)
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
  assert.equal(packageJson.scripts['test:demo'], 'node --test "tests/project/*.test.js"')
  assert.equal(packageJson.scripts['test:watch'], 'node --test --watch "tests/**/*.test.js"')
  assertFile('frontend/tests/project/demoWorkflowSmoke.test.js')
})

test('demo seed data tells a complete cross-role care story', () => {
  assertFile('演示流程.md')

  const sql = readProjectFile('backend/src/main/resources/db/migration/h2/V1__demo_schema_and_seed.sql')
  const initializer = readProjectFile('backend/src/main/java/com/baicaoyuan/config/DataInitializer.java')
  assert.match(sql, /'caregiver2'/)
  assert.match(sql, /'赵阿姨'/)
  assert.match(sql, /'晨间血压复测'/)
  assert.match(sql, /'caregiver_reply'/)
  assert.match(sql, /'manager_reply'/)
  assert.match(sql, /'handled'/)
  assert.match(sql, /'activity_host'/)
  assert.match(sql, /'activity_assist'/)
  assert.match(sql, /'百草园今日活动安排'/)
  assert.match(initializer, /initSecondCaregiverAccount/)
  assert.match(initializer, /setElderlyCount\(3\)/)

  const activitySignInRows = (sql.match(/INSERT INTO activity_sign_in/g) || []).length
  assert.ok(activitySignInRows >= 1, 'demo data should include activity participation records')

  const demoGuide = readProjectFile('演示流程.md')
  assert.match(demoGuide, /admin \/ admin123/)
  assert.match(demoGuide, /center \/ center123/)
  assert.match(demoGuide, /caregiver \/ caregiver123/)
  assert.match(demoGuide, /123 \/ 123/)
  assert.match(demoGuide, /elderly \/ elderly123/)
})

test('project documents realtime notification integration points', () => {
  assertFile('docs/实时通知说明.md')

  const realtimeDoc = readProjectFile('docs/实时通知说明.md')
  assert.match(realtimeDoc, /\/ws/)
  assert.match(realtimeDoc, /\/topic\/health\/\{elderlyId\}/)
  assert.match(realtimeDoc, /\/topic\/caregiver\/\{caregiverId\}\/tasks/)
  assert.match(realtimeDoc, /\/topic\/family\/\{familyUserId\}\/messages/)
  assert.match(realtimeDoc, /RealtimeNotificationService/)
  assert.match(realtimeDoc, /WebSocket 握手鉴权/)
})
