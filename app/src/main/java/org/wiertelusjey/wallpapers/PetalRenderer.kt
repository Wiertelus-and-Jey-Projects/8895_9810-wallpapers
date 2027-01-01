package org.wiertelusjey.wallpapers

import android.content.Context
import android.opengl.GLES30.*
import android.opengl.GLSurfaceView
import android.os.SystemClock
import android.util.Log
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.util.concurrent.Executors
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * S20 Reimagined: draw() of petals.html on OpenGL ES 3.0. Shadow map of the front petals,
 * then the far and middle layers small and blurred, then the front petals at full size.
 * The petals come from PetalField.build(), made once per seed on a background thread.
 */
internal class PetalRenderer(context: Context, palette: Int, private val seed: Int) : GLSurfaceView.Renderer {
    private val app = context.applicationContext
    @Volatile private var field: Array<FloatArray>? = null

    private var pp = 0; private var ps = 0; private var pb = 0; private var pc = 0
    private val loc = HashMap<Long, Int>()
    private val meshes = arrayOfNulls<Mesh>(2)
    private var groups: Array<Group>? = null
    private var shadowTex = 0; private var shadowFb = 0; private var empty = 0
    private var layers: Array<Fbo>? = null
    private var width = 1; private var height = 1

    private var time = 0.0
    private var last = 0L
    private val touch = FloatArray(3)
    @Volatile private var touchX = 0f
    @Volatile private var touchY = 0f
    @Volatile private var touchOn = false
    private var vel = 0f
    private var touchOnLast = false
    private val drag = FloatArray(2); private val dragPos = FloatArray(2)
    @Volatile private var gyroX = 0f
    @Volatile private var gyroY = 0f
    private val tilt = FloatArray(2); private val tiltVel = FloatArray(2)
    @Volatile private var gustStart = -1L
    private val gust = FloatArray(2)
    private var flickArmed = true
    /** Whether a shake may change the colours now (the setting can keep them). */
    var canChange: java.util.function.BooleanSupplier? = null
    /** Told the new palette after a change, to keep it. */
    var onChange: java.util.function.IntConsumer? = null
    // colour change as go() in the script: from palette palA to palB, spreading out from the wave point
    private var palA = palette; private var palB = palette; private var mix = 1f
    private val wave = FloatArray(2)
    /** The palette shown or coming; changed by next() on the main thread. */
    @Volatile var target = palette
        private set
    @Volatile private var changeAt = -1L
    @Volatile private var waveX = 0f
    @Volatile private var waveY = 0f
    /** Light palettes change among themselves, dark ones too. */
    private val family = if (PAL_BG[palette].sum() > 1.5f) LIGHT else DARK

    private class Mesh(val vb: Int, val ib: Int, val n: Int)
    private class Group(val ib: Int, val va: IntArray, val n: Int)
    private class Fbo(val t: Int, val f: Int, val d: Int, val w: Int, val h: Int)

    /** Finger in screen pixels; down = still touching. */
    fun touch(x: Float, y: Float, down: Boolean) {
        touchX = x; touchY = y; touchOn = down
    }

    /** The latest gyroscope reading in rad/s, around the screen's x and y axes. */
    fun gyro(x: Float, y: Float) {
        gyroX = x; gyroY = y
        // a shake or quick turn of the wrist brings the next colours, rolling in the way the petals lean
        val gx = y; val gy = -x
        val m = maxOf(kotlin.math.abs(gx), kotlin.math.abs(gy))
        if (m < FLICK_REARM) flickArmed = true
        if (m < FLICK || !flickArmed) return
        if (kotlin.math.abs(gx) > kotlin.math.abs(gy)) next(if (gx > 0) -.6f else .6f, -.45f)
        else next(0f, if (gy > 0) -1.5f else .6f)
    }

    /** Next colours of the same family, spreading out from (x, y) in picture units. */
    private fun next(x: Float, y: Float) {
        val now = SystemClock.uptimeMillis()
        if (changeAt >= 0 && now - changeAt < CHANGE_MS) return
        flickArmed = false
        if (canChange?.asBoolean == false) return
        waveX = x; waveY = y
        target = family[(family.indexOf(target) + 1) % family.size]
        changeAt = now
        onChange?.accept(target)
    }

    /** A big gust over the whole field, as after unlocking. */
    fun gust() {
        gustStart = SystemClock.uptimeMillis()
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // a new context: everything from the last one is gone
        loc.clear(); groups = null; layers = null
        pp = prog(R.raw.s20_petal_vert, R.raw.s20_petal_frag)
        ps = prog(R.raw.s20_petal_vert, R.raw.s20_shadow_frag)
        pb = prog(R.raw.s20_full_vert, R.raw.s20_blur_frag)
        pc = prog(R.raw.s20_full_vert, R.raw.s20_copy_frag)
        meshes[0] = mesh(2, 8); meshes[1] = mesh(2, 5)
        shadowTex = tex(SM, SM, GL_DEPTH_COMPONENT24)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_FUNC, GL_LEQUAL)
        shadowFb = gen { glGenFramebuffers(1, it, 0) }
        glBindFramebuffer(GL_FRAMEBUFFER, shadowFb)
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_2D, shadowTex, 0)
        glDrawBuffers(1, intArrayOf(GL_NONE), 0); glReadBuffer(GL_NONE)
        empty = gen { glGenVertexArrays(1, it, 0) }
        if (field == null) load(app, seed) { field = it }
    }

    override fun onSurfaceChanged(gl: GL10?, w: Int, h: Int) {
        width = w; height = h
        layers?.forEach { glDeleteTextures(1, intArrayOf(it.t), 0); glDeleteFramebuffers(1, intArrayOf(it.f), 0); glDeleteRenderbuffers(1, intArrayOf(it.d), 0) }
        val lw = 540; val lh = (540f * h / w).roundToInt()
        layers = arrayOf(fbo(lw / 2, lh shr 1), fbo(lw / 2, lh shr 1), fbo(lw, lh), fbo(lw, lh))
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = SystemClock.uptimeMillis()
        val dt = if (last == 0L) 0f else min((now - last) / 1000f, .05f)
        last = now
        // the wind repeats after 40 pi seconds (0.55 and 0.9 rad/s), so wrapping there keeps the float exact
        time = (time + dt) % (40 * PI)
        // finger: a soft spring, so the petals go down gently and wobble back slowly
        val on = touchOn
        vel += (((if (on) FINGER else 0f) - touch[2]) * 30 - vel * 5) * dt; touch[2] += vel * dt
        val fx = touchX / width - .5f; val fy = (.5f - touchY / height) * height / width
        if (on && !touchOnLast) { dragPos[0] = fx; dragPos[1] = fy; drag.fill(0f) }
        touchOnLast = on
        if (on && dt > 0f) {
            // the finger's speed, smoothed: the petals are brushed over the way it moves
            val k = 1 - kotlin.math.exp(-dt / .06f)
            val nx = dragPos[0] + (fx - dragPos[0]) * k; val ny = dragPos[1] + (fy - dragPos[1]) * k
            val vx = (nx - dragPos[0]) / dt * .35f; val vy = (ny - dragPos[1]) / dt * .35f
            drag[0] += (vx - drag[0]) * k; drag[1] += (vy - drag[1]) * k
            val l = sqrt(drag[0] * drag[0] + drag[1] * drag[1])
            if (l > 1.2f) { drag[0] *= 1.2f / l; drag[1] *= 1.2f / l }
            dragPos[0] = nx; dragPos[1] = ny
        } else {
            val k = kotlin.math.exp(-dt * 3f); drag[0] *= k; drag[1] *= k
        }
        touch[0] = dragPos[0]; touch[1] = dragPos[1]
        val g = gustStart
        gust[1] = 0f
        if (g >= 0) {
            val u = (now - g) / GUST_MS
            if (u >= 1f) gustStart = -1L
            else if (u > 0f) { gust[0] = -1.7f + u * 3.0f; gust[1] = GUST * sin(u * PI.toFloat()).pow(.3f) }
        }
        // tilt: a spring driven by the gyroscope, the readings get old between events
        val fade = kotlin.math.exp(-dt * 8f)
        gyroX *= fade; gyroY *= fade
        val gx = gyroY; val gy = -gyroX   // turning around y leans them sideways, around x up or down
        for ((i, g) in floatArrayOf(gx, gy).withIndex()) {
            tiltVel[i] += (TILT * g - 30f * tilt[i] - 7f * tiltVel[i]) * dt
            tilt[i] = (tilt[i] + tiltVel[i] * dt).coerceIn(-MAX_TILT, MAX_TILT)
        }
        if (target != palB && mix >= 1f) {
            palA = palB; palB = target; mix = 0f
            wave[0] = waveX; wave[1] = waveY
        }
        if (mix < 1f) mix = min(mix + dt / (CHANGE_MS / 1000f), 1f)
        val f = field
        if (groups == null && f != null) groups = upload(f)
        draw(time.toFloat())
    }

    private fun draw(t: Float) {
        val m = min(max0(mix * 1.3f - .15f), 1f)
        val a = PAL_BG[palA]; val b = PAL_BG[palB]
        val bg = FloatArray(3) { i -> ((1 - m) * a[i].pow(2.2f) + m * b[i].pow(2.2f)).pow(1 / 2.2f) }
        val gs = groups
        if (gs == null) {   // still building
            glBindFramebuffer(GL_FRAMEBUFFER, 0); glViewport(0, 0, width, height)
            glClearColor(bg[0], bg[1], bg[2], 1f); glClear(GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT)
            return
        }
        val L = layers!!
        glEnable(GL_DEPTH_TEST); glDisable(GL_BLEND)
        // 1 shadow map of the front flowers
        glBindTexture(GL_TEXTURE_2D, 0); glBindFramebuffer(GL_FRAMEBUFFER, shadowFb); glViewport(0, 0, SM, SM); glClear(GL_DEPTH_BUFFER_BIT)
        uni(ps, t); glUniformMatrix4fv(u(ps, "uVP"), 1, false, S, 0); petals(gs, 0, 1)
        // 2 far and middle flowers: small pictures, blurred. alpha = coverage (premultiplied)
        glClearColor(0f, 0f, 0f, 0f); glBindTexture(GL_TEXTURE_2D, shadowTex); uni(pp, t); glUniform1f(u(pp, "uUseSh"), 0f)
        for ((k, fb) in arrayOf(2 to L[0], 1 to L[2])) {
            glBindFramebuffer(GL_FRAMEBUFFER, fb.f); glViewport(0, 0, fb.w, fb.h); glClear(GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT); petals(gs, k, 1)
        }
        glDisable(GL_DEPTH_TEST); glBindVertexArray(empty); glUseProgram(pb)
        blur(L[0], L[1], .8f); blur(L[0], L[1], 1.2f); blur(L[2], L[3], .55f)
        // 3 screen
        glBindFramebuffer(GL_FRAMEBUFFER, 0); glViewport(0, 0, width, height); glClearColor(bg[0], bg[1], bg[2], 1f); glClear(GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT)
        glEnable(GL_BLEND); glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA); glUseProgram(pc)
        for (k in intArrayOf(0, 2)) { glBindTexture(GL_TEXTURE_2D, L[k].t); glDrawArrays(GL_TRIANGLES, 0, 3) }
        glDisable(GL_BLEND)
        glEnable(GL_DEPTH_TEST); glBindTexture(GL_TEXTURE_2D, shadowTex); uni(pp, t); glUniform1f(u(pp, "uUseSh"), 1f)
        glUniform1f(u(pp, "uN"), gs[0].n.toFloat()); petals(gs, 0, 0)
    }

    private fun blur(a: Fbo, b: Fbo, r: Float) {
        blurPass(a, b, r / a.w, 0f); blurPass(b, a, 0f, r / a.h)
    }

    private fun blurPass(s: Fbo, d: Fbo, x: Float, y: Float) {
        glBindFramebuffer(GL_FRAMEBUFFER, d.f); glViewport(0, 0, d.w, d.h); glBindTexture(GL_TEXTURE_2D, s.t)
        glUniform2f(u(pb, "d"), x, y); glDrawArrays(GL_TRIANGLES, 0, 3)
    }

    private fun uni(p: Int, t: Float) {
        glUseProgram(p)
        val a = height.toFloat() / width
        glUniformMatrix4fv(u(p, "uVP"), 1, false, floatArrayOf(2f, 0f, 0f, 0f, 0f, 2 / a, 0f, 0f, 0f, 0f, -.38f, 0f, 0f, 0f, -.2f, 1f), 0)
        glUniformMatrix4fv(u(p, "uShadowVP"), 1, false, S, 0); glUniform1f(u(p, "uTime"), t); glUniform1f(u(p, "uMix"), mix); glUniform1f(u(p, "uN"), 0f)
        glUniform3fv(u(p, "uColA"), 11, PAL[palA], 0); glUniform3fv(u(p, "uColB"), 11, PAL[palB], 0)
        glUniform4f(u(p, "uTouch"), touch[0], touch[1], touch[2], 0f); glUniform3f(u(p, "uWave"), wave[0], wave[1], 0f)
        glUniform2f(u(p, "uTilt"), tilt[0], tilt[1]); glUniform2f(u(p, "uDrag"), drag[0], drag[1]); glUniform2f(u(p, "uGust"), gust[0], gust[1])
        glUniform3fv(u(p, "uL"), 1, LD, 0); glUniform3fv(u(p, "uBgA"), 1, PAL_BG[palA], 0); glUniform3fv(u(p, "uBgB"), 1, PAL_BG[palB], 0)
        glUniform1i(u(p, "uShadow"), 0)
    }

    private fun petals(gs: Array<Group>, k: Int, l: Int) {
        if (gs[k].n == 0) return
        glBindVertexArray(gs[k].va[l]); glDrawElementsInstanced(GL_TRIANGLES, meshes[l]!!.n, GL_UNSIGNED_SHORT, 0, gs[k].n)
    }

    private fun upload(f: Array<FloatArray>) = Array(3) { k ->
        val ib = gen { glGenBuffers(1, it, 0) }
        glBindVertexArray(0); glBindBuffer(GL_ARRAY_BUFFER, ib)
        glBufferData(GL_ARRAY_BUFFER, f[k].size * 4, floats(f[k]), GL_STATIC_DRAW)
        val va = IntArray(2) { l ->
            val m = meshes[l]!!
            val v = gen { glGenVertexArrays(1, it, 0) }
            glBindVertexArray(v)
            glBindBuffer(GL_ARRAY_BUFFER, m.vb); glEnableVertexAttribArray(0); glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, 0)
            glBindBuffer(GL_ARRAY_BUFFER, ib)
            for (i in 0 until 5) { glEnableVertexAttribArray(i + 1); glVertexAttribPointer(i + 1, 4, GL_FLOAT, false, 80, i * 16); glVertexAttribDivisor(i + 1, 1) }
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, m.ib)
            v
        }
        glBindVertexArray(0)
        Group(ib, va, f[k].size / PetalField.FLOATS)
    }

    // petal mesh, two levels of detail
    private fun mesh(nx: Int, ny: Int): Mesh {
        val v = ArrayList<Float>(); val ix = ArrayList<Short>()
        for (j in 0..ny) for (i in 0..nx) {
            val y = j.toDouble() / ny
            v.add((i.toDouble() / nx * 2 - 1).toFloat()); v.add((if (y < .5) y * 1.44 else .72 + .28 * sin((y - .5) / .5 * PI / 2)).toFloat())
        }
        for (j in 0 until ny) for (i in 0 until nx) {
            val a = j * (nx + 1) + i
            for (x in intArrayOf(a, a + 1, a + nx + 1, a + 1, a + nx + 2, a + nx + 1)) ix.add(x.toShort())
        }
        val vb = gen { glGenBuffers(1, it, 0) }; val ib = gen { glGenBuffers(1, it, 0) }
        glBindVertexArray(0)
        glBindBuffer(GL_ARRAY_BUFFER, vb); glBufferData(GL_ARRAY_BUFFER, v.size * 4, floats(v.toFloatArray()), GL_STATIC_DRAW)
        val ibuf = ByteBuffer.allocateDirect(ix.size * 2).order(ByteOrder.nativeOrder()).asShortBuffer().put(ix.toShortArray()).position(0)
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ib); glBufferData(GL_ELEMENT_ARRAY_BUFFER, ix.size * 2, ibuf, GL_STATIC_DRAW)
        return Mesh(vb, ib, ix.size)
    }

    private fun tex(w: Int, h: Int, format: Int): Int {
        val x = gen { glGenTextures(1, it, 0) }
        glBindTexture(GL_TEXTURE_2D, x); glTexStorage2D(GL_TEXTURE_2D, 1, format, w, h)
        for (k in intArrayOf(GL_TEXTURE_MIN_FILTER, GL_TEXTURE_MAG_FILTER)) glTexParameteri(GL_TEXTURE_2D, k, GL_LINEAR)
        for (k in intArrayOf(GL_TEXTURE_WRAP_S, GL_TEXTURE_WRAP_T)) glTexParameteri(GL_TEXTURE_2D, k, GL_CLAMP_TO_EDGE)
        return x
    }

    private fun fbo(w: Int, h: Int): Fbo {
        val t = tex(w, h, GL_RGBA8); val f = gen { glGenFramebuffers(1, it, 0) }; val d = gen { glGenRenderbuffers(1, it, 0) }
        glBindFramebuffer(GL_FRAMEBUFFER, f); glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, t, 0)
        glBindRenderbuffer(GL_RENDERBUFFER, d); glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT16, w, h)
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, d)
        return Fbo(t, f, d, w, h)
    }

    private fun prog(vs: Int, fs: Int): Int {
        val p = glCreateProgram()
        glAttachShader(p, shader(GL_VERTEX_SHADER, vs)); glAttachShader(p, shader(GL_FRAGMENT_SHADER, fs)); glLinkProgram(p)
        val ok = IntArray(1); glGetProgramiv(p, GL_LINK_STATUS, ok, 0)
        if (ok[0] == 0) throw RuntimeException(glGetProgramInfoLog(p))
        return p
    }

    private fun shader(type: Int, res: Int): Int {
        val x = glCreateShader(type)
        glShaderSource(x, app.resources.openRawResource(res).use { String(it.readBytes()) }); glCompileShader(x)
        val ok = IntArray(1); glGetShaderiv(x, GL_COMPILE_STATUS, ok, 0)
        if (ok[0] == 0) throw RuntimeException(glGetShaderInfoLog(x))
        return x
    }

    private fun u(p: Int, n: String) = loc.getOrPut((p.toLong() shl 32) or n.hashCode().toLong().and(0xffffffffL)) { glGetUniformLocation(p, n) }

    companion object {
        private const val SM = 1024
        private const val GUST_MS = 1800f
        /** Strength of the unlock gust and of a finger. */
        private const val GUST = .8f
        private const val FINGER = .85f
        /** rad/s of a quick turn that changes the colours, and below which the next one can come. */
        private const val FLICK = 3.5f
        private const val FLICK_REARM = 1f
        private val LIGHT = intArrayOf(0, 1, 2, 4, 6)
        private val DARK = intArrayOf(3, 5)

        /** Whether two palettes are both light or both dark. */
        @JvmStatic
        fun sameFamily(a: Int, b: Int) = (a in LIGHT) == (b in LIGHT)
        /** How long a colour change takes, as in the script. */
        private const val CHANGE_MS = 1600L
        private const val TILT = 6f
        private const val MAX_TILT = .45f
        /** Bump when build() changes, so old caches are not used. */
        private const val CACHE_VERSION = 1

        private fun hex(h: String) = FloatArray(3) { i -> h.substring(i * 2, i * 2 + 2).toInt(16) / 255f }

        // slots: 0 hero core 1 hero edge 2 dark mid 3 light mid 4 accent 5 ridge 6 front 7 pale front 8 cool 9 far 10 deep
        // 0 = Violet (the S20's white video), 3 = Night (the black one)
        private val PAL_SRC = arrayOf(
            "e7e4ee" to "5c3bd0 6f1fb4 7d4390 c486c0 ab3ab6 c93a90 dabdf0 f2d0e8 7f9ae6 dccfe4 260b48",
            "e1e6f0" to "25b6d2 1257c6 17688a 5fb2bc d9c84c 2f8fdc a9def6 dcefd8 4fa6ba bcdde0 00294a",
            "efe0e4" to "ff6c12 8b3cc4 7450a4 a98bcb 8a5dc2 e80c30 ff3c6c f6d2e0 e88ea6 e6c6d6 4a0a30",
            "030306" to "2a4cff 6a18d8 17256e 3a58b0 e0249a 8a1cff 4fb4ff a8c8ff 10a0b8 1c2c60 02031c",
            "f3ead9" to "f2b632 c8741c 7a5a3c cfae84 f6e0a0 b0482a f2dcb4 fbf3e2 8fa08a e8d8bc 3c1a10",
            "0a0e0b" to "a8d84a 2c8a4a 1e4a38 5c8f6a f0e07a 2a7a70 bfe6a8 e6f4d2 4a90a0 2a4a3c 02150f",
            "e8e8ea" to "2a2a2e 18181b 55555a a0a0a6 c9302c 3a3a40 d8d8dc f2f2f4 88888e d4d4d8 101018")
        const val VIOLET = 0
        const val NIGHT = 3
        private val PAL = Array(PAL_SRC.size) { i -> PAL_SRC[i].second.split(" ").flatMap { hex(it).asList() }.toFloatArray() }
        private val PAL_BG = Array(PAL_SRC.size) { i -> hex(PAL_SRC[i].first) }

        private fun nrm(a: FloatArray): FloatArray { val l = sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]); return floatArrayOf(a[0] / l, a[1] / l, a[2] / l) }
        private fun dot(a: FloatArray, b: FloatArray) = a[0] * b[0] + a[1] * b[1] + a[2] * b[2]
        private fun cross(a: FloatArray, b: FloatArray) = floatArrayOf(a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
        private fun max0(x: Float) = if (x > 0) x else 0f

        private val LD = nrm(floatArrayOf(-.30f, .62f, .78f))
        private val LX = nrm(cross(floatArrayOf(0f, 1f, 0f), LD))
        private val LY = cross(LD, LX)
        // shadow camera looks at (0,-.55,.2)
        private val SC = floatArrayOf(0f, -.55f, .2f)
        private val S = floatArrayOf(LX[0] / .78f, LY[0] / 1.02f, -LD[0] / 1.6f, 0f, LX[1] / .78f, LY[1] / 1.02f, -LD[1] / 1.6f, 0f,
            LX[2] / .78f, LY[2] / 1.02f, -LD[2] / 1.6f, 0f, -dot(LX, SC) / .78f, -dot(LY, SC) / 1.02f, dot(LD, SC) / 1.6f, 1f)

        private inline fun gen(f: (IntArray) -> Unit): Int { val a = IntArray(1); f(a); return a[0] }
        private fun floats(a: FloatArray) = ByteBuffer.allocateDirect(a.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().put(a).position(0)

        // build() takes seconds, so it runs once per seed: in memory for this process, on disk for the next one
        private val cache = HashMap<Int, Array<FloatArray>>()
        private val builder = Executors.newSingleThreadExecutor { Thread(it, "petals").apply { priority = Thread.MIN_PRIORITY } }

        fun load(context: Context, seed: Int, done: (Array<FloatArray>) -> Unit) {
            builder.execute {
                val f = synchronized(cache) { cache[seed] } ?: run {
                    val file = File(context.cacheDir, "petals-$CACHE_VERSION-$seed.bin")
                    val t0 = SystemClock.uptimeMillis()
                    val made = read(file) ?: PetalField.build(seed).also { write(file, it) }
                    Log.i("PetalRenderer", "seed $seed: ${made.map { it.size / PetalField.FLOATS }} petals in ${SystemClock.uptimeMillis() - t0} ms")
                    synchronized(cache) { cache[seed] = made }
                    made
                }
                done(f)
            }
        }

        private fun read(file: File): Array<FloatArray>? = try {
            RandomAccessFile(file, "r").use { r ->
                val b = r.channel.map(FileChannel.MapMode.READ_ONLY, 0, r.length()).order(ByteOrder.LITTLE_ENDIAN)
                Array(3) { FloatArray(b.getInt()).also { a -> b.asFloatBuffer().get(a); b.position(b.position() + a.size * 4) } }
            }
        } catch (e: Exception) { null }

        private fun write(file: File, f: Array<FloatArray>) {
            val part = File(file.path + ".part")
            try {
                RandomAccessFile(part, "rw").use { r ->
                    val b = ByteBuffer.allocate(12 + f.sumOf { it.size } * 4).order(ByteOrder.LITTLE_ENDIAN)
                    for (a in f) { b.putInt(a.size); b.asFloatBuffer().put(a); b.position(b.position() + a.size * 4) }
                    b.flip(); r.channel.write(b)
                }
                part.renameTo(file)
            } catch (e: Exception) { Log.w("PetalRenderer", e) }
        }

        /** RGB 8-8-8, 24-bit depth, 4x MSAA, ES 3. Falls back to no MSAA, then 16-bit depth. */
        @JvmField
        val CONFIG = GLSurfaceView.EGLConfigChooser { egl, display -> choose(egl, display) }

        private fun choose(egl: EGL10, display: EGLDisplay): EGLConfig {
            for ((depth, samples) in arrayOf(24 to 4, 24 to 0, 16 to 0)) {
                val attr = intArrayOf(EGL10.EGL_RED_SIZE, 8, EGL10.EGL_GREEN_SIZE, 8, EGL10.EGL_BLUE_SIZE, 8, EGL10.EGL_DEPTH_SIZE, depth,
                    EGL10.EGL_SAMPLE_BUFFERS, if (samples > 0) 1 else 0, EGL10.EGL_SAMPLES, samples,
                    EGL10.EGL_RENDERABLE_TYPE, 0x40 /* EGL_OPENGL_ES3_BIT_KHR */, EGL10.EGL_NONE)
                val out = arrayOfNulls<EGLConfig>(1); val n = IntArray(1)
                if (egl.eglChooseConfig(display, attr, out, 1, n) && n[0] > 0) return out[0]!!
            }
            throw IllegalArgumentException("no OpenGL ES 3 config")
        }
    }
}
