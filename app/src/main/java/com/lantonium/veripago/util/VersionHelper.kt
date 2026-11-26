package com.lantonium.veripago.util

import com.lantonium.veripago.BuildConfig

object VersionHelper {
    private val buildLabels = BuildConfig.BUILD_LABELS.split('|')

    fun getGreekVersionString(): String {
        return "Ver ${BuildConfig.DISPLAY_VERSION} build ${getBuildLabel(BuildConfig.VERSION_CODE)}"
    }

    internal fun getBuildLabel(versionCode: Int): String {
        val buildIndex = (versionCode.coerceAtLeast(1) - 1)
        return if (buildIndex < buildLabels.size) {
            buildLabels[buildIndex]
        } else {
            val labelsAfterCycleStart = buildLabels.drop(BuildConfig.BUILD_LABEL_CYCLE_START_INDEX)
            val cycleOffset = buildIndex - BuildConfig.BUILD_LABEL_CYCLE_START_INDEX
            val god = labelsAfterCycleStart[cycleOffset.mod(labelsAfterCycleStart.size)]
            val cycle = cycleOffset / labelsAfterCycleStart.size + 1
            if (cycle == 1) god else "$god-$cycle"
        }
    }
}
