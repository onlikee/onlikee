<template>
  <Container max-width="768px">
    <div class="ad-placeholder">
      <img src="@/modules/application/assets/ad.png" class="ad-image" alt="广告位图片" />
    </div>
    <div class="page-header">
      <div class="page-title">已有自己的网站？</div>
      <span class="page-description"> 填写网站信息并验证归属后发布。 </span>
    </div>

    <form ref="formRef" novalidate @submit.prevent="submit">
      <Timeline clip-sidebar>
        <Timeline.Item>
          <Timeline.Badge>1</Timeline.Badge>
          <Timeline.Body>
            <div class="creatForm-heading">填写网站与基本信息</div>
            <FirstStep
              :app-name="appName"
              :app-url="appUrl"
              :visibility="visibility"
              :app-description="appDescription"
              :app-name-error="displayedAppNameError"
              :app-url-error="displayedAppUrlError"
              :app-description-error="displayedAppDescriptionError"
              @update:app-name="setAppName"
              @update:app-url="setAppUrl"
              @update:visibility="setVisibility"
              @update:app-description="setAppDescription"
            />
          </Timeline.Body>
        </Timeline.Item>
        <Timeline.Item>
          <Timeline.Badge>2</Timeline.Badge>
          <Timeline.Body>
            <div class="creatForm-heading">验证</div>
            <SecondStep
              :status="verificationStatus"
              :app-url="appUrl"
              :verified-app-url="verifiedAppUrl"
              :verification-expires-at="verificationExpiresAt"
              :nickname="nickname"
              :disabled="Boolean(appUrlError) || !nickname || isSubmitting"
              :loading="isVerifying"
              @verify="verifyWebsite"
            />
          </Timeline.Body>
        </Timeline.Item>
      </Timeline>
      <div class="submit-actions">
        <Button
          type="submit"
          :leading-visual="RocketIcon"
          variant="primary"
          :loading="isSubmitting"
          :disabled="isSubmitting"
        >
          发布应用
        </Button>
        <InlineMessage v-if="submitError" variant="critical" role="alert">
          {{ submitError }}
        </InlineMessage>
      </div>
    </form>
  </Container>
</template>

<script setup lang="ts">
import { nextTick, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import SecondStep, {
  type VerificationStatus,
} from '@/modules/application/components/connectForm/SecondStep.vue'
import { useRouter } from 'vue-router'
import { Container } from '@/components/primer-vue/Container'
import { Button } from '@/components/primer-vue/Button'
import { InlineMessage } from '@/components/primer-vue/InlineMessage'
import { Timeline } from '@/components/primer-vue/Timeline'
import {
  applicationCreateConnect,
  verifyConnectApplication,
} from '@/modules/application/api/create-connect'
import FirstStep from '@/modules/application/components/connectForm/FirstStep.vue'
import { useConnectApplicationForm } from '@/modules/application/components/connectForm/useConnectApplicationForm'
import RocketIcon from '@onlikee/octicons-vue/icons/rocket'

const router = useRouter()
const formRef = ref<HTMLFormElement | null>(null)

const {
  appName,
  appUrl,
  visibility,
  appDescription,
  appUrlError,
  displayedAppNameError,
  displayedAppUrlError,
  displayedAppDescriptionError,
  setAppName,
  setAppUrl,
  setVisibility,
  setAppDescription,
  prepareSubmit,
  buildRequest,
} = useConnectApplicationForm()

const isSubmitting = ref(false)
const submitError = ref('')

const nickname = useUserStore().userInfo?.nickname ?? ''
const isVerifying = ref(false)
const verificationStatus = ref<VerificationStatus>()
const verifiedAppUrl = ref('')
const verificationExpiresAt = ref('')

async function verifyWebsite() {
  const requestedUrl = appUrl.value
  isVerifying.value = true
  const result = await verifyConnectApplication({ appUrl: requestedUrl }).catch(() => null)
  isVerifying.value = false
  if (!result) {
    verificationStatus.value = 'failed'
    return
  }
  verifiedAppUrl.value = requestedUrl
  verificationExpiresAt.value = new Date(result.expiresAt).toLocaleString('zh-CN', {
    hour12: false,
  })
  verificationStatus.value = 'success'
}

async function submit() {
  if (isSubmitting.value) {
    return
  }

  submitError.value = ''
  if (!prepareSubmit()) {
    await nextTick()
    formRef.value?.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus()
    return
  }

  isSubmitting.value = true
  try {
    const request = await buildRequest()
    const response = await applicationCreateConnect(request)
    await router.push({
      path: '/application/create/success',
      query: {
        method: 'connect',
        appUrl: response.appUrl,
      },
    })
  } catch (error) {
    submitError.value = error instanceof Error ? error.message : '发布失败，请重试。'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
.ad-placeholder {
  position: relative;
  overflow: hidden;
  margin-bottom: 2rem;
  border-radius: 12px;
}

.ad-image {
  display: block;
  width: 100%;
  height: auto;
}

.ad-placeholder::after {
  position: absolute;
  right: 1rem;
  bottom: 2rem;
  padding: 0.4rem 0.5rem;
  border-radius: 999px;
  background: color-mix(in srgb, var(--fgColor-default) 50%, transparent);
  color: var(--bgColor-default);
  font-size: 12px;
  line-height: 1;
  font-weight: 600;
  box-shadow: 0 8px 24px -12px color-mix(in srgb, var(--fgColor-default) 48%, transparent);
  content: '展示广告位，联系2533643340@qq.com';
}

.page-header {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin-left: 2rem;
  margin-bottom: 2rem;
}

.page-title {
  color: var(--fgColor-default);
  font-size: 20px;
  font-weight: 600;
  line-height: 1.25;
}

.page-description {
  color: var(--fgColor-muted);
  display: block;
  font-size: 14px;
  line-height: 1.6;
}

.creatForm-heading {
  line-height: 24px;
  font-size: 1rem;
  font-weight: 600;
  color: var(--fgColor-default);
  margin-bottom: 1rem;
}

.submit-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  margin-top: 1.5rem;
}

@media (max-width: 768px) {
  .page-header {
    margin-top: 2rem;
  }

  .page-title {
    font-size: 1.5rem;
  }

  .page-description {
    font-size: 0.875rem;
  }
}
</style>
