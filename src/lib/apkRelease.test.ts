import { describe, expect, it } from 'vitest'
import { PUBLIC_ANDROID_APK_URL, PUBLIC_ANDROID_APK_VERSION, resolveAndroidRelease } from './apkRelease'

describe('public Android release', () => {
  it('uses the published 1.0 APK when platform settings are not configured', () => {
    expect(resolveAndroidRelease(undefined, undefined)).toEqual({
      url: PUBLIC_ANDROID_APK_URL,
      version: PUBLIC_ANDROID_APK_VERSION,
    })
  })

  it('lets a valid Firestore release override the fallback', () => {
    expect(resolveAndroidRelease('https://example.test/veripago.apk', '1.1')).toEqual({
      url: 'https://example.test/veripago.apk',
      version: '1.1',
    })
  })

  it('rejects unsafe URLs and keeps the public fallback', () => {
    expect(resolveAndroidRelease('javascript:alert(1)', '')).toEqual({
      url: PUBLIC_ANDROID_APK_URL,
      version: PUBLIC_ANDROID_APK_VERSION,
    })
  })
})
