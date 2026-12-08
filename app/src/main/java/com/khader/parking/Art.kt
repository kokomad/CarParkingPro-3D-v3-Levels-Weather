package com.khader.parking

object Art {

    private fun col(r: Float, g: Float, b: Float, a: Float = 1f) = floatArrayOf(r, g, b, a)

    /** Glowing bay outline + inner pad + a "P" mark on the floor. Local +Z is the bay's long axis. */
    fun buildTargetSpotMesh(glModeTriangles: Int, w: Float, d: Float, r: Float, g: Float, b: Float): Mesh3D {
        val mb = MeshBuilder()
        val bar = 0.14f
        val h = 0.08f
        val hw = w / 2f
        val hd = d / 2f
        val c = col(r, g, b)
        mb.box(0f, 0.01f, hd - bar / 2f, w, h, bar, c)
        mb.box(0f, 0.01f, -hd + bar / 2f, w, h, bar, c)
        mb.box(-hw + bar / 2f, 0.01f, 0f, bar, h, d, c)
        mb.box(hw - bar / 2f, 0.01f, 0f, bar, h, d, c)
        mb.box(0f, 0.005f, 0f, w - bar * 2f, 0.02f, d - bar * 2f, col(r * 0.7f, g * 0.7f, b * 0.7f, 0.40f))

        // "P" (readable from behind the car, i.e. looking along +Z)
        val pc = col(r, g, b, 0.85f)
        mb.box(0.30f, 0.016f, 0f, 0.14f, 0.02f, 1.10f, pc)
        mb.box(0f, 0.016f, 0.48f, 0.74f, 0.02f, 0.14f, pc)
        mb.box(0f, 0.016f, 0.02f, 0.74f, 0.02f, 0.14f, pc)
        mb.box(-0.30f, 0.016f, 0.25f, 0.14f, 0.02f, 0.60f, pc)
        return mb.build(glModeTriangles)
    }

    /** Hazard barrier: yellow block with dark warning stripes. */
    fun buildBarrierMesh(glModeTriangles: Int, length: Float = 3.2f): Mesh3D {
        val mb = MeshBuilder()
        val yellow = col(0.96f, 0.76f, 0.10f)
        val dark = col(0.10f, 0.11f, 0.14f)
        val white = col(0.92f, 0.92f, 0.90f)
        mb.box(0f, 0f, 0f, length, 0.65f, 0.45f, yellow)
        mb.box(0f, 0.65f, 0f, length * 0.96f, 0.06f, 0.36f, white)
        val n = 4
        for (i in 0 until n) {
            val x = -length / 2f + length * (i + 0.5f) / n
            mb.box(x, 0.02f, 0f, length / (n * 2.2f), 0.60f, 0.47f, dark)
        }
        return mb.build(glModeTriangles)
    }

    fun buildCarShadowMesh(glModeTriangles: Int, w: Float = 2.15f, d: Float = 4.55f): Mesh3D {
        val mb = MeshBuilder()
        mb.box(0f, 0.004f, 0f, w, 0.012f, d, col(0.02f, 0.03f, 0.04f, 0.60f))
        return mb.build(glModeTriangles)
    }

    /**
     * Arena wall, lit part: a low kerb + accent strip, plus decoration chosen by [style]:
     * 0 plain kerb, 1 neon pillars, 2 wooden posts and rail, 3 glowing glass frame,
     * 4 stone posts with red caps, 5 snow-capped rock blocks. The textured panel itself is [buildWallPanelMesh].
     */
    fun buildWallsMesh(glModeTriangles: Int, half: Float, r: Float, g: Float, b: Float, style: Int = 0, wallH: Float = 2.6f): Mesh3D {
        val mb = MeshBuilder()
        val accent = col(r, g, b)
        val e = half + 2.7f
        val len = e * 2f + 0.6f
        val kerbCol = when (style) {
            2 -> col(0.30f, 0.20f, 0.12f)
            4 -> col(0.58f, 0.58f, 0.62f)
            5 -> col(0.86f, 0.89f, 0.94f)
            else -> col(0.16f, 0.18f, 0.22f)
        }
        val kerbH = if (style == 5) 0.9f else 0.55f
        mb.box(0f, 0f, e, len, kerbH, 0.7f, kerbCol)
        mb.box(0f, 0f, -e, len, kerbH, 0.7f, kerbCol)
        mb.box(e, 0f, 0f, 0.7f, kerbH, len, kerbCol)
        mb.box(-e, 0f, 0f, 0.7f, kerbH, len, kerbCol)
        val inner = 0.30f
        mb.box(0f, kerbH, e - inner, len, 0.06f, 0.12f, accent)
        mb.box(0f, kerbH, -e + inner, len, 0.06f, 0.12f, accent)
        mb.box(e - inner, kerbH, 0f, 0.12f, 0.06f, len, accent)
        mb.box(-e + inner, kerbH, 0f, 0.12f, 0.06f, len, accent)

        val topY = wallH
        // top cap of the textured panel
        val capCol = if (style == 5) col(0.95f, 0.97f, 1.0f) else col(0.10f, 0.11f, 0.14f)
        mb.box(0f, topY, e, len, 0.14f, 0.5f, capCol)
        mb.box(0f, topY, -e, len, 0.14f, 0.5f, capCol)
        mb.box(e, topY, 0f, 0.5f, 0.14f, len, capCol)
        mb.box(-e, topY, 0f, 0.5f, 0.14f, len, capCol)

        fun post(x: Float, z: Float, w: Float, h: Float, c: FloatArray, cap: FloatArray?) {
            mb.box(x, 0f, z, w, h, w, c)
            if (cap != null) mb.box(x, h, z, w * 1.25f, 0.18f, w * 1.25f, cap)
        }
        val postStep = when (style) { 1 -> 6.4f; 2 -> 3.2f; 4 -> 8.0f; 3 -> 11.0f; else -> 10f }
        if (style in 1..4) {
            val dark = when (style) {
                2 -> col(0.36f, 0.24f, 0.13f)
                4 -> col(0.62f, 0.62f, 0.66f)
                else -> col(0.08f, 0.09f, 0.11f)
            }
            val h = when (style) { 2 -> topY + 0.2f; 4 -> topY + 0.5f; else -> topY + 0.35f }
            val w = if (style == 2) 0.32f else 0.6f
            val capc = if (style == 2) col(0.55f, 0.38f, 0.20f) else accent
            var t = -e
            while (t <= e + 0.01f) {
                post(t, e, w, h, dark, capc)
                post(t, -e, w, h, dark, capc)
                post(e, t, w, h, dark, capc)
                post(-e, t, w, h, dark, capc)
                t += postStep
            }
            if (style == 2) { // wooden rail
                val rail = col(0.45f, 0.30f, 0.16f)
                val ry = topY * 0.62f
                mb.box(0f, ry, e + 0.18f, len, 0.12f, 0.1f, rail)
                mb.box(0f, ry, -e - 0.18f, len, 0.12f, 0.1f, rail)
                mb.box(e + 0.18f, ry, 0f, 0.1f, 0.12f, len, rail)
                mb.box(-e - 0.18f, ry, 0f, 0.1f, 0.12f, len, rail)
            }
            if (style == 3) { // glowing frame bars
                for (yy in floatArrayOf(kerbH + 0.5f, topY * 0.7f)) {
                    mb.box(0f, yy, e - 0.12f, len, 0.07f, 0.08f, accent)
                    mb.box(0f, yy, -e + 0.12f, len, 0.07f, 0.08f, accent)
                    mb.box(e - 0.12f, yy, 0f, 0.08f, 0.07f, len, accent)
                    mb.box(-e + 0.12f, yy, 0f, 0.08f, 0.07f, len, accent)
                }
            }
        }
        if (style == 5) { // snowy rock lumps along the wall base
            val rock = col(0.30f, 0.32f, 0.38f)
            val snow = col(0.96f, 0.98f, 1f)
            var t = -e + 2f
            var k = 0
            while (t < e - 1f) {
                val s = 1.2f + (k % 3) * 0.5f
                for (side in 0 until 4) {
                    val x = if (side < 2) t else (if (side == 2) e - 1.1f else -e + 1.1f)
                    val z = if (side == 0) e - 1.1f else if (side == 1) -e + 1.1f else t
                    mb.box(x, 0f, z, s, 0.5f + 0.25f * (k % 3), s, rock)
                    mb.box(x, 0.5f + 0.25f * (k % 3), z, s * 0.85f, 0.18f, s * 0.85f, snow)
                }
                t += 4.6f; k++
            }
        }
        // corner towers (all styles except the plain kerb)
        if (style != 0) {
            val tc = if (style == 2) col(0.36f, 0.24f, 0.13f) else if (style == 5) col(0.40f, 0.42f, 0.48f) else col(0.07f, 0.08f, 0.10f)
            val th = topY + 1.0f
            for (sx in intArrayOf(-1, 1)) for (sz in intArrayOf(-1, 1)) {
                mb.box(sx * e, 0f, sz * e, 1.3f, th, 1.3f, tc)
                mb.box(sx * e, th, sz * e, 1.0f, 0.22f, 1.0f, accent)
            }
        }
        return mb.build(glModeTriangles)
    }

    /** Textured wall panels (inner face of the arena), one image band tiled every ~4x the panel height. */
    fun buildWallPanelMesh(half: Float, wallH: Float, kerbH: Float = 0.55f): TexMesh {
        val e = half + 2.7f - 0.05f
        val h0 = kerbH
        val h1 = wallH
        val tileLen = (h1 - h0) * 4f
        val pts = ArrayList<FloatArray>()
        fun quad(x0: Float, z0: Float, x1: Float, z1: Float) {
            val len = Math.hypot((x1 - x0).toDouble(), (z1 - z0).toDouble()).toFloat()
            val u1 = len / tileLen
            fun v(x: Float, y: Float, z: Float, u: Float, t: Float) = floatArrayOf(x, y, z, u, t)
            val a = v(x0, h0, z0, 0f, 1f)
            val b = v(x1, h0, z1, u1, 1f)
            val c = v(x1, h1, z1, u1, 0f)
            val d = v(x0, h1, z0, 0f, 0f)
            pts.add(a); pts.add(b); pts.add(c)
            pts.add(a); pts.add(c); pts.add(d)
        }
        quad(-e, e, e, e)
        quad(e, e, e, -e)
        quad(e, -e, -e, -e)
        quad(-e, -e, -e, e)
        val arr = FloatArray(pts.size * 5)
        var k = 0
        for (p in pts) for (f in p) arr[k++] = f
        return TexMesh(CarArt.createFloatBuffer(arr), pts.size)
    }

    /** Ground plane at y = 0 with UVs repeating every [tile] world units. */
    fun buildGroundMesh(half: Float, tile: Float): TexMesh {
        fun v(x: Float, z: Float) = floatArrayOf(x, 0f, z, x / tile, z / tile)
        val pts = listOf(
            v(-half, -half), v(half, -half), v(half, half),
            v(-half, -half), v(half, half), v(-half, half)
        )
        val arr = FloatArray(pts.size * 5)
        var k = 0
        for (p in pts) for (f in p) arr[k++] = f
        return TexMesh(CarArt.createFloatBuffer(arr), pts.size)
    }

    /** Screen-space quad (NDC) used for the backdrop panorama. */
    fun buildBackdropMesh(yBottom: Float, yTop: Float): TexMesh {
        fun v(x: Float, y: Float, u: Float, t: Float) = floatArrayOf(x, y, 0f, u, t)
        val pts = listOf(
            // image row 0 is v = 0 (GLUtils), so the top of the picture goes on the top edge
            v(-1f, yBottom, 0f, 1f), v(1f, yBottom, 1f, 1f), v(1f, yTop, 1f, 0f),
            v(-1f, yBottom, 0f, 1f), v(1f, yTop, 1f, 0f), v(-1f, yTop, 0f, 0f)
        )
        val arr = FloatArray(pts.size * 5)
        var k = 0
        for (p in pts) for (f in p) arr[k++] = f
        return TexMesh(CarArt.createFloatBuffer(arr), pts.size)
    }
}
