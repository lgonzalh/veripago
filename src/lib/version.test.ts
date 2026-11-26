import { describe, expect, it } from 'vitest'
import { getBuildLabel, mobileVersionName, webBuildLabel } from './version'

describe('shared app version', () => {
  it('uses the same release number and display label as Android', () => {
  expect(mobileVersionName).toBe('1.0.0-alpha.68')
  expect(webBuildLabel).toBe('Ver 1.0 build Mars')
  })

  it('continues from Greek to Latin labels and then deity names', () => {
    expect(getBuildLabel(24)).toBe('omega')
    expect(getBuildLabel(25)).toBe('a')
    expect(getBuildLabel(50)).toBe('z')
    expect(getBuildLabel(51)).toBe('Zeus')
    expect(getBuildLabel(66)).toBe('Ceres')
  expect(getBuildLabel(68)).toBe('Mars')
    expect(getBuildLabel(75)).toBe('Zeus-2')
  })
})
