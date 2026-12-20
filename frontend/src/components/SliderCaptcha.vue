<script setup>
import { computed, onMounted, ref, watch } from 'vue'

import { getSliderCaptcha } from '@/api/captcha'

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({ captchaId: '', captchaX: 0 }),
  },
  disabled: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue'])

const challenge = ref(null)
const offset = ref(0)
const loading = ref(false)
const errorText = ref('')
let requestSeq = 0

const stageStyle = computed(() => {
  if (!challenge.value) return {}
  return { aspectRatio: `${challenge.value.canvasWidth} / ${challenge.value.canvasHeight}` }
})

const puzzleStyle = computed(() => {
  const current = challenge.value
  if (!current) return {}
  return {
    left: `${(offset.value / current.canvasWidth) * 100}%`,
    top: `${(current.puzzleY / current.canvasHeight) * 100}%`,
    width: `${(current.puzzleWidth / current.canvasWidth) * 100}%`,
  }
})

function emitAnswer() {
  emit('update:modelValue', {
    captchaId: challenge.value?.captchaId || '',
    captchaX: offset.value,
  })
}

async function refresh() {
  const seq = ++requestSeq
  loading.value = true
  errorText.value = ''
  offset.value = 0
  challenge.value = null
  emit('update:modelValue', { captchaId: '', captchaX: 0 })
  try {
    const res = await getSliderCaptcha()
    if (seq !== requestSeq) return
    const data = res.data || null
    if (!data?.captchaId) throw new Error('验证码返回缺少 captchaId')
    challenge.value = data
    emitAnswer()
  } catch {
    if (seq === requestSeq) {
      challenge.value = null
      errorText.value = '验证码加载失败，请点击重新加载'
    }
  } finally {
    if (seq === requestSeq) loading.value = false
  }
}

watch(offset, emitAnswer)
onMounted(refresh)

defineExpose({ refresh })
</script>

<template>
  <div class="slider-captcha">
    <div v-if="loading && !challenge" class="captcha-placeholder">验证码加载中...</div>
    <template v-else-if="challenge">
      <div class="captcha-stage" :style="stageStyle">
        <img
          class="captcha-background"
          :src="challenge.backgroundImage"
          alt="图像滑动验证码：请拖动下方滑块，使拼图与缺口对齐"
          draggable="false"
        />
        <img class="captcha-puzzle" :src="challenge.puzzleImage" :style="puzzleStyle" alt="" draggable="false" />
      </div>
      <div class="captcha-controls">
        <input
          v-model.number="offset"
          class="captcha-range"
          type="range"
          min="0"
          :max="challenge.maxOffset"
          step="1"
          :disabled="disabled || loading"
          aria-label="拖动滑块，对齐图像缺口"
        />
        <button type="button" class="captcha-refresh" :disabled="disabled || loading" @click="refresh">
          {{ loading ? '加载中' : '换一张' }}
        </button>
      </div>
      <p class="captcha-hint">拖动滑块，将拼图块移到缺口位置；提交时校验，验证码 2 分钟内有效。</p>
    </template>
    <div v-else class="captcha-error">
      <span>{{ errorText || '验证码不可用' }}</span>
      <button type="button" class="captcha-refresh" :disabled="disabled || loading" @click="refresh">
        重新加载
      </button>
    </div>
  </div>
</template>

<style scoped>
.slider-captcha {
  width: 100%;
  max-width: 360px;
}

.captcha-stage {
  position: relative;
  width: 100%;
  max-width: 320px;
  overflow: hidden;
  border: 1px solid #dbe3ef;
  border-radius: 10px;
  background: #eef2f7;
  line-height: 0;
  user-select: none;
}

.captcha-background {
  display: block;
  width: 100%;
  height: 100%;
}

.captcha-puzzle {
  position: absolute;
  height: auto;
  pointer-events: none;
  filter: drop-shadow(0 2px 4px rgba(15, 23, 42, 0.3));
}

.captcha-controls {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
}

.captcha-range {
  flex: 1;
  min-width: 0;
  height: 28px;
  accent-color: #2563eb;
  cursor: pointer;
}

.captcha-refresh {
  flex-shrink: 0;
  padding: 4px 10px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: #ffffff;
  color: #374151;
  font-size: 12px;
  cursor: pointer;
}

.captcha-refresh:hover:not(:disabled) {
  border-color: #93c5fd;
  color: #1d4ed8;
}

.captcha-refresh:disabled,
.captcha-range:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.captcha-hint {
  margin: 8px 0 0;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.6;
}

.captcha-placeholder,
.captcha-error {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
  min-height: 128px;
  padding: 12px;
  border: 1px dashed #d1d5db;
  border-radius: 10px;
  background: #f8fafc;
  color: #6b7280;
  font-size: 13px;
}
</style>
