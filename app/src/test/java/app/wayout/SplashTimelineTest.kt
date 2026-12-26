// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 the WayOut project
package app.wayout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The splash showcase timing, pinned: exactly 15 seconds of uniform
 * progress with the spec's checkpoints, the gentle dot cycle, and
 * clamped phase entrances. The splash never touches the VPN state;
 * these tests keep it that way by holding the shape of the numbers
 * the artwork shows.
 */
class SplashTimelineTest {

    @Test
    fun progressIsExactlyFifteenSecondsUniform() {
        assertEquals(15_000L, SplashTimeline.TOTAL_MS)
        assertEquals(0, SplashTimeline.progressPercent(0L))
        assertEquals(19, SplashTimeline.progressPercent(2_999L))
        assertEquals(20, SplashTimeline.progressPercent(3_000L))
        assertEquals(40, SplashTimeline.progressPercent(6_000L))
        assertEquals(59, SplashTimeline.progressPercent(8_999L))
        assertEquals(60, SplashTimeline.progressPercent(9_000L))
        assertEquals(80, SplashTimeline.progressPercent(12_000L))
        assertEquals(99, SplashTimeline.progressPercent(14_999L))
        assertEquals(100, SplashTimeline.progressPercent(15_000L))
        assertEquals(100, SplashTimeline.progressPercent(19_999L))
    }

    @Test
    fun fractionRidesTheSameRamp() {
        assertEquals(0f, SplashTimeline.progressFraction(0L), 0f)
        assertEquals(0.5f, SplashTimeline.progressFraction(7_500L), 0.0001f)
        assertEquals(1f, SplashTimeline.progressFraction(15_000L), 0f)
        assertEquals(1f, SplashTimeline.progressFraction(30_000L), 0f)
    }

    @Test
    fun dotsCycleGentlyEveryEighthSecond() {
        assertEquals(0, SplashTimeline.statusDots(0L))
        assertEquals(0, SplashTimeline.statusDots(799L))
        assertEquals(1, SplashTimeline.statusDots(800L))
        assertEquals(2, SplashTimeline.statusDots(1_600L))
        assertEquals(3, SplashTimeline.statusDots(2_400L))
        assertEquals(0, SplashTimeline.statusDots(3_200L))
        assertEquals(0, SplashTimeline.statusDots(-1L))
    }

    @Test
    fun entrancesAreClampedBothWays() {
        assertEquals(0f, SplashTimeline.entranceFraction(0L, 2_800L, 1_400L), 0f)
        assertEquals(0f, SplashTimeline.entranceFraction(2_799L, 2_800L, 1_400L), 0f)
        assertEquals(0.5f, SplashTimeline.entranceFraction(3_500L, 2_800L, 1_400L), 0.01f)
        assertEquals(1f, SplashTimeline.entranceFraction(4_200L, 2_800L, 1_400L), 0f)
        assertEquals(1f, SplashTimeline.entranceFraction(90_000L, 2_800L, 1_400L), 0f)
        assertTrue(SplashTimeline.HOLD_MS in 1_000L..2_000L)
        assertTrue(SplashTimeline.FADE_OUT_MS in 300L..600L)
    }
}
