import { describe, expect, it } from 'vitest'
import { getBuildLabel, mobileVersionName, webBuildLabel } from './version'

describe('shared app version', () => {
  it('uses the same release number and display label as Android', () => {
    expect(mobileVersionName).toBe('1.0.0-alpha.73')
    expect(webBuildLabel).toBe('Ver 1.0 build Bacchus')
  })

  it('continues from Greek and Latin labels through deities, NATO, minerals, cats and colors', () => {
    expect(getBuildLabel(24)).toBe('omega')
    expect(getBuildLabel(25)).toBe('a')
    expect(getBuildLabel(50)).toBe('z')
    expect(getBuildLabel(51)).toBe('Zeus')
    expect(getBuildLabel(66)).toBe('Ceres')
    expect(getBuildLabel(68)).toBe('Mars')
    expect(getBuildLabel(69)).toBe('Venus')
    expect(getBuildLabel(70)).toBe('Vulcan')
    expect(getBuildLabel(74)).toBe('Janus')
    expect(getBuildLabel(75)).toBe('Alpha')
    expect(getBuildLabel(100)).toBe('Zulu')
    expect(getBuildLabel(101)).toBe('Amber')
    expect(getBuildLabel(107)).toBe('Granite')
    expect(getBuildLabel(108)).toBe('Guepardo')
    expect(getBuildLabel(113)).toBe('Puma')
    expect(getBuildLabel(114)).toBe('Carmesí')
    expect(getBuildLabel(119)).toBe('Ocre')
    expect(getBuildLabel(120)).toBe('Zeus-2')
  })
})
