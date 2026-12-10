import { describe, expect, it } from 'vitest'
import hostingConfig from '../../firebase.json'

type Header = { key: string; value: string }
type HeaderRule = { source: string; headers: Header[] }

const hosting = hostingConfig as { hosting: { headers: HeaderRule[] } }

describe('Firebase Hosting cache policy', () => {
  it('keeps SPA navigation fresh while allowing immutable hashed assets', () => {
    const rules = hosting.hosting.headers
    const spaIndex = rules.findIndex((rule) => rule.source === '/VeriPago/**')
    const assetsIndex = rules.findIndex((rule) => rule.source === '/VeriPago/assets/**')
    expect(spaIndex).toBeGreaterThanOrEqual(0)
    expect(assetsIndex).toBeGreaterThan(spaIndex)
    expect(rules[spaIndex]!.headers).toContainEqual({
      key: 'Cache-Control',
      value: 'no-cache, no-store, must-revalidate',
    })
    expect(rules[assetsIndex]!.headers).toContainEqual({
      key: 'Cache-Control',
      value: 'public, max-age=31536000, immutable',
    })
  })
})
