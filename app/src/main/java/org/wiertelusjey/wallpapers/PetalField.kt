package org.wiertelusjey.wallpapers

import kotlin.math.acos
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The petal landscape of the S20 wallpaper: build() and order() of petals.html, 1:1.
 * Each petal is 20 numbers, the 5 vec4 of the vertex shader (iP, iN, iT, iC, iS).
 * Math.imul is a plain Int multiply and >>> is ushr, so a seed gives the same petals.
 */
internal object PetalField {
    const val FLOATS = 20

    // bumps in the petal landscape: x,y in pixels of a 720x1600 picture, depth, radius, pole(x,y,z) = the point the petals lean away from, petal size, core slot, edge slot, height
    private val BALLS = arrayOf(
        doubleArrayOf(235.0, 845.0, 0.0, 142.0, .35, .05, 1.0, 1.0, 0.0, 1.0, .42), doubleArrayOf(95.0, 960.0, 0.0, 120.0, .9, .7, .8, .9, 1.0, 3.0, 0.0),
        doubleArrayOf(500.0, 860.0, 0.0, 135.0, .5, .7, .9, .8, 2.0, 2.0, 0.0), doubleArrayOf(660.0, 930.0, 0.0, 120.0, .2, .9, .9, .85, 3.0, 2.0, 0.0),
        doubleArrayOf(360.0, 1000.0, 0.0, 100.0, -.3, .9, 1.0, .8, 2.0, 3.0, -.1), doubleArrayOf(590.0, 1030.0, 0.0, 110.0, -.5, .6, .9, .8, 3.0, 3.0, -.1),
        doubleArrayOf(30.0, 1110.0, 0.0, 140.0, .1, 1.0, .7, .95, 3.0, 2.0, .05), doubleArrayOf(240.0, 1120.0, 0.0, 125.0, .05, .95, .75, .95, 4.0, 1.0, .1),
        doubleArrayOf(425.0, 1100.0, 0.0, 85.0, .1, .8, 1.0, .85, 8.0, 8.0, 0.0), doubleArrayOf(610.0, 1170.0, 0.0, 150.0, 1.3, 1.0, .05, 1.05, 5.0, 5.0, .15),
        doubleArrayOf(490.0, 1270.0, 0.0, 120.0, 1.0, .8, .6, 1.0, 6.0, 5.0, .05), doubleArrayOf(690.0, 1230.0, 0.0, 110.0, .3, .9, 1.0, 1.15, 7.0, 8.0, .1),
        doubleArrayOf(10.0, 890.0, 0.0, 110.0, 1.2, .8, .2, .9, 1.0, 2.0, 0.0),
        doubleArrayOf(110.0, 1400.0, 0.0, 150.0, .25, .5, 1.0, 1.2, 7.0, 8.0, .1), doubleArrayOf(285.0, 1470.0, 0.0, 150.0, .5, .8, .8, 1.05, 3.0, 5.0, 0.0),
        doubleArrayOf(585.0, 1420.0, 0.0, 160.0, .3, .9, .8, 1.1, 6.0, 3.0, .05), doubleArrayOf(20.0, 1550.0, 0.0, 130.0, .5, .3, 1.0, 1.25, 7.0, 8.0, .1),
        doubleArrayOf(440.0, 1400.0, 0.0, 110.0, -.5, .8, .9, 1.0, 3.0, 6.0, -.1), doubleArrayOf(690.0, 1560.0, 0.0, 140.0, -.4, .8, .9, 1.1, 6.0, 3.0, .05),
        doubleArrayOf(440.0, 1580.0, 0.0, 130.0, .4, .6, 1.0, 1.1, 3.0, 7.0, .05), doubleArrayOf(20.0, 1270.0, 0.0, 100.0, .7, .8, .7, 1.0, 8.0, 7.0, .05),
        doubleArrayOf(310.0, 1290.0, 0.0, 110.0, .5, 1.1, .5, .95, 2.0, 4.0, -.1), doubleArrayOf(150.0, 1240.0, 0.0, 90.0, .7, .8, .7, .95, 1.0, 2.0, -.1),
        doubleArrayOf(560.0, 690.0, -.75, 150.0, 1.2, .9, .1, .9, 2.0, 1.0, 9.0), doubleArrayOf(340.0, 640.0, -.85, 120.0, .3, .9, .9, .75, 9.0, 3.0, 9.0),
        doubleArrayOf(330.0, 530.0, -1.0, 95.0, .2, .7, 1.0, .75, 9.0, 8.0, 9.0), doubleArrayOf(690.0, 650.0, -.85, 150.0, 1.0, .8, .3, .8, 8.0, 2.0, 9.0),
        doubleArrayOf(440.0, 600.0, -.95, 110.0, .8, .8, .6, .75, 3.0, 9.0, 9.0), doubleArrayOf(440.0, 730.0, -.6, 120.0, .6, .9, .7, .85, 2.0, 2.0, 9.0),
        doubleArrayOf(690.0, 790.0, -.55, 130.0, .4, .9, .8, .85, 3.0, 8.0, 9.0),
        doubleArrayOf(540.0, 420.0, -1.5, 175.0, .7, .8, .6, .85, 9.0, 3.0, 9.0), doubleArrayOf(690.0, 290.0, -1.7, 165.0, .9, .7, .5, .85, 4.0, 9.0, 9.0),
        doubleArrayOf(630.0, 540.0, -1.35, 140.0, .9, .8, .4, .85, 3.0, 5.0, 9.0), doubleArrayOf(460.0, 340.0, -1.6, 105.0, .6, .8, .7, .85, 9.0, 3.0, 9.0),
        doubleArrayOf(700.0, 430.0, -1.5, 120.0, .8, .8, .5, .85, 5.0, 9.0, 9.0))

    private fun ground(y: Double) = .40 - (y + 1.1) * .45   // the slope the front bumps sit on

    private class Ball(
        val x: Double, val y: Double, val z: Double, val r: Double,
        val px: Double, val py: Double, val pz: Double, val s: Double, val a: Int, val b: Int, val g: Int,
    ) {
        var D = 0.0
    }

    private fun nrm(a: DoubleArray): DoubleArray {
        val l = sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2])
        return doubleArrayOf(a[0] / l, a[1] / l, a[2] / l)
    }

    private fun dot(a: DoubleArray, b: DoubleArray) = a[0] * b[0] + a[1] * b[1] + a[2] * b[2]
    private fun cross(a: DoubleArray, b: DoubleArray) =
        doubleArrayOf(a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
    private fun add(a: DoubleArray, b: DoubleArray, k: Double) = doubleArrayOf(a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k)

    /** JavaScript's Math.round: halves go up. */
    private fun round(x: Double) = floor(x + .5).toInt()

    /** The three layers: 0 front (sorted by order()), 1 middle, 2 far. */
    fun build(seed: Int): Array<FloatArray> {
        var s = seed * 7919 + 13
        fun R(): Double {
            s += 0x6D2B79F5
            var t = (s xor (s ushr 15)) * (1 or s)
            t = (t + (t xor (t ushr 7)) * (61 or t)) xor t
            return ((t xor (t ushr 14)).toLong() and 0xffffffffL).toDouble() / 4294967296.0
        }
        fun J(k: Double) = (R() * 2 - 1) * k

        val first = seed == 1
        val B = BALLS.map { b ->
            val x = b[0] / 720 - .5 + (if (first) 0.0 else J(.08))
            val y = (800 - b[1]) / 720 + (if (first) 0.0 else J(.05))
            val r = b[3] / 720 * (if (first) 1.0 else 1 + J(.16))
            val g = if (b[10] < 9) 0 else if (b[2] > -1.2) 1 else 2
            val p = nrm(doubleArrayOf(b[4] + (if (first) 0.0 else J(.5)), b[5] + (if (first) 0.0 else J(.4)), b[6]))
            Ball(x, y, if (g != 0) b[2] else ground(y) + (b[10] - .38) * r, r, p[0], p[1], p[2],
                b[7] * (if (first) 1.0 else 1 + J(.1)), b[8].toInt(), b[9].toInt(), g)
        }
        val o1 = J(3.0)
        val o2 = J(3.0)
        val K = .05
        val GN = doubleArrayOf(0.0, .4104, .9119)
        // F in the script
        var Ff = 0.0
        val Fn = DoubleArray(3)
        val Ft = DoubleArray(3)
        var Fb: Ball? = null
        var Fc: Ball? = null
        var Fwb = 0.0
        var Fwc = 0.0
        var Fwp = 0.0

        // distance to one connected hilly surface (smooth union of all bumps and the slope, plus soft noise).
        // full: also the normal, the blended lean direction and the two strongest bumps
        fun field(x: Double, y: Double, z: Double, G: List<Ball>, g: Int, full: Boolean) {
            var w = 0.0
            var m = 1e9
            for (o in G) {
                val a = x - o.x
                val b = y - o.y
                val c = z - o.z
                o.D = sqrt(a * a + b * b + c * c)
                val d = o.D - o.r
                if (d < m) m = d
            }
            val pl = if (g != 0) 1e9 else (z - ground(y)) * GN[2]
            if (pl < m) m = pl
            var nx = 0.0; var ny = 0.0; var nz = 0.0; var tx = 0.0; var ty = 0.0; var tz = 0.0
            var wb = 0.0; var wc = 0.0
            var B1: Ball? = null
            var B2: Ball? = null
            for (o in G) {
                val q = (m - o.D + o.r) / K
                if (q < -7) continue
                val e = exp(q)
                w += e
                if (!full) continue
                val a = (x - o.x) / o.D
                val b = (y - o.y) / o.D
                val c = (z - o.z) / o.D
                val k = a * o.px + b * o.py + c * o.pz
                nx += a * e; ny += b * e; nz += c * e
                tx += (a * k - o.px) * e; ty += (b * k - o.py) * e; tz += (c * k - o.pz) * e
                if (e > wb) { wc = wb; B2 = B1; wb = e; B1 = o } else if (e > wc) { wc = e; B2 = o }
            }
            var wp = 0.0
            if (g == 0) { wp = exp((m - pl) / K); w += wp }
            Ff = m - K * ln(w) - (if (g != 0) .034 else .016) * sin(x * 19 + o1 + y * 7) * sin(y * 17 + o2 - x * 5)
            if (full) {
                ny += GN[1] * wp; nz += GN[2] * wp
                val l = sqrt(nx * nx + ny * ny + nz * nz)
                Fn[0] = nx / l; Fn[1] = ny / l; Fn[2] = nz / l
                val u = sin(x * 9 + o1) * .8
                tx += (-.45 + u) * wp * .6; ty += -.9 * wp * .6; tz += .2 * wp * .6
                Ft[0] = tx / w; Ft[1] = ty / w; Ft[2] = tz / w
                Fb = B1; Fc = B2; Fwb = wb; Fwc = wc; Fwp = wp
            }
        }

        val BB = Ball(0.0, 0.0, 0.0, 0.0, 0.0, .5, .86, .9, 2, 3, 0)
        val out = arrayOf(ArrayList<Pair<Double, List<DoubleArray>>>(), ArrayList(), ArrayList())

        // move a point onto the surface and grow a petal there
        fun put(x0: Double, y0: Double, z0: Double, G: List<Ball>, g: Int, b: Ball?, list: MutableList<DoubleArray>) {
            var x = x0; var y = y0; var z = z0
            for (k in 0 until 3) {
                field(x, y, z, G, g, true)
                if (k == 0 && b != null && Fb !== b) return
                x -= Fn[0] * Ff; y -= Fn[1] * Ff; z -= Fn[2] * Ff
            }
            if (x < -.64 || x > .64 || y < -1.25) return
            if (g == 0 && y > .02 && (b == null || Fwp > Fwb)) return
            field(x, y, z, G, g, true)
            if (if (b != null) Fb !== b || Fwp > Fwb else Fwp < Fwb) return
            val N = Fn.copyOf()
            if (N[2] < -.35) return
            val b1 = Fb ?: BB
            val b2 = Fc
            val mixw = if (b2 != null) Fwc / Fwb else 0.0
            var t = Ft.copyOf()
            t = add(t, N, -dot(t, N))
            val fl = sqrt(dot(t, t))
            if (fl < .35) t = add(t, doubleArrayOf(J(1.0), J(1.0), J(1.0)), .35)
            t = nrm(add(t, N, -dot(t, N)))
            t = nrm(add(t, cross(N, t), J(.34)))
            var oc = 0.0
            for ((h, a) in arrayOf(.05 to .6, .11 to .8, .22 to .8)) {
                field(x + N[0] * h, y + N[1] * h, z + N[2] * h, G, g, false)
                oc += max(h - Ff, 0.0) / h * a
            }
            val pole = acos(min(max(b1.px * N[0] + b1.py * N[1] + b1.pz * N[2], -1.0), 1.0))
            val lean = .66 + min(pole * .26, .36) + J(.17)
            val L = .095 * b1.s
            val ao = exp(-oc * 1.5) * (.55 + .45 * (N[1] * .5 + .5)) *
                (if (g != 0) 1.0 else if (b === B[0]) 1.0 else .60 + min(max(-y - .34, 0.0), .5) * .95)
            val e = b != null && (pole - .8) * 1.2 + J(.45) > 0          // colour: core, edge, or the neighbour's
            val nb = b2 != null && mixw + J(.5) > .5
            list.add(doubleArrayOf(x, y, z, L * (1 + J(.2)), N[0], N[1], N[2], R(), t[0], t[1], t[2], lean,
                (if (e) b1.b else b1.a).toDouble(), (if (nb) b2!!.a else if (e) b1.a else b1.b).toDouble(),
                if (nb) .3 + R() * .5 else R() * .22, min(ao, 1.1), L * (.222 + J(.03)), .25 + R() * .5, J(.3), R()))
        }

        for (b in B) {
            val G = B.filter { o ->
                val dx = o.x - b.x; val dy = o.y - b.y; val dz = o.z - b.z
                o.g == b.g && sqrt(dx * dx + dy * dy + dz * dz) < o.r + b.r + .3
            }
            val rr = b.r / .2
            val n = round(1750 * (rr * rr) / (b.s * b.s) * (if (b.g != 0) .85 else 1.0))
            val list = ArrayList<DoubleArray>()
            val ax = doubleArrayOf(b.px, b.py, b.pz)
            val u = nrm(cross(if (kotlin.math.abs(ax[1]) > .9) doubleArrayOf(1.0, 0.0, 0.0) else doubleArrayOf(0.0, 1.0, 0.0), ax))
            val w = cross(ax, u)
            for (i in 0 until n) {
                val z = 1 - (i + .5) / n * 1.8
                val ph = i * 2.399963 + J(.25)
                val q = sqrt(max(1 - z * z, 0.0))
                val c = q * cos(ph)
                val d = q * sin(ph)
                val N = DoubleArray(3) { k -> ax[k] * z + u[k] * c + w[k] * d }
                if (N[2] < -.5) continue
                put(b.x + N[0] * b.r, b.y + N[1] * b.r, b.z + N[2] * b.r, G, b.g, b, list)
            }
            for (i in 0 until (if (b.g != 0) 14 else 8)) {
                val a = R() * 6.28
                list.add(doubleArrayOf(b.x + J(b.r * .5), b.y + J(b.r * .5), b.z - (if (b.g != 0) .02 else -.1 * b.r),
                    b.r * (if (b.g != 0) .9 else .55), 0.0, 0.0, 1.0, R(), cos(a), sin(a), 0.0, 1.45, b.a.toDouble(), b.b.toDouble(),
                    R(), if (b.g != 0) .30 else .04, b.r * (if (b.g != 0) .45 else .4), .3, 0.0, .5))
            }
            if (b.g == 0) for (i in 0 until 9) {   // dark backing, closes holes in the flower
                val a = i * .698
                list.add(doubleArrayOf(b.x, b.y, b.z - .3 * b.r, b.r * .88, 0.0, 0.0, 1.0, R(), cos(a), sin(a), 0.0, 1.45,
                    b.a.toDouble(), b.b.toDouble(), .5, .04, max(b.r * .36, .046), .3, 0.0, .5))
            }
            list.sortWith { p, q -> q[2].compareTo(p[2]) }   // stable, like Array.prototype.sort
            out[b.g].add(b.z to list)
        }
        run {
            val G = B.filter { it.g == 0 }
            val l = ArrayList<DoubleArray>()
            val h = .0235
            var y = -1.25
            while (y < .02) {
                var x = -.62
                while (x < .62) {
                    val X = x + J(h * .5)
                    val Y = y + J(h * .5)
                    put(X, Y, ground(Y), G, 0, null, l)
                    x += h
                }
                y += h
            }
            l.sortWith { p, q -> q[2].compareTo(p[2]) }
            out[0].add(-5.0 to l)
            val k = ArrayList<DoubleArray>()   // dark ground, closes the gaps
            for (i in 0 until 80) {
                val a = R() * 6.28
                val yy = -.34 - R() * .9
                k.add(doubleArrayOf(J(.6), yy, ground(yy) - .16, .34, 0.0, 0.0, 1.0, R(), cos(a), sin(a), 0.0, 1.45,
                    2.0, if (i % 3 != 0) 2.0 else 1.0, R(), .05, .13, .3, 0.0, .5))
            }
            for (x in doubleArrayOf(-.5, -.42, .5)) {
                k.add(doubleArrayOf(x, -.2, ground(-.2) - .2, .34, 0.0, 0.0, 1.0, R(), 0.0, -1.0, 0.0, 1.45, 2.0, 1.0, R(),
                    .05, .1, .3, 0.0, .5))
            }
            out[0].add(-9.0 to k)
        }
        return Array(3) { k ->
            val o = out[k]
            o.sortWith { a, b -> b.first.compareTo(a.first) }
            val all = o.flatMap { it.second }
            val sorted = if (k != 0) all else order(all)
            val f = FloatArray(sorted.size * FLOATS)
            for ((i, p) in sorted.withIndex()) for (j in 0 until FLOATS) f[i * FLOATS + j] = p[j].toFloat()
            f
        }
    }

    // Sort petals so that each one is completely above or below its neighbours: lay all petals on a grid, look which one is
    // on top in every cell, let the cells vote for each pair, then take petals from the top down.
    private fun order(P: List<DoubleArray>): List<DoubleArray> {
        val n = P.size
        val H = .0056; val X0 = -.66; val Y0 = -1.3; val W = 236; val HH = 268; val NC = W * HH; val cap = 1 shl 22
        val cC = IntArray(cap); val cP = IntArray(cap); val cZ = FloatArray(cap)
        var m = 0
        val st = IntArray(NC) { -1 }; val at = IntArray(NC); val num = IntArray(NC)
        for (i in 0 until n) {
            val p = P[i]
            val L = p[3]; val nx = p[4]; val ny = p[5]; val nz = p[6]; val r = p[7]; val tx = p[8]; val ty = p[9]; val tz = p[10]
            val le = p[11]; val hw = p[16]; val be = p[17]; val tw = p[18]
            val nv = ceil(L / H * 1.25).toInt(); val nu = ceil(hw * 2 / H * 1.25).toInt()
            val sl = sin(le); val cl = cos(le)
            for (j in 0..nv) {
                val v = j.toDouble() / nv; val a = le + be * v; val sa = sin(a); val ca = cos(a)
                val A = (sa - sl) / be * L; val Bv = (cl - ca) / be * L
                val Tx = nx * ca + tx * sa; val Ty = ny * ca + ty * sa; val Tz = nz * ca + tz * sa
                var Nx = nx * sa - tx * ca; var Ny = ny * sa - ty * ca; var Nz = nz * sa - tz * ca
                val Sx = Ty * Nz - Tz * Ny; val Sy = Tz * Nx - Tx * Nz; val Sz = Tx * Ny - Ty * Nx
                val c = cos(tw * v); val s = sin(tw * v)
                val Ux = Sx * c + Nx * s; val Uy = Sy * c + Ny * s; val Uz = Sz * c + Nz * s
                Nx = Nx * c - Sx * s; Ny = Ny * c - Sy * s; Nz = Nz * c - Sz * s
                val tip = max((v - .72) / .28, 0.0); val q = min(v / .75, 1.0)
                val wd = (.62 + .38 * q * q * (3 - 2 * q)) * sqrt(1 - tip * tip * .985) * hw
                val cu = (.10 + .16 * p[19]) * (1 - .5 * v) / hw; val rp = sin(v * 5 + r * 20) * .025 * hw
                for (k in 0..nu) {
                    val g = k.toDouble() / nu * 2 - 1; val x = g * wd; val h = cu * x * x + rp * g
                    val gx = ((p[0] + nx * A + tx * Bv + Ux * x + Nx * h - X0) / H).toInt()   // |0 truncates like toInt()
                    val gy = ((p[1] + ny * A + ty * Bv + Uy * x + Ny * h - Y0) / H).toInt()
                    if (gx < 0 || gy < 0 || gx >= W || gy >= HH) continue
                    val z = p[2] + nz * A + tz * Bv + Uz * x + Nz * h; val C = gy * W + gx
                    if (st[C] == i) { if (z > cZ[at[C]]) cZ[at[C]] = z.toFloat(); continue }
                    if (m == cap) continue
                    st[C] = i; at[C] = m; cC[m] = C; cP[m] = i; cZ[m++] = z.toFloat(); num[C]++
                }
            }
        }
        val s0 = IntArray(NC + 1)
        for (i in 0 until NC) s0[i + 1] = s0[i] + num[i]
        val w = s0.copyOf(); val l = IntArray(m)
        for (i in 0 until m) {   // each cell: top to bottom
            var a = w[cC[i]]++; val b = s0[cC[i]]
            while (a > b && cZ[l[a - 1]] < cZ[i]) { l[a] = l[a - 1]; a-- }
            l[a] = i
        }
        // petals that never reach the top three layers stay at the very back
        val vis = BooleanArray(n); val vc = IntArray(n)
        for (c in 0 until NC) {
            var i = s0[c]
            while (i < s0[c + 1] && i < s0[c] + 3) { if (++vc[cP[l[i]]] > 1) vis[cP[l[i]]] = true; i++ }
        }
        val E = 1 shl 21; val K = LongArray(E) { -1L }; val V = IntArray(E); val ks = IntArrayList()
        for (c in 0 until NC) {
            var i = s0[c]; var d = 0
            while (i < s0[c + 1] - 1 && d < 3) {
                if (!vis[cP[l[i]]]) { i++; continue }
                d++
                for (j in i + 1 until s0[c + 1]) {
                    var a = cP[l[i]]; var b = cP[l[j]]; var g = 4 - d
                    if (!vis[b]) continue
                    if (a > b) { val t = a; a = b; b = t; g = -g }
                    val key = a.toLong() * n + b
                    var h = ((a * 73856093) xor (b * 19349663)) * 0x9E3779B1.toInt() ushr 11
                    while (K[h] != -1L && K[h] != key) h = (h + 1) and (E - 1)
                    if (K[h] == -1L) { K[h] = key; ks.add(h) }
                    V[h] += g
                }
                i++
            }
        }
        val deg = IntArray(n + 1); val ab = IntArray(n)
        for (x in 0 until ks.size) {
            val h = ks[x]; val a = (K[h] / n).toInt(); val b = (K[h] - a.toLong() * n).toInt()
            if (V[h] > 0) { deg[a + 1]++; ab[b] += V[h] } else if (V[h] < 0) { deg[b + 1]++; ab[a] -= V[h] }
        }
        for (i in 0 until n) deg[i + 1] += deg[i]
        val f = deg.copyOf(); val to = IntArray(deg[n]); val we = IntArray(deg[n])
        for (x in 0 until ks.size) {
            val h = ks[x]; val a = (K[h] / n).toInt(); val b = (K[h] - a.toLong() * n).toInt(); val v = V[h]
            if (v > 0) { to[f[a]] = b; we[f[a]++] = v } else if (v < 0) { to[f[b]] = a; we[f[b]++] = -v }
        }
        // heap: fewest votes still above it first, then nearest
        val hp = Heap()
        val done = BooleanArray(n); val o = ArrayList<DoubleArray>(n); val back = ArrayList<DoubleArray>()
        for (i in 0 until n) if (vis[i]) hp.push(ab[i], i, P[i][2]) else back.add(P[i])
        while (hp.size > 0) {
            hp.pop()
            val a = hp.topA; val i = hp.topI
            if (done[i] || a != ab[i]) continue
            done[i] = true; o.add(P[i])
            for (e in deg[i] until deg[i + 1]) {
                val t = to[e]
                if (!done[t]) { ab[t] -= we[e]; hp.push(ab[t], t, P[t][2]) }
            }
        }
        o.addAll(back)
        return o
    }

    private class IntArrayList {
        private var data = IntArray(1024)
        var size = 0
            private set
        fun add(v: Int) { if (size == data.size) data = data.copyOf(size * 2); data[size++] = v }
        operator fun get(i: Int) = data[i]
    }

    /** The binary heap of order(), same pushes and pops, so ties come out the same. */
    private class Heap {
        private var a = IntArray(1024); private var i = IntArray(1024); private var z = DoubleArray(1024)
        var size = 0
        var topA = 0; var topI = 0

        private fun less(a1: Int, z1: Double, a2: Int, z2: Double) = a1 < a2 || a1 == a2 && z1 > z2

        fun push(xa: Int, xi: Int, xz: Double) {
            if (size == a.size) { a = a.copyOf(size * 2); i = i.copyOf(size * 2); z = z.copyOf(size * 2) }
            var k = size++
            while (k > 0) {
                val q = (k - 1) shr 1
                if (!less(xa, xz, a[q], z[q])) break
                a[k] = a[q]; i[k] = i[q]; z[k] = z[q]; k = q
            }
            a[k] = xa; i[k] = xi; z[k] = xz
        }

        fun pop() {
            topA = a[0]; topI = i[0]
            size--
            val xa = a[size]; val xi = i[size]; val xz = z[size]
            if (size == 0) return
            var k = 0
            while (true) {
                var c = 2 * k + 1
                if (c >= size) break
                if (c + 1 < size && less(a[c + 1], z[c + 1], a[c], z[c])) c++
                if (!less(a[c], z[c], xa, xz)) break
                a[k] = a[c]; i[k] = i[c]; z[k] = z[c]; k = c
            }
            a[k] = xa; i[k] = xi; z[k] = xz
        }
    }
}
