export function getDeliveredItemProgress(itemCount: number, deliveredIndexes: readonly number[] = []) {
  const validIndexes = new Set(deliveredIndexes.filter((index) => Number.isInteger(index) && index >= 0 && index < itemCount))
  return {
    deliveredCount: validIndexes.size,
    itemCount,
    allDelivered: itemCount > 0 && validIndexes.size === itemCount,
  }
}
