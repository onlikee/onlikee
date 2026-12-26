import { computed, ref } from 'vue'

import type { ConnectApplicationRequest } from '@/modules/application/api/create-connect'
import { getWebsiteUrlError } from '@/modules/application/utils/url-utils'

export function useConnectApplicationForm() {
  const appName = ref('')
  const appUrl = ref('')
  const visibility = ref('公开的')
  const appDescription = ref('')

  const submitAttempted = ref(false)

  const appNameError = computed(() => {
    if (!appName.value.trim()) {
      return '请输入应用名称。'
    }

    if (appName.value.length > 100) {
      return '应用名称不能超过 100 个字符。'
    }

    return ''
  })

  const appUrlError = computed(() => getWebsiteUrlError(appUrl.value))

  const appDescriptionError = computed(() => {
    if (!appDescription.value.trim()) {
      return '请输入应用描述。'
    }

    if (appDescription.value.length > 1000) {
      return '应用描述不能超过 1000 个字符。'
    }

    return ''
  })

  const displayedAppNameError = computed(() => {
    return submitAttempted.value ? appNameError.value : ''
  })

  const displayedAppUrlError = computed(() => {
    return submitAttempted.value ? appUrlError.value : ''
  })

  const displayedAppDescriptionError = computed(() => {
    return submitAttempted.value ? appDescriptionError.value : ''
  })

  const isFormValid = computed(() => {
    return !appNameError.value && !appUrlError.value && !appDescriptionError.value
  })

  function setAppName(value: string) {
    appName.value = value
  }

  function setAppUrl(value: string) {
    appUrl.value = value
  }

  function setVisibility(value: string) {
    visibility.value = value
  }

  function setAppDescription(value: string) {
    appDescription.value = value
  }

  async function buildRequest(): Promise<ConnectApplicationRequest> {
    return {
      appName: appName.value,
      appUrl: appUrl.value,
      visibility: visibility.value,
      appDescription: appDescription.value,
    }
  }

  function prepareSubmit() {
    submitAttempted.value = true
    return isFormValid.value
  }

  return {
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
  }
}
