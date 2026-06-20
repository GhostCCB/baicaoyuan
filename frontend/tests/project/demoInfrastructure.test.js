import test from 'node:test'
import assert from 'node:assert/strict'
import { existsSync, readFileSync, statSync } from 'node:fs'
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

test('project has Docker entrypoints for demo and full development stacks', () => {
  for (const path of [
    'backend/Dockerfile',
    'backend/.dockerignore',
    'frontend/Dockerfile',
    'frontend/.dockerignore',
    'frontend/nginx.conf',
    'docker-compose.yml',
    'docker-compose.demo.yml'
  ]) {
    assertFile(path)
  }

  const backendDockerfile = readProjectFile('backend/Dockerfile')
  const frontendDockerfile = readProjectFile('frontend/Dockerfile')
  const nginxConfig = readProjectFile('frontend/nginx.conf')
  const devCompose = readProjectFile('docker-compose.yml')
  const demoCompose = readProjectFile('docker-compose.demo.yml')
  const devConfig = readProjectFile('backend/src/main/resources/application-dev.yml')
  const wrapperConfig = readProjectFile('backend/.mvn/wrapper/maven-wrapper.properties')

  assert.match(backendDockerfile, /eclipse-temurin:21-jdk/)
  assert.match(backendDockerfile, /SPRING_PROFILES_ACTIVE=demo/)
  assert.match(wrapperConfig, /distributionType=only-script/)
  assert.match(frontendDockerfile, /node:22-alpine/)
  assert.match(frontendDockerfile, /VITE_WS_URL/)
  assert.match(nginxConfig, /proxy_pass http:\/\/backend:8080\//)
  assert.match(nginxConfig, /proxy_pass http:\/\/backend:8080\/ws\//)
  assert.match(nginxConfig, /try_files \$uri \$uri\/ \/index\.html/)
  assert.match(devCompose, /mysql:8\.4/)
  assert.match(devCompose, /rabbitmq:3-management-alpine/)
  assert.match(devCompose, /minio\/minio:latest/)
  assert.match(devCompose, /DB_URL: jdbc:mysql:\/\/mysql:3306\/baicaoyuan/)
  assert.match(devCompose, /AI_PROVIDER: demo/)
  assert.match(demoCompose, /SPRING_PROFILES_ACTIVE: demo/)
  assert.match(demoCompose, /VITE_API_BASE_URL: \/api/)
  assert.match(devConfig, /\$\{DB_URL:jdbc:mysql:\/\/localhost:3306\/baicaoyuan/)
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

test('frontend build uses project CSS without Tailwind or auto component plugins', () => {
  const packageJson = JSON.parse(readProjectFile('frontend/package.json'))
  const packageLock = readProjectFile('frontend/package-lock.json')
  const viteConfig = readProjectFile('frontend/vite.config.js')
  const globalCss = readProjectFile('frontend/src/assets/css/global.css')

  const allDependencies = {
    ...packageJson.dependencies,
    ...packageJson.devDependencies
  }

  for (const name of [
    'tailwindcss',
    'autoprefixer',
    'unplugin-auto-import',
    'unplugin-vue-components'
  ]) {
    assert.equal(allDependencies[name], undefined)
    assert.doesNotMatch(packageLock, new RegExp(`"${name}"`))
    assert.doesNotMatch(viteConfig, new RegExp(name))
  }

  assert.equal(allDependencies.postcss, undefined)
  assert.equal(existsSync(resolve(root, 'frontend/postcss.config.js')), false)
  assert.equal(existsSync(resolve(root, 'frontend/tailwind.config.js')), false)
  assert.doesNotMatch(globalCss, /@tailwind/)
  assert.match(viteConfig, /postcss:\s*\{\s*plugins:\s*\[\]/s)
  assert.match(viteConfig, /manualChunks/)
  assert.match(viteConfig, /vendor-echarts/)
  assert.match(viteConfig, /vendor-element-plus/)
  assert.match(viteConfig, /define:\s*\{\s*global:\s*'globalThis'/s)
  assert.match(viteConfig, /optimizeDeps:\s*\{[\s\S]*esbuildOptions:\s*\{[\s\S]*define:\s*\{[\s\S]*global:\s*'globalThis'/)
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

test('project README and collaboration docs describe startup, checks and deferred AI integration', () => {
  assertFile('README.md')
  assertFile('docs/部署与协作说明.md')

  const readme = readProjectFile('README.md')
  const collaborationDoc = readProjectFile('docs/部署与协作说明.md')

  assert.match(readme, /scripts\/start-demo\.sh/)
  assert.match(readme, /scripts\/start-frontend\.sh/)
  assert.match(readme, /admin \/ admin123/)
  assert.match(readme, /center \/ center123/)
  assert.match(readme, /caregiver \/ caregiver123/)
  assert.match(readme, /123 \/ 123/)
  assert.match(readme, /真实 OpenAPI \/ AI API key \/ prompt 接入暂缓/)
  assert.match(readme, /docs\/部署与协作说明\.md/)

  assert.match(collaborationDoc, /npm run test:demo/)
  assert.match(collaborationDoc, /\.\/mvnw test/)
  assert.match(collaborationDoc, /npm run build/)
  assert.match(collaborationDoc, /git@github\.com:GhostCCB\/baicaoyuan\.git/)
  assert.match(collaborationDoc, /没有真实 API key/)
})
