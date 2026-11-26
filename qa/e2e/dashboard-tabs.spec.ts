import { expect, test } from '@playwright/test'

test('dashboard tabs never expose horizontal or vertical scrollbars', async ({ page }) => {
  await page.goto('./')

  for (const width of [320, 360, 390, 466, 680, 681, 768, 1280]) {
    await page.setViewportSize({ width, height: 844 })
    const tabs = await page.evaluate(() => {
      const wrap = document.createElement('div')
      wrap.className = 'dashboard-wrap'
      wrap.innerHTML = `<nav class="dashboard-tabs" aria-label="Opciones de administrador">
        <button><svg aria-hidden="true" width="16" height="16"></svg>Resumen</button>
        <button><svg aria-hidden="true" width="16" height="16"></svg>Reglas Regex</button>
        <button><svg aria-hidden="true" width="16" height="16"></svg>Usuarios</button>
        <button><svg aria-hidden="true" width="16" height="16"></svg>Plataforma</button>
        <button><svg aria-hidden="true" width="16" height="16"></svg>Perfil</button>
        <button><svg aria-hidden="true" width="16" height="16"></svg>Acerca de</button>
      </nav>`
      document.body.append(wrap)
      const nav = wrap.querySelector('.dashboard-tabs') as HTMLElement
      const style = getComputedStyle(nav)
      const buttons = [...nav.querySelectorAll('button')] as HTMLElement[]
      const result = {
        width: nav.clientWidth,
        scrollWidth: nav.scrollWidth,
        height: nav.clientHeight,
        scrollHeight: nav.scrollHeight,
        display: style.display,
        overflowX: style.overflowX,
        overflowY: style.overflowY,
        buttonWidths: buttons.map((button) => ({ client: button.clientWidth, scroll: button.scrollWidth })),
      }
      wrap.remove()
      return result
    })

    expect(tabs.display, `tab layout at ${width}px`).toBe(width <= 680 ? 'grid' : 'flex')
    expect(tabs.overflowX, `horizontal overflow at ${width}px`).toBe('visible')
    expect(tabs.overflowY, `vertical overflow at ${width}px`).toBe('visible')
    expect(tabs.scrollWidth, `tab content width at ${width}px`).toBeLessThanOrEqual(tabs.width)
    // Account for the active tab's 1px underline, which can extend beyond the
    // nav's content box without creating a scroll container or visible bar.
    expect(tabs.scrollHeight, `tab content height at ${width}px`).toBeLessThanOrEqual(tabs.height + 1)
    for (const button of tabs.buttonWidths) {
      expect(button.scroll, `tab label width at ${width}px`).toBeLessThanOrEqual(button.client)
    }
  }
})
