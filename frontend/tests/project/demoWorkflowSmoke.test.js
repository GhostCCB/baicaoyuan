import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

const root = resolve(import.meta.dirname, '../../..')

function readProjectFile(path) {
  return readFileSync(resolve(root, path), 'utf8')
}

const demoSql = readProjectFile('backend/src/main/resources/db/migration/h2/V1__demo_schema_and_seed.sql')
const demoGuide = readProjectFile('演示流程.md')

test('demo workflow links activities from manager setup to family and caregiver execution', () => {
  assert.match(demoSql, /'午后太极'/)
  assert.match(demoSql, /'认知小游戏'/)
  assert.match(demoSql, /INSERT INTO activity_sign_in/)
  assert.match(demoSql, /'registered', 'family'/)
  assert.match(demoSql, /'signed', 'caregiver'/)
  assert.match(demoSql, /'activity_host', '组织午后太极'/)
  assert.match(demoSql, /'activity_assist', '认知小游戏协助'/)

  assert.match(demoGuide, /管理者建活动|打开“活动管理”/)
  assert.match(demoGuide, /家属.*活动/)
  assert.match(demoGuide, /活动类任务中点击“参与者”/)
})

test('demo workflow provides shift schedules and caregiver task handoff', () => {
  assert.match(demoSql, /'caregiver', .*'护工张三'/)
  assert.match(demoSql, /'caregiver2', .*'护工赵六'/)
  assert.match(demoSql, /'2026-06-15', 'day'/)
  assert.match(demoSql, /'2026-06-15', 'evening'/)
  assert.match(demoSql, /'working'/)
  assert.match(demoSql, /'晨间血压复测'/)
  assert.match(demoSql, /'餐后血糖观察'/)

  assert.match(demoGuide, /张三.*白班/)
  assert.match(demoGuide, /赵六.*晚班/)
  assert.match(demoGuide, /排班打卡/)
})

test('demo workflow keeps family messages connected to caregivers and managers', () => {
  assert.match(demoSql, /'caregiver', '想了解王奶奶今天晨间血压复测情况/)
  assert.match(demoSql, /'caregiver_reply', '今天 9:20 已复测/)
  assert.match(demoSql, /'manager', '希望李爷爷下周能多参加一次康复活动/)
  assert.match(demoSql, /'manager_reply', '已收到建议/)
  assert.match(demoSql, /'caregiver', '赵阿姨今天血压预警后情况怎么样？'/)

  const familyApi = readProjectFile('frontend/src/api/family.js')
  assert.match(familyApi, /getMessageTargets/)
  assert.match(familyApi, /sendMessage/)
  assert.match(familyApi, /markMessageRead/)
})

test('demo workflow exposes institution announcements across manager, caregiver and family portals', () => {
  const controller = readProjectFile('backend/src/main/java/com/baicaoyuan/controller/AnnouncementController.java')
  const service = readProjectFile('backend/src/main/java/com/baicaoyuan/service/impl/AnnouncementServiceImpl.java')
  const api = readProjectFile('frontend/src/api/announcements.js')
  const router = readProjectFile('frontend/src/router/index.js')
  const adminMenus = readProjectFile('frontend/src/config/adminMenus.js')
  const portalLayout = readProjectFile('frontend/src/layouts/PortalLayout.vue')

  assert.match(controller, /@GetMapping\("\/announcements"\)/)
  assert.match(controller, /@GetMapping\("\/center\/announcements"\)/)
  assert.match(controller, /@PostMapping\("\/center\/announcements"\)/)
  assert.match(service, /getPublishedAnnouncementsForCurrentUser/)

  assert.match(api, /getAnnouncements/)
  assert.match(api, /getCenterAnnouncements/)
  assert.match(api, /createCenterAnnouncement/)
  assert.match(api, /updateCenterAnnouncement/)
  assert.match(api, /deleteCenterAnnouncement/)

  assert.match(router, /views\/family\/Announcements\.vue/)
  assert.match(router, /views\/management\/Announcements\.vue/)
  assert.match(router, /views\/caregiver\/Announcements\.vue/)
  assert.match(adminMenus, /\/admin\/management\/announcements/)
  assert.match(adminMenus, /\/caregiver\/announcements/)
  assert.match(portalLayout, /\/family\/announcements/)
})

test('demo workflow wires realtime notifications for alerts, caregiver tasks and family replies', () => {
  const realtimeService = readProjectFile('backend/src/main/java/com/baicaoyuan/service/RealtimeNotificationService.java')
  const healthService = readProjectFile('backend/src/main/java/com/baicaoyuan/service/impl/HealthServiceImpl.java')
  const caregiverService = readProjectFile('backend/src/main/java/com/baicaoyuan/service/impl/CaregiverServiceImpl.java')
  const managementService = readProjectFile('backend/src/main/java/com/baicaoyuan/service/impl/CenterManagementServiceImpl.java')
  const useWebSocket = readProjectFile('frontend/src/composables/useWebSocket.js')
  const portalLayout = readProjectFile('frontend/src/layouts/PortalLayout.vue')
  const caregiverLayout = readProjectFile('frontend/src/layouts/CaregiverLayout.vue')
  const adminLayout = readProjectFile('frontend/src/layouts/AdminLayout.vue')

  assert.match(realtimeService, /publishHealthData/)
  assert.match(realtimeService, /publishHealthAlert/)
  assert.match(realtimeService, /publishCaregiverTask/)
  assert.match(realtimeService, /publishFamilyMessage/)
  assert.match(healthService, /publishHealthData/)
  assert.match(healthService, /publishHealthAlert/)
  assert.match(caregiverService, /publishCaregiverTask/)
  assert.match(caregiverService, /publishFamilyMessage/)
  assert.match(managementService, /publishCaregiverTask/)
  assert.match(managementService, /publishFamilyMessage/)

  assert.match(useWebSocket, /subscribeAlerts/)
  assert.match(useWebSocket, /subscribeCaregiverTasks/)
  assert.match(useWebSocket, /subscribeFamilyMessages/)
  assert.match(portalLayout, /subscribeFamilyMessages/)
  assert.match(caregiverLayout, /subscribeCaregiverTasks/)
  assert.match(adminLayout, /subscribeAlerts/)
})

test('demo workflow serves health reports as demo-rule output while keeping future AI integration open', () => {
  const reportRows = demoSql.match(/'demo', 'generated'/g) || []
  assert.ok(reportRows.length >= 3, 'demo should include generated reports for all bound elderly')
  assert.match(demoSql, /'近7日健康报告'/)
  assert.match(demoSql, /'本周整体状态平稳。'/)
  assert.match(demoSql, /'建议护工晚班复测，并向家属同步观察结果。'/)

  const demoConfig = readProjectFile('backend/src/main/resources/application-demo.yml')
  const familyService = readProjectFile('backend/src/main/java/com/baicaoyuan/service/impl/FamilyServiceImpl.java')
  const familyApi = readProjectFile('frontend/src/api/family.js')
  const healthViewModel = readProjectFile('frontend/src/views/family/familyHealthOverviewViewModel.js')
  assert.match(demoConfig, /provider:\s*demo/)
  assert.match(demoConfig, /api-key:\s*demo/)
  assert.match(familyService, /buildDemoReportSummary/)
  assert.match(familyService, /buildDemoReportAnalysis/)
  assert.match(familyService, /buildDemoReportSuggestion/)
  assert.match(familyService, /report\.setAiGenerated\("demo"\)/)
  assert.match(familyApi, /getHealthReport/)
  assert.match(familyApi, /requestReport/)
  assert.match(healthViewModel, /Demo 规则生成/)
  assert.match(healthViewModel, /后续可替换为真实 AI 分析/)
})
