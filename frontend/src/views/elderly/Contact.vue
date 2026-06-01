<template>
  <div class="contact-container">
    <div class="contact-header">
      <h1 class="page-title">联系护工</h1>
      <p class="page-subtitle">如需帮助，请随时联系我们</p>
    </div>

    <!-- SOS按钮 -->
    <section class="sos-section">
      <button class="sos-button" @click="showSOSDialog = true">
        <span class="sos-icon">🆘</span>
        <span class="sos-text">紧急求助</span>
      </button>
      <p class="sos-hint">点击按钮寻求紧急帮助</p>
    </section>

    <!-- 护工信息 -->
    <section class="caregiver-section">
      <h2 class="section-title">我的护工</h2>
      <div class="caregiver-card">
        <div class="caregiver-avatar">
          <span>👩‍⚕️</span>
        </div>
        <div class="caregiver-info">
          <h3 class="caregiver-name">{{ caregiver.name }}</h3>
          <p class="caregiver-phone">电话: {{ caregiver.phone }}</p>
          <p class="caregiver-shift">值班时间: {{ caregiver.shift }}</p>
        </div>
      </div>
    </section>

    <!-- 快速联系 -->
    <section class="quick-contact-section">
      <h2 class="section-title">快速联系</h2>
      <div class="contact-buttons">
        <button class="contact-button" @click="callCenter">
          <span class="contact-icon">📞</span>
          <span>拨打中心</span>
        </button>
        <button class="contact-button" @click="showMessageDialog = true">
          <span class="contact-icon">💬</span>
          <span>发送消息</span>
        </button>
      </div>
    </section>

    <!-- SOS弹窗 -->
    <el-dialog v-model="showSOSDialog" title="紧急求助" width="90%" center>
      <div class="sos-dialog-content">
        <p>请选择求助类型：</p>
        <div class="sos-options">
          <button
            v-for="option in sosOptions"
            :key="option.type"
            class="sos-option"
            @click="sendSOS(option.type)"
          >
            <span class="sos-option-icon">{{ option.icon }}</span>
            <span>{{ option.label }}</span>
          </button>
        </div>
      </div>
    </el-dialog>

    <!-- 消息弹窗 -->
    <el-dialog v-model="showMessageDialog" title="发送消息" width="90%" center>
      <el-input
        v-model="messageContent"
        type="textarea"
        :rows="4"
        placeholder="请输入您想发送的消息..."
      />
      <template #footer>
        <el-button @click="showMessageDialog = false">取消</el-button>
        <el-button type="primary" @click="sendMessage">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const showSOSDialog = ref(false)
const showMessageDialog = ref(false)
const messageContent = ref('')

const caregiver = ref({
  name: '李护工',
  phone: '138-0000-1234',
  shift: '周一至周五 08:00-18:00',
})

const sosOptions = [
  { type: 'emergency', label: '紧急医疗', icon: '🚑' },
  { type: 'fall', label: '摔倒协助', icon: '🤕' },
  { type: 'other', label: '其他帮助', icon: '🆘' },
]

function sendSOS(type) {
  showSOSDialog.value = false
  ElMessage.success('求助信息已发送，护工正在赶来')
}

function callCenter() {
  ElMessage.info('正在拨打中心电话...')
}

function sendMessage() {
  if (!messageContent.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  showMessageDialog.value = false
  messageContent.value = ''
  ElMessage.success('消息已发送')
}
</script>

<style scoped>
.contact-container {
  padding: 64px 2rem 2rem;
  max-width: 600px;
  margin: 0 auto;
}

.contact-header {
  text-align: center;
  padding: 2rem 0;
}

.page-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #171717;
  margin: 0;
}

.page-subtitle {
  font-size: 1.125rem;
  color: #737373;
  margin: 0.5rem 0 0;
}

.sos-section {
  text-align: center;
  padding: 2rem 0;
  margin-bottom: 2rem;
}

.sos-button {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 180px;
  height: 180px;
  background: #DC2626;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: transform 0.3s;
}

.sos-button:hover {
  transform: scale(1.05);
}

.sos-icon {
  font-size: 3rem;
}

.sos-text {
  font-size: 1.25rem;
  font-weight: 700;
  color: #ffffff;
  margin-top: 0.5rem;
}

.sos-hint {
  font-size: 1rem;
  color: #737373;
  margin-top: 1rem;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #171717;
  margin: 0 0 1rem;
}

.caregiver-section {
  margin-bottom: 2rem;
}

.caregiver-card {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 1.5rem;
  background: #ffffff;
  border-radius: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.caregiver-avatar {
  width: 80px;
  height: 80px;
  background: #E0F2FE;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
}

.caregiver-name {
  font-size: 1.25rem;
  font-weight: 600;
  color: #171717;
  margin: 0;
}

.caregiver-phone,
.caregiver-shift {
  font-size: 1rem;
  color: #737373;
  margin: 0.5rem 0 0;
}

.quick-contact-section {
  margin-bottom: 2rem;
}

.contact-buttons {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.contact-button {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 1.5rem;
  background: #ffffff;
  border: 2px solid #E5E5E5;
  border-radius: 1rem;
  cursor: pointer;
  transition: all 0.3s;
}

.contact-button:hover {
  border-color: #0051FF;
  background: #F0F7FF;
}

.contact-icon {
  font-size: 2rem;
}

.contact-button span:last-child {
  font-size: 1rem;
  font-weight: 600;
  color: #171717;
}

.sos-dialog-content {
  text-align: center;
}

.sos-dialog-content p {
  font-size: 1.125rem;
  color: #171717;
  margin-bottom: 1.5rem;
}

.sos-options {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.sos-option {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem 1.5rem;
  background: #ffffff;
  border: 2px solid #E5E5E5;
  border-radius: 1rem;
  cursor: pointer;
  transition: all 0.3s;
}

.sos-option:hover {
  border-color: #DC2626;
  background: #FEF2F2;
}

.sos-option-icon {
  font-size: 2rem;
}

.sos-option span:last-child {
  font-size: 1.125rem;
  font-weight: 600;
  color: #171717;
}
</style>
