import appVersion from '../../app-version.json'

const buildLabels = appVersion.buildLabels
const buildLabelCycleStartIndex = appVersion.buildLabelCycleStartIndex

export const mobileVersionName = `${appVersion.displayVersion}.0-alpha.${appVersion.buildNumber}`

export function getBuildLabel(buildNumber: number): string {
  const buildIndex = Math.max(1, Math.trunc(buildNumber)) - 1
  if (buildIndex < buildLabels.length) return buildLabels[buildIndex]

  const labelsAfterCycleStart = buildLabels.slice(buildLabelCycleStartIndex)
  const cycleOffset = buildIndex - buildLabelCycleStartIndex
  const label = labelsAfterCycleStart[cycleOffset % labelsAfterCycleStart.length]
  const cycle = Math.floor(cycleOffset / labelsAfterCycleStart.length) + 1
  return cycle === 1 ? label : `${label}-${cycle}`
}

export const webBuildLabel = `Ver ${appVersion.displayVersion} build ${getBuildLabel(appVersion.buildNumber)}`
