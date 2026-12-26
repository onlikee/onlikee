// @vitest-environment jsdom
import { VueMonacoEditor } from '@guolao/vue-monaco-editor'
import { enableAutoUnmount, flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, describe, expect, it, vi } from 'vitest'
import FirstStep from '../../../components/newForm/FirstStep.vue'
import Collect from './Collect.vue'
import Connect from './Connect.vue'
import New from './New.vue'

vi.mock('vue-router', () => ({ useRouter: () => ({ push: vi.fn() }) }))
vi.mock('../../../api/create-new', () => ({ applicationCreateNew: vi.fn() }))
vi.mock('../../../api/create-collect', () => ({ applicationCreateCollect: vi.fn() }))
vi.mock('../../../api/create-connect', () => ({
  applicationCreateConnect: vi.fn(),
  verifyConnectApplication: vi.fn(),
}))

enableAutoUnmount(afterEach)

function mountForm(page: typeof New | typeof Connect | typeof Collect) {
  return mount(page, {
    attachTo: document.body,
    global: { plugins: [createPinia()], stubs: { VueMonacoEditor: true } },
  })
}

it('创建应用时优先聚焦空白的 HTML 编辑器', async () => {
  const wrapper = mountForm(New)
  const focus = vi.fn()
  wrapper.getComponent(VueMonacoEditor).vm.$emit('mount', { focus })
  await wrapper.get('.submit-actions button').trigger('click')
  await flushPromises()
  expect(focus).toHaveBeenCalledTimes(1)
})

it('编辑器加载前提交不移动焦点，加载完成后也不自动聚焦', async () => {
  const wrapper = mountForm(New)
  const submit = wrapper.get<HTMLButtonElement>('.submit-actions button')
  submit.element.focus()
  await submit.trigger('click')
  await flushPromises()
  expect(document.activeElement).toBe(submit.element)
  const focus = vi.fn()
  wrapper.getComponent(VueMonacoEditor).vm.$emit('mount', { focus })
  expect(focus).not.toHaveBeenCalled()
})

it('缺少构建产物时聚焦选择文件夹按钮', async () => {
  const wrapper = mountForm(New)
  wrapper.getComponent(FirstStep).vm.$emit('update:selected-framework', 'Vue')
  await wrapper.get('.submit-actions button').trigger('click')
  await flushPromises()
  expect(document.activeElement).toBe(wrapper.get('[data-component="Upload.Drop"]').element)
})

describe.each([
  { name: 'New', page: New, address: '应用地址', validAddress: 'demo' },
  { name: 'Connect', page: Connect, address: '网站地址', validAddress: 'example.com' },
  { name: 'Collect', page: Collect, address: '网站地址', validAddress: 'example.com' },
])('$name 基本信息校验', ({ page, address, validAddress }) => {
  it('每次提交只聚焦当前表单中第一个未通过校验的输入框', async () => {
    const wrapper = mountForm(page)
    if (page === New) {
      wrapper.getComponent(VueMonacoEditor).vm.$emit('update:value', '<main>示例</main>')
    }
    const submit = wrapper.get('.submit-actions button')
    for (const [field, value] of [
      ['应用名称', '示例'],
      [address, validAddress],
      ['应用描述', '简介'],
    ]) {
      const input = wrapper.get(`[placeholder="请输入${field}"]`)
      await submit.trigger('click')
      await flushPromises()
      expect(document.activeElement).toBe(input.element)
      await input.setValue(value)
    }
  })

  it('首次提交前输入和失焦都不显示基本信息错误', async () => {
    const wrapper = mountForm(page)
    const validation = '[data-component="FormControl.Validation"]'
    for (const field of ['应用名称', address, '应用描述']) {
      const input = wrapper.get(`[placeholder="请输入${field}"]`)
      await input.trigger('focus')
      await input.setValue(' ')
      expect(wrapper.find(validation).exists()).toBe(false)
      await input.trigger('blur')
      expect(wrapper.find(validation).exists()).toBe(false)
    }
  })

  it('直接提交显示所有未触碰字段的错误，修改时立即更新', async () => {
    const wrapper = mountForm(page)
    await wrapper.get('form').trigger('submit')
    for (const field of ['应用名称', address, '应用描述']) {
      expect(wrapper.text()).toContain(`请输入${field}。`)
    }
    await wrapper.get(`[placeholder="请输入${address}"]`).setValue(validAddress)
    expect(wrapper.text()).not.toContain(`请输入${address}。`)
    expect(wrapper.text()).toContain('请输入应用名称。')
    await wrapper.get(`[placeholder="请输入${address}"]`).setValue('')
    expect(wrapper.text()).toContain(`请输入${address}。`)
  })
})
