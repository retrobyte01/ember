package app.ember.ui.icons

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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.ember.domain.model.CategoryId
import app.ember.ui.theme.Ember

enum class EmberIconKind {
    HOME,
    HISTORY,
    PEOPLE,
    STATS,
    SETTINGS,
    PLUS,
    SEARCH,
    FILTER,
    MORE,
    ARROW_UP,
    ARROW_DOWN,
    ARROW_UP_RIGHT,
    ARROW_DOWN_LEFT,
    BACK,
    CLOSE,
    CHECK,
    EDIT,
    TRASH,
    CALENDAR,
    WALLET,
    PALETTE,
    SHIELD,
    INFO,
    CLOCK,
    ALERT,
    CHEVRON_LEFT,
    CHEVRON_RIGHT,
    SPARKLE,
    QR,
    EYE,
    EYE_OFF,
    REPEAT
}

private val pixelMaps: Map<EmberIconKind, List<String>> = mapOf(
    EmberIconKind.HOME to listOf(
        ".....##.....",
        "....####....",
        "...##..##...",
        "..##....##..",
        ".##......##.",
        "##..####..##",
        ".#..#..#..#.",
        ".#..#..#..#.",
        ".#..#..#..#.",
        ".#..#..#..#.",
        ".##########.",
        "............"
    ),
    EmberIconKind.HISTORY to listOf(
        "..#......#..",
        "..#......#..",
        ".###....###.",
        "#.#.#....#..",
        "..#......#..",
        "..#......#..",
        "..#...#.#.#.",
        "..#....###..",
        "..#......#..",
        "..#......#..",
        "............",
        "............"
    ),
    EmberIconKind.PEOPLE to listOf(
        "...###......",
        "..#...#.##..",
        "..#...#...#.",
        "...###..##..",
        "............",
        "..#####..#..",
        ".#.....#..#.",
        "#.......#..#",
        "#.......#..#",
        "#########...",
        "............",
        "............"
    ),
    EmberIconKind.STATS to listOf(
        "............",
        ".........##.",
        ".........##.",
        ".....##..##.",
        ".....##..##.",
        ".....##..##.",
        ".##..##..##.",
        ".##..##..##.",
        ".##..##..##.",
        "############",
        "............",
        "............"
    ),
    EmberIconKind.SETTINGS to listOf(
        "....####....",
        "..#.#..#.#..",
        ".###....###.",
        ".#..####..#.",
        "##.#....#.##",
        "#..#....#..#",
        "#..#....#..#",
        "##.#....#.##",
        ".#..####..#.",
        ".###....###.",
        "..#.#..#.#..",
        "....####...."
    ),
    EmberIconKind.PLUS to listOf(
        "............",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".##########.",
        ".##########.",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        "............"
    ),
    EmberIconKind.SEARCH to listOf(
        "..#####.....",
        ".#.....#....",
        "#.......#...",
        "#.......#...",
        "#.......#...",
        "#.......#...",
        ".#.....#....",
        "..#####.#...",
        ".........#..",
        "..........#.",
        "...........#",
        "............"
    ),
    EmberIconKind.FILTER to listOf(
        "############",
        "............",
        ".##########.",
        "............",
        "...######...",
        "............",
        ".....##.....",
        ".....##.....",
        "............",
        "............",
        "............",
        "............"
    ),
    EmberIconKind.MORE to listOf(
        ".....##.....",
        ".....##.....",
        "............",
        "............",
        ".....##.....",
        ".....##.....",
        "............",
        "............",
        ".....##.....",
        ".....##.....",
        "............",
        "............"
    ),
    EmberIconKind.ARROW_UP to listOf(
        ".....##.....",
        "....####....",
        "...##..##...",
        "..##.##.##..",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        "............",
        "............"
    ),
    EmberIconKind.ARROW_DOWN to listOf(
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        "..##.##.##..",
        "...##..##...",
        "....####....",
        ".....##.....",
        "............",
        "............"
    ),
    EmberIconKind.ARROW_UP_RIGHT to listOf(
        "............",
        "....#######.",
        ".........##.",
        "........###.",
        ".......##.#.",
        "......##..#.",
        ".....##...#.",
        "....##....#.",
        "...##.......",
        "..##........",
        "............",
        "............"
    ),
    EmberIconKind.ARROW_DOWN_LEFT to listOf(
        "............",
        "........##..",
        ".......##...",
        "..#...##....",
        "..#..##.....",
        "..#.##......",
        "..###.......",
        "..##........",
        "..#######...",
        "............",
        "............",
        "............"
    ),
    EmberIconKind.WALLET to listOf(
        ".##########.",
        "#..........#",
        "#.########.#",
        "#..........#",
        "#......#####",
        "#......#.#.#",
        "#......#####",
        "#..........#",
        "#..........#",
        ".##########.",
        "............",
        "............"
    ),
    EmberIconKind.CALENDAR to listOf(
        "..#......#..",
        ".##########.",
        "#..........#",
        "############",
        "#.##.##.##.#",
        "#.##.##.##.#",
        "#..........#",
        "#.##.##....#",
        "#.##.##....#",
        ".##########.",
        "............",
        "............"
    ),
    EmberIconKind.CHECK to listOf(
        "............",
        "..........#.",
        ".........##.",
        "........##..",
        ".......##...",
        ".#....##....",
        ".##..##.....",
        "..####......",
        "...##.......",
        "............",
        "............",
        "............"
    ),
    EmberIconKind.CLOSE to listOf(
        "............",
        ".#........#.",
        "..#......#..",
        "...#....#...",
        "....#..#....",
        ".....##.....",
        ".....##.....",
        "....#..#....",
        "...#....#...",
        "..#......#..",
        ".#........#.",
        "............"
    ),
    EmberIconKind.BACK to listOf(
        "............",
        "......#.....",
        ".....#......",
        "....#.......",
        "...#........",
        "..#########.",
        "...#........",
        "....#.......",
        ".....#......",
        "......#.....",
        "............",
        "............"
    ),
    EmberIconKind.CHEVRON_LEFT to listOf(
        "............",
        ".......#....",
        "......#.....",
        ".....#......",
        "....#.......",
        "...#........",
        "....#.......",
        ".....#......",
        "......#.....",
        ".......#....",
        "............",
        "............"
    ),
    EmberIconKind.CHEVRON_RIGHT to listOf(
        "............",
        "....#.......",
        ".....#......",
        "......#.....",
        ".......#....",
        "........#...",
        ".......#....",
        "......#.....",
        ".....#......",
        "....#.......",
        "............",
        "............"
    ),
    EmberIconKind.TRASH to listOf(
        "....####....",
        ".##########.",
        "............",
        "..#..#..#...",
        "..#..#..#...",
        "..#..#..#...",
        "..#..#..#...",
        "..#..#..#...",
        "..#..#..#...",
        "...######...",
        "............",
        "............"
    ),
    EmberIconKind.EDIT to listOf(
        "........##..",
        ".......#..#.",
        "......#..#..",
        ".....#..#...",
        "....#..#....",
        "...#..#.....",
        "..#..#......",
        ".#..#.......",
        ".###........",
        ".##.........",
        "............",
        "............"
    ),
    EmberIconKind.PALETTE to listOf(
        "...######...",
        ".##......##.",
        "#..#...#...#",
        "#.#.....#..#",
        "#..........#",
        "#..#....####",
        "#......#....",
        ".##....#....",
        "...#####....",
        "............",
        "............",
        "............"
    ),
    EmberIconKind.SHIELD to listOf(
        ".....##.....",
        ".###.##.###.",
        "#..........#",
        "#....##....#",
        "#...#..#...#",
        "#...#..#...#",
        ".#..####..#.",
        "..#......#..",
        "...#....#...",
        "....####....",
        "............",
        "............"
    ),
    EmberIconKind.INFO to listOf(
        "...######...",
        ".##......##.",
        "#....##....#",
        "#..........#",
        "#....##....#",
        "#....##....#",
        "#....##....#",
        "#....##....#",
        ".##......##.",
        "...######...",
        "............",
        "............"
    ),
    EmberIconKind.CLOCK to listOf(
        "...######...",
        ".##......##.",
        "#....#.....#",
        "#....#.....#",
        "#....#.....#",
        "#....####..#",
        "#..........#",
        "#..........#",
        ".##......##.",
        "...######...",
        "............",
        "............"
    ),
    EmberIconKind.ALERT to listOf(
        ".....##.....",
        "....#..#....",
        "...#.##.#...",
        "..#..##..#..",
        ".#...##...#.",
        ".#...##...#.",
        "#..........#",
        "#....##....#",
        "############",
        "............",
        "............",
        "............"
    ),
    EmberIconKind.SPARKLE to listOf(
        ".....##.....",
        ".....##.....",
        "....#..#....",
        "...#....#...",
        "..#......#..",
        "###..##..###",
        "..#......#..",
        "...#....#...",
        "....#..#....",
        ".....##.....",
        ".....##.....",
        "............"
    ),
    EmberIconKind.QR to listOf(
        "#####..#####",
        "#...#..#...#",
        "#.###..###.#",
        "#...#..#...#",
        "#####..#####",
        "............",
        "#####..#.#.#",
        "#...#...#.#.",
        "#.###..#.##.",
        "#...#...#..#",
        "#####..#.##.",
        "............"
    ),
    EmberIconKind.EYE to listOf(
        "............",
        "...######...",
        ".##......##.",
        "#...####...#",
        "#..#.##.#..#",
        "#..#.##.#..#",
        "#...####...#",
        ".##......##.",
        "...######...",
        "............",
        "............",
        "............"
    ),
    EmberIconKind.EYE_OFF to listOf(
        ".#..........",
        "..##.####...",
        ".#.#.....##.",
        "#...##....#.",
        "#..#..##..#.",
        "#..#....#.#.",
        ".##.....##..",
        "...####..##.",
        "..........#.",
        "............",
        "............",
        "............"
    ),
    EmberIconKind.REPEAT to listOf(
        ".......#....",
        "..#######...",
        ".#......#...",
        "#........#..",
        "#...........",
        "............",
        "..........#.",
        "..#.......#.",
        "...#......#.",
        "...#######..",
        "....#.......",
        "............"
    )
)

@Composable
fun EmberIcon(
    kind: EmberIconKind,
    tint: Color = Ember.colors.textPrimary,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val usePixel = Ember.spec.usePixelIcons
    if (usePixel) {
        val grid = pixelMaps[kind] ?: pixelMaps[EmberIconKind.SPARKLE]!!
        Canvas(modifier = modifier.size(size)) {
            val rows = grid.size
            val cols = grid[0].length
            val cellW = this.size.width / cols
            val cellH = this.size.height / rows
            for (r in 0 until rows) {
                val line = grid[r]
                for (c in 0 until cols) {
                    if (line[c] == '#') {
                        drawRect(
                            color = tint,
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW + 0.35f, cellH + 0.35f)
                        )
                    }
                }
            }
        }
    } else {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (kind) {
                EmberIconKind.HOME -> {
                    val p = Path().apply {
                        moveTo(w * 0.14f, h * 0.46f)
                        lineTo(w * 0.5f, h * 0.16f)
                        lineTo(w * 0.86f, h * 0.46f)
                        moveTo(w * 0.24f, h * 0.42f)
                        lineTo(w * 0.24f, h * 0.84f)
                        lineTo(w * 0.76f, h * 0.84f)
                        lineTo(w * 0.76f, h * 0.42f)
                    }
                    drawPath(p, tint, style = stroke)
                }
                EmberIconKind.HISTORY -> {
                    drawLine(tint, Offset(w * 0.33f, h * 0.2f), Offset(w * 0.33f, h * 0.8f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.19f, h * 0.34f), Offset(w * 0.33f, h * 0.2f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.47f, h * 0.34f), Offset(w * 0.33f, h * 0.2f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.67f, h * 0.2f), Offset(w * 0.67f, h * 0.8f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.53f, h * 0.66f), Offset(w * 0.67f, h * 0.8f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.81f, h * 0.66f), Offset(w * 0.67f, h * 0.8f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.PEOPLE -> {
                    drawCircle(tint, w * 0.16f, Offset(w * 0.39f, h * 0.34f), style = stroke)
                    val arc = Path().apply {
                        moveTo(w * 0.14f, h * 0.82f)
                        cubicTo(w * 0.14f, h * 0.56f, w * 0.64f, h * 0.56f, w * 0.64f, h * 0.82f)
                    }
                    drawPath(arc, tint, style = stroke)
                    drawCircle(tint, w * 0.11f, Offset(w * 0.72f, h * 0.38f), style = stroke)
                    val arc2 = Path().apply {
                        moveTo(w * 0.68f, h * 0.62f)
                        cubicTo(w * 0.82f, h * 0.62f, w * 0.88f, h * 0.70f, w * 0.88f, h * 0.82f)
                    }
                    drawPath(arc2, tint, style = stroke)
                }
                EmberIconKind.STATS -> {
                    drawLine(tint, Offset(w * 0.14f, h * 0.82f), Offset(w * 0.86f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawRoundRect(tint, Offset(w * 0.2f, h * 0.52f), Size(w * 0.15f, h * 0.3f), CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.43f, h * 0.34f), Size(w * 0.15f, h * 0.48f), CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.66f, h * 0.18f), Size(w * 0.15f, h * 0.64f), CornerRadius(3f, 3f), style = stroke)
                }
                EmberIconKind.SETTINGS -> {
                    drawCircle(tint, w * 0.16f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                    drawCircle(tint, w * 0.34f, Offset(w * 0.5f, h * 0.5f), style = Stroke(w * 0.08f))
                    for (i in 0 until 8) {
                        val angle = Math.toRadians(i * 45.0)
                        val sx = (w * 0.5f + kotlin.math.cos(angle) * w * 0.34f).toFloat()
                        val sy = (h * 0.5f + kotlin.math.sin(angle) * h * 0.34f).toFloat()
                        val ex = (w * 0.5f + kotlin.math.cos(angle) * w * 0.44f).toFloat()
                        val ey = (h * 0.5f + kotlin.math.sin(angle) * h * 0.44f).toFloat()
                        drawLine(tint, Offset(sx, sy), Offset(ex, ey), stroke.width, StrokeCap.Round)
                    }
                }
                EmberIconKind.PLUS -> {
                    drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.18f, h * 0.5f), Offset(w * 0.82f, h * 0.5f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.SEARCH -> {
                    drawCircle(tint, w * 0.27f, Offset(w * 0.44f, h * 0.44f), style = stroke)
                    drawLine(tint, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.84f, h * 0.84f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.FILTER -> {
                    drawLine(tint, Offset(w * 0.16f, h * 0.28f), Offset(w * 0.84f, h * 0.28f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.28f, h * 0.5f), Offset(w * 0.72f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.42f, h * 0.72f), Offset(w * 0.58f, h * 0.72f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.MORE -> {
                    drawCircle(tint, w * 0.06f, Offset(w * 0.5f, h * 0.24f))
                    drawCircle(tint, w * 0.06f, Offset(w * 0.5f, h * 0.5f))
                    drawCircle(tint, w * 0.06f, Offset(w * 0.5f, h * 0.76f))
                }
                EmberIconKind.ARROW_UP -> {
                    drawLine(tint, Offset(w * 0.5f, h * 0.82f), Offset(w * 0.5f, h * 0.18f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.44f), Offset(w * 0.5f, h * 0.18f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.44f), Offset(w * 0.5f, h * 0.18f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.ARROW_DOWN -> {
                    drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.56f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.56f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.ARROW_UP_RIGHT -> {
                    drawLine(tint, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.76f, h * 0.24f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.76f, h * 0.24f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.76f, h * 0.64f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.ARROW_DOWN_LEFT -> {
                    drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.36f), Offset(w * 0.24f, h * 0.76f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.64f, h * 0.76f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.BACK -> {
                    drawLine(tint, Offset(w * 0.8f, h * 0.5f), Offset(w * 0.2f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.45f, h * 0.24f), Offset(w * 0.2f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.45f, h * 0.76f), Offset(w * 0.2f, h * 0.5f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.CHEVRON_LEFT -> {
                    drawLine(tint, Offset(w * 0.62f, h * 0.22f), Offset(w * 0.34f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.34f, h * 0.5f), Offset(w * 0.62f, h * 0.78f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.CHEVRON_RIGHT -> {
                    drawLine(tint, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.66f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.66f, h * 0.5f), Offset(w * 0.38f, h * 0.78f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.CLOSE -> {
                    drawLine(tint, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.CHECK -> {
                    val p = Path().apply {
                        moveTo(w * 0.18f, h * 0.52f)
                        lineTo(w * 0.4f, h * 0.74f)
                        lineTo(w * 0.82f, h * 0.26f)
                    }
                    drawPath(p, tint, style = stroke)
                }
                EmberIconKind.WALLET -> {
                    drawRoundRect(tint, Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.54f), CornerRadius(w * 0.12f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.58f, h * 0.42f), Size(w * 0.28f, h * 0.18f), CornerRadius(w * 0.06f), style = stroke)
                }
                EmberIconKind.CALENDAR -> {
                    drawRoundRect(tint, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.62f), CornerRadius(w * 0.1f), style = stroke)
                    drawLine(tint, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.84f, h * 0.42f), stroke.width)
                    drawLine(tint, Offset(w * 0.34f, h * 0.14f), Offset(w * 0.34f, h * 0.28f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.66f, h * 0.14f), Offset(w * 0.66f, h * 0.28f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.TRASH -> {
                    drawLine(tint, Offset(w * 0.2f, h * 0.26f), Offset(w * 0.8f, h * 0.26f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), stroke.width, StrokeCap.Round)
                    drawRoundRect(tint, Offset(w * 0.26f, h * 0.3f), Size(w * 0.48f, h * 0.54f), CornerRadius(w * 0.08f), style = stroke)
                }
                EmberIconKind.EDIT -> {
                    val p = Path().apply {
                        moveTo(w * 0.2f, h * 0.8f)
                        lineTo(w * 0.32f, h * 0.78f)
                        lineTo(w * 0.78f, h * 0.32f)
                        lineTo(w * 0.68f, h * 0.22f)
                        lineTo(w * 0.22f, h * 0.68f)
                        close()
                    }
                    drawPath(p, tint, style = stroke)
                }
                EmberIconKind.PALETTE, EmberIconKind.SPARKLE -> {
                    drawCircle(tint, w * 0.32f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                    drawCircle(tint, w * 0.08f, Offset(w * 0.38f, h * 0.42f))
                    drawCircle(tint, w * 0.08f, Offset(w * 0.62f, h * 0.42f))
                    drawCircle(tint, w * 0.08f, Offset(w * 0.5f, h * 0.64f))
                }
                EmberIconKind.SHIELD -> {
                    val p = Path().apply {
                        moveTo(w * 0.5f, h * 0.14f)
                        lineTo(w * 0.82f, h * 0.28f)
                        lineTo(w * 0.8f, h * 0.56f)
                        cubicTo(w * 0.76f, h * 0.72f, w * 0.62f, h * 0.82f, w * 0.5f, h * 0.88f)
                        cubicTo(w * 0.38f, h * 0.82f, w * 0.24f, h * 0.72f, w * 0.2f, h * 0.56f)
                        lineTo(w * 0.18f, h * 0.28f)
                        close()
                    }
                    drawPath(p, tint, style = stroke)
                }
                EmberIconKind.INFO -> {
                    drawCircle(tint, w * 0.36f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                    drawLine(tint, Offset(w * 0.5f, h * 0.48f), Offset(w * 0.5f, h * 0.7f), stroke.width, StrokeCap.Round)
                    drawCircle(tint, w * 0.05f, Offset(w * 0.5f, h * 0.32f))
                }
                EmberIconKind.CLOCK -> {
                    drawCircle(tint, w * 0.36f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                    drawLine(tint, Offset(w * 0.5f, h * 0.3f), Offset(w * 0.5f, h * 0.52f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.5f, h * 0.52f), Offset(w * 0.66f, h * 0.62f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.ALERT -> {
                    val p = Path().apply {
                        moveTo(w * 0.5f, h * 0.16f)
                        lineTo(w * 0.86f, h * 0.82f)
                        lineTo(w * 0.14f, h * 0.82f)
                        close()
                    }
                    drawPath(p, tint, style = stroke)
                    drawLine(tint, Offset(w * 0.5f, h * 0.4f), Offset(w * 0.5f, h * 0.6f), stroke.width, StrokeCap.Round)
                    drawCircle(tint, w * 0.045f, Offset(w * 0.5f, h * 0.72f))
                }
                EmberIconKind.QR -> {
                    val sq = Size(w * 0.28f, h * 0.28f)
                    drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), sq, CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.58f, h * 0.14f), sq, CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.14f, h * 0.58f), sq, CornerRadius(3f, 3f), style = stroke)
                    drawRect(tint, Offset(w * 0.58f, h * 0.58f), Size(w * 0.12f, h * 0.12f))
                    drawRect(tint, Offset(w * 0.74f, h * 0.74f), Size(w * 0.12f, h * 0.12f))
                    drawRect(tint, Offset(w * 0.74f, h * 0.58f), Size(w * 0.12f, h * 0.08f))
                    drawRect(tint, Offset(w * 0.58f, h * 0.74f), Size(w * 0.08f, h * 0.12f))
                }
                EmberIconKind.EYE -> {
                    val p = Path().apply {
                        moveTo(w * 0.12f, h * 0.5f)
                        cubicTo(w * 0.3f, h * 0.22f, w * 0.7f, h * 0.22f, w * 0.88f, h * 0.5f)
                        cubicTo(w * 0.7f, h * 0.78f, w * 0.3f, h * 0.78f, w * 0.12f, h * 0.5f)
                    }
                    drawPath(p, tint, style = stroke)
                    drawCircle(tint, w * 0.13f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                }
                EmberIconKind.EYE_OFF -> {
                    val p = Path().apply {
                        moveTo(w * 0.12f, h * 0.5f)
                        cubicTo(w * 0.3f, h * 0.24f, w * 0.7f, h * 0.24f, w * 0.88f, h * 0.5f)
                    }
                    drawPath(p, tint, style = stroke)
                    drawLine(tint, Offset(w * 0.18f, h * 0.2f), Offset(w * 0.82f, h * 0.82f), stroke.width, StrokeCap.Round)
                }
                EmberIconKind.REPEAT -> {
                    drawLine(tint, Offset(w * 0.22f, h * 0.32f), Offset(w * 0.78f, h * 0.32f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.64f, h * 0.18f), Offset(w * 0.78f, h * 0.32f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.64f, h * 0.46f), Offset(w * 0.78f, h * 0.32f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.78f, h * 0.68f), Offset(w * 0.22f, h * 0.68f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.36f, h * 0.54f), Offset(w * 0.22f, h * 0.68f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.36f, h * 0.82f), Offset(w * 0.22f, h * 0.68f), stroke.width, StrokeCap.Round)
                }
            }
        }
    }
}

fun categoryTag(category: CategoryId): String = when (category) {
    CategoryId.FOOD -> "FD"
    CategoryId.TRANSPORT -> "TR"
    CategoryId.SHOPPING -> "SH"
    CategoryId.EDUCATION -> "ED"
    CategoryId.ENTERTAINMENT -> "EN"
    CategoryId.BILLS -> "BL"
    CategoryId.HEALTH -> "HL"
    CategoryId.SUBSCRIPTIONS -> "SB"
    CategoryId.SALARY -> "SL"
    CategoryId.POCKET_MONEY -> "PM"
    CategoryId.FREELANCE -> "FL"
    CategoryId.GIFT -> "GF"
    CategoryId.REFUND -> "RF"
    CategoryId.OTHER -> "OT"
}

fun categoryAccentColor(category: CategoryId): Color = when (category) {
    CategoryId.FOOD -> Color(0xFFFF8A4C)
    CategoryId.TRANSPORT -> Color(0xFF24D4FF)
    CategoryId.SHOPPING -> Color(0xFFC084FC)
    CategoryId.EDUCATION -> Color(0xFF60A5FA)
    CategoryId.ENTERTAINMENT -> Color(0xFFF472B6)
    CategoryId.BILLS -> Color(0xFFFFB020)
    CategoryId.HEALTH -> Color(0xFF34D399)
    CategoryId.SUBSCRIPTIONS -> Color(0xFF818CF8)
    CategoryId.SALARY -> Color(0xFFB8F200)
    CategoryId.POCKET_MONEY -> Color(0xFF4ADE80)
    CategoryId.FREELANCE -> Color(0xFF2DD4BF)
    CategoryId.GIFT -> Color(0xFFFBBF24)
    CategoryId.REFUND -> Color(0xFF38BDF8)
    CategoryId.OTHER -> Color(0xFF94A3B8)
}
