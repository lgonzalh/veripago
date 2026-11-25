import { describe, expect, it } from 'vitest'
import { parserWalletChoices, validateParserRulePatterns } from './bankParserRuleConfig'

describe('bank parser rule configuration', () => {
  it('uses the Android package identifiers shared by both clients', () => {
    expect(parserWalletChoices.NEQUI.androidPackage).toBe('com.nequi.MobileApp')
    expect(parserWalletChoices.DAVIPLATA.androidPackage).toBe('com.davivienda.daviplataapp')
  })

  it('accepts Android compatible patterns with captured values', () => {
    expect(() => validateParserRulePatterns('(?i)(?:recibiste)\\s*([0-9.,]+)', '')).not.toThrow()
    expect(() => validateParserRulePatterns('([0-9.,]+)', '(?i)de\\s+([A-Z ]+)')).not.toThrow()
  })

  it('rejects malformed, missing, uncaptured, and oversized patterns', () => {
    expect(() => validateParserRulePatterns('', '')).toThrow('Escribe la expresión para monto')
    expect(() => validateParserRulePatterns('[0-9]+', '')).toThrow('grupo')
    expect(() => validateParserRulePatterns('([0-9]+)', 'de\\s+Ana')).toThrow('grupo')
    expect(() => validateParserRulePatterns('([', '')).toThrow()
    expect(() => validateParserRulePatterns('('.repeat(513), '')).toThrow('512')
  })
})
