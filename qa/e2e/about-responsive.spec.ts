import { expect, test } from '@playwright/test'

test('About page uses a real desktop composition and compact mobile layout', async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 })
  await page.goto('acerca-de')

  await expect(page.getByRole('heading', { name: 'Sobre VeriPago' })).toBeVisible()

  const desktop = await page.locator('.about-page').evaluate((about) => {
    const creator = about.querySelector('.about-creator')?.getBoundingClientRect()
    const copy = about.querySelector('.about-copy')?.getBoundingClientRect()
    const heading = about.querySelector('.about-copy h3')
    const paragraph = about.querySelector('.about-copy p')
    return {
      width: about.getBoundingClientRect().width,
      creatorWidth: creator?.width ?? 0,
      creatorTop: creator?.top ?? 0,
      copyLeft: copy?.left ?? 0,
      copyTop: copy?.top ?? 0,
      headingSize: heading ? Number.parseFloat(getComputedStyle(heading).fontSize) : 0,
      paragraphSize: paragraph ? Number.parseFloat(getComputedStyle(paragraph).fontSize) : 0,
      overflow: document.documentElement.scrollWidth > window.innerWidth,
    }
  })

  expect(desktop.width).toBeGreaterThan(1000)
  expect(desktop.creatorWidth).toBeGreaterThan(250)
  expect(desktop.copyLeft).toBeGreaterThan(desktop.creatorWidth)
  expect(Math.abs(desktop.copyTop - desktop.creatorTop)).toBeLessThan(4)
  expect(desktop.headingSize).toBeGreaterThanOrEqual(20)
  expect(desktop.paragraphSize).toBeGreaterThanOrEqual(13)
  expect(desktop.overflow).toBe(false)

  for (const width of [1280, 1024, 768]) {
    await page.setViewportSize({ width, height: 900 })
    await page.reload()
    const intermediate = await page.locator('.about-page').evaluate((about) => {
      const creator = about.querySelector('.about-creator')?.getBoundingClientRect()
      const copy = about.querySelector('.about-copy')?.getBoundingClientRect()
      return {
        width: about.getBoundingClientRect().width,
        creatorWidth: creator?.width ?? 0,
        copyLeft: copy?.left ?? 0,
        overflow: document.documentElement.scrollWidth > window.innerWidth,
      }
    })
    expect(intermediate.width, `About width at ${width}px`).toBeGreaterThan(680)
    expect(intermediate.copyLeft, `two-column layout at ${width}px`).toBeGreaterThan(intermediate.creatorWidth)
    expect(intermediate.overflow, `horizontal overflow at ${width}px`).toBe(false)
  }

  await page.setViewportSize({ width: 390, height: 844 })
  await page.reload()
  const mobile = await page.locator('.about-page').evaluate((about) => {
    const creator = about.querySelector('.about-creator')?.getBoundingClientRect()
    const copy = about.querySelector('.about-copy')?.getBoundingClientRect()
    return {
      width: about.getBoundingClientRect().width,
      creatorLeft: creator?.left ?? 0,
      creatorBottom: creator?.bottom ?? 0,
      copyTop: copy?.top ?? 0,
      overflow: document.documentElement.scrollWidth > window.innerWidth,
    }
  })

  expect(mobile.width).toBeLessThanOrEqual(358)
  expect(mobile.creatorLeft).toBeGreaterThan(0)
  expect(mobile.copyTop).toBeGreaterThanOrEqual(mobile.creatorBottom)
  expect(mobile.overflow).toBe(false)
})
