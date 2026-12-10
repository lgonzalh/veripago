package com.lantonium.veripago.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VersionHelperTest {
    @Test
    fun `build labels progress through Greek Latin deities NATO stones cats and colors`() {
        assertEquals("alfa", VersionHelper.getBuildLabel(1))
        assertEquals("omega", VersionHelper.getBuildLabel(24))
        assertEquals("a", VersionHelper.getBuildLabel(25))
        assertEquals("z", VersionHelper.getBuildLabel(50))
        assertEquals("Zeus", VersionHelper.getBuildLabel(51))
        assertEquals("Aphrodite", VersionHelper.getBuildLabel(59))
        assertEquals("Hephaestus", VersionHelper.getBuildLabel(60))
        assertEquals("Hermes", VersionHelper.getBuildLabel(61))
        assertEquals("Dionysus", VersionHelper.getBuildLabel(62))
        assertEquals("Jupiter", VersionHelper.getBuildLabel(63))
        assertEquals("Neptune", VersionHelper.getBuildLabel(65))
        assertEquals("Ceres", VersionHelper.getBuildLabel(66))
        assertEquals("Mars", VersionHelper.getBuildLabel(68))
        assertEquals("Venus", VersionHelper.getBuildLabel(69))
        assertEquals("Vulcan", VersionHelper.getBuildLabel(70))
        assertEquals("Mercury", VersionHelper.getBuildLabel(71))
        assertEquals("Vesta", VersionHelper.getBuildLabel(72))
        assertEquals("Ver 1.0 build Bacchus", VersionHelper.getGreekVersionString())
        assertEquals("Janus", VersionHelper.getBuildLabel(74))
        assertEquals("Alpha", VersionHelper.getBuildLabel(75))
        assertEquals("Zulu", VersionHelper.getBuildLabel(100))
        assertEquals("Amber", VersionHelper.getBuildLabel(101))
        assertEquals("Granite", VersionHelper.getBuildLabel(107))
        assertEquals("Guepardo", VersionHelper.getBuildLabel(108))
        assertEquals("Puma", VersionHelper.getBuildLabel(113))
        assertEquals("Carmesí", VersionHelper.getBuildLabel(114))
        assertEquals("Ocre", VersionHelper.getBuildLabel(119))
        assertEquals("Zeus-2", VersionHelper.getBuildLabel(120))
    }
}
