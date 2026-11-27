package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.ChildPhaseType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private object IllustrationColors {
    val SkinLight = Color(0xFFFFDFC9)
    val SkinWarm = Color(0xFFFAD0B4)
    val CheekBlush = Color(0xFFFFA8A0)
    val HairDark = Color(0xFF4A3B32)
    val HairBrown = Color(0xFF6B4F3B)
    val EyeDark = Color(0xFF3A322D)

    val Peach = Color(0xFFFF8A7A)
    val PeachSoft = Color(0xFFFFC5BC)
    val Sage = Color(0xFF7BC09E)
    val SageLight = Color(0xFFD5EDE1)
    val Sky = Color(0xFF7AB8F5)
    val SkyLight = Color(0xFFD9ECFF)
    val Butter = Color(0xFFFFD873)
    val ButterLight = Color(0xFFFFF2C7)
    val Lavender = Color(0xFFB39DF7)
    val LavenderLight = Color(0xFFEAE2FF)
    val White = Color(0xFFFFFFFF)
    val Outline = Color(0xFF4E443E)
}

/**
 * 1. Header Illustration: Young smiling husband & wife holding a house-shaped piggy bank
 * with decorative pastel stars.
 */
@Composable
fun CouplePiggyBankIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w / 220f, h / 140f)
        val ox = (w - 220f * s) / 2f
        val oy = (h - 140f * s) / 2f

        fun pt(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

        // Soft pastel background clouds/blobs
        drawCircle(
            color = IllustrationColors.SkyLight.copy(alpha = 0.85f),
            radius = 52f * s,
            center = pt(62f, 75f)
        )
        drawCircle(
            color = IllustrationColors.SageLight.copy(alpha = 0.85f),
            radius = 54f * s,
            center = pt(158f, 74f)
        )
        drawOval(
            color = IllustrationColors.ButterLight.copy(alpha = 0.9f),
            topLeft = pt(30f, 114f),
            size = Size(160f * s, 18f * s)
        )

        // Twinkling decorative stars
        drawStar(pt(24f, 34f), 8f * s, IllustrationColors.Butter)
        drawStar(pt(194f, 30f), 9f * s, IllustrationColors.Peach)
        drawStar(pt(110f, 16f), 7f * s, IllustrationColors.Butter)
        drawStar(pt(42f, 18f), 4.5f * s, IllustrationColors.Sky)
        drawStar(pt(178f, 52f), 5f * s, IllustrationColors.Sage)

        // --- Husband (Left) ---
        // Shirt/torso
        drawRoundRect(
            color = IllustrationColors.Sky,
            topLeft = pt(42f, 74f),
            size = Size(40f * s, 44f * s),
            cornerRadius = CornerRadius(14f * s, 14f * s)
        )
        // Hair
        drawCircle(color = IllustrationColors.HairDark, radius = 19f * s, center = pt(62f, 47f))
        // Face
        drawCircle(color = IllustrationColors.SkinWarm, radius = 17f * s, center = pt(62f, 52f))
        // Hair fringe
        drawArc(
            color = IllustrationColors.HairDark,
            startAngle = 195f,
            sweepAngle = 155f,
            useCenter = true,
            topLeft = pt(44f, 32f),
            size = Size(36f * s, 26f * s)
        )
        // Eyes & smile
        drawHappyFace(center = pt(62f, 54f), scale = s * 0.95f)

        // --- Wife (Right) ---
        // Back hair
        drawCircle(color = IllustrationColors.HairBrown, radius = 21f * s, center = pt(158f, 52f))
        drawRoundRect(
            color = IllustrationColors.HairBrown,
            topLeft = pt(137f, 50f),
            size = Size(42f * s, 30f * s),
            cornerRadius = CornerRadius(14f * s, 14f * s)
        )
        // Dress/shirt
        drawRoundRect(
            color = IllustrationColors.PeachSoft,
            topLeft = pt(138f, 74f),
            size = Size(40f * s, 44f * s),
            cornerRadius = CornerRadius(14f * s, 14f * s)
        )
        // Face
        drawCircle(color = IllustrationColors.SkinLight, radius = 17f * s, center = pt(158f, 52f))
        // Hair bangs
        drawArc(
            color = IllustrationColors.HairBrown,
            startAngle = 185f,
            sweepAngle = 170f,
            useCenter = true,
            topLeft = pt(140f, 33f),
            size = Size(36f * s, 24f * s)
        )
        // Cute hair bow/clip
        drawCircle(color = IllustrationColors.Peach, radius = 4f * s, center = pt(172f, 41f))
        // Eyes & smile
        drawHappyFace(center = pt(158f, 54f), scale = s * 0.95f)

        // Arms holding the house piggy bank
        drawLine(
            color = IllustrationColors.SkinWarm,
            start = pt(74f, 88f),
            end = pt(88f, 94f),
            strokeWidth = 7f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = IllustrationColors.SkinLight,
            start = pt(146f, 88f),
            end = pt(132f, 94f),
            strokeWidth = 7f * s,
            cap = StrokeCap.Round
        )

        // --- House Piggy Bank (Center) ---
        // House body
        drawRoundRect(
            color = IllustrationColors.White,
            topLeft = pt(86f, 74f),
            size = Size(48f * s, 44f * s),
            cornerRadius = CornerRadius(10f * s, 10f * s)
        )
        drawRoundRect(
            color = IllustrationColors.Sage,
            topLeft = pt(86f, 74f),
            size = Size(48f * s, 44f * s),
            cornerRadius = CornerRadius(10f * s, 10f * s),
            style = Stroke(width = 2.4f * s)
        )
        // House roof
        val roofPath = Path().apply {
            moveTo(ox + 80f * s, oy + 78f * s)
            lineTo(ox + 110f * s, oy + 53f * s)
            lineTo(ox + 140f * s, oy + 78f * s)
            close()
        }
        drawPath(roofPath, color = IllustrationColors.Peach)
        drawPath(
            roofPath,
            color = IllustrationColors.Outline.copy(alpha = 0.7f),
            style = Stroke(width = 2f * s, join = StrokeJoin.Round)
        )
        // Coin slot on roof
        drawLine(
            color = IllustrationColors.Outline,
            start = pt(103f, 67f),
            end = pt(117f, 67f),
            strokeWidth = 3f * s,
            cap = StrokeCap.Round
        )
        // Golden coin dropping in
        drawCircle(color = IllustrationColors.Butter, radius = 6.5f * s, center = pt(110f, 44f))
        drawCircle(
            color = Color(0xFFE0A82E),
            radius = 6.5f * s,
            center = pt(110f, 44f),
            style = Stroke(width = 1.5f * s)
        )
        // Cute heart on house piggy bank
        drawHeart(center = pt(110f, 96f), size = 14f * s, color = IllustrationColors.Peach)
    }
}

/**
 * 2. Phase Illustrations Router
 */
@Composable
fun PhaseIllustration(
    phaseType: ChildPhaseType,
    modifier: Modifier = Modifier.size(60.dp)
) {
    when (phaseType) {
        ChildPhaseType.PREGNANCY -> PregnantMotherIllustration(modifier)
        ChildPhaseType.BIRTH_AND_BABY -> BabyBottleIllustration(modifier)
        ChildPhaseType.SCHOOL -> SchoolChildIllustration(modifier)
        ChildPhaseType.UNIVERSITY -> UniversityStudentIllustration(modifier)
    }
}

@Composable
fun PregnantMotherIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height) / 100f
        val ox = (size.width - 100f * s) / 2f
        val oy = (size.height - 100f * s) / 2f
        fun pt(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

        // Pastel backdrop
        drawCircle(color = IllustrationColors.PeachSoft.copy(alpha = 0.55f), radius = 44f * s, center = pt(50f, 50f))

        // Hair back
        drawCircle(color = IllustrationColors.HairBrown, radius = 17f * s, center = pt(46f, 28f))
        // Dress & baby bump silhouette
        drawCircle(color = IllustrationColors.Peach, radius = 19f * s, center = pt(53f, 68f))
        drawRoundRect(
            color = IllustrationColors.Peach,
            topLeft = pt(32f, 44f),
            size = Size(28f * s, 42f * s),
            cornerRadius = CornerRadius(14f * s, 14f * s)
        )
        // Head
        drawCircle(color = IllustrationColors.SkinLight, radius = 14f * s, center = pt(46f, 30f))
        drawArc(
            color = IllustrationColors.HairBrown,
            startAngle = 190f,
            sweepAngle = 165f,
            useCenter = true,
            topLeft = pt(32f, 15f),
            size = Size(28f * s, 19f * s)
        )
        drawHappyFace(center = pt(47f, 31f), scale = s * 0.78f)

        // Gentle arm resting on bump
        drawLine(
            color = IllustrationColors.SkinLight,
            start = pt(42f, 56f),
            end = pt(58f, 66f),
            strokeWidth = 6f * s,
            cap = StrokeCap.Round
        )
        // Floating Heart Icon
        drawHeart(center = pt(74f, 32f), size = 16f * s, color = IllustrationColors.Peach)
    }
}

@Composable
fun BabyBottleIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height) / 100f
        val ox = (size.width - 100f * s) / 2f
        val oy = (size.height - 100f * s) / 2f
        fun pt(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

        // Backdrop
        drawCircle(color = IllustrationColors.SkyLight.copy(alpha = 0.7f), radius = 44f * s, center = pt(50f, 50f))

        // Swaddle / baby body
        drawRoundRect(
            color = IllustrationColors.Sky,
            topLeft = pt(24f, 54f),
            size = Size(38f * s, 32f * s),
            cornerRadius = CornerRadius(16f * s, 16f * s)
        )
        // Baby head
        drawCircle(color = IllustrationColors.SkinLight, radius = 18f * s, center = pt(43f, 43f))
        // Cozy baby beanie hat
        drawArc(
            color = IllustrationColors.Butter,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = pt(24f, 20f),
            size = Size(38f * s, 30f * s)
        )
        drawCircle(color = IllustrationColors.White, radius = 5f * s, center = pt(43f, 20f))
        drawRoundRect(
            color = IllustrationColors.White,
            topLeft = pt(24f, 32f),
            size = Size(38f * s, 6f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        drawHappyFace(center = pt(43f, 46f), scale = s * 0.9f)

        // Milk Bottle (Right)
        drawRoundRect(
            color = IllustrationColors.White,
            topLeft = pt(67f, 44f),
            size = Size(18f * s, 36f * s),
            cornerRadius = CornerRadius(6f * s, 6f * s)
        )
        drawRoundRect(
            color = IllustrationColors.Sky,
            topLeft = pt(67f, 44f),
            size = Size(18f * s, 36f * s),
            cornerRadius = CornerRadius(6f * s, 6f * s),
            style = Stroke(width = 2f * s)
        )
        // Bottle cap & nipple
        drawRoundRect(
            color = IllustrationColors.Peach,
            topLeft = pt(69f, 38f),
            size = Size(14f * s, 7f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        drawCircle(color = IllustrationColors.Butter, radius = 4f * s, center = pt(76f, 34f))
        // Measurement lines
        drawLine(color = IllustrationColors.Sky, start = pt(71f, 56f), end = pt(77f, 56f), strokeWidth = 1.8f * s)
        drawLine(color = IllustrationColors.Sky, start = pt(71f, 64f), end = pt(77f, 64f), strokeWidth = 1.8f * s)
    }
}

@Composable
fun SchoolChildIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height) / 100f
        val ox = (size.width - 100f * s) / 2f
        val oy = (size.height - 100f * s) / 2f
        fun pt(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

        // Backdrop
        drawCircle(color = IllustrationColors.SageLight.copy(alpha = 0.8f), radius = 44f * s, center = pt(50f, 50f))

        // Backpack behind child
        drawRoundRect(
            color = IllustrationColors.Peach,
            topLeft = pt(20f, 48f),
            size = Size(22f * s, 32f * s),
            cornerRadius = CornerRadius(8f * s, 8f * s)
        )
        // Uniform shirt
        drawRoundRect(
            color = IllustrationColors.White,
            topLeft = pt(32f, 50f),
            size = Size(32f * s, 34f * s),
            cornerRadius = CornerRadius(12f * s, 12f * s)
        )
        // Backpack strap
        drawLine(color = IllustrationColors.Peach, start = pt(37f, 52f), end = pt(37f, 76f), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
        // Head & Hair
        drawCircle(color = IllustrationColors.HairDark, radius = 17f * s, center = pt(48f, 32f))
        drawCircle(color = IllustrationColors.SkinWarm, radius = 15f * s, center = pt(48f, 35f))
        drawArc(
            color = IllustrationColors.HairDark,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = true,
            topLeft = pt(33f, 18f),
            size = Size(30f * s, 20f * s)
        )
        drawHappyFace(center = pt(48f, 37f), scale = s * 0.82f)

        // Books held on right
        drawRoundRect(
            color = IllustrationColors.Sky,
            topLeft = pt(60f, 52f),
            size = Size(22f * s, 14f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        drawRoundRect(
            color = IllustrationColors.Butter,
            topLeft = pt(62f, 65f),
            size = Size(22f * s, 13f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        drawLine(color = IllustrationColors.White, start = pt(64f, 59f), end = pt(78f, 59f), strokeWidth = 2f * s)
    }
}

@Composable
fun UniversityStudentIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height) / 100f
        val ox = (size.width - 100f * s) / 2f
        val oy = (size.height - 100f * s) / 2f
        fun pt(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

        // Backdrop
        drawCircle(color = IllustrationColors.LavenderLight.copy(alpha = 0.85f), radius = 44f * s, center = pt(50f, 50f))

        // Toga gown
        drawRoundRect(
            color = IllustrationColors.Lavender,
            topLeft = pt(28f, 52f),
            size = Size(40f * s, 34f * s),
            cornerRadius = CornerRadius(14f * s, 14f * s)
        )
        // Head
        drawCircle(color = IllustrationColors.SkinLight, radius = 15f * s, center = pt(48f, 38f))
        drawHappyFace(center = pt(48f, 40f), scale = s * 0.8f)

        // Graduation Cap (Toga hat)
        val capPath = Path().apply {
            moveTo(ox + 24f * s, oy + 24f * s)
            lineTo(ox + 48f * s, oy + 14f * s)
            lineTo(ox + 72f * s, oy + 24f * s)
            lineTo(ox + 48f * s, oy + 32f * s)
            close()
        }
        drawPath(capPath, color = IllustrationColors.Outline)
        drawRoundRect(
            color = IllustrationColors.Outline,
            topLeft = pt(35f, 25f),
            size = Size(26f * s, 8f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        // Golden tassel
        drawLine(color = IllustrationColors.Butter, start = pt(66f, 25f), end = pt(68f, 38f), strokeWidth = 2.5f * s, cap = StrokeCap.Round)
        drawCircle(color = IllustrationColors.Butter, radius = 3f * s, center = pt(68f, 39f))

        // Laptop in front
        drawRoundRect(
            color = IllustrationColors.White,
            topLeft = pt(36f, 60f),
            size = Size(38f * s, 24f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s)
        )
        drawRoundRect(
            color = IllustrationColors.Sky,
            topLeft = pt(36f, 60f),
            size = Size(38f * s, 24f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s),
            style = Stroke(width = 2.2f * s)
        )
        drawCircle(color = IllustrationColors.Peach, radius = 3f * s, center = pt(55f, 72f))
    }
}

/**
 * 3. Advice Card Illustration: Small family (father, mother, and child) under a warm protective umbrella.
 */
@Composable
fun FamilyUmbrellaIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height) / 120f
        val ox = (size.width - 120f * s) / 2f
        val oy = (size.height - 120f * s) / 2f
        fun pt(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

        // Warm pastel glow
        drawCircle(color = IllustrationColors.ButterLight, radius = 52f * s, center = pt(60f, 64f))

        // Umbrella Handle
        drawLine(
            color = IllustrationColors.Outline,
            start = pt(60f, 22f),
            end = pt(60f, 96f),
            strokeWidth = 3f * s,
            cap = StrokeCap.Round
        )

        // Protective Umbrella Canopy
        drawArc(
            color = IllustrationColors.Peach,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = pt(12f, 18f),
            size = Size(96f * s, 56f * s)
        )
        drawArc(
            color = IllustrationColors.PeachSoft,
            startAngle = 215f,
            sweepAngle = 110f,
            useCenter = true,
            topLeft = pt(28f, 18f),
            size = Size(64f * s, 56f * s)
        )

        // Father (Left)
        drawRoundRect(
            color = IllustrationColors.Sky,
            topLeft = pt(25f, 75f),
            size = Size(22f * s, 30f * s),
            cornerRadius = CornerRadius(9f * s, 9f * s)
        )
        drawCircle(color = IllustrationColors.HairDark, radius = 11f * s, center = pt(36f, 60f))
        drawCircle(color = IllustrationColors.SkinWarm, radius = 10f * s, center = pt(36f, 63f))
        drawHappyFace(center = pt(36f, 64f), scale = s * 0.55f)

        // Mother (Right)
        drawCircle(color = IllustrationColors.HairBrown, radius = 12f * s, center = pt(84f, 62f))
        drawRoundRect(
            color = IllustrationColors.Sage,
            topLeft = pt(73f, 75f),
            size = Size(22f * s, 30f * s),
            cornerRadius = CornerRadius(9f * s, 9f * s)
        )
        drawCircle(color = IllustrationColors.SkinLight, radius = 10f * s, center = pt(84f, 63f))
        drawHappyFace(center = pt(84f, 64f), scale = s * 0.55f)

        // Child (Center front)
        drawRoundRect(
            color = IllustrationColors.Butter,
            topLeft = pt(50f, 84f),
            size = Size(20f * s, 21f * s),
            cornerRadius = CornerRadius(8f * s, 8f * s)
        )
        drawCircle(color = IllustrationColors.HairDark, radius = 9.5f * s, center = pt(60f, 73f))
        drawCircle(color = IllustrationColors.SkinLight, radius = 8.5f * s, center = pt(60f, 75f))
        drawHappyFace(center = pt(60f, 76f), scale = s * 0.48f)

        // Little protective hearts
        drawHeart(center = pt(20f, 22f), size = 10f * s, color = IllustrationColors.Peach)
        drawHeart(center = pt(100f, 24f), size = 10f * s, color = IllustrationColors.Peach)
    }
}

/**
 * 4. Cute Mini Child Avatar cluster for the interactive Child Count Selector buttons
 */
@Composable
fun ChildOptionIllustration(
    count: Int,
    modifier: Modifier = Modifier.size(44.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h) / 60f
        val ox = (w - 60f * s) / 2f
        val oy = (h - 60f * s) / 2f

        val positions = when (count) {
            1 -> listOf(Offset(30f, 32f))
            2 -> listOf(Offset(20f, 32f), Offset(40f, 32f))
            3 -> listOf(Offset(30f, 21f), Offset(18f, 39f), Offset(42f, 39f))
            else -> listOf(Offset(19f, 21f), Offset(41f, 21f), Offset(19f, 41f), Offset(41f, 41f))
        }
        val radius = when (count) {
            1 -> 15f
            2 -> 11.5f
            3 -> 9.5f
            else -> 8.5f
        }
        val shirtColors = listOf(
            IllustrationColors.Peach,
            IllustrationColors.Sky,
            IllustrationColors.Sage,
            IllustrationColors.Butter
        )

        positions.forEachIndexed { idx, p ->
            val cx = ox + p.x * s
            val cy = oy + p.y * s
            val r = radius * s
            // Hair cap
            drawCircle(
                color = IllustrationColors.HairBrown,
                radius = r * 1.05f,
                center = Offset(cx, cy - r * 0.12f)
            )
            // Face
            drawCircle(
                color = IllustrationColors.SkinLight,
                radius = r,
                center = Offset(cx, cy)
            )
            // Cute pastel collar dot
            drawCircle(
                color = shirtColors[idx % shirtColors.size],
                radius = r * 0.38f,
                center = Offset(cx, cy + r * 0.95f)
            )
            drawHappyFace(center = Offset(cx, cy + r * 0.08f), scale = (r / 17f))
        }
    }
}

private fun DrawScope.drawHappyFace(center: Offset, scale: Float) {
    val eyeDx = 5.2f * scale
    val eyeY = center.y - 1.5f * scale
    drawCircle(color = IllustrationColors.EyeDark, radius = 1.7f * scale, center = Offset(center.x - eyeDx, eyeY))
    drawCircle(color = IllustrationColors.EyeDark, radius = 1.7f * scale, center = Offset(center.x + eyeDx, eyeY))

    // Rosy cheeks
    drawOval(
        color = IllustrationColors.CheekBlush.copy(alpha = 0.7f),
        topLeft = Offset(center.x - eyeDx - 3f * scale, center.y + 0.8f * scale),
        size = Size(4.4f * scale, 2.5f * scale)
    )
    drawOval(
        color = IllustrationColors.CheekBlush.copy(alpha = 0.7f),
        topLeft = Offset(center.x + eyeDx - 1.4f * scale, center.y + 0.8f * scale),
        size = Size(4.4f * scale, 2.5f * scale)
    )

    // Smile arc
    drawArc(
        color = IllustrationColors.EyeDark,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - 4f * scale, center.y - 0.5f * scale),
        size = Size(8f * scale, 6f * scale),
        style = Stroke(width = 1.5f * scale, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawHeart(center: Offset, size: Float, color: Color) {
    val half = size / 2f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.8f)
        cubicTo(
            center.x - size * 0.9f, center.y + half * 0.1f,
            center.x - half * 0.9f, center.y - half * 0.9f,
            center.x, center.y - half * 0.25f
        )
        cubicTo(
            center.x + half * 0.9f, center.y - half * 0.9f,
            center.x + size * 0.9f, center.y + half * 0.1f,
            center.x, center.y + half * 0.8f
        )
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawStar(center: Offset, outerRadius: Float, color: Color) {
    val innerRadius = outerRadius * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * PI / 5.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
