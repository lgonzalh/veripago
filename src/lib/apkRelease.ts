export const PUBLIC_ANDROID_APK_VERSION = '1.0'
export const PUBLIC_ANDROID_APK_URL =
  'https://firebasestorage.googleapis.com/v0/b/veripago-9cda6.firebasestorage.app/o/veripago-1.0.apk?alt=media&token=2928e8a5-7e2d-4741-969c-8aae44925d9e'

export function resolveAndroidRelease(latestApkUrl?: unknown, latestApkVersion?: unknown) {
  const publishedUrl = typeof latestApkUrl === 'string' ? latestApkUrl.trim() : ''
  const publishedVersion = typeof latestApkVersion === 'string' ? latestApkVersion.trim() : ''
  return {
    url: /^https:\/\/\S+$/i.test(publishedUrl) ? publishedUrl : PUBLIC_ANDROID_APK_URL,
    version: publishedVersion || PUBLIC_ANDROID_APK_VERSION,
  }
}
