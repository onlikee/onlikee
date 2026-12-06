<script setup lang="ts">
import { ControlGroup } from '@/components/common/ControlGroup'
import { Button } from '@/components/primer-vue/Button'
import CheckCircleFillIcon from '@onlikee/octicons-vue/icons/check-circle-fill'
import AlertFillIcon from '@onlikee/octicons-vue/icons/alert-fill'

/**
 * 网站归属验证状态。
 * - idle：尚未发起验证。
 * - checking：验证请求已发出，正在等待结果。
 * - success：最近一次验证通过。
 * - failed：验证请求失败，可以重试。
 */
export type VerificationStatus = 'idle' | 'checking' | 'success' | 'failed'
defineProps<{
  status: VerificationStatus
  appUrl: string
  verifiedAppUrl: string
  verificationExpiresAt: string
  nickname: string
  disabled: boolean
}>()
defineEmits<{ verify: [] }>()
</script>

<template>
  <ControlGroup>
    <ControlGroup.Item label="证明这个网站属于你" required>
      <template #description>
        <template v-if="status === 'idle'">
          向 {{ appUrl }}/onlikee-verify/{{ nickname }} 发送请求，返回 True 通过。
        </template>
        <template v-else-if="status === 'checking'">验证中...</template>
        <template v-else-if="status === 'success'">
          <CheckCircleFillIcon class="success" /> {{ verifiedAppUrl }} 验证成功，{{
            verificationExpiresAt
          }}
          失效
        </template>
        <template v-else> <AlertFillIcon class="alert" /> 验证失败 </template>
      </template>
      <template #control>
        <Button :disabled="disabled || status === 'checking'" @click="$emit('verify')">
          验证
        </Button>
      </template>
    </ControlGroup.Item>
  </ControlGroup>
</template>

<style scoped>
.success,
.alert {
  vertical-align: text-bottom;
}
.success {
  color: var(--fgColor-success);
}
.alert {
  color: var(--fgColor-attention);
}
</style>
