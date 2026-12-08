package com.khader.parking

// LEVELS_GEN: levels 1-4 original, levels 5-20 added in v3 (each verified solvable by a path planner)

data class LevelSpec3D(
    val levelNumber: Int,
    val name: String,
    val floorIndex: Int,
    val startX: Float,
    val startZ: Float,
    val startYawDeg: Float,
    val targetSpot: GameView.ParkingSpot,
    val obstacles: List<GameView.ObstacleCar>,
    val barriers: List<GameView.BarrierItem> = emptyList(),
    val parTimeSec: Float = 45f
)

object Level {

    val levels: List<LevelSpec3D> = listOf(
        LevelSpec3D(
            levelNumber = 1,
            name = "الاصطفاف العمودي الأساسي",
            floorIndex = 1,
            startX = 0f,
            startZ = -11f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 3.2f, z = -1.2f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-3.2f, 4.0f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(3.2f, 4.0f, 0f, 0.90f, 0.55f, 0.18f),
                GameView.ObstacleCar(-3.2f, -1.2f, 0f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(-3.2f, -6.4f, 0f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(3.2f, -6.4f, 0f, 0.25f, 0.72f, 0.52f)
            ),
            barriers = listOf(
                GameView.BarrierItem(0f, 8.5f, 0f),
                GameView.BarrierItem(-6.5f, 8.5f, 0f),
                GameView.BarrierItem(6.5f, 8.5f, 0f)
            ),
            parTimeSec = 40f
        ),
        LevelSpec3D(
            levelNumber = 2,
            name = "ممر الموقف الضيق",
            floorIndex = 2,
            startX = -7.5f,
            startZ = -9.5f,
            startYawDeg = 90f,
            targetSpot = GameView.ParkingSpot(x = 0f, z = 5.5f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-3.1f, 5.5f, 0f, 0.88f, 0.30f, 0.28f),
                GameView.ObstacleCar(3.1f, 5.5f, 0f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-6.0f, 0.5f, 90f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(5.5f, 0.5f, 90f, 0.85f, 0.25f, 0.25f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-3.2f, -4.0f, 0f),
                GameView.BarrierItem(3.2f, -4.0f, 0f)
            ),
            parTimeSec = 50f
        ),
        LevelSpec3D(
            levelNumber = 3,
            name = "مناورة الرجوع للخلف",
            floorIndex = 3,
            startX = 2.5f,
            startZ = -10.5f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = -4.2f, z = 4.5f, yawDeg = 90f),
            obstacles = listOf(
                GameView.ObstacleCar(-4.2f, 0.2f, 90f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(-4.2f, 8.8f, 90f, 0.30f, 0.65f, 0.85f),
                GameView.ObstacleCar(2.8f, 2.2f, 0f, 0.90f, 0.52f, 0.20f),
                GameView.ObstacleCar(6.5f, -3.5f, 0f, 0.55f, 0.58f, 0.62f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-8.2f, 4.5f, 90f)
            ),
            parTimeSec = 60f
        ),
        LevelSpec3D(
            levelNumber = 4,
            name = "الاصطفاف الموازي الاحترافي",
            floorIndex = 4,
            startX = -2.8f,
            startZ = -11.0f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 3.5f, z = 1.0f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(3.5f, 6.4f, 0f, 0.86f, 0.26f, 0.26f),
                GameView.ObstacleCar(3.5f, -4.4f, 0f, 0.28f, 0.68f, 0.82f),
                GameView.ObstacleCar(-5.2f, 2.0f, 0f, 0.92f, 0.62f, 0.18f),
                GameView.ObstacleCar(-5.2f, -4.0f, 0f, 0.45f, 0.48f, 0.55f)
            ),
            barriers = listOf(
                GameView.BarrierItem(6.2f, 1.0f, 90f),
                GameView.BarrierItem(6.2f, 5.5f, 90f),
                GameView.BarrierItem(6.2f, -3.5f, 90f)
            ),
            parTimeSec = 65f
        ),
        LevelSpec3D(
            levelNumber = 5,
            name = "الصف الطويل",
            floorIndex = 5,
            startX = -17f,
            startZ = -12f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 0f, z = 10f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-12.8f, 10f, 0f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(-9.6f, 10f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(-6.4f, 10f, 0f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(-3.2f, 10f, 0f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(3.2f, 10f, 0f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(6.4f, 10f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(9.6f, 10f, 0f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(12.8f, 10f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(-6.4f, -1.2f, 180f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(-3.2f, -1.2f, 180f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(0f, -1.2f, 180f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(3.2f, -1.2f, 180f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(6.4f, -1.2f, 180f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(9.6f, -1.2f, 180f, 0.25f, 0.72f, 0.52f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-12.8f, 14.6f, 0f),
                GameView.BarrierItem(-9.6f, 14.6f, 0f),
                GameView.BarrierItem(-6.4f, 14.6f, 0f),
                GameView.BarrierItem(-3.2f, 14.6f, 0f),
                GameView.BarrierItem(0f, 14.6f, 0f),
                GameView.BarrierItem(3.2f, 14.6f, 0f),
                GameView.BarrierItem(6.4f, 14.6f, 0f),
                GameView.BarrierItem(9.6f, 14.6f, 0f),
                GameView.BarrierItem(12.8f, 14.6f, 0f)
            ),
            parTimeSec = 55f
        ),
        LevelSpec3D(
            levelNumber = 6,
            name = "الممر والمطبات",
            floorIndex = 6,
            startX = 0f,
            startZ = -17f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 0f, z = 13.5f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-3.1f, 13.5f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(3.1f, 13.5f, 0f, 0.22f, 0.23f, 0.27f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-4.6f, -12.4f, 90f),
                GameView.BarrierItem(4.6f, -12.4f, 90f),
                GameView.BarrierItem(-4.6f, -9.2f, 90f),
                GameView.BarrierItem(4.6f, -9.2f, 90f),
                GameView.BarrierItem(-4.6f, -6f, 90f),
                GameView.BarrierItem(4.6f, -6f, 90f),
                GameView.BarrierItem(-4.6f, -2.8f, 90f),
                GameView.BarrierItem(4.6f, -2.8f, 90f),
                GameView.BarrierItem(-4.6f, 0.4f, 90f),
                GameView.BarrierItem(4.6f, 0.4f, 90f),
                GameView.BarrierItem(-4.6f, 3.6f, 90f),
                GameView.BarrierItem(4.6f, 3.6f, 90f),
                GameView.BarrierItem(-2.3f, -9f, 0f),
                GameView.BarrierItem(2.3f, -2f, 0f),
                GameView.BarrierItem(-4.8f, 18f, 0f),
                GameView.BarrierItem(-1.6f, 18f, 0f),
                GameView.BarrierItem(1.6f, 18f, 0f),
                GameView.BarrierItem(4.8f, 18f, 0f)
            ),
            parTimeSec = 60f
        ),
        LevelSpec3D(
            levelNumber = 7,
            name = "الاصطفاف الموازي الأول",
            floorIndex = 7,
            startX = 0f,
            startZ = -17f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 8f, z = 3.1f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(8f, -13f, 0f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(8f, -7.8f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(8f, -2.2f, 0f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(8f, 8.4f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(8f, 13.6f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(8f, 18.8f, 0f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(-9f, -6f, 0f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(-9f, 4.5f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(-9f, 15f, 0f, 0.9f, 0.55f, 0.18f)
            ),
            barriers = listOf(
                GameView.BarrierItem(11.6f, -14.4f, 90f),
                GameView.BarrierItem(11.6f, -11.2f, 90f),
                GameView.BarrierItem(11.6f, -8f, 90f),
                GameView.BarrierItem(11.6f, -4.8f, 90f),
                GameView.BarrierItem(11.6f, -1.6f, 90f),
                GameView.BarrierItem(11.6f, 1.6f, 90f),
                GameView.BarrierItem(11.6f, 4.8f, 90f),
                GameView.BarrierItem(11.6f, 8f, 90f),
                GameView.BarrierItem(11.6f, 11.2f, 90f),
                GameView.BarrierItem(11.6f, 14.4f, 90f),
                GameView.BarrierItem(11.6f, 17.6f, 90f),
                GameView.BarrierItem(11.6f, 20.8f, 90f)
            ),
            parTimeSec = 60f
        ),
        LevelSpec3D(
            levelNumber = 8,
            name = "الدوّار",
            floorIndex = 8,
            startX = -17f,
            startZ = -15f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 9f, z = 2f, yawDeg = 180f),
            obstacles = listOf(
                GameView.ObstacleCar(0f, 11f, 90f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(6.36f, 8.36f, 135f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(6.36f, -4.36f, 225f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(0f, -7f, 270f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-6.36f, -4.36f, 315f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(-9f, 2f, 360f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(-6.36f, 8.36f, 405f, 0.3f, 0.65f, 0.85f)
            ),
            barriers = listOf(
                GameView.BarrierItem(0f, 2f, 0f),
                GameView.BarrierItem(0f, 2f, 90f),
                GameView.BarrierItem(15.5f, 8.5f, 60f),
                GameView.BarrierItem(15.5f, -4.5f, -60f),
                GameView.BarrierItem(-14f, 2f, 90f),
                GameView.BarrierItem(-14f, -1.2f, 90f)
            ),
            parTimeSec = 70f
        ),
        LevelSpec3D(
            levelNumber = 9,
            name = "الجراج الضيق",
            floorIndex = 9,
            startX = -13f,
            startZ = -6f,
            startYawDeg = 90f,
            targetSpot = GameView.ParkingSpot(x = 0f, z = 11.2f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-8f, 8f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(8.5f, 6f, 90f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(9f, -6f, 45f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(-4f, -13f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(5f, -12f, 170f, 0.9f, 0.55f, 0.18f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-2.45f, 7.4f, 90f),
                GameView.BarrierItem(2.45f, 7.4f, 90f),
                GameView.BarrierItem(-2.45f, 10.6f, 90f),
                GameView.BarrierItem(2.45f, 10.6f, 90f),
                GameView.BarrierItem(-2.45f, 13.8f, 90f),
                GameView.BarrierItem(2.45f, 13.8f, 90f),
                GameView.BarrierItem(0f, 16.1f, 0f)
            ),
            parTimeSec = 75f
        ),
        LevelSpec3D(
            levelNumber = 10,
            name = "المتاهة",
            floorIndex = 10,
            startX = -17f,
            startZ = -15.5f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = -12f, z = 17f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-15.2f, 17f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(-8.8f, 17f, 0f, 0.82f, 0.25f, 0.35f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-20.4f, -9f, 0f),
                GameView.BarrierItem(-17.2f, -9f, 0f),
                GameView.BarrierItem(-14f, -9f, 0f),
                GameView.BarrierItem(-10.8f, -9f, 0f),
                GameView.BarrierItem(-7.6f, -9f, 0f),
                GameView.BarrierItem(-4.4f, -9f, 0f),
                GameView.BarrierItem(-1.2f, -9f, 0f),
                GameView.BarrierItem(2f, -9f, 0f),
                GameView.BarrierItem(5.2f, -9f, 0f),
                GameView.BarrierItem(-5.6f, -1f, 0f),
                GameView.BarrierItem(-2.4f, -1f, 0f),
                GameView.BarrierItem(0.8f, -1f, 0f),
                GameView.BarrierItem(4f, -1f, 0f),
                GameView.BarrierItem(7.2f, -1f, 0f),
                GameView.BarrierItem(10.4f, -1f, 0f),
                GameView.BarrierItem(13.6f, -1f, 0f),
                GameView.BarrierItem(16.8f, -1f, 0f),
                GameView.BarrierItem(20f, -1f, 0f),
                GameView.BarrierItem(-20.4f, 7f, 0f),
                GameView.BarrierItem(-17.2f, 7f, 0f),
                GameView.BarrierItem(-14f, 7f, 0f),
                GameView.BarrierItem(-10.8f, 7f, 0f),
                GameView.BarrierItem(-7.6f, 7f, 0f),
                GameView.BarrierItem(-4.4f, 7f, 0f),
                GameView.BarrierItem(-1.2f, 7f, 0f),
                GameView.BarrierItem(2f, 7f, 0f),
                GameView.BarrierItem(5.2f, 7f, 0f)
            ),
            parTimeSec = 100f
        ),
        LevelSpec3D(
            levelNumber = 11,
            name = "المواقف المائلة",
            floorIndex = 11,
            startX = -17f,
            startZ = -12f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = -4f, z = 10f, yawDeg = 45f),
            obstacles = listOf(
                GameView.ObstacleCar(-11.21f, 17.21f, 45f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(-8.81f, 14.81f, 45f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(-6.4f, 12.4f, 45f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-1.6f, 7.6f, 45f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(0.81f, 5.19f, 45f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(3.21f, 2.79f, 45f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(8f, -8f, 90f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(-8f, -3f, 0f, 0.45f, 0.48f, 0.55f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-8.02f, 21.82f, 45f),
                GameView.BarrierItem(-5.76f, 19.56f, 45f),
                GameView.BarrierItem(-3.49f, 17.29f, 45f),
                GameView.BarrierItem(-1.23f, 15.03f, 45f),
                GameView.BarrierItem(1.03f, 12.77f, 45f),
                GameView.BarrierItem(3.29f, 10.51f, 45f),
                GameView.BarrierItem(5.56f, 8.24f, 45f),
                GameView.BarrierItem(7.82f, 5.98f, 45f)
            ),
            parTimeSec = 60f
        ),
        LevelSpec3D(
            levelNumber = 12,
            name = "الزقاق الضيق",
            floorIndex = 12,
            startX = 0f,
            startZ = -18.5f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 5.2f, z = 3f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-5.2f, -14.2f, 0f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(-5.2f, -9f, 0f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(-5.2f, -3.8f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(-5.2f, 1.4f, 0f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(-5.2f, 6.6f, 0f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(-5.2f, 11.8f, 0f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-5.2f, 17f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(5.2f, -14.2f, 0f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(5.2f, -9f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(5.2f, -2.1f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(5.2f, 8.1f, 0f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(5.2f, 13.3f, 0f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(5.2f, 18.5f, 0f, 0.85f, 0.85f, 0.88f)
            ),
            parTimeSec = 75f
        ),
        LevelSpec3D(
            levelNumber = 13,
            name = "الصفان المتقابلان",
            floorIndex = 13,
            startX = -15f,
            startZ = -12f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 0f, z = 9f, yawDeg = 180f),
            obstacles = listOf(
                GameView.ObstacleCar(-11.8f, 9f, 180f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(-8.85f, 9f, 180f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(-5.9f, 9f, 180f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(-2.95f, 9f, 180f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(2.95f, 9f, 180f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(5.9f, 9f, 180f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(8.85f, 9f, 180f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(11.8f, 9f, 180f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(-8.85f, -0.8f, 0f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-5.9f, -0.8f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(-2.95f, -0.8f, 0f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(0f, -0.8f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(2.95f, -0.8f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(5.9f, -0.8f, 0f, 0.45f, 0.48f, 0.55f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-12.8f, 13.6f, 0f),
                GameView.BarrierItem(-9.6f, 13.6f, 0f),
                GameView.BarrierItem(-6.4f, 13.6f, 0f),
                GameView.BarrierItem(-3.2f, 13.6f, 0f),
                GameView.BarrierItem(0f, 13.6f, 0f),
                GameView.BarrierItem(3.2f, 13.6f, 0f),
                GameView.BarrierItem(6.4f, 13.6f, 0f),
                GameView.BarrierItem(9.6f, 13.6f, 0f),
                GameView.BarrierItem(12.8f, 13.6f, 0f)
            ),
            parTimeSec = 80f
        ),
        LevelSpec3D(
            levelNumber = 14,
            name = "حديقة الزن",
            floorIndex = 14,
            startX = -17f,
            startZ = -17f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 16.3f, z = 16.3f, yawDeg = 45f),
            obstacles = listOf(
                GameView.ObstacleCar(18.4f, 13.6f, 45f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(13.6f, 18.4f, 45f, 0.92f, 0.72f, 0.18f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-10f, -4f, 30f),
                GameView.BarrierItem(-4f, 6f, 100f),
                GameView.BarrierItem(4f, -8f, 60f),
                GameView.BarrierItem(10f, 2f, -20f),
                GameView.BarrierItem(-14f, 10f, 0f),
                GameView.BarrierItem(0f, 14f, 80f),
                GameView.BarrierItem(-2f, -14f, 10f),
                GameView.BarrierItem(8f, -15f, 45f),
                GameView.BarrierItem(14f, -4f, 100f),
                GameView.BarrierItem(-12f, -12f, 70f)
            ),
            parTimeSec = 70f
        ),
        LevelSpec3D(
            levelNumber = 15,
            name = "سلالم الصاعقة",
            floorIndex = 15,
            startX = 0f,
            startZ = -18f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 10f, z = 17f, yawDeg = 90f),
            obstacles = listOf(
                GameView.ObstacleCar(-3.4f, -12f, 0f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(3.4f, -6f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(-3.4f, 0f, 0f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(3.4f, 6f, 0f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(-3.4f, 12f, 0f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(2.9f, 17f, 90f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(17.8f, 17f, 90f, 0.82f, 0.25f, 0.35f)
            ),
            barriers = listOf(
                GameView.BarrierItem(5f, 19.9f, 0f),
                GameView.BarrierItem(8.2f, 19.9f, 0f),
                GameView.BarrierItem(11.4f, 19.9f, 0f),
                GameView.BarrierItem(14.6f, 19.9f, 0f),
                GameView.BarrierItem(-9f, -2f, 0f),
                GameView.BarrierItem(9f, 3f, 0f)
            ),
            parTimeSec = 80f
        ),
        LevelSpec3D(
            levelNumber = 16,
            name = "المربع المغلق",
            floorIndex = 16,
            startX = -15f,
            startZ = -14f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 0f, z = 7f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-3.1f, 7f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(3.1f, 7f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(-9f, -2f, 90f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(10f, -2f, 90f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(-12f, 6f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(12f, 8f, 0f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(0f, 17f, 180f, 0.25f, 0.72f, 0.52f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-1.6f, 10.9f, 0f),
                GameView.BarrierItem(1.6f, 10.9f, 0f),
                GameView.BarrierItem(-4.9f, 10.9f, 0f),
                GameView.BarrierItem(4.9f, 10.9f, 0f),
                GameView.BarrierItem(-6.4f, -0.3f, 0f),
                GameView.BarrierItem(6.4f, -0.3f, 0f)
            ),
            parTimeSec = 85f
        ),
        LevelSpec3D(
            levelNumber = 17,
            name = "طريق الجبال",
            floorIndex = 17,
            startX = 2.68f,
            startZ = -18f,
            startYawDeg = -51.78f,
            targetSpot = GameView.ParkingSpot(x = -9f, z = 18f, yawDeg = 90f),
            obstacles = listOf(
                GameView.ObstacleCar(-15f, 18f, 90f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-3f, 18f, 90f, 0.85f, 0.28f, 0.28f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-1.85f, -19.97f, 36.2f),
                GameView.BarrierItem(3.22f, -13.03f, 36.2f),
                GameView.BarrierItem(-6.04f, -16.82f, 39.5f),
                GameView.BarrierItem(-0.56f, -10.18f, 39.5f),
                GameView.BarrierItem(-9.78f, -12.84f, 57.1f),
                GameView.BarrierItem(-2.56f, -8.16f, 57.1f),
                GameView.BarrierItem(-11.23f, -6.93f, 97.7f),
                GameView.BarrierItem(-2.7f, -8.07f, 97.7f),
                GameView.BarrierItem(-8.65f, -1.67f, 131.1f),
                GameView.BarrierItem(-2.17f, -7.33f, 131.1f),
                GameView.BarrierItem(-4.63f, 1.92f, 142.8f),
                GameView.BarrierItem(0.57f, -4.92f, 142.8f),
                GameView.BarrierItem(-0.57f, 4.92f, 142.8f),
                GameView.BarrierItem(4.63f, -1.92f, 142.8f),
                GameView.BarrierItem(2.17f, 7.33f, 131.1f),
                GameView.BarrierItem(8.65f, 1.67f, 131.1f),
                GameView.BarrierItem(2.7f, 8.07f, 97.7f),
                GameView.BarrierItem(11.23f, 6.93f, 97.7f),
                GameView.BarrierItem(2.56f, 8.16f, 57.1f),
                GameView.BarrierItem(9.78f, 12.84f, 57.1f)
            ),
            parTimeSec = 90f
        ),
        LevelSpec3D(
            levelNumber = 18,
            name = "ساحة القرية",
            floorIndex = 18,
            startX = -16f,
            startZ = -16f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 11f, z = 11f, yawDeg = 100f),
            obstacles = listOf(
                GameView.ObstacleCar(-10.2f, 5.17f, 60f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(-8.34f, 14.46f, 150f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(-0.19f, -0.65f, 90f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(12.38f, -9.72f, 150f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-10.59f, -9.59f, 60f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(2.42f, -9.54f, 150f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(-0.2f, 6.92f, 60f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(-15.79f, 15.22f, 30f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(8.7f, -3.01f, 60f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(10.42f, 3.2f, 60f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(2.36f, 13.19f, 30f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(15.86f, -15.65f, 90f, 0.9f, 0.55f, 0.18f)
            ),
            barriers = listOf(
                GameView.BarrierItem(6f, -6f, 0f),
                GameView.BarrierItem(-6f, 6f, 90f),
                GameView.BarrierItem(-9f, -9f, 45f),
                GameView.BarrierItem(14f, 0f, 90f)
            ),
            parTimeSec = 80f
        ),
        LevelSpec3D(
            levelNumber = 19,
            name = "الموازي الصعب",
            floorIndex = 19,
            startX = -1f,
            startZ = -18.5f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 7f, z = 3f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-7f, -13.8f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(-7f, -8.6f, 0f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(-7f, -3.4f, 0f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(-7f, 1.8f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(-7f, 6.9f, 0f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(-7f, 12.1f, 0f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(-7f, 17.3f, 0f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(7f, -12.9f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(7f, -7.7f, 0f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(7f, -2.2f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(7f, 8.2f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(7f, 13.4f, 0f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(7f, 18.6f, 0f, 0.52f, 0.35f, 0.78f)
            ),
            barriers = listOf(
                GameView.BarrierItem(10.7f, -14.4f, 90f),
                GameView.BarrierItem(10.7f, -11.2f, 90f),
                GameView.BarrierItem(10.7f, -8f, 90f),
                GameView.BarrierItem(10.7f, -4.8f, 90f),
                GameView.BarrierItem(10.7f, -1.6f, 90f),
                GameView.BarrierItem(10.7f, 1.6f, 90f),
                GameView.BarrierItem(10.7f, 4.8f, 90f),
                GameView.BarrierItem(10.7f, 8f, 90f),
                GameView.BarrierItem(10.7f, 11.2f, 90f),
                GameView.BarrierItem(10.7f, 14.4f, 90f),
                GameView.BarrierItem(10.7f, 17.6f, 90f),
                GameView.BarrierItem(10.7f, 20.8f, 90f)
            ),
            parTimeSec = 90f
        ),
        LevelSpec3D(
            levelNumber = 20,
            name = "التحدي الأخير",
            floorIndex = 20,
            startX = -17f,
            startZ = -18f,
            startYawDeg = 0f,
            targetSpot = GameView.ParkingSpot(x = 0f, z = 13f, yawDeg = 0f),
            obstacles = listOf(
                GameView.ObstacleCar(-12f, 13f, 0f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(-9f, 13f, 0f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(-6f, 13f, 0f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(-3f, 13f, 0f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(3f, 13f, 0f, 0.45f, 0.48f, 0.55f),
                GameView.ObstacleCar(6f, 13f, 0f, 0.52f, 0.35f, 0.78f),
                GameView.ObstacleCar(9f, 13f, 0f, 0.85f, 0.85f, 0.88f),
                GameView.ObstacleCar(12f, 13f, 0f, 0.9f, 0.55f, 0.18f),
                GameView.ObstacleCar(-9f, 1.4f, 180f, 0.25f, 0.72f, 0.52f),
                GameView.ObstacleCar(-6f, 1.4f, 180f, 0.92f, 0.72f, 0.18f),
                GameView.ObstacleCar(-3f, 1.4f, 180f, 0.85f, 0.28f, 0.28f),
                GameView.ObstacleCar(0f, 1.4f, 180f, 0.82f, 0.25f, 0.35f),
                GameView.ObstacleCar(3f, 1.4f, 180f, 0.3f, 0.65f, 0.85f),
                GameView.ObstacleCar(6f, 1.4f, 180f, 0.22f, 0.23f, 0.27f),
                GameView.ObstacleCar(9f, 1.4f, 180f, 0.45f, 0.48f, 0.55f)
            ),
            barriers = listOf(
                GameView.BarrierItem(-20.4f, -10f, 0f),
                GameView.BarrierItem(-17.2f, -10f, 0f),
                GameView.BarrierItem(-14f, -10f, 0f),
                GameView.BarrierItem(-10.8f, -10f, 0f),
                GameView.BarrierItem(-7.6f, -10f, 0f),
                GameView.BarrierItem(-4.4f, -10f, 0f),
                GameView.BarrierItem(-1.2f, -10f, 0f),
                GameView.BarrierItem(2f, -10f, 0f),
                GameView.BarrierItem(5.2f, -10f, 0f),
                GameView.BarrierItem(-12.8f, 17.4f, 0f),
                GameView.BarrierItem(-9.6f, 17.4f, 0f),
                GameView.BarrierItem(-6.4f, 17.4f, 0f),
                GameView.BarrierItem(-3.2f, 17.4f, 0f),
                GameView.BarrierItem(0f, 17.4f, 0f),
                GameView.BarrierItem(3.2f, 17.4f, 0f),
                GameView.BarrierItem(6.4f, 17.4f, 0f),
                GameView.BarrierItem(9.6f, 17.4f, 0f),
                GameView.BarrierItem(12.8f, 17.4f, 0f),
                GameView.BarrierItem(14.5f, -4f, 90f),
                GameView.BarrierItem(-14.5f, -4f, 90f)
            ),
            parTimeSec = 110f
        )
    )

    fun applyLevel(gameView: GameView, levelNumber: Int): LevelSpec3D {
        val spec = levels.firstOrNull { it.levelNumber == levelNumber } ?: levels.first()
        val floor = Floors.byIndex(spec.floorIndex)
        gameView.obstacles = spec.obstacles
        gameView.barriers = spec.barriers
        gameView.targetSpot = spec.targetSpot
        gameView.currentFloor = floor
        gameView.currentLevelSpec = spec
        gameView.beginWeather(floor, spec.levelNumber)
        gameView.resetLevel(
            startX = spec.startX,
            startZ = spec.startZ,
            startYaw = spec.startYawDeg
        )
        return spec
    }
}
