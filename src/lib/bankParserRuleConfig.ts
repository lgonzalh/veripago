export const parserWalletChoices = {
  NEQUI: { walletName: 'Nequi', androidPackage: 'com.nequi.MobileApp' },
  DAVIPLATA: { walletName: 'DaviPlata', androidPackage: 'com.davivienda.daviplataapp' },
} as const

export type ParserWalletChoice = keyof typeof parserWalletChoices | 'CUSTOM'

/** Validate the common pattern contract used by the Web editor and Android parser. */
export function validateParserRulePatterns(amountPattern: string, senderPattern: string) {
  const validateCaptureGroup = (pattern: string, label: string, required: boolean) => {
    if (!pattern.trim()) {
      if (required) throw new Error(`Escribe la expresión para ${label}.`)
      return
    }
    if (pattern.length > 512) throw new Error(`La expresión para ${label} supera 512 caracteres.`)
    const source = pattern.startsWith('(?i)') ? pattern.slice(4) : pattern
    new RegExp(source, pattern.startsWith('(?i)') ? 'i' : '')
    let captures = 0
    let escaped = false
    let inCharacterClass = false
    for (let index = 0; index < source.length; index += 1) {
      const char = source[index]
      if (escaped) { escaped = false; continue }
      if (char === '\\') { escaped = true; continue }
      if (char === '[') { inCharacterClass = true; continue }
      if (char === ']' && inCharacterClass) { inCharacterClass = false; continue }
      if (char !== '(' || inCharacterClass) continue
      if (source[index + 1] !== '?') captures += 1
      else if (source[index + 2] === '<' && source[index + 3] !== '=' && source[index + 3] !== '!') captures += 1
    }
    if (captures < 1) throw new Error(`La expresión para ${label} debe encerrar el dato en un grupo (…).`)
  }
  validateCaptureGroup(amountPattern, 'monto', true)
  validateCaptureGroup(senderPattern, 'remitente', false)
}
