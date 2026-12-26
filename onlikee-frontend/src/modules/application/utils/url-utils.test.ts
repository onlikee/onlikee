import { expect, test } from 'vitest'
import { getWebsiteUrlError } from './url-utils'

test.each([
  'http://www.demo.com',
  'HTTPS://www.demo.com/path?from=connect#top',
  'www.demo.com',
  'www.demo.com/path?from=connect#top',
  'example.com:65535/中文?items[]=a%20b',
  '127.0.0.1:8080',
  'https://192.168.1.255:1/',
  'a'.repeat(63) + '.com',
])('允许网站地址 %s', (url) => {
  expect(getWebsiteUrlError(url)).toBe('')
})

test.each([
  'demo',
  'http://localhost:8080',
  'ftp://www.demo.com',
  'mailto:test@example.com',
  'https:///path',
  'https://',
  'https://user:pass@example.com',
  'https://www.demo .com',
  'https://www.demo.com/a b',
  ' example.com',
  'example.com/%xx',
  'example.com:0',
  'example.com:65536',
  'example.com:port',
  'a.b',
  'example.com.',
  'example..com',
  '-example.com',
  'example-.com',
  'a'.repeat(64) + '.com',
  ('a'.repeat(63) + '.').repeat(4) + 'com',
  '127.1',
  '256.0.0.1',
])('拒绝网站地址 %s', (url) => {
  expect(getWebsiteUrlError(url)).toBe('网站地址格式无效。')
})
