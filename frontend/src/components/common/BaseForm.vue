<template>
  <el-form
    ref="formRef"
    :model="modelValue"
    :rules="rules"
    :label-width="labelWidth"
    :label-position="labelPosition"
    v-bind="$attrs"
  >
    <el-row :gutter="gutter">
      <el-col
        v-for="field in fields"
        :key="field.prop"
        :span="field.span || 24"
        :xs="field.xs || 24"
      >
        <el-form-item :label="field.label" :prop="field.prop">
          <!-- 输入框 -->
          <template v-if="field.type === 'input'">
            <el-input
              v-model="modelValue[field.prop]"
              :placeholder="field.placeholder"
              :type="field.inputType || 'text'"
              :clearable="field.clearable !== false"
              :disabled="field.disabled"
              :size="field.size"
              show-password
            />
          </template>

          <!-- 数字输入 -->
          <template v-else-if="field.type === 'number'">
            <el-input-number
              v-model="modelValue[field.prop]"
              :min="field.min"
              :max="field.max"
              :step="field.step"
              :placeholder="field.placeholder"
              :disabled="field.disabled"
              :size="field.size"
              :controls-position="field.controlsPosition"
            />
          </template>

          <!-- 选择器 -->
          <template v-else-if="field.type === 'select'">
            <el-select
              v-model="modelValue[field.prop]"
              :placeholder="field.placeholder"
              :clearable="field.clearable !== false"
              :disabled="field.disabled"
              :size="field.size"
              :multiple="field.multiple"
              style="width: 100%"
            >
              <el-option
                v-for="opt in field.options"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </template>

          <!-- 日期选择 -->
          <template v-else-if="field.type === 'date'">
            <el-date-picker
              v-model="modelValue[field.prop]"
              :type="field.dateType || 'date'"
              :placeholder="field.placeholder"
              :disabled="field.disabled"
              :size="field.size"
              :format="field.format"
              :value-format="field.valueFormat"
              :clearable="field.clearable !== false"
              style="width: 100%"
            />
          </template>

          <!-- 日期范围 -->
          <template v-else-if="field.type === 'daterange'">
            <el-date-picker
              v-model="modelValue[field.prop]"
              type="daterange"
              :placeholder="field.placeholder"
              :disabled="field.disabled"
              :size="field.size"
              :format="field.format"
              :value-format="field.valueFormat"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 100%"
            />
          </template>

          <!-- 文本域 -->
          <template v-else-if="field.type === 'textarea'">
            <el-input
              v-model="modelValue[field.prop]"
              type="textarea"
              :placeholder="field.placeholder"
              :rows="field.rows || 3"
              :disabled="field.disabled"
              :maxlength="field.maxlength"
              :show-word-limit="field.showWordLimit"
            />
          </template>

          <!-- 开关 -->
          <template v-else-if="field.type === 'switch'">
            <el-switch v-model="modelValue[field.prop]" :disabled="field.disabled" />
          </template>

          <!-- 默认插槽 -->
          <template v-else>
            <slot :name="field.prop" :field="field" />
          </template>
        </el-form-item>
      </el-col>
    </el-row>

    <!-- 操作按钮 -->
    <el-form-item v-if="showActions">
      <el-button type="primary" @click="submit" :loading="submitting">
        {{ submitText }}
      </el-button>
      <el-button @click="reset">
        {{ resetText }}
      </el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  modelValue: {
    type: Object,
    required: true,
  },
  fields: {
    type: Array,
    required: true,
  },
  rules: {
    type: Object,
    default: () => ({}),
  },
  labelWidth: {
    type: [String, Number],
    default: '100px',
  },
  labelPosition: {
    type: String,
    default: 'right',
  },
  gutter: {
    type: Number,
    default: 20,
  },
  showActions: {
    type: Boolean,
    default: true,
  },
  submitText: {
    type: String,
    default: '提交',
  },
  resetText: {
    type: String,
    default: '重置',
  },
  submitting: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue', 'submit', 'reset'])

const formRef = ref(null)

function submit() {
  formRef.value?.validate((valid) => {
    if (valid) {
      emit('submit', props.modelValue)
    }
  })
}

function reset() {
  formRef.value?.resetFields()
  emit('reset')
}
</script>
