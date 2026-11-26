import { expect, test } from '@playwright/test'

test('role avatar badge stays visible, thick, and attached to the avatar', async ({ page }) => {
  await page.goto('./')

  const result = await page.evaluate(() => {
    const roles = ['administrator', 'merchant'] as const
    return roles.map((role) => {
      const link = document.createElement('a')
      link.className = 'avatar-link'
      link.style.position = 'fixed'
      link.style.left = role === 'administrator' ? '20px' : '80px'
      link.style.top = '20px'
      link.innerHTML = `<span class="avatar-picture avatar-picture--${role}"><img alt=""><span class="avatar-role-indicator"></span></span>`
      link.querySelector('img')!.src = (document.querySelector('.brand-lockup img') as HTMLImageElement).src
      document.body.append(link)
      const avatar = link.querySelector('.avatar-picture')!

      const image = avatar.querySelector('img')!
      const indicator = avatar.querySelector('.avatar-role-indicator')!
      const avatarRect = avatar.getBoundingClientRect()
      const indicatorRect = indicator.getBoundingClientRect()
      const result = {
        role,
        color: getComputedStyle(avatar).getPropertyValue('--badge-color').trim(),
        ring: getComputedStyle(avatar).boxShadow,
        indicatorColor: getComputedStyle(indicator).backgroundColor,
        indicatorBorder: getComputedStyle(indicator).borderTopWidth,
        indicatorPosition: getComputedStyle(indicator).position,
        visible: indicatorRect.width > 0 && indicatorRect.height > 0,
        overlapsAvatar: indicatorRect.right >= avatarRect.right && indicatorRect.bottom >= avatarRect.bottom,
        avatarWidth: avatarRect.width,
        imageLoaded: (image as HTMLImageElement).naturalWidth > 0,
      }
      link.remove()
      return result
    })
  })

  expect(result).toHaveLength(2)
  expect(result[0]).toMatchObject({ role: 'administrator', color: '#2c69dc', indicatorColor: 'rgb(44, 105, 220)', indicatorPosition: 'absolute', visible: true, overlapsAvatar: true, avatarWidth: 31, imageLoaded: true })
  expect(result[1]).toMatchObject({ role: 'merchant', color: '#1fb879', indicatorColor: 'rgb(31, 184, 121)', indicatorPosition: 'absolute', visible: true, overlapsAvatar: true, avatarWidth: 31, imageLoaded: true })
  for (const badge of result) {
    expect(badge.ring).toContain('3px')
    expect(badge.ring).toContain('inset')
    expect(badge.indicatorBorder).toBe('2px')
  }
})
