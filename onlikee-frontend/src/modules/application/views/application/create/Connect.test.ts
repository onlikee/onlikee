// @vitest-environment jsdom
import { mount, flushPromises, type VueWrapper } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { useUserStore } from '@/stores/user'
import type { UserInfo } from '@/modules/user/api/user'
import { applicationCreateConnect, verifyConnectApplication } from '../../../api/create-connect'
import Connect from './Connect.vue'

const { push } = vi.hoisted(() => ({ push: vi.fn() }))
vi.mock('vue-router', async (importOriginal) => ({
  ...(await importOriginal<typeof import('vue-router')>()),
  useRouter: () => ({ push }),
}))
vi.mock('../../../api/create-connect', () => ({
  applicationCreateConnect: vi.fn(),
  verifyConnectApplication: vi.fn(),
}))

describe('关联网站归属验证', () => {
  const url = 'https://example.com/app'
  const errorHandler = vi.fn()
  let wrapper: VueWrapper
  const button = (name: string) =>
    wrapper
      .findAll('button')
      .find(
        (b) => b.element.querySelector('[data-component="text"]')?.textContent?.trim() === name,
      )!
  const banner = () => wrapper.get('[data-component="Banner"]')
  const bannerDescription = () => banner().get('[data-component="Banner.Description"]').text()
  const setUrl = (value: string) =>
    wrapper.get('input[placeholder="请输入网站地址"]').setValue(value)
  const grant = () => ({ expiresAt: Date.now() + 300_000 })
  const successText = (appUrl: string, expiresAt: number) =>
    `${appUrl} 验证成功，${new Date(expiresAt).toLocaleString('zh-CN', { hour12: false })} 失效`

  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['Date', 'setTimeout', 'clearTimeout'] })
    vi.resetAllMocks()
    const pinia = createPinia()
    const user = useUserStore(pinia)
    user.setUserInfo({ uuid: 'user1', nickname: '小猫' } as UserInfo)
    wrapper = mount(Connect, {
      attachTo: document.body,
      global: { plugins: [pinia], config: { errorHandler } },
    })
  })

  afterEach(() => {
    wrapper.unmount()
    vi.useRealTimers()
  })

  it('网站地址格式无效时禁用验证，修正后允许验证', async () => {
    await setUrl('demo')
    expect(button('验证').element.disabled).toBe(true)
    await button('验证').trigger('click')
    expect(verifyConnectApplication).not.toHaveBeenCalled()

    await setUrl('example.com')
    expect(button('验证').element.disabled).toBe(false)
  })

  it('显示验证状态，过期后的发布结果由服务端决定', async () => {
    await setUrl(url)
    expect(wrapper.text()).toContain(`${url}/onlikee-verify/小猫`)
    expect(wrapper.find('[data-component="Banner"]').exists()).toBe(false)
    vi.mocked(verifyConnectApplication).mockRejectedValueOnce(new Error('失败'))
    await button('验证').trigger('click')
    await flushPromises()
    expect(bannerDescription()).toBe('验证失败')
    expect(banner().attributes()).toHaveProperty('data-title-hidden')
    expect(banner().attributes('data-variant')).toBe('critical')
    expect(wrapper.text()).toContain(`${url}/onlikee-verify/小猫`)

    const failedBanner = banner().element
    let failRetry!: (reason: Error) => void
    vi.mocked(verifyConnectApplication).mockImplementationOnce(
      () =>
        new Promise((_, reject) => {
          failRetry = reject
        }),
    )
    await button('验证').trigger('click')
    expect(button('验证').attributes('data-loading')).toBe('true')
    expect(banner().element).toBe(failedBanner)
    failRetry(new Error('失败'))
    await flushPromises()
    expect(button('验证').attributes('data-loading')).toBe('false')
    expect(banner().element).toBe(failedBanner)
    expect(bannerDescription()).toBe('验证失败')

    const verification = grant()
    vi.mocked(verifyConnectApplication).mockResolvedValueOnce(verification)
    await button('验证').trigger('click')
    await flushPromises()
    expect(bannerDescription()).toBe(successText(url, verification.expiresAt))
    expect(banner().attributes('data-variant')).toBe('success')
    expect(verifyConnectApplication).toHaveBeenCalledWith({ appUrl: url })
    await vi.advanceTimersByTimeAsync(300_000)
    expect(wrapper.text()).toContain(successText(url, verification.expiresAt))
    await wrapper.get('input[placeholder="请输入应用名称"]').setValue('示例')
    await wrapper.get('textarea').setValue('应用简介')
    const error = new Error('网站归属未验证成功')
    let failSubmit!: (reason: Error) => void
    vi.mocked(applicationCreateConnect).mockImplementationOnce(
      () =>
        new Promise((_, reject) => {
          failSubmit = reject
        }),
    )
    await button('发布应用').trigger('click')
    await flushPromises()
    expect(applicationCreateConnect).toHaveBeenCalledTimes(1)
    expect(button('发布应用').attributes('data-loading')).toBe('true')
    expect(button('发布应用').element.disabled).toBe(true)
    failSubmit(error)
    await flushPromises()
    const message = wrapper.get('.submit-actions > [data-component="InlineMessage"]:last-child')
    expect(message.attributes('role')).toBe('alert')
    expect(message.attributes('data-variant')).toBe('critical')
    expect(message.text()).toBe(error.message)
    expect(errorHandler).not.toHaveBeenCalled()
    expect(button('发布应用').attributes('data-loading')).toBe('false')
    expect(button('发布应用').element.disabled).toBe(false)
    expect(push).not.toHaveBeenCalled()
    vi.mocked(verifyConnectApplication).mockResolvedValueOnce(grant())
    await button('验证').trigger('click')
    vi.mocked(applicationCreateConnect).mockResolvedValue({ appUrl: url })
    await button('发布应用').trigger('click')
    expect(wrapper.find('.submit-actions [role="alert"]').exists()).toBe(false)
    await flushPromises()
    expect(push).toHaveBeenCalledWith({
      path: '/application/create/success',
      query: { method: 'connect', appUrl: url },
    })
  })

  it('显示请求中的网址和服务端到期时间，重新验证后更新', async () => {
    const newUrl = 'https://example.org/app'
    let finish!: (response: { expiresAt: number }) => void
    vi.mocked(verifyConnectApplication).mockImplementationOnce(
      () =>
        new Promise((resolve) => {
          finish = resolve
        }),
    )
    await setUrl(url)
    await button('验证').trigger('click')
    await setUrl(newUrl)
    expect(wrapper.find('[data-component="Banner"]').exists()).toBe(false)
    expect(button('验证').attributes('data-loading')).toBe('true')
    expect(button('验证').attributes('aria-disabled')).toBe('true')
    expect(wrapper.text()).toContain(`${newUrl}/onlikee-verify/小猫`)
    await button('验证').trigger('click')
    expect(verifyConnectApplication).toHaveBeenCalledTimes(1)
    const verification = grant()
    finish(verification)
    await flushPromises()
    expect(wrapper.text()).toContain(successText(url, verification.expiresAt))
    expect(button('验证').attributes('data-loading')).toBe('false')

    await vi.advanceTimersByTimeAsync(60_000)
    const newVerification = grant()
    vi.mocked(verifyConnectApplication).mockResolvedValueOnce(newVerification)
    await button('验证').trigger('click')
    await flushPromises()
    expect(verifyConnectApplication).toHaveBeenLastCalledWith({ appUrl: newUrl })
    expect(wrapper.text()).toContain(successText(newUrl, newVerification.expiresAt))
  })

  it('改成未验证的网址后仍提交该网址，发布被拒绝时保留验证提示', async () => {
    const newUrl = 'https://example.org/app'
    await setUrl(url)
    const verification = grant()
    vi.mocked(verifyConnectApplication).mockResolvedValue(verification)
    await button('验证').trigger('click')
    await flushPromises()
    await setUrl(newUrl)
    expect(wrapper.text()).toContain(successText(url, verification.expiresAt))
    await wrapper.get('input[placeholder="请输入应用名称"]').setValue('示例')
    await wrapper.get('textarea').setValue('应用简介')
    vi.mocked(applicationCreateConnect).mockRejectedValue(new Error('网站归属未验证成功'))
    await button('发布应用').trigger('click')
    await flushPromises()
    expect(applicationCreateConnect).toHaveBeenCalledWith(
      expect.objectContaining({ appUrl: newUrl }),
    )
    expect(wrapper.get('.submit-actions [role="alert"]').text()).toBe('网站归属未验证成功')
    expect(wrapper.text()).toContain(successText(url, verification.expiresAt))
    expect(push).not.toHaveBeenCalled()
  })
})
