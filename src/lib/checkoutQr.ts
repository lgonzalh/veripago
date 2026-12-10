import type { MerchantQrRecord } from './merchantProfile'
import type { PaymentProvider } from './types'

export function checkoutQrPreview(
  provider: PaymentProvider,
  saved: MerchantQrRecord | undefined,
  draftQrUrl: string,
): string {
  if (provider === 'OTHER') return draftQrUrl
  if (saved?.imageBase64) return `data:image/png;base64,${saved.imageBase64}`
  return draftQrUrl
}
