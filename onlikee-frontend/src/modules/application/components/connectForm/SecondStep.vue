<script setup lang="ts">
import { computed } from 'vue'
import { ControlGroup } from '@/components/common/ControlGroup'
import { Banner } from '@/components/primer-vue/Banner'
import { Button } from '@/components/primer-vue/Button'
import { Stack } from '@/components/primer-vue/Stack'

/**
 * 网站归属验证状态。
 * - success：最近一次验证通过。
 * - failed：验证请求失败，可以重试。
 */
export type VerificationStatus = 'success' | 'failed'
const props = defineProps<{
  status?: VerificationStatus
  appUrl: string
  verifiedAppUrl: string
  verificationExpiresAt: string
  nickname: string
  disabled: boolean
  loading: boolean
}>()
defineEmits<{ verify: [] }>()

const notice = computed(() => {
  const { status, verifiedAppUrl, verificationExpiresAt } = props
  if (!status) return

  const notices = {
    success: {
      variant: 'success',
      description: `${verifiedAppUrl} 验证成功，${verificationExpiresAt} 失效`,
    },
    failed: { variant: 'critical', description: '验证失败' },
  } as const

  return notices[status]
})
</script>

<template>
  <Stack gap="normal">
    <ControlGroup>
      <ControlGroup.Item label="证明这个网站属于你" required>
        <template #description>
          向 {{ appUrl }}/onlikee-verify/{{ nickname }} 发送请求，返回 True 通过。
        </template>
        <template #control>
          <Button
            :disabled="disabled"
            :loading="loading"
            loading-announcement="验证中..."
            @click="$emit('verify')"
          >
            验证
          </Button>
        </template>
      </ControlGroup.Item>
    </ControlGroup>
    <Banner
      v-if="notice"
      :variant="notice.variant"
      title="网站归属验证"
      hide-title
      :description="notice.description"
    />
  </Stack>
</template>
