import { describe, expect, it } from 'vitest'
import { buildCustomerWhatsAppUrl, buildPaymentWhatsAppMessage } from './whatsappShare'

describe('WhatsApp payment sharing', () => {
  it('sends to the customer and includes a clickable merchant contact', () => {
    const message = buildPaymentWhatsAppMessage('Pedido rápido', '$ 7.500', 'https://veripago.example/pedido-1', '+57 324 686 4991')
    const url = buildCustomerWhatsAppUrl('+57 320 918 5011', message)

    expect(url).toContain('https://wa.me/573209185011?text=')
    expect(decodeURIComponent(url)).toContain('https://wa.me/573246864991')
    expect(decodeURIComponent(url)).toContain('https://veripago.example/pedido-1')
  })

  it('rejects missing customer and merchant phone numbers', () => {
    expect(() => buildCustomerWhatsAppUrl('', 'test')).toThrow('cliente')
    expect(() => buildPaymentWhatsAppMessage('Pedido', '$ 0', 'https://example.test', '')).toThrow('comercio')
  })
})
