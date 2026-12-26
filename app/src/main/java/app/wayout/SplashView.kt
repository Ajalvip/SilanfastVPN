// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 the WayOut project
package app.wayout

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.os.SystemClock
import android.view.View

/**
 * The cinematic SilanVPN splash screen, drawn entirely with Canvas:
 * a deep navy field with slow light halos, drifting particles and
 * thin rays, the shield logo fading and scaling in over a pulsing
 * glow, tilted neon orbit rings spinning around it with a travelling
 * light dot, the SilanVPN wordmark with its tagline, the four
 * feature glyphs, and the showcase progress bar that runs exactly
 * 15 seconds (SplashTimeline) with the "Preparing SilanVPN..."
 * status line beneath. Nothing here reads or touches the VPN state:
 * the bar is a pure animation, and the caller removes the whole
 * view when SplashTimeline finishes.
 *
 * Every resource loads defensively: a missing font falls back to
 * the platform sans and a missing logo just skips the artwork, so
 * the splash can never crash the app; the caller also wraps this
 * view behind a runCatching with a plain fallback. All positions
 * derive from the view's own size, so the scene scales to any
 * screen.
 */
class SplashView(context: Context) : View(context) {

    private var startedAt = 0L
    private var finished = false
    private var finishNotified = false
    private var sized = false

    /** Fired once after the ramp, the hold and the fade-out. */
    var onFinish: (() -> Unit)? = null

    // Palette, from the reference artwork.
    private val bgBase = Color.parseColor("#080D19")
    private val bgDeep = Color.parseColor("#04070F")
    private val blue = Color.parseColor("#2E7BFF")
    private val blueDeep = Color.parseColor("#1E6FFF")
    private val cyan = Color.parseColor("#45E0FF")
    private val ice = Color.parseColor("#F2F8FF")
    private val taglineBlue = Color.parseColor("#7FD2FF")

    private lateinit var bgPaint: Paint
    private lateinit var haloPaint: Paint
    private lateinit var tealPaint: Paint
    private lateinit var bottomGlowPaint: Paint
    private lateinit var barFillPaint: Paint
    private lateinit var barTrackPaint: Paint
    private lateinit var vpnPaint: Paint

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        letterSpacing = 0.14f
    }
    private val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = cyan
    }
    private val glyphLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2f
        color = taglineBlue
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2f
        color = Color.parseColor("#3A6FD8")
    }

    private var logo: Bitmap? = null
    private var logoGlow: Bitmap? = null
    private var outfitBold: Typeface? = null
    private var outfitSemiBold: Typeface? = null
    private var outfitRegular: Typeface? = null

    // Precomputed scene particles: tiny drifting motes.
    private class Mote(val fx: Float, val fy: Float, val r: Float,
                       val rise: Float, val phase: Float, val cyanish: Boolean)

    private var motes: List<Mote> = emptyList()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startedAt = SystemClock.elapsedRealtime()
        contentDescription = "SilanVPN"
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // Removal is the end of the road: drop the callback so the
        // detached view never pins the activity.
        onFinish = null
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        sized = true
        val fw = w.toFloat()
        val fh = h.toFloat()
        bgPaint = Paint().apply {
            shader = RadialGradient(
                fw / 2f, fh * 0.34f, fw * 0.95f,
                intArrayOf(bgBase, bgDeep), floatArrayOf(0.55f, 1f),
                android.graphics.Shader.TileMode.CLAMP,
            )
        }
        haloPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        tealPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        bottomGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        barFillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        barTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        vpnPaint = Paint(textPaint)

        // Fonts, each with a platform fallback: a missing resource
        // degrades the lettering, never the app. minSdk 29, so
        // resources.getFont is the plain road.
        val res = context.resources
        outfitBold = runCatching {
            res.getFont(R.font.outfit_bold)
        }.getOrNull() ?: Typeface.create("sans-serif", Typeface.BOLD)
        outfitSemiBold = runCatching {
            res.getFont(R.font.outfit_semibold)
        }.getOrNull() ?: Typeface.create("sans-serif", Typeface.BOLD)
        outfitRegular = runCatching {
            res.getFont(R.font.vazir_regular)
        }.getOrNull() ?: Typeface.SANS_SERIF

        logo = runCatching {
            BitmapFactory.decodeResource(res, R.drawable.splash_logo)
        }.getOrNull()
        logo?.let { bmp ->
            // Cheap neon silhouette: the logo tinted cyan, drawn
            // slightly larger beneath the artwork each frame.
            val glow = Bitmap.createBitmap(bmp.width, bmp.height,
                Bitmap.Config.ARGB_8888)
            val c = Canvas(glow)
            c.drawBitmap(bmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = PorterDuffColorFilter(cyan, PorterDuff.Mode.SRC_IN)
            })
            logoGlow = glow
        }

        motes = List(64) { i ->
            Mote(
                fx = java.util.Random(i * 7919L).nextFloat(),
                fy = java.util.Random(i * 104729L).nextFloat(),
                r = 0.9f + java.util.Random(i * 31L).nextFloat() * 1.8f,
                rise = 0.010f + java.util.Random(i * 101L).nextFloat() * 0.022f,
                phase = java.util.Random(i * 7L).nextFloat() * 6.28f,
                cyanish = i % 3 == 0,
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!sized) return
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val now = SystemClock.elapsedRealtime()
        val elapsed = now - startedAt
        val t = elapsed / 1000f

        // Overall fade-out at the very end, then removal.
        val overBy = elapsed - SplashTimeline.TOTAL_MS -
            SplashTimeline.HOLD_MS
        val overlayAlpha = if (overBy > 0) {
            1f - SplashTimeline.entranceFraction(
                overBy, 0L, SplashTimeline.FADE_OUT_MS,
            )
        } else {
            1f
        }
        if (overlayAlpha <= 0f) {
            if (!finishNotified) {
                finishNotified = true
                finished = true
                onFinish?.invoke()
            }
            return
        }
        if (!finishNotified) postInvalidateOnAnimation()

        canvas.drawPaint(bgPaint)
        val save = canvas.saveLayerAlpha(0f, 0f, w, h,
            (overlayAlpha * 255).toInt().coerceIn(0, 255))

        drawHalos(canvas, w, h, cx, t)
        drawRays(canvas, w, h, cx, t)
        drawMotes(canvas, w, h, t)
        drawBottomHorizon(canvas, w, h, t)

        val logoCenterY = h * 0.34f
        drawLogo(canvas, w, cx, logoCenterY, elapsed, t)

        drawTitle(canvas, w, h, cx, elapsed)
        drawTagline(canvas, w, h, cx, elapsed)
        drawFeatures(canvas, w, h, elapsed)

        drawProgress(canvas, w, h, elapsed)
        drawStatus(canvas, w, h, cx, elapsed)

        canvas.restoreToCount(save)
    }

    // --- background layers ------------------------------------------------

    private fun drawHalos(canvas: Canvas, w: Float, h: Float, cx: Float, t: Float) {
        // Electric blue behind the logo, breathing slowly.
        val logoCenterY = h * 0.34f
        val pulse = 0.55f + 0.45f * sin01(t * 0.55f)
        haloPaint.shader = RadialGradient(
            cx, logoCenterY, w * 0.46f,
            intArrayOf(withAlpha(blueDeep, (150 * pulse).toInt()),
                withAlpha(blue, (52 * pulse).toInt()),
                Color.TRANSPARENT),
            floatArrayOf(0f, 0.42f, 1f),
            android.graphics.Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, haloPaint)
        // Teal wave drifting sideways at its own slow pace.
        val drift = (t * 0.05f) % 1f
        tealPaint.shader = RadialGradient(
            w * (0.25f + 0.5f * drift), h * 0.62f, w * 0.55f,
            intArrayOf(withAlpha(cyan, 42), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            android.graphics.Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, h * 0.3f, w, h, tealPaint)
    }

    private fun drawRays(canvas: Canvas, w: Float, h: Float, cx: Float, t: Float) {
        // Three very faint beams sweeping behind the logo.
        val logoCenterY = h * 0.34f
        rayPaint.shader = LinearGradient(
            cx, logoCenterY, cx, 0f,
            withAlpha(Color.WHITE, 26), Color.TRANSPARENT,
            android.graphics.Shader.TileMode.CLAMP,
        )
        repeat(3) { i ->
            val angle = -90f + (i - 1) * 26f + sin01(t * 0.18f + i) * 9f
            canvas.save()
            canvas.rotate(angle, cx, logoCenterY)
            canvas.drawRect(cx - w * 0.035f, 0f, cx + w * 0.035f,
                logoCenterY, rayPaint)
            canvas.restore()
        }
    }

    private fun drawMotes(canvas: Canvas, w: Float, h: Float, t: Float) {
        for (mote in motes) {
            val y = ((mote.fy - t * mote.rise) % 1f + 1f) % 1f
            val twinkle = 0.35f + 0.65f * sin01(t * 1.4f + mote.phase)
            dotPaint.color = withAlpha(
                if (mote.cyanish) cyan else Color.WHITE,
                (110 * twinkle).toInt(),
            )
            canvas.drawCircle(
                mote.fx * w, y * h, mote.r * densityScale(), dotPaint,
            )
        }
    }

    private fun drawBottomHorizon(canvas: Canvas, w: Float, h: Float, t: Float) {
        // The Earth-limb glow of the reference: a huge dark circle
        // whose rim catches light, breathing gently.
        val rimY = h * 1.12f
        val radius = w * 1.35f
        bottomGlowPaint.shader = RadialGradient(
            w / 2f, rimY, radius,
            intArrayOf(Color.parseColor("#030610"),
                withAlpha(blue, (46 + 18 * sin01(t * 0.5f)).toInt()),
                Color.TRANSPARENT),
            floatArrayOf(0.86f, 0.985f, 1f),
            android.graphics.Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, h * 0.62f, w, h, bottomGlowPaint)
    }

    // --- logo -------------------------------------------------------------

    private fun drawLogo(canvas: Canvas, w: Float, cx: Float, cy: Float,
                         elapsed: Long, t: Float) {
        val bmp = logo ?: return
        val enter = SplashTimeline.entranceFraction(elapsed, 0L, 1_100L)
        if (enter <= 0f) return
        val eased = easeOut(enter)
        val breathe = 1f + 0.015f * sin01((t - 6f).coerceAtLeast(0f) * 0.9f)
        val scale = (0.85f + 0.15f * eased) * breathe *
            (w * 0.40f / bmp.width.toFloat())
        val alpha = (255 * eased).toInt()

        // Halo silhouette glow beneath, breathing with the halo.
        logoGlow?.let { glow ->
            val gAlpha = (70 + 45 * sin01(t * 0.55f)).toInt()
            val gs = scale * 1.14f
            glowPaint.alpha = (gAlpha * eased).toInt().coerceIn(0, 255)
            canvas.drawBitmap(
                glow, null,
                RectF(cx - glow.width / 2f * gs, cy - glow.height / 2f * gs,
                    cx + glow.width / 2f * gs, cy + glow.height / 2f * gs),
                glowPaint,
            )
        }

        drawOrbits(canvas, cx, cy, w, t, eased)

        val lw = bmp.width * scale
        val lh = bmp.height * scale
        // Metallic shine sweeping across the shield every few seconds.
        val shineT = ((t - 3.2f) % 4.5f) / 4.5f
        val save = if (shineT in 0f..1f) {
            canvas.saveLayerAlpha(cx - lw / 2f, cy - lh / 2f,
                cx + lw / 2f, cy + lh / 2f, 255)
            true
        } else {
            false
        }
        glowPaint.alpha = alpha
        canvas.drawBitmap(bmp, null,
            RectF(cx - lw / 2f, cy - lh / 2f, cx + lw / 2f, cy + lh / 2f),
            glowPaint)
        if (save) {
            val sweepX = cx - lw / 2f + (lw * 1.6f) * shineT - lw * 0.3f
            val shine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    sweepX - lw * 0.22f, cy - lh / 2f,
                    sweepX + lw * 0.22f, cy + lh / 2f,
                    withAlpha(Color.WHITE, 0), withAlpha(Color.WHITE, 90),
                    android.graphics.Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(cx - lw / 2f, cy - lh / 2f,
                cx + lw / 2f, cy + lh / 2f, shine)
            canvas.restore()
        }
    }

    private fun drawOrbits(canvas: Canvas, cx: Float, cy: Float, w: Float,
                           t: Float, eased: Float) {
        // Two tilted neon ellipses spinning slowly, each carrying a
        // travelling light dot; the logo's own ring stays untouched.
        val tilt = -14f
        val pairs = listOf(
            Triple(w * 0.30f, w * 0.105f, 16f),
            Triple(w * 0.34f, w * 0.120f, -11f),
        )
        pairs.forEachIndexed { i, (rx, ry, speed) ->
            val spin = t * speed
            ringPaint.strokeWidth = (1.6f + i) * densityScale()
            val colors = intArrayOf(
                withAlpha(cyan, 0), withAlpha(cyan, 150),
                withAlpha(blue, 190), withAlpha(cyan, 40),
                withAlpha(cyan, 0),
            )
            val sweep = SweepGradient(cx, cy, colors, null)
            val m = android.graphics.Matrix()
            m.postRotate(spin, cx, cy)
            sweep.setLocalMatrix(m)
            ringPaint.shader = sweep
            ringPaint.alpha = (190 * eased).toInt()
            val path = Path()
            path.addOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW)
            canvas.save()
            canvas.rotate(tilt, cx, cy)
            canvas.drawPath(path, ringPaint)
            // The travelling dot, elliptical parametric position.
            val ang = Math.toRadians(spin * 2.2 + i * 120.0)
            val dx = (rx * Math.cos(ang)).toFloat()
            val dy = (ry * Math.sin(ang)).toFloat()
            dotPaint.color = withAlpha(Color.WHITE, (230 * eased).toInt())
            canvas.drawCircle(cx + dx, cy + dy, 2.6f * densityScale(), dotPaint)
            dotPaint.color = withAlpha(cyan, (90 * eased).toInt())
            canvas.drawCircle(cx + dx, cy + dy, 6.5f * densityScale(), dotPaint)
            canvas.restore()
        }
    }

    // --- lettering --------------------------------------------------------

    private fun drawTitle(canvas: Canvas, w: Float, h: Float, cx: Float,
                          elapsed: Long) {
        val enter = SplashTimeline.entranceFraction(elapsed, 2_800L, 1_400L)
        if (enter <= 0f) return
        val eased = easeOut(enter)
        textPaint.typeface = outfitBold
        textPaint.textSkewX = -0.06f
        textPaint.textSize = 21f * densityScale() * 1.9f
        val titleY = h * 0.60f
        val silan = "Silan"
        val vpn = "VPN"
        val silanW = textPaint.measureText(silan)
        val vpnW = textPaint.measureText(vpn)
        val startX = cx - (silanW + vpnW) / 2f
        val rise = (1f - eased) * 14f * densityScale()

        textPaint.alpha = (255 * eased).toInt()
        textPaint.color = ice
        canvas.drawText(silan, startX, titleY + rise, textPaint)
        vpnPaint.set(textPaint)
        vpnPaint.shader = LinearGradient(
            startX + silanW, titleY - textPaint.textSize,
            startX + silanW + vpnW, titleY,
            intArrayOf(cyan, blue), null,
            android.graphics.Shader.TileMode.CLAMP,
        )
        canvas.drawText(vpn, startX + silanW, titleY + rise, vpnPaint)
    }

    private fun drawTagline(canvas: Canvas, w: Float, h: Float, cx: Float,
                            elapsed: Long) {
        val enter = SplashTimeline.entranceFraction(elapsed, 4_600L, 1_400L)
        if (enter <= 0f) return
        val eased = easeOut(enter)
        tagPaint.typeface = outfitSemiBold
        tagPaint.textSize = 11f * densityScale()
        tagPaint.color = withAlpha(taglineBlue, (230 * eased).toInt())
        val tag = "SECURE YOUR DIGITAL WORLD"
        val tw = tagPaint.measureText(tag)
        val tagY = h * 0.648f
        val rise = (1f - eased) * 10f * densityScale()
        canvas.drawText(tag, cx - tw / 2f, tagY + rise, tagPaint)
        // Short dashes on both sides of the tagline.
        val gap = 14f * densityScale()
        dashPaint.alpha = (150 * eased).toInt()
        canvas.drawLine(cx - tw / 2f - gap - 26f * densityScale(), tagY - 4f * densityScale() + rise,
            cx - tw / 2f - gap, tagY - 4f * densityScale() + rise, dashPaint)
        canvas.drawLine(cx + tw / 2f + gap, tagY - 4f * densityScale() + rise,
            cx + tw / 2f + gap + 26f * densityScale(), tagY - 4f * densityScale() + rise, dashPaint)
    }

    private fun drawFeatures(canvas: Canvas, w: Float, h: Float,
                             elapsed: Long) {
        val enter = SplashTimeline.entranceFraction(elapsed, 6_200L, 1_400L)
        if (enter <= 0f) return
        val eased = easeOut(enter)
        val labels = listOf("Secure", "Fast", "Global", "Free")
        val rowY = h * 0.735f
        val labelY = rowY + 26f * densityScale()
        val slot = w / 4f
        glyphPaint.strokeWidth = 2f * densityScale()
        glyphPaint.alpha = (235 * eased).toInt()
        glyphLabelPaint.typeface = outfitRegular
        glyphLabelPaint.textSize = 10.5f * densityScale()
        glyphLabelPaint.color = withAlpha(ice, (220 * eased).toInt())

        labels.forEachIndexed { i, label ->
            val gx = slot * i + slot / 2f
            drawFeatureGlyph(canvas, i, gx, rowY, eased)
            val lw = glyphLabelPaint.measureText(label)
            canvas.drawText(label, gx - lw / 2f, labelY, glyphLabelPaint)
            if (i < 3) {
                linePaint.alpha = (70 * eased).toInt()
                canvas.drawLine(slot * (i + 1), rowY - 16f * densityScale(),
                    slot * (i + 1), rowY + 14f * densityScale(), linePaint)
            }
        }
    }

    private fun drawFeatureGlyph(canvas: Canvas, index: Int, gx: Float,
                                 gy: Float, eased: Float) {
        val s = 7f * densityScale()
        canvas.save()
        canvas.translate(gx, gy - s)
        when (index) {
            0 -> { // shield with lock
                val shield = Path().apply {
                    moveTo(0f, -s)
                    cubicTo(s * 0.85f, -s * 0.62f, s, -s * 0.5f, s, -s * 0.1f)
                    cubicTo(s, s * 0.55f, s * 0.45f, s * 0.9f, 0f, s * 1.15f)
                    cubicTo(-s * 0.45f, s * 0.9f, -s, s * 0.55f, -s, -s * 0.1f)
                    cubicTo(-s, -s * 0.5f, -s * 0.85f, -s * 0.62f, 0f, -s)
                }
                canvas.drawPath(shield, glyphPaint)
                canvas.drawLine(0f, -s * 0.05f, 0f, s * 0.42f, glyphPaint)
                canvas.drawCircle(0f, -s * 0.08f, s * 0.22f, glyphPaint)
            }
            1 -> { // bolt
                val bolt = Path().apply {
                    moveTo(s * 0.35f, -s * 1.1f)
                    lineTo(-s * 0.45f, s * 0.12f)
                    lineTo(-s * 0.02f, s * 0.12f)
                    lineTo(-s * 0.35f, s * 1.1f)
                    lineTo(s * 0.45f, -s * 0.12f)
                    lineTo(s * 0.02f, -s * 0.12f)
                    close()
                }
                canvas.drawPath(bolt, glyphPaint)
            }
            2 -> { // globe
                canvas.drawCircle(0f, 0f, s, glyphPaint)
                canvas.drawArc(RectF(-s, -s, s, s), -90f, 180f, false, glyphPaint)
                canvas.drawLine(-s, 0f, s, 0f, glyphPaint)
                canvas.drawArc(RectF(-s * 0.42f, -s, s * 0.42f, s),
                    0f, 360f, false, glyphPaint)
            }
            else -> { // infinity
                canvas.drawCircle(-s * 0.55f, 0f, s * 0.45f, glyphPaint)
                canvas.drawCircle(s * 0.55f, 0f, s * 0.45f, glyphPaint)
            }
        }
        canvas.restore()
    }

    // --- showcase progress ------------------------------------------------

    private fun drawProgress(canvas: Canvas, w: Float, h: Float,
                             elapsed: Long) {
        val barW = w * 0.78f
        val barH = 8f * densityScale()
        val left = (w - barW) / 2f
        val top = h * 0.845f
        val rect = RectF(left, top, left + barW, top + barH)
        val r = barH / 2f

        barTrackPaint.color = withAlpha(Color.WHITE, 22)
        canvas.drawRoundRect(rect, r, r, barTrackPaint)
        linePaint.alpha = 60
        canvas.drawRoundRect(rect, r, r, linePaint)

        val fraction = SplashTimeline.progressFraction(elapsed)
        if (fraction > 0f) {
            val fill = RectF(rect.left, rect.top,
                rect.left + barW * fraction, rect.bottom)
            barFillPaint.shader = LinearGradient(
                rect.left, 0f, rect.right, 0f,
                blue, cyan, android.graphics.Shader.TileMode.CLAMP,
            )
            canvas.drawRoundRect(fill, r, r, barFillPaint)
            // Glowing tip at the fill's end.
            val tipX = fill.right
            val tipY = rect.centerY()
            dotPaint.color = withAlpha(cyan, 120)
            canvas.drawCircle(tipX, tipY, barH * 1.5f, dotPaint)
            dotPaint.color = withAlpha(Color.WHITE, 235)
            canvas.drawCircle(tipX, tipY, barH * 0.55f, dotPaint)
        }

        // Percent counter inside the bar's right end.
        textPaint.typeface = outfitSemiBold
        textPaint.textSkewX = 0f
        textPaint.textSize = 11f * densityScale()
        textPaint.color = withAlpha(ice, 235)
        textPaint.alpha = 235
        val pct = "${SplashTimeline.progressPercent(elapsed)}%"
        val pw = textPaint.measureText(pct)
        canvas.drawText(pct, rect.right - pw - 10f * densityScale(),
            rect.centerY() + textPaint.textSize * 0.36f, textPaint)

        // The spec's final flourish: one soft light sweep when the
        // bar reaches 100%.
        if (fraction >= 1f) {
            val sweep = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    withAlpha(Color.WHITE, 0), withAlpha(Color.WHITE, 70),
                    android.graphics.Shader.TileMode.CLAMP,
                )
                alpha = (120 * sin01(
                    (elapsed - SplashTimeline.TOTAL_MS) / 500f,
                )).toInt().coerceIn(0, 120)
            }
            canvas.drawRoundRect(rect, r, r, sweep)
        }
    }

    private fun drawStatus(canvas: Canvas, w: Float, h: Float, cx: Float,
                           elapsed: Long) {
        textPaint.typeface = outfitRegular
        textPaint.textSkewX = 0f
        textPaint.textSize = 12f * densityScale()
        textPaint.color = withAlpha(Color.WHITE, 210)
        val base = "Preparing SilanVPN"
        val dots = ".".repeat(SplashTimeline.statusDots(elapsed))
        val text = base + dots
        val tw = textPaint.measureText(text)
        canvas.drawText(text, cx - tw / 2f, h * 0.895f, textPaint)
    }

    // --- helpers ----------------------------------------------------------

    private fun densityScale(): Float =
        resources.displayMetrics.density.coerceAtLeast(1f)

    /** 0..1..0 sine, argument in seconds. */
    private fun sin01(x: Float): Float =
        ((Math.sin(x.toDouble()) + 1.0) / 2.0).toFloat()

    /** Quadratic ease-out. */
    private fun easeOut(f: Float): Float = 1f - (1f - f) * (1f - f)

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0xFFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}

/**
 * The error road of the splash spec: if anything in the cinematic
 * view fails to build, a plain logo on the navy field stands in for
 * a moment and the app continues into the main screen exactly as
 * usual. Drawn defensively for the same reason: it must never crash.
 */
class SplashFallbackView(context: Context) : View(context) {

    private var startedAt = 0L
    private var logo: Bitmap? = null
    private val bgPaint = Paint().apply {
        color = Color.parseColor("#080D19")
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Fired after the short stand-in moment. */
    var onFinish: (() -> Unit)? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startedAt = SystemClock.elapsedRealtime()
        logo = runCatching {
            BitmapFactory.decodeResource(
                resources, R.drawable.splash_logo,
            )
        }.getOrNull()
        postInvalidateOnAnimation()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(bgPaint.color)
        logo?.let { bmp ->
            val w = width * 0.42f
            val scale = w / bmp.width
            paint.alpha = 255
            canvas.drawBitmap(
                bmp, null,
                RectF(width / 2f - w / 2f, height * 0.38f - bmp.height * scale / 2f,
                    width / 2f + w / 2f,
                    height * 0.38f + bmp.height * scale / 2f),
                paint,
            )
        }
        val elapsed = SystemClock.elapsedRealtime() - startedAt
        if (elapsed < SplashTimeline.TOTAL_MS + SplashTimeline.HOLD_MS) {
            postInvalidateOnAnimation()
        } else {
            onFinish?.invoke()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        onFinish = null
    }
}

/**
 * Process-wide guard for the splash: a cold launch shows it once;
 * an activity recreation (rotation, theme, language) and any later
 * navigation never re-show it. Process death starts a new launch,
 * which is exactly when a splash belongs.
 */
internal var splashShownThisProcess = false
