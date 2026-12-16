// @vitest-environment jsdom
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import type { AxiosAdapter } from 'axios'
import request, { get } from '@/api/request'
import router from '@/router'
import { useUserStore } from '@/stores/user'
import { restoreSession } from './session'

const originalAdapter = request.defaults.adapter
const adapter = vi.fn<AxiosAdapter>()

const respondWith = (code: string, data: unknown = null) => {
  adapter.mockImplementationOnce(async (config) => ({
    config,
    status: 200,
    statusText: 'OK',
    headers: {},
    data: { code, message: code, data },
  }))
}

beforeEach(() => {
  setActivePinia(createPinia())
  vi.stubGlobal('scrollTo', vi.fn())
  request.defaults.adapter = adapter.mockReset()
})

afterEach(async () => {
  await router.replace('/')
  request.defaults.adapter = originalAdapter
  document.cookie = 'logged_in=; Max-Age=0; Path=/'
  document.cookie = 'other_logged_in=; Max-Age=0; Path=/'
})

it.each(['', 'logged_in=0', 'logged_in=10', 'other_logged_in=1'])(
  'skips /auth/me without an exact login marker (%s)',
  async (cookie) => {
    if (cookie) document.cookie = cookie
    await restoreSession()
    expect(adapter).not.toHaveBeenCalled()
    expect(useUserStore().isLoggedIn).toBe(false)
  },
)

it('restores the user once before auth navigation and reuses the login state', async () => {
  document.cookie = 'other_logged_in=0'
  document.cookie = 'logged_in=1'
  const user = { uuid: 'user-1', nickname: 'tester' }
  respondWith('OK', user)

  await restoreSession()
  await router.push('/auth/login')
  expect(router.currentRoute.value.path).toBe('/')
  await router.push('/auth/logout')
  expect(router.currentRoute.value.path).toBe('/auth/logout')

  expect(adapter).toHaveBeenCalledTimes(1)
  expect(adapter).toHaveBeenCalledWith(
    expect.objectContaining({ url: '/auth/me', withCredentials: true }),
  )
  expect(useUserStore().userInfo).toEqual(user)
})

it.each(['NOT_LOGIN', 'TOKEN_EXPIRED'])(
  'redirects to login on %s from /auth/me and skips the next startup request',
  async (code) => {
    document.cookie = 'logged_in=1'
    document.cookie = 'other_logged_in=1'
    window.history.replaceState(window.history.state, '', '/application?tab=one&sort=desc#details')
    const returnTo = window.location.href
    respondWith(code)
    await restoreSession()
    expect(document.cookie).toBe('other_logged_in=1')
    expect(router.currentRoute.value.path).toBe('/auth/login')
    expect(router.currentRoute.value.query.return_to).toBe(returnTo)

    setActivePinia(createPinia())
    await restoreSession()
    expect(adapter).toHaveBeenCalledTimes(1)
  },
)

it('keeps the OAuth callback URL when the session expires on the login page', async () => {
  document.cookie = 'logged_in=1'
  await router.replace('/auth/login?code=abc&state=xyz')
  const callback = window.location.href
  respondWith('TOKEN_EXPIRED')
  await restoreSession()
  expect(window.location.href).toBe(callback)
  expect(document.cookie).toBe('')
})

it('clears an active session when another API returns NOT_LOGIN and preserves the error', async () => {
  document.cookie = 'logged_in=1'
  respondWith('OK', { uuid: 'user-1' })
  const store = useUserStore()
  await restoreSession()
  expect(store.isLoggedIn).toBe(true)

  respondWith('NOT_LOGIN')
  await expect(get('/application')).rejects.toThrow('NOT_LOGIN')
  expect(store.userInfo).toBeNull()
  expect(document.cookie).toBe('')
  expect(router.currentRoute.value.path).toBe('/auth/login')
})

it('keeps the marker and user on other business errors', async () => {
  document.cookie = 'logged_in=1'
  respondWith('OK', { uuid: 'user-1' })
  const store = useUserStore()
  await restoreSession()
  respondWith('VALIDATION_FAILED')
  await expect(get('/application')).rejects.toThrow('VALIDATION_FAILED')
  expect(router.currentRoute.value.path).toBe('/')
  expect(store.isLoggedIn).toBe(true)
  expect(document.cookie).toBe('logged_in=1')
})

it('keeps the marker on network failure without treating it as proof of login', async () => {
  document.cookie = 'logged_in=1'
  adapter.mockRejectedValueOnce(new Error('Network Error'))
  const store = useUserStore()
  await restoreSession()
  expect(store.isLoggedIn).toBe(false)
  expect(router.currentRoute.value.path).toBe('/')
  expect(document.cookie).toBe('logged_in=1')
})
