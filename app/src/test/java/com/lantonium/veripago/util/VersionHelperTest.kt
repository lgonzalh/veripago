package com.lantonium.veripago.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VersionHelperTest {
    @Test
    fun `build labels progress through Greek then Latin alphabets before deities`() {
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
        assertEquals("Ver 1.0 build Vesta", VersionHelper.getGreekVersionString())
        assertEquals("Janus", VersionHelper.getBuildLabel(74))
        assertEquals("Zeus-2", VersionHelper.getBuildLabel(75))
    }
}
