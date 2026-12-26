// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 the WayOut project
package app.wayout

/**
 * Pure timing math for the cinematic splash screen, unit-tested:
 * a uniform 15 second ramp from 0% to 100% (the spec pins the
 * exact checkpoints 0/20/40/60/80/100 at 0/3/6/9/12/15 seconds,
 * which one linear ramp through them satisfies), the gentle
 * status-dot cycle, and the phase entrances of the layered
 * artwork. The splash is a showcase animation only: none of this
 * touches the connection state or the VPN roads.
 */
object SplashTimeline {
    /** Progress reaches 100% exactly here, milliseconds. */
    const val TOTAL_MS = 15_000L

    /** The finished state stands this long before the fade. */
    const val HOLD_MS = 1_400L

    /** The overlay fades out over this long before removal. */
    const val FADE_OUT_MS = 420L

    /** One status-dot step every 800ms, cycling 0..3. */
    const val DOT_STEP_MS = 800L

    /** Percent the bar and the counter show together. */
    fun progressPercent(elapsedMs: Long): Int {
        val clamped = elapsedMs.coerceIn(0L, TOTAL_MS)
        return ((clamped * 100L) / TOTAL_MS).toInt()
    }

    /** Smooth 0..1 fraction for the bar fill, same ramp. */
    fun progressFraction(elapsedMs: Long): Float =
        elapsedMs.coerceIn(0L, TOTAL_MS) / TOTAL_MS.toFloat()

    /** 0..3 trailing dots of the status line, cycling gently. */
    fun statusDots(elapsedMs: Long): Int =
        (elapsedMs.coerceAtLeast(0L) / DOT_STEP_MS % 4L).toInt()

    /**
     * 0..1 entrance ramp for one layer of the artwork, starting
     * at startMs and lasting durationMs; clamped, so layers stay
     * fully in place after their entrance and never flicker.
     */
    fun entranceFraction(elapsedMs: Long, startMs: Long, durationMs: Long): Float =
        ((elapsedMs - startMs).toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}
