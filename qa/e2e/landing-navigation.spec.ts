import { expect, test } from '@playwright/test'

async function expectSectionNavigation(
  page: Parameters<typeof test>[0]['page'],
  linkName: string,
  sectionId: string,
) {
  await page.evaluate(() => window.scrollTo(0, 0))
  await page.getByRole('link', { name: linkName }).click()
  await expect.poll(() => page.evaluate(() => window.scrollY)).toBeGreaterThan(0)
  await expect.poll(() => page.evaluate(() => window.location.hash)).toBe(`#${sectionId}`)
  const position = await page.evaluate((id) => {
    const header = document.querySelector('.topbar')?.getBoundingClientRect()
    const target = document.getElementById(id)?.getBoundingClientRect()
    return {
      headerBottom: header?.bottom ?? 0,
      targetTop: target?.top ?? -1,
      targetBottom: target?.bottom ?? -1,
    }
  }, sectionId)
  expect(position.targetTop).toBeGreaterThanOrEqual(position.headerBottom)
  expect(position.targetBottom).toBeGreaterThan(position.targetTop)
}

test('landing navigation scrolls to each desktop section', async ({ page }) => {
  await page.goto('./')
  await expectSectionNavigation(page, 'Cómo funciona', 'como-funciona')
  await page.evaluate(() => window.scrollTo(0, 0))
  await expectSectionNavigation(page, 'Beneficios', 'beneficios')
})

test('landing navigation works from the mobile menu and another route', async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 })
  await page.goto('./')
  await page.getByRole('button', { name: 'Abrir menú' }).click()
  await page.getByRole('link', { name: 'Cómo funciona' }).click()
  await expect.poll(() => page.evaluate(() => window.location.hash)).toBe('#como-funciona')

  await page.evaluate(() => window.scrollTo(0, 0))
  await page.goto('acerca-de')
  await page.getByRole('button', { name: 'Abrir menú' }).click()
  await page.getByRole('link', { name: 'Beneficios' }).click()
  await expect.poll(() => page.evaluate(() => window.location.pathname)).toBe('/VeriPago/')
  await expect.poll(() => page.evaluate(() => window.location.hash)).toBe('#beneficios')
  await expect.poll(() => page.evaluate(() => window.scrollY)).toBeGreaterThan(0)
})
