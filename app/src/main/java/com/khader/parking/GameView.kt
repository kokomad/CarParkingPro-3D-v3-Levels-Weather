package com.khader.parking

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.AttributeSet
import android.view.MotionEvent
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : GLSurfaceView(context, attrs) {

    enum class CameraMode { FOLLOW, TOP_DOWN }

    data class ObstacleCar(
        val x: Float,
        val z: Float,
        val yawDeg: Float,
        val r: Float = 0.85f,
        val g: Float = 0.28f,
        val b: Float = 0.28f,
        val width: Float = 1.90f,
        val depth: Float = 4.24f
    )

    data class BarrierItem(
        val x: Float,
        val z: Float,
        val yawDeg: Float,
        val width: Float = 3.20f,
        val depth: Float = 0.45f
    )

    data class ParkingSpot(
        val x: Float,
        val z: Float,
        val yawDeg: Float,
        val width: Float = 2.50f,
        val depth: Float = 4.95f
    )

    @Volatile var carX = 0f
    @Volatile var carZ = -10f
    @Volatile var carYawDeg = 0f
    @Volatile var speed = 0f
    @Volatile var steerAngleDeg = 0f
    @Volatile var wheelSpinDeg = 0f
    @Volatile var cameraMode = CameraMode.FOLLOW
    @Volatile var levelCompleted = false
    @Volatile var collisionFlashTimer = 0f
    @Volatile var elapsedLevelTime = 0f
    @Volatile var nearestObstacleDist = 10f
    @Volatile var soundEnabled = true
    @Volatile var carModel = 4

    private var completionNotified = false

    // ---- automatic weather (targets live in [Weather]; these are the eased current values) ----
    @Volatile var weather: Weather = Weather.CLEAR
    @Volatile var wxLightR = 1f
    @Volatile var wxLightG = 1f
    @Volatile var wxLightB = 1f
    @Volatile var wxFogScale = 1f
    @Volatile var wxFogMix = 0f
    @Volatile var wxFogR = 0.5f
    @Volatile var wxFogG = 0.5f
    @Volatile var wxFogB = 0.5f
    @Volatile var wxRain = 0f
    @Volatile var wxSnow = 0f
    @Volatile var wxDust = 0f
    @Volatile var wxGrip = 1f
    @Volatile var lightningFlash = 0f
    private var weatherTimer = 30f
    private var lightningTimer = 4f
    private var allowedWeathers: List<Weather> = listOf(Weather.CLEAR)
    private val rng = Random(System.nanoTime())

    /** Called when a level loads: picks the opening weather for that level; it then changes by itself. */
    fun beginWeather(floor: FloorSpec3D, levelNumber: Int) {
        allowedWeathers = if (floor.weathers.isEmpty()) listOf(Weather.CLEAR) else floor.weathers
        weather = allowedWeathers[levelNumber % allowedWeathers.size]
        weatherTimer = 18f + rng.nextFloat() * 14f
        lightningTimer = 2f + rng.nextFloat() * 4f
    }

    private fun updateWeather(dt: Float) {
        val d = min(dt, 0.1f)
        weatherTimer -= d
        if (weatherTimer <= 0f) {
            val pool = allowedWeathers.filter { it != weather }
            if (pool.isNotEmpty()) weather = pool[rng.nextInt(pool.size)]
            weatherTimer = 24f + rng.nextFloat() * 22f
        }
        val w = weather
        val k = min(1f, d * 0.55f)
        wxLightR += (w.lightR - wxLightR) * k
        wxLightG += (w.lightG - wxLightG) * k
        wxLightB += (w.lightB - wxLightB) * k
        wxFogScale += (w.fogScale - wxFogScale) * k
        wxFogMix += (w.fogMix - wxFogMix) * k
        wxFogR += (w.fogR - wxFogR) * k
        wxFogG += (w.fogG - wxFogG) * k
        wxFogB += (w.fogB - wxFogB) * k
        wxRain += (w.rain - wxRain) * k
        wxSnow += (w.snow - wxSnow) * k
        wxDust += (w.dust - wxDust) * k
        wxGrip += (w.grip - wxGrip) * k
        if (w.lightning) {
            lightningTimer -= d
            if (lightningTimer <= 0f) {
                lightningFlash = 1f
                lightningTimer = 3f + rng.nextFloat() * 7f
            }
        }
        lightningFlash = max(0f, lightningFlash - d * 2.8f)
    }

    @Volatile var inputLeft = false
    @Volatile var inputRight = false
    @Volatile var inputForward = false
    @Volatile var inputReverse = false
    @Volatile var inputBrake = false

    private val carWidth = 1.90f
    private val carDepth = 4.24f
    private val wheelbase = 2.60f

    @Volatile var obstacles: List<ObstacleCar> = emptyList()
    @Volatile var barriers: List<BarrierItem> = emptyList()
    @Volatile var targetSpot: ParkingSpot = ParkingSpot(3.2f, -1.2f, 0f)
    @Volatile var currentFloor: FloorSpec3D = Floors.byIndex(1)
    @Volatile var currentLevelSpec: LevelSpec3D = Level.levels.first()

    var onResetRequested: (() -> Unit)? = null
    var onLevelCompleted: (() -> Unit)? = null
    var onNextLevelRequested: (() -> Unit)? = null

    val sfx = Sfx()
    private val renderer = GameRenderer3D()
    private var lastFrameNs = System.nanoTime()

    private val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val btnLeft = RectF()
    private val btnRight = RectF()
    private val btnBrake = RectF()
    private val btnReverse = RectF()
    private val btnForward = RectF()
    private val btnCam = RectF()
    private val btnSound = RectF()
    private val btnCar = RectF()
    private val btnReset = RectF()
    private val btnNext = RectF()

    init {
        setEGLContextClientVersion(3)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
        setWillNotDraw(false)
    }

    fun toggleCameraMode() {
        cameraMode = if (cameraMode == CameraMode.FOLLOW) CameraMode.TOP_DOWN else CameraMode.FOLLOW
    }

    fun cycleCar() {
        carModel = (carModel + 1) % CarArt.MODEL_COUNT
    }

    fun toggleSound() {
        soundEnabled = !soundEnabled
        sfx.enabled = soundEnabled
        if (!soundEnabled) {
            sfx.stopEngine()
            sfx.skid(0f)
        }
    }

    fun resetLevel(
        startX: Float = 0f,
        startZ: Float = -10f,
        startYaw: Float = 0f
    ) {
        carX = startX
        carZ = startZ
        carYawDeg = startYaw
        speed = 0f
        steerAngleDeg = 0f
        elapsedLevelTime = 0f
        levelCompleted = false
        completionNotified = false
        collisionFlashTimer = 0f
        sfx.skid(0f)
    }

    private fun vibrateCollision() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(45)
                }
            }
        } catch (_: Throwable) { }
    }

    private fun stepPhysics(dt: Float) {
        val clampedDt = min(dt, 0.05f)
        if (collisionFlashTimer > 0f) {
            collisionFlashTimer = max(0f, collisionFlashTimer - clampedDt)
        }

        if (levelCompleted) {
            speed *= 0.88f
            sfx.engine(0.05f)
            sfx.skid(0f)
            if (!completionNotified) {
                completionNotified = true
                sfx.win()
                post { onLevelCompleted?.invoke() }
            }
            return
        }

        elapsedLevelTime += clampedDt

        val maxSteer = 33f
        val steerRate = 98f * (0.7f + 0.3f * wxGrip)
        when {
            inputLeft && !inputRight -> steerAngleDeg = min(maxSteer, steerAngleDeg + steerRate * clampedDt)
            inputRight && !inputLeft -> steerAngleDeg = max(-maxSteer, steerAngleDeg - steerRate * clampedDt)
            else -> {
                val returnStep = 115f * clampedDt
                steerAngleDeg = when {
                    abs(steerAngleDeg) <= returnStep -> 0f
                    steerAngleDeg > 0f -> steerAngleDeg - returnStep
                    else -> steerAngleDeg + returnStep
                }
            }
        }

        val accel = 11.8f
        val reverseAccel = 8.8f
        val brakeDecel = 19.0f * (0.45f + 0.55f * wxGrip)
        val drag = 3.2f * (0.5f + 0.5f * wxGrip)
        val maxForwardSpeed = 9.8f
        val maxReverseSpeed = -5.2f

        when {
            inputBrake -> {
                speed = if (abs(speed) <= brakeDecel * clampedDt) 0f
                else speed - Math.signum(speed) * brakeDecel * clampedDt
            }
            inputForward -> speed = min(maxForwardSpeed, speed + accel * clampedDt)
            inputReverse -> speed = max(maxReverseSpeed, speed - reverseAccel * clampedDt)
            else -> {
                speed = if (abs(speed) <= drag * clampedDt) 0f
                else speed - Math.signum(speed) * drag * clampedDt
            }
        }

        val speedFrac = (abs(speed) / maxForwardSpeed).coerceIn(0f, 1f)
        sfx.engine(speedFrac)
        if (inputBrake && abs(speed) > 2.2f) {
            sfx.skid((abs(speed) / maxForwardSpeed).coerceIn(0f, 0.75f))
        } else {
            sfx.skid(0f)
        }

        val prevX = carX
        val prevZ = carZ
        val prevYaw = carYawDeg

        val yawRad = Math.toRadians(carYawDeg.toDouble())
        val forwardX = sin(yawRad).toFloat()
        val forwardZ = cos(yawRad).toFloat()

        val nextX = carX + forwardX * speed * clampedDt
        val nextZ = carZ + forwardZ * speed * clampedDt

        val steerRad = Math.toRadians(steerAngleDeg.toDouble())
        val angularVelRad = if (abs(speed) > 0.05f) {
            (speed / wheelbase) * tan(steerRad)
        } else {
            0.0
        }
        val nextYaw = (carYawDeg + Math.toDegrees(angularVelRad * clampedDt)).toFloat()

        val boundsLimit = currentFloor.arenaHalfSize
        val outOfBounds = abs(nextX) > boundsLimit || abs(nextZ) > boundsLimit
        val hitsCar = !outOfBounds && obstacles.any { obs ->
            obbOverlapXZ(
                nextX, nextZ, nextYaw, carWidth * 0.92f, carDepth * 0.92f,
                obs.x, obs.z, obs.yawDeg, obs.width * 0.95f, obs.depth * 0.95f
            )
        }
        val hitsBarrier = !outOfBounds && !hitsCar && barriers.any { bar ->
            obbOverlapXZ(
                nextX, nextZ, nextYaw, carWidth * 0.92f, carDepth * 0.92f,
                bar.x, bar.z, bar.yawDeg, bar.width * 0.95f, bar.depth * 0.95f
            )
        }

        if (outOfBounds || hitsCar || hitsBarrier) {
            if (collisionFlashTimer <= 0.05f && abs(speed) > 0.35f) {
                sfx.crash()
                vibrateCollision()
            }
            carX = prevX - forwardX * Math.signum(speed) * 0.12f
            carZ = prevZ - forwardZ * Math.signum(speed) * 0.12f
            carYawDeg = prevYaw
            speed = -speed * 0.25f
            collisionFlashTimer = 0.28f
        } else {
            carX = nextX
            carZ = nextZ
            carYawDeg = nextYaw
        }

        wheelSpinDeg = (wheelSpinDeg + (speed / 0.36f) * 57.2958f * clampedDt) % 360f

        var minD = 99f
        for (obs in obstacles) {
            val d = hypot((carX - obs.x).toDouble(), (carZ - obs.z).toDouble()).toFloat() - 2.6f
            if (d < minD) minD = d
        }
        for (bar in barriers) {
            val d = hypot((carX - bar.x).toDouble(), (carZ - bar.z).toDouble()).toFloat() - 2.1f
            if (d < minD) minD = d
        }
        nearestObstacleDist = max(0f, minD)

        val dx = carX - targetSpot.x
        val dz = carZ - targetSpot.z
        val dist = hypot(dx.toDouble(), dz.toDouble()).toFloat()
        val angleDiff = abs(normalizeAngleDeg(carYawDeg - targetSpot.yawDeg))
        val reverseAngleDiff = abs(normalizeAngleDeg(carYawDeg - (targetSpot.yawDeg + 180f)))
        val bestAngleDiff = min(angleDiff, reverseAngleDiff)

        if (dist < 0.60f && bestAngleDiff < 13f && abs(speed) < 0.75f) {
            levelCompleted = true
        }
    }

    private fun normalizeAngleDeg(deg: Float): Float {
        var a = (deg + 180f) % 360f
        if (a < 0f) a += 360f
        return a - 180f
    }

    private fun obbOverlapXZ(
        ax: Float, az: Float, aYawDeg: Float, aw: Float, ad: Float,
        bx: Float, bz: Float, bYawDeg: Float, bw: Float, bd: Float
    ): Boolean {
        val aYaw = Math.toRadians(aYawDeg.toDouble())
        val bYaw = Math.toRadians(bYawDeg.toDouble())

        val axes = arrayOf(
            floatArrayOf(cos(aYaw).toFloat(), -sin(aYaw).toFloat()),
            floatArrayOf(sin(aYaw).toFloat(), cos(aYaw).toFloat()),
            floatArrayOf(cos(bYaw).toFloat(), -sin(bYaw).toFloat()),
            floatArrayOf(sin(bYaw).toFloat(), cos(bYaw).toFloat())
        )

        val tx = bx - ax
        val tz = bz - az

        for (axis in axes) {
            val ux = axis[0]
            val uz = axis[1]

            val rA = (aw * 0.5f) * abs(ux * cos(aYaw).toFloat() + uz * (-sin(aYaw).toFloat())) +
                (ad * 0.5f) * abs(ux * sin(aYaw).toFloat() + uz * cos(aYaw).toFloat())
            val rB = (bw * 0.5f) * abs(ux * cos(bYaw).toFloat() + uz * (-sin(bYaw).toFloat())) +
                (bd * 0.5f) * abs(ux * sin(bYaw).toFloat() + uz * cos(bYaw).toFloat())

            val distProj = abs(tx * ux + tz * uz)
            if (distProj > rA + rB) return false
        }
        return true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val wf = w.toFloat()
        val hf = h.toFloat()
        val pad = 26f
        val btnSize = min(wf, hf) * 0.165f

        btnLeft.set(pad, hf - pad - btnSize, pad + btnSize, hf - pad)
        btnRight.set(pad * 2f + btnSize, hf - pad - btnSize, pad * 2f + btnSize * 2f, hf - pad)

        btnBrake.set(wf - pad - btnSize, hf - pad - btnSize, wf - pad, hf - pad)
        btnReverse.set(wf - pad * 2f - btnSize * 2f, hf - pad - btnSize, wf - pad * 2f - btnSize, hf - pad)
        btnForward.set(wf - pad - btnSize, hf - pad * 2f - btnSize * 2f, wf - pad, hf - pad * 2f - btnSize)

        val topY = pad + 12f
        val topH = btnSize * 0.62f
        val topW = btnSize * 1.10f
        btnCam.set(pad, topY, pad + topW, topY + topH)
        btnSound.set(pad * 1.7f + topW, topY, pad * 1.7f + topW * 2f, topY + topH)
        btnCar.set(pad * 2.4f + topW * 2f, topY, pad * 2.4f + topW * 3f, topY + topH)

        btnReset.set(wf - pad - topW, topY, wf - pad, topY + topH)
        btnNext.set(wf - pad * 1.7f - topW * 2f, topY, wf - pad * 1.7f - topW, topY + topH)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val actionMasked = event.actionMasked
        inputLeft = false
        inputRight = false
        inputForward = false
        inputReverse = false
        inputBrake = false

        if (actionMasked != MotionEvent.ACTION_UP && actionMasked != MotionEvent.ACTION_CANCEL) {
            for (i in 0 until event.pointerCount) {
                if (actionMasked == MotionEvent.ACTION_POINTER_UP && i == event.actionIndex) continue
                val x = event.getX(i)
                val y = event.getY(i)
                if (btnLeft.contains(x, y)) inputLeft = true
                if (btnRight.contains(x, y)) inputRight = true
                if (btnForward.contains(x, y)) inputForward = true
                if (btnReverse.contains(x, y)) inputReverse = true
                if (btnBrake.contains(x, y)) inputBrake = true

                if (actionMasked == MotionEvent.ACTION_DOWN || actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
                    val activeIdx = event.actionIndex
                    if (i == activeIdx) {
                        when {
                            btnCam.contains(x, y) -> toggleCameraMode()
                            btnSound.contains(x, y) -> toggleSound()
                            btnCar.contains(x, y) -> cycleCar()
                            btnReset.contains(x, y) -> {
                                onResetRequested?.invoke() ?: resetLevel()
                            }
                            btnNext.contains(x, y) -> {
                                onNextLevelRequested?.invoke()
                            }
                        }
                    }
                }
            }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawWeatherOverlay(canvas)
        drawTouchHud(canvas)
    }

    private class Particles(val count: Int, rng: Random) {
        val x = FloatArray(count) { rng.nextFloat() }
        val y = FloatArray(count) { rng.nextFloat() }
        val s = FloatArray(count) { 0.6f + rng.nextFloat() * 0.8f }
    }

    private val rainP = Particles(150, Random(1))
    private val snowP = Particles(110, Random(2))
    private val dustP = Particles(70, Random(3))
    private val wxPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var lastOverlayNs = 0L

    /** Rain / snow / dust particles, lightning flash and sandstorm haze, drawn over the 3D view. */
    private fun drawWeatherOverlay(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val now = System.nanoTime()
        val dt = if (lastOverlayNs == 0L) 0.016f else min(0.05f, (now - lastOverlayNs) / 1_000_000_000f)
        lastOverlayNs = now
        val sc = h / 1080f

        val rain = wxRain
        if (rain > 0.02f) {
            val n = min(rainP.count, (rainP.count * min(1f, rain / 1.6f + 0.1f)).toInt())
            wxPaint.style = Paint.Style.STROKE
            wxPaint.strokeWidth = max(1.5f, 2.4f * sc)
            wxPaint.color = Color.argb(115, 205, 220, 240)
            for (i in 0 until n) {
                rainP.y[i] += (1.15f + 0.7f * rainP.s[i]) * dt
                rainP.x[i] -= 0.10f * dt
                if (rainP.y[i] > 1.05f || rainP.x[i] < -0.05f) {
                    rainP.y[i] = -0.05f
                    rainP.x[i] = rng.nextFloat() * 1.1f
                }
                val px = rainP.x[i] * w
                val py = rainP.y[i] * h
                canvas.drawLine(px + 9f * sc, py - 30f * sc * rainP.s[i], px, py, wxPaint)
            }
        }

        val snow = wxSnow
        if (snow > 0.02f) {
            val n = min(snowP.count, (snowP.count * min(1f, snow)).toInt())
            wxPaint.style = Paint.Style.FILL
            wxPaint.color = Color.argb(215, 255, 255, 255)
            for (i in 0 until n) {
                snowP.y[i] += (0.10f + 0.10f * snowP.s[i]) * dt
                snowP.x[i] += sin(snowP.y[i] * 9f + snowP.s[i] * 6f) * dt * 0.05f
                if (snowP.y[i] > 1.04f) {
                    snowP.y[i] = -0.04f
                    snowP.x[i] = rng.nextFloat()
                }
                canvas.drawCircle(snowP.x[i] * w, snowP.y[i] * h, (2.2f + 2.6f * snowP.s[i]) * sc, wxPaint)
            }
        }

        val dust = wxDust
        if (dust > 0.02f) {
            canvas.drawColor(Color.argb((dust * 46f).toInt().coerceIn(0, 70), 190, 150, 90))
            val n = min(dustP.count, (dustP.count * min(1f, dust)).toInt())
            wxPaint.style = Paint.Style.STROKE
            wxPaint.strokeWidth = max(1.5f, 2f * sc)
            wxPaint.color = Color.argb(85, 225, 190, 130)
            for (i in 0 until n) {
                dustP.x[i] += (0.9f + 0.6f * dustP.s[i]) * dt
                dustP.y[i] += 0.03f * dt
                if (dustP.x[i] > 1.1f) {
                    dustP.x[i] = -0.1f
                    dustP.y[i] = rng.nextFloat()
                }
                val px = dustP.x[i] * w
                val py = dustP.y[i] * h
                canvas.drawLine(px - 70f * sc * dustP.s[i], py, px, py, wxPaint)
            }
        }

        val flash = lightningFlash
        if (flash > 0.02f) {
            canvas.drawColor(Color.argb((flash * 150f).toInt().coerceIn(0, 170), 235, 240, 255))
        }
    }

    private fun drawTouchHud(canvas: Canvas) {
        fun drawPad(rect: RectF, label: String, active: Boolean, fillColor: Int) {
            hudPaint.style = Paint.Style.FILL
            hudPaint.color = if (active) Color.argb(220, 255, 205, 55) else fillColor
            canvas.drawRoundRect(rect, 22f, 22f, hudPaint)

            hudPaint.style = Paint.Style.STROKE
            hudPaint.strokeWidth = 2.8f
            hudPaint.color = Color.argb(175, 255, 255, 255)
            canvas.drawRoundRect(rect, 22f, 22f, hudPaint)

            hudPaint.style = Paint.Style.FILL
            hudPaint.color = Color.WHITE
            hudPaint.textSize = rect.height() * 0.34f
            hudPaint.textAlign = Paint.Align.CENTER
            val yPos = rect.centerY() - ((hudPaint.descent() + hudPaint.ascent()) / 2f)
            canvas.drawText(label, rect.centerX(), yPos, hudPaint)
        }

        val baseDark = Color.argb(145, 18, 24, 34)
        drawPad(btnLeft, "◀", inputLeft, baseDark)
        drawPad(btnRight, "▶", inputRight, baseDark)
        drawPad(btnForward, "▲", inputForward, Color.argb(160, 24, 130, 72))
        drawPad(btnReverse, "▼", inputReverse, Color.argb(160, 42, 88, 150))
        drawPad(btnBrake, "STOP", inputBrake, Color.argb(170, 175, 36, 36))

        drawPad(btnCam, if (cameraMode == CameraMode.FOLLOW) "CAM 3D" else "CAM TOP", false, baseDark)
        drawPad(btnSound, if (soundEnabled) "SFX ON" else "SFX OFF", false, baseDark)
        drawPad(btnCar, CarArt.MODEL_NAMES[carModel], false, baseDark)
        drawPad(btnNext, "NEXT ▶", false, baseDark)
        drawPad(btnReset, "RESET", false, baseDark)

        val infoRect = RectF(
            max(width * 0.33f, btnCar.right + 12f), btnCam.top,
            min(width * 0.67f, btnNext.left - 12f), btnCam.bottom
        )
        hudPaint.style = Paint.Style.FILL
        hudPaint.color = Color.argb(150, 15, 20, 28)
        canvas.drawRoundRect(infoRect, 18f, 18f, hudPaint)

        hudPaint.color = Color.WHITE
        hudPaint.textSize = infoRect.height() * 0.32f
        hudPaint.textAlign = Paint.Align.CENTER
        val lvlTitle = "LVL ${currentLevelSpec.levelNumber} • ${String.format("%.1fs", elapsedLevelTime)}"
        canvas.drawText(lvlTitle, infoRect.centerX(), infoRect.top + infoRect.height() * 0.42f, hudPaint)

        val sensorColor = when {
            nearestObstacleDist < 0.8f -> Color.rgb(255, 75, 75)
            nearestObstacleDist < 1.8f -> Color.rgb(255, 200, 60)
            else -> Color.rgb(80, 230, 140)
        }
        hudPaint.color = sensorColor
        hudPaint.textSize = infoRect.height() * 0.27f
        val distText = if (nearestObstacleDist < 5f) "SENSOR: ${String.format("%.1fm", nearestObstacleDist)}" else "SENSOR: CLEAR"
        canvas.drawText(distText, infoRect.centerX(), infoRect.top + infoRect.height() * 0.82f, hudPaint)

        // current weather
        val wl = weather
        val pill = RectF(
            infoRect.centerX() - infoRect.width() * 0.40f, infoRect.bottom + 8f,
            infoRect.centerX() + infoRect.width() * 0.40f, infoRect.bottom + 8f + infoRect.height() * 0.64f
        )
        hudPaint.style = Paint.Style.FILL
        hudPaint.color = Color.argb(140, 15, 20, 28)
        canvas.drawRoundRect(pill, 16f, 16f, hudPaint)
        hudPaint.color = Color.WHITE
        hudPaint.textSize = pill.height() * 0.56f
        hudPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("${wl.icon} ${wl.label}", pill.centerX(), pill.centerY() - ((hudPaint.descent() + hudPaint.ascent()) / 2f), hudPaint)

        // level title for the first seconds
        val tIn = elapsedLevelTime
        if (tIn < 3.6f && !levelCompleted) {
            val a = if (tIn < 2.8f) 255 else (255f * (3.6f - tIn) / 0.8f).toInt().coerceIn(0, 255)
            val box = RectF(width * 0.22f, height * 0.30f, width * 0.78f, height * 0.46f)
            hudPaint.style = Paint.Style.FILL
            hudPaint.color = Color.argb(a * 150 / 255, 10, 14, 20)
            canvas.drawRoundRect(box, 26f, 26f, hudPaint)
            hudPaint.color = Color.argb(a, 255, 255, 255)
            hudPaint.textAlign = Paint.Align.CENTER
            hudPaint.textSize = box.height() * 0.34f
            canvas.drawText(currentFloor.title, box.centerX(), box.top + box.height() * 0.46f, hudPaint)
            hudPaint.color = Color.argb(a, 255, 205, 55)
            hudPaint.textSize = box.height() * 0.24f
            canvas.drawText("الزمن المثالي ${currentLevelSpec.parTimeSec.toInt()} ثانية", box.centerX(), box.top + box.height() * 0.82f, hudPaint)
        }

        // developer credit
        hudPaint.style = Paint.Style.FILL
        hudPaint.color = Color.argb(150, 255, 255, 255)
        hudPaint.textAlign = Paint.Align.CENTER
        hudPaint.textSize = height * 0.030f
        canvas.drawText("المطوّر: خضر أبو صالحة", width / 2f, height - 22f, hudPaint)

        if (levelCompleted) {
            hudPaint.style = Paint.Style.FILL
            hudPaint.color = Color.argb(220, 14, 128, 72)
            val banner = RectF(width * 0.24f, height * 0.22f, width * 0.76f, height * 0.36f)
            canvas.drawRoundRect(banner, 26f, 26f, hudPaint)

            hudPaint.color = Color.WHITE
            hudPaint.textSize = banner.height() * 0.36f
            hudPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(
                "تم الاصطفاف بنجاح! جاري الانتقال...",
                banner.centerX(),
                banner.centerY() - ((hudPaint.descent() + hudPaint.ascent()) / 2f),
                hudPaint
            )
        }
    }

    private inner class GameRenderer3D : GLSurfaceView.Renderer {

        private var litProg = 0
        private var texProg = 0

        private var litMvp = -1
        private var litModel = -1
        private var litFogColor = -1
        private var litFogRange = -1
        private var litLight = -1

        private var texMvp = -1
        private var texSampler = -1
        private var texTint = -1
        private var texFogColor = -1
        private var texFogRange = -1
        private var texUvOff = -1
        private var texLight = -1

        private var stoneTex = 0
        private var noiseTex = 0
        private var snowTex = 0

        private val projMatrix = FloatArray(16)
        private val viewMatrix = FloatArray(16)
        private val vpMatrix = FloatArray(16)
        private val modelMatrix = FloatArray(16)
        private val mvpMatrix = FloatArray(16)
        private val playerBase = FloatArray(16)
        private val wheelMatrix = FloatArray(16)
        private val identity = FloatArray(16)

        private lateinit var playerShadowMesh: Mesh3D
        private lateinit var spotMesh: Mesh3D
        private lateinit var barrierMesh: Mesh3D
        private lateinit var groundMesh: TexMesh
        private lateinit var wallsMesh: Mesh3D
        private lateinit var backdropMesh: TexMesh
        private lateinit var wallPanelMesh: TexMesh
        private val texCache = HashMap<String, Int>()

        private val playerCarCache = HashMap<Int, Mesh3D>()
        private val wheelCache = HashMap<Int, Mesh3D>()
        private val obstacleMeshCache = HashMap<Int, Mesh3D>()
        private var cacheLevel = -1

        private var lastSpotW = -1f
        private var lastSpotD = -1f
        private var lastFloorIdx = -1
        private var meshFloorIdx = -1
        private var meshHalf = -1f

        private val litVertex = """
            #version 300 es
            uniform mat4 uMVP;
            uniform mat4 uModel;
            layout(location = 0) in vec3 aPosition;
            layout(location = 1) in vec4 aColor;
            layout(location = 2) in vec3 aNormal;
            out vec4 vColor;
            out float vDepth;
            void main() {
                gl_Position = uMVP * vec4(aPosition, 1.0);
                vec3 n = normalize(mat3(uModel) * aNormal);
                vec3 l = normalize(vec3(0.45, 0.85, 0.30));
                float diff = max(dot(n, l), 0.0);
                float hemi = 0.5 + 0.5 * n.y;
                float lit = 0.30 + 0.34 * hemi + 0.50 * diff;
                vColor = vec4(aColor.rgb * lit, aColor.a);
                vDepth = gl_Position.w;
            }
        """.trimIndent()

        private val litFragment = """
            #version 300 es
            precision mediump float;
            uniform vec3 uFogColor;
            uniform vec2 uFogRange;
            uniform vec3 uLight;
            in vec4 vColor;
            in float vDepth;
            out vec4 fragColor;
            void main() {
                float f = clamp((vDepth - uFogRange.x) / (uFogRange.y - uFogRange.x), 0.0, 1.0);
                fragColor = vec4(mix(vColor.rgb * uLight, uFogColor, f), vColor.a);
            }
        """.trimIndent()

        private val texVertex = """
            #version 300 es
            uniform mat4 uMVP;
            uniform vec2 uUvOff;
            layout(location = 0) in vec3 aPosition;
            layout(location = 1) in vec2 aUV;
            out vec2 vUV;
            out float vDepth;
            void main() {
                gl_Position = uMVP * vec4(aPosition, 1.0);
                vUV = aUV + uUvOff;
                vDepth = gl_Position.w;
            }
        """.trimIndent()

        private val texFragment = """
            #version 300 es
            precision highp float;
            uniform sampler2D uTex;
            uniform vec3 uTint;
            uniform vec3 uFogColor;
            uniform vec2 uFogRange;
            uniform vec3 uLight;
            in vec2 vUV;
            in float vDepth;
            out vec4 fragColor;
            void main() {
                vec3 c = texture(uTex, vUV).rgb * uTint * uLight;
                float f = clamp((vDepth - uFogRange.x) / (uFogRange.y - uFogRange.x), 0.0, 1.0);
                fragColor = vec4(mix(c, uFogColor, f), 1.0);
            }
        """.trimIndent()

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            GLES20.glEnable(GLES20.GL_DEPTH_TEST)
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

            Matrix.setIdentityM(identity, 0)

            litProg = buildProgram(litVertex, litFragment)
            litMvp = GLES20.glGetUniformLocation(litProg, "uMVP")
            litModel = GLES20.glGetUniformLocation(litProg, "uModel")
            litFogColor = GLES20.glGetUniformLocation(litProg, "uFogColor")
            litFogRange = GLES20.glGetUniformLocation(litProg, "uFogRange")
            litLight = GLES20.glGetUniformLocation(litProg, "uLight")

            texProg = buildProgram(texVertex, texFragment)
            texMvp = GLES20.glGetUniformLocation(texProg, "uMVP")
            texSampler = GLES20.glGetUniformLocation(texProg, "uTex")
            texTint = GLES20.glGetUniformLocation(texProg, "uTint")
            texFogColor = GLES20.glGetUniformLocation(texProg, "uFogColor")
            texFogRange = GLES20.glGetUniformLocation(texProg, "uFogRange")
            texUvOff = GLES20.glGetUniformLocation(texProg, "uUvOff")
            texLight = GLES20.glGetUniformLocation(texProg, "uLight")

            texCache.clear() // GL context (re)created: old texture ids are gone
            stoneTex = loadTexture(R.drawable.tex_stone)
            noiseTex = loadTexture(R.drawable.tex_noise)
            snowTex = loadTexture(R.drawable.tex_snow)

            playerShadowMesh = Art.buildCarShadowMesh(GLES20.GL_TRIANGLES)
            barrierMesh = Art.buildBarrierMesh(GLES20.GL_TRIANGLES)
            backdropMesh = Art.buildBackdropMesh(0.02f, 1f)

            lastSpotW = -1f
            meshFloorIdx = -1
            ensureSpotMesh()
            ensureFloorMeshes()
        }

        private fun loadTexture(resId: Int): Int {
            val ids = IntArray(1)
            GLES20.glGenTextures(1, ids, 0)
            val opts = BitmapFactory.Options()
            opts.inScaled = false
            val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return 0
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0])
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_MIRRORED_REPEAT)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_MIRRORED_REPEAT)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
            GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
            bmp.recycle()
            return ids[0]
        }

        /** Texture by drawable name (cached). Returns 0 when the name is empty or the drawable is missing. */
        private fun texByName(name: String): Int {
            if (name.isEmpty()) return 0
            return texCache.getOrPut(name) {
                val id = context.resources.getIdentifier(name, "drawable", context.packageName)
                if (id == 0) 0 else loadTexture(id)
            }
        }

        private fun pruneTextures(f: FloorSpec3D) {
            val keep = setOf(f.bdTex, f.gndTex, f.wallTex)
            val it = texCache.entries.iterator()
            while (it.hasNext()) {
                val e = it.next()
                if (e.key !in keep) {
                    if (e.value != 0) GLES20.glDeleteTextures(1, intArrayOf(e.value), 0)
                    it.remove()
                }
            }
        }

        private fun ensureSpotMesh() {
            val f = currentFloor
            val s = targetSpot
            if (lastSpotW != s.width || lastSpotD != s.depth || lastFloorIdx != f.floorIndex) {
                spotMesh = Art.buildTargetSpotMesh(
                    GLES20.GL_TRIANGLES, s.width, s.depth,
                    f.spotColorR, f.spotColorG, f.spotColorB
                )
                lastSpotW = s.width
                lastSpotD = s.depth
                lastFloorIdx = f.floorIndex
            }
        }

        private fun ensureFloorMeshes() {
            val f = currentFloor
            if (meshFloorIdx != f.floorIndex || meshHalf != f.arenaHalfSize) {
                groundMesh = Art.buildGroundMesh(f.arenaHalfSize + 9f, f.tile)
                wallsMesh = Art.buildWallsMesh(
                    GLES20.GL_TRIANGLES, f.arenaHalfSize,
                    f.spotColorR, f.spotColorG, f.spotColorB,
                    f.wallStyle, f.wallH
                )
                wallPanelMesh = Art.buildWallPanelMesh(f.arenaHalfSize, f.wallH, if (f.wallStyle == 5) 0.9f else 0.55f)
                pruneTextures(f)
                meshFloorIdx = f.floorIndex
                meshHalf = f.arenaHalfSize
            }
        }

        private fun playerMesh(model: Int): Mesh3D =
            playerCarCache.getOrPut(model) { CarArt.buildCarMesh(GLES20.GL_TRIANGLES, model) }

        private fun wheelMesh(model: Int): Mesh3D =
            wheelCache.getOrPut(model) { CarArt.buildWheelMesh(GLES20.GL_TRIANGLES, model) }

        private fun obstacleMesh(model: Int, obs: ObstacleCar): Mesh3D {
            val rgb = ((obs.r * 255).toInt() shl 16) or ((obs.g * 255).toInt() shl 8) or (obs.b * 255).toInt()
            val key = (model shl 24) or rgb
            return obstacleMeshCache.getOrPut(key) {
                CarArt.buildCarMesh(GLES20.GL_TRIANGLES, model, obs.r, obs.g, obs.b, true)
            }
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            GLES20.glViewport(0, 0, width, height)
            val ratio = if (height > 0) width.toFloat() / height.toFloat() else 1f
            Matrix.perspectiveM(projMatrix, 0, 54f, ratio, 0.5f, 140f)
            lastFrameNs = System.nanoTime()
        }

        override fun onDrawFrame(gl: GL10?) {
            val now = System.nanoTime()
            val dt = (now - lastFrameNs) / 1_000_000_000f
            lastFrameNs = now

            updateWeather(dt)
            stepPhysics(dt)
            ensureSpotMesh()
            ensureFloorMeshes()
            val lvlNow = currentLevelSpec.levelNumber
            if (lvlNow != cacheLevel) { // free the previous level's obstacle meshes
                obstacleMeshCache.clear()
                cacheLevel = lvlNow
            }
            postInvalidate() // refresh the HUD (timer, sensor, pressed buttons)

            val f = currentFloor
            val fm = wxFogMix
            val fogR = f.bgR + (wxFogR - f.bgR) * fm
            val fogG = f.bgG + (wxFogG - f.bgG) * fm
            val fogB = f.bgB + (wxFogB - f.bgB) * fm
            val flash = lightningFlash
            val lightR = wxLightR + flash * 0.9f
            val lightG = wxLightG + flash * 0.9f
            val lightB = wxLightB + flash * 0.9f
            val topDown = cameraMode == CameraMode.TOP_DOWN
            val fogNear = 26f * wxFogScale + (if (topDown) 18f else 0f)
            val fogFar = fogNear + 49f * wxFogScale
            if (collisionFlashTimer > 0f) {
                GLES20.glClearColor(0.32f, 0.08f, 0.09f, 1.0f)
            } else {
                GLES20.glClearColor(fogR, fogG, fogB, 1.0f)
            }
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

            val yawRad = Math.toRadians(carYawDeg.toDouble())
            val fwdX = sin(yawRad).toFloat()
            val fwdZ = cos(yawRad).toFloat()

            when (cameraMode) {
                CameraMode.FOLLOW -> {
                    val eyeX = carX - fwdX * 8.2f
                    val eyeY = 4.9f
                    val eyeZ = carZ - fwdZ * 8.2f
                    val lookX = carX + fwdX * 3.4f
                    val lookY = 0.95f
                    val lookZ = carZ + fwdZ * 3.4f
                    Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, lookX, lookY, lookZ, 0f, 1f, 0f)
                }
                CameraMode.TOP_DOWN -> {
                    Matrix.setLookAtM(viewMatrix, 0, carX, 19.5f, carZ - 0.01f, carX, 0f, carZ, 0f, 0f, 1f)
                }
            }
            Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

            // ---- textured pass: backdrop panorama + ground
            GLES20.glUseProgram(texProg)
            GLES20.glUniform1i(texSampler, 0)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glUniform3f(texFogColor, fogR, fogG, fogB)
            GLES20.glUniform3f(texLight, lightR, lightG, lightB)

            if (cameraMode == CameraMode.FOLLOW) {
                GLES20.glDisable(GLES20.GL_DEPTH_TEST)
                val bdId = if (f.backdrop == 2) texByName(f.bdTex) else 0
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, if (bdId != 0) bdId else if (f.backdrop == 1) snowTex else noiseTex)
                GLES20.glUniform3f(texTint, f.bdTintR, f.bdTintG, f.bdTintB)
                val bf = fm * 0.8f // backdrop sits at depth w = 1, so this range gives a constant haze of bf
                GLES20.glUniform2f(texFogRange, 1f - bf, 2f - bf)
                GLES20.glUniform2f(texUvOff, -(carYawDeg % 360f) / 360f * 3.6f, 0f) // one screen width per ~100 degrees of turn
                drawTex(backdropMesh, identity)
                GLES20.glEnable(GLES20.GL_DEPTH_TEST)
            }

            val gndId = texByName(f.gndTex)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, if (gndId != 0) gndId else stoneTex)
            GLES20.glUniform3f(texTint, f.groundTintR, f.groundTintG, f.groundTintB)
            GLES20.glUniform2f(texFogRange, fogNear, fogFar)
            GLES20.glUniform2f(texUvOff, 0f, 0f)
            drawTex(groundMesh, vpMatrix)

            // textured wall panels cut from the reference images
            val wallId = texByName(f.wallTex)
            if (wallId != 0) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, wallId)
                GLES20.glUniform3f(texTint, f.wallTintR, f.wallTintG, f.wallTintB)
                drawTex(wallPanelMesh, vpMatrix)
            }

            // ---- lit pass
            GLES20.glUseProgram(litProg)
            GLES20.glUniform3f(litFogColor, fogR, fogG, fogB)
            GLES20.glUniform2f(litFogRange, fogNear, fogFar)
            GLES20.glUniform3f(litLight, lightR, lightG, lightB)

            Matrix.setIdentityM(modelMatrix, 0)
            drawLit(wallsMesh, modelMatrix)

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, targetSpot.x, 0f, targetSpot.z)
            Matrix.rotateM(modelMatrix, 0, targetSpot.yawDeg, 0f, 1f, 0f)
            drawLit(spotMesh, modelMatrix)

            for (bar in barriers) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, bar.x, 0f, bar.z)
                Matrix.rotateM(modelMatrix, 0, bar.yawDeg, 0f, 1f, 0f)
                drawLit(barrierMesh, modelMatrix)
            }

            val lvl = currentLevelSpec.levelNumber
            for ((i, obs) in obstacles.withIndex()) {
                val model = (i * 3 + lvl * 5) % CarArt.MODEL_COUNT
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, obs.x, 0f, obs.z)
                Matrix.rotateM(modelMatrix, 0, obs.yawDeg, 0f, 1f, 0f)
                drawLit(playerShadowMesh, modelMatrix)
                drawLit(obstacleMesh(model, obs), modelMatrix)
            }

            val pm = ((carModel % CarArt.MODEL_COUNT) + CarArt.MODEL_COUNT) % CarArt.MODEL_COUNT
            Matrix.setIdentityM(playerBase, 0)
            Matrix.translateM(playerBase, 0, carX, 0f, carZ)
            Matrix.rotateM(playerBase, 0, carYawDeg, 0f, 1f, 0f)
            drawLit(playerShadowMesh, playerBase)
            drawLit(playerMesh(pm), playerBase)

            val ws = CarArt.wheelSpec(pm)
            val wm = wheelMesh(pm)
            drawWheel(wm, playerBase, -ws[2], ws[0], ws[3], true)
            drawWheel(wm, playerBase, ws[2], ws[0], ws[3], true)
            drawWheel(wm, playerBase, -ws[2], ws[0], ws[4], false)
            drawWheel(wm, playerBase, ws[2], ws[0], ws[4], false)
        }

        private fun drawWheel(mesh: Mesh3D, parent: FloatArray, wx: Float, wy: Float, wz: Float, isFront: Boolean) {
            Matrix.translateM(wheelMatrix, 0, parent, 0, wx, wy, wz)
            if (isFront) {
                Matrix.rotateM(wheelMatrix, 0, steerAngleDeg, 0f, 1f, 0f)
            }
            Matrix.rotateM(wheelMatrix, 0, wheelSpinDeg, 1f, 0f, 0f)
            drawLit(mesh, wheelMatrix)
        }

        private fun drawLit(mesh: Mesh3D, mMat: FloatArray) {
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, mMat, 0)
            GLES20.glUniformMatrix4fv(litMvp, 1, false, mvpMatrix, 0)
            GLES20.glUniformMatrix4fv(litModel, 1, false, mMat, 0)

            val stride = CarArt.STRIDE_FLOATS * 4
            val buf = mesh.vertexBuffer
            buf.position(0)
            GLES20.glEnableVertexAttribArray(0)
            GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, stride, buf)
            buf.position(3)
            GLES20.glEnableVertexAttribArray(1)
            GLES20.glVertexAttribPointer(1, 4, GLES20.GL_FLOAT, false, stride, buf)
            buf.position(7)
            GLES20.glEnableVertexAttribArray(2)
            GLES20.glVertexAttribPointer(2, 3, GLES20.GL_FLOAT, false, stride, buf)

            GLES20.glDrawArrays(mesh.mode, 0, mesh.vertexCount)

            GLES20.glDisableVertexAttribArray(0)
            GLES20.glDisableVertexAttribArray(1)
            GLES20.glDisableVertexAttribArray(2)
        }

        private fun drawTex(mesh: TexMesh, mvp: FloatArray) {
            GLES20.glUniformMatrix4fv(texMvp, 1, false, mvp, 0)
            val stride = 5 * 4
            val buf = mesh.buffer
            buf.position(0)
            GLES20.glEnableVertexAttribArray(0)
            GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, stride, buf)
            buf.position(3)
            GLES20.glEnableVertexAttribArray(1)
            GLES20.glVertexAttribPointer(1, 2, GLES20.GL_FLOAT, false, stride, buf)

            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.count)

            GLES20.glDisableVertexAttribArray(0)
            GLES20.glDisableVertexAttribArray(1)
        }

        private fun compileShader(type: Int, code: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader, code)
            GLES20.glCompileShader(shader)
            val ok = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, ok, 0)
            if (ok[0] == 0) {
                android.util.Log.e("GameView", "Shader error: " + GLES20.glGetShaderInfoLog(shader))
            }
            return shader
        }

        private fun buildProgram(vs: String, fs: String): Int {
            val vShader = compileShader(GLES20.GL_VERTEX_SHADER, vs)
            val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fs)
            return GLES20.glCreateProgram().also { prog ->
                GLES20.glAttachShader(prog, vShader)
                GLES20.glAttachShader(prog, fShader)
                GLES20.glLinkProgram(prog)
            }
        }
    }
}
