// @vitest-environment jsdom
import { enableAutoUnmount, flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, expect, it, vi } from 'vitest'
import { useUserStore } from '@/stores/user'
import type { UserInfo } from '@/modules/user/api/user'
import { applicationCreateCollect } from '../../../api/create-collect'
import { applicationCreateConnect } from '../../../api/create-connect'
import Collect from './Collect.vue'
import Connect from './Connect.vue'

vi.mock('vue-router', () => ({ useRouter: () => ({ push: vi.fn() }) }))
vi.mock('../../../api/create-collect', () => ({ applicationCreateCollect: vi.fn() }))
vi.mock('../../../api/create-connect', () => ({
  applicationCreateConnect: vi.fn(),
  verifyConnectApplication: vi.fn(),
}))

enableAutoUnmount(afterEach)

it.each([
  { name: 'Connect', page: Connect, create: applicationCreateConnect },
  { name: 'Collect', page: Collect, create: applicationCreateCollect },
])('$name 在网站地址下方提示格式错误，修正后原样提交', async ({ page, create }) => {
  const pinia = createPinia()
  useUserStore(pinia).setUserInfo({ uuid: 'user1', nickname: '小猫' } as UserInfo)
  const wrapper = mount(page, { attachTo: document.body, global: { plugins: [pinia] } })
  const input = wrapper.get('input[placeholder="请输入网站地址"]')
  const publish = wrapper.get('.submit-actions button')
  const validation = '[data-component="FormControl.Validation"]'
  await wrapper.get('input[placeholder="请输入应用名称"]').setValue('示例')
  await wrapper.get('textarea').setValue('应用简介')
  expect(wrapper.find(validation).exists()).toBe(false)
  await input.setValue('h')
  expect(wrapper.find(validation).exists()).toBe(false)
  await input.trigger('blur')
  expect(wrapper.find(validation).exists()).toBe(false)
  await publish.trigger('click')
  expect(create).not.toHaveBeenCalled()
  expect(wrapper.get(validation).text()).toBe('网站地址格式无效。')
  await input.setValue('   ')
  expect(wrapper.get(validation).text()).toBe('请输入网站地址。')
  await input.setValue('demo')
  expect(wrapper.get(validation).text()).toBe('网站地址格式无效。')
  await publish.trigger('click')
  await flushPromises()
  expect(create).not.toHaveBeenCalled()

  const appUrl = 'Example.com:8080/Path?key=Value#Top'
  await input.setValue(appUrl)
  expect(wrapper.find(validation).exists()).toBe(false)
  vi.mocked(create).mockResolvedValue({ appUrl })
  await publish.trigger('click')
  await flushPromises()
  expect(create).toHaveBeenCalledWith(expect.objectContaining({ appUrl }))
})
