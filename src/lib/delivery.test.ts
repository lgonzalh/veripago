import { describe, expect, it } from 'vitest'
import { getDeliveredItemProgress } from './delivery'

describe('order delivery progress', () => {
  it('requires every item index before allowing order completion', () => {
    expect(getDeliveredItemProgress(3, [0, 1])).toEqual({ deliveredCount: 2, itemCount: 3, allDelivered: false })
    expect(getDeliveredItemProgress(3, [0, 1, 2]).allDelivered).toBe(true)
  })

  it('ignores duplicate and out-of-range indexes and keeps empty orders incomplete', () => {
    expect(getDeliveredItemProgress(2, [0, 0, 2, -1])).toEqual({ deliveredCount: 1, itemCount: 2, allDelivered: false })
    expect(getDeliveredItemProgress(0, []).allDelivered).toBe(false)
  })
})
