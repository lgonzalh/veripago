import { describe, expect, it } from 'vitest'
import { calculateExpression, calculateMerchantBreakdown, calculateMerchantTotal, calculateOrderTotal, calculateProductPricing, formatCOP } from './money'
import { normalizeCopAmount, parseNotification } from './bankParser'

describe('order calculator', () => {
  it('sums multiple products and quantities in whole Colombian pesos', () => {
    expect(calculateOrderTotal([{ unitPrice: 12500, qty: 2 }, { unitPrice: 8000, qty: 1 }])).toBe(33000)
  })

  it('allows zero quantities but rejects negative and fractional input', () => {
    expect(calculateOrderTotal([{ unitPrice: 15000, qty: 0 }])).toBe(0)
    expect(() => calculateOrderTotal([{ unitPrice: 1000, qty: -1 }])).toThrow('Cantidad inválida')
    expect(() => calculateOrderTotal([{ unitPrice: 1000, qty: 1.5 }])).toThrow('Cantidad inválida')
  })

  it('evaluates a restricted arithmetic grammar without JavaScript execution', () => {
    expect(calculateExpression('price * qty + 500', { price: 1000, qty: 3 })).toBe(3500)
    expect(calculateExpression(' (price + 2) * qty ', { price: 3, qty: 2 })).toBe(10)
    expect(() => calculateExpression('process.exit()', {})).toThrow()
    expect(() => calculateExpression('1 2', {})).toThrow()
    expect(() => calculateExpression('price / 0', { price: 1 })).toThrow()
  })

  it('formats whole COP amounts without decimals', () => {
    expect(formatCOP(15000)).toBe('$ 15.000')
    expect(formatCOP(15000)).not.toContain('COP')
  })
})

describe('merchant catalog pricing', () => {
  it('calculates VAT on top of the entered price', () => {
    expect(calculateProductPricing(25000, 19, false)).toEqual({ priceWithoutVat: 25000, vatAmount: 4750, priceWithVat: 29750 })
  })

  it('splits a VAT-inclusive price with the same rounding as Android', () => {
    expect(calculateProductPricing(11900, 19, true)).toEqual({ priceWithoutVat: 10000, vatAmount: 1900, priceWithVat: 11900 })
  })

  it('rejects invalid VAT rates and prices', () => {
    expect(() => calculateProductPricing(-1, 19, false)).toThrow('Precio inválido')
    expect(() => calculateProductPricing(1000, 101, false)).toThrow('IVA inválido')
  })
})

describe('merchant adjustments', () => {
  it('shows product subtotals and the order adjustment separately in the merchant view', () => {
    expect(calculateMerchantBreakdown([{ id: 'bunuelos', name: 'Buñuelitos', unitPrice: 3000, qty: 1 }], {
      perProduct: { enabled: false, mode: 'FIXED', value: 0 },
      perOrder: { enabled: true, mode: 'FIXED', value: 500 },
    })).toEqual({
      items: [{ id: 'bunuelos', name: 'Buñuelitos', qty: 1, unitPrice: 3000, lineTotal: 3000 }],
      subtotal: 3000,
      orderAdjustment: 500,
      total: 3500,
    })
  })

  it('applies per-product adjustments to each displayed unit and keeps order adjustment consistent', () => {
    expect(calculateMerchantBreakdown([{ id: 'vaso', name: 'Vaso', unitPrice: 500, qty: 2 }], {
      perProduct: { enabled: true, mode: 'FIXED', value: 100 },
      perOrder: { enabled: true, mode: 'FIXED', value: 500 },
    })).toEqual({
      items: [{ id: 'vaso', name: 'Vaso', qty: 2, unitPrice: 600, lineTotal: 1200 }],
      subtotal: 1200,
      orderAdjustment: 500,
      total: 1700,
    })
  })

  it('applies a fixed per-product adjustment and percentage per-order adjustment', () => {
    expect(calculateMerchantTotal([{ unitPrice: 1000, qty: 2 }, { unitPrice: 500, qty: 1 }], {
      perProduct: { enabled: true, mode: 'FIXED', value: 100 },
      perOrder: { enabled: true, mode: 'PERCENT', value: 10 },
    })).toBe(3080)
  })

  it('leaves totals unchanged when both adjustments are disabled', () => {
    expect(calculateMerchantTotal([{ unitPrice: 11900, qty: 2 }], {
      perProduct: { enabled: false, mode: 'FIXED', value: 500 },
      perOrder: { enabled: false, mode: 'PERCENT', value: 10 },
    })).toBe(23800)
  })
})

describe('bank notification parsing', () => {
  it.each([
    ['$15.000', 15000],
    ['$15,000', 15000],
    ['15.000,00', 15000],
    ['15,000.00', 15000],
    ['1.250.000', 1250000],
    ['$ 800', 800],
  ])('normalizes COP amount %s', (raw, expected) => {
    expect(normalizeCopAmount(raw)).toBe(expected)
  })

  it('extracts a Nequi transfer amount and sender', () => {
    const parsed = parseNotification(
      '(?i)(?:te\\s+)?(?:lleg(?:aron|ó|o)|recibiste|recib[ií]).*?\\$?\\s*([0-9][0-9.,]*)\\s*(?:COP|pesos)?',
      '(?i)(?:de|enviado\\s+por|remitente)\\s*[:\\-]?\\s*([A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑa-záéíóúñ ]{2,60})',
      '¡Listo! Recibiste $15.000 de Maria Perez',
    )
    expect(parsed).toEqual({ amount: 15000, sender: 'Maria Perez' })
  })

  it('extracts a Daviplata transfer with decimal-formatted thousands', () => {
    const parsed = parseNotification(
      '(?i)(?:abono|recibiste|transferencia\\s+recibida).*?\\$?\\s*([0-9][0-9.,]*)\\s*(?:COP|pesos)?',
      '(?i)(?:de|remitente|origen)\\s*[:\\-]?\\s*([A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑa-záéíóúñ ]{2,60})',
      'Transferencia recibida por $ 23.500,00 de Juan Carlos Rojas',
    )
    expect(parsed).toEqual({ amount: 23500, sender: 'Juan Carlos Rojas' })
  })

  it('recognizes the Nequi "te llegaron" notification wording', () => {
    const parsed = parseNotification(
      '(?i)(?:te\\s+)?(?:lleg(?:aron|ó|o)|recibiste|recib[ií]).*?\\$?\\s*([0-9][0-9.,]*)\\s*(?:COP|pesos)?',
      '(?i)(?:de|enviado\\s+por|remitente)\\s*[:\\-]?\\s*([A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑa-záéíóúñ ]{2,60})',
      'Te llegaron hace un momento $8.500 de Familia Gómez',
    )
    expect(parsed).toEqual({ amount: 8500, sender: 'Familia Gómez' })
  })
})
