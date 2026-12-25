package app.nivra.ui.icons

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
import app.nivra.domain.model.CategoryId
import app.nivra.ui.theme.Nivra

enum class NivraIconKind {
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

private val pixelMaps: Map<NivraIconKind, List<String>> = mapOf(
    NivraIconKind.HOME to listOf(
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
    NivraIconKind.HISTORY to listOf(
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
    NivraIconKind.PEOPLE to listOf(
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
    NivraIconKind.STATS to listOf(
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
    NivraIconKind.SETTINGS to listOf(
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
    NivraIconKind.PLUS to listOf(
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
    NivraIconKind.SEARCH to listOf(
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
    NivraIconKind.FILTER to listOf(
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
    NivraIconKind.MORE to listOf(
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
    NivraIconKind.ARROW_UP to listOf(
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
    NivraIconKind.ARROW_DOWN to listOf(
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
    NivraIconKind.ARROW_UP_RIGHT to listOf(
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
    NivraIconKind.ARROW_DOWN_LEFT to listOf(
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
    NivraIconKind.WALLET to listOf(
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
    NivraIconKind.CALENDAR to listOf(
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
    NivraIconKind.CHECK to listOf(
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
    NivraIconKind.CLOSE to listOf(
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
    NivraIconKind.BACK to listOf(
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
    NivraIconKind.CHEVRON_LEFT to listOf(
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
    NivraIconKind.CHEVRON_RIGHT to listOf(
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
    NivraIconKind.TRASH to listOf(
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
    NivraIconKind.EDIT to listOf(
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
    NivraIconKind.PALETTE to listOf(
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
    NivraIconKind.SHIELD to listOf(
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
    NivraIconKind.INFO to listOf(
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
    NivraIconKind.CLOCK to listOf(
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
    NivraIconKind.ALERT to listOf(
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
    NivraIconKind.SPARKLE to listOf(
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
    NivraIconKind.QR to listOf(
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
    NivraIconKind.EYE to listOf(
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
    NivraIconKind.EYE_OFF to listOf(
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
    NivraIconKind.REPEAT to listOf(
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
fun NivraIcon(
    kind: NivraIconKind,
    tint: Color = Nivra.colors.textPrimary,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val usePixel = Nivra.spec.usePixelIcons
    if (usePixel) {
        val grid = pixelMaps[kind] ?: pixelMaps[NivraIconKind.SPARKLE]!!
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
                NivraIconKind.HOME -> {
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
                NivraIconKind.HISTORY -> {
                    drawLine(tint, Offset(w * 0.33f, h * 0.2f), Offset(w * 0.33f, h * 0.8f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.19f, h * 0.34f), Offset(w * 0.33f, h * 0.2f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.47f, h * 0.34f), Offset(w * 0.33f, h * 0.2f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.67f, h * 0.2f), Offset(w * 0.67f, h * 0.8f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.53f, h * 0.66f), Offset(w * 0.67f, h * 0.8f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.81f, h * 0.66f), Offset(w * 0.67f, h * 0.8f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.PEOPLE -> {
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
                NivraIconKind.STATS -> {
                    drawLine(tint, Offset(w * 0.14f, h * 0.82f), Offset(w * 0.86f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawRoundRect(tint, Offset(w * 0.2f, h * 0.52f), Size(w * 0.15f, h * 0.3f), CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.43f, h * 0.34f), Size(w * 0.15f, h * 0.48f), CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.66f, h * 0.18f), Size(w * 0.15f, h * 0.64f), CornerRadius(3f, 3f), style = stroke)
                }
                NivraIconKind.SETTINGS -> {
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
                NivraIconKind.PLUS -> {
                    drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.18f, h * 0.5f), Offset(w * 0.82f, h * 0.5f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.SEARCH -> {
                    drawCircle(tint, w * 0.27f, Offset(w * 0.44f, h * 0.44f), style = stroke)
                    drawLine(tint, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.84f, h * 0.84f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.FILTER -> {
                    drawLine(tint, Offset(w * 0.16f, h * 0.28f), Offset(w * 0.84f, h * 0.28f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.28f, h * 0.5f), Offset(w * 0.72f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.42f, h * 0.72f), Offset(w * 0.58f, h * 0.72f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.MORE -> {
                    drawCircle(tint, w * 0.06f, Offset(w * 0.5f, h * 0.24f))
                    drawCircle(tint, w * 0.06f, Offset(w * 0.5f, h * 0.5f))
                    drawCircle(tint, w * 0.06f, Offset(w * 0.5f, h * 0.76f))
                }
                NivraIconKind.ARROW_UP -> {
                    drawLine(tint, Offset(w * 0.5f, h * 0.82f), Offset(w * 0.5f, h * 0.18f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.44f), Offset(w * 0.5f, h * 0.18f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.44f), Offset(w * 0.5f, h * 0.18f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.ARROW_DOWN -> {
                    drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.56f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.56f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.ARROW_UP_RIGHT -> {
                    drawLine(tint, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.76f, h * 0.24f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.76f, h * 0.24f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.76f, h * 0.64f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.ARROW_DOWN_LEFT -> {
                    drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.36f), Offset(w * 0.24f, h * 0.76f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.64f, h * 0.76f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.BACK -> {
                    drawLine(tint, Offset(w * 0.8f, h * 0.5f), Offset(w * 0.2f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.45f, h * 0.24f), Offset(w * 0.2f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.45f, h * 0.76f), Offset(w * 0.2f, h * 0.5f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.CHEVRON_LEFT -> {
                    drawLine(tint, Offset(w * 0.62f, h * 0.22f), Offset(w * 0.34f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.34f, h * 0.5f), Offset(w * 0.62f, h * 0.78f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.CHEVRON_RIGHT -> {
                    drawLine(tint, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.66f, h * 0.5f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.66f, h * 0.5f), Offset(w * 0.38f, h * 0.78f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.CLOSE -> {
                    drawLine(tint, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.CHECK -> {
                    val p = Path().apply {
                        moveTo(w * 0.18f, h * 0.52f)
                        lineTo(w * 0.4f, h * 0.74f)
                        lineTo(w * 0.82f, h * 0.26f)
                    }
                    drawPath(p, tint, style = stroke)
                }
                NivraIconKind.WALLET -> {
                    drawRoundRect(tint, Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.54f), CornerRadius(w * 0.12f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.58f, h * 0.42f), Size(w * 0.28f, h * 0.18f), CornerRadius(w * 0.06f), style = stroke)
                }
                NivraIconKind.CALENDAR -> {
                    drawRoundRect(tint, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.62f), CornerRadius(w * 0.1f), style = stroke)
                    drawLine(tint, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.84f, h * 0.42f), stroke.width)
                    drawLine(tint, Offset(w * 0.34f, h * 0.14f), Offset(w * 0.34f, h * 0.28f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.66f, h * 0.14f), Offset(w * 0.66f, h * 0.28f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.TRASH -> {
                    drawLine(tint, Offset(w * 0.2f, h * 0.26f), Offset(w * 0.8f, h * 0.26f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), stroke.width, StrokeCap.Round)
                    drawRoundRect(tint, Offset(w * 0.26f, h * 0.3f), Size(w * 0.48f, h * 0.54f), CornerRadius(w * 0.08f), style = stroke)
                }
                NivraIconKind.EDIT -> {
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
                NivraIconKind.PALETTE, NivraIconKind.SPARKLE -> {
                    drawCircle(tint, w * 0.32f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                    drawCircle(tint, w * 0.08f, Offset(w * 0.38f, h * 0.42f))
                    drawCircle(tint, w * 0.08f, Offset(w * 0.62f, h * 0.42f))
                    drawCircle(tint, w * 0.08f, Offset(w * 0.5f, h * 0.64f))
                }
                NivraIconKind.SHIELD -> {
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
                NivraIconKind.INFO -> {
                    drawCircle(tint, w * 0.36f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                    drawLine(tint, Offset(w * 0.5f, h * 0.48f), Offset(w * 0.5f, h * 0.7f), stroke.width, StrokeCap.Round)
                    drawCircle(tint, w * 0.05f, Offset(w * 0.5f, h * 0.32f))
                }
                NivraIconKind.CLOCK -> {
                    drawCircle(tint, w * 0.36f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                    drawLine(tint, Offset(w * 0.5f, h * 0.3f), Offset(w * 0.5f, h * 0.52f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.5f, h * 0.52f), Offset(w * 0.66f, h * 0.62f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.ALERT -> {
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
                NivraIconKind.QR -> {
                    val sq = Size(w * 0.28f, h * 0.28f)
                    drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), sq, CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.58f, h * 0.14f), sq, CornerRadius(3f, 3f), style = stroke)
                    drawRoundRect(tint, Offset(w * 0.14f, h * 0.58f), sq, CornerRadius(3f, 3f), style = stroke)
                    drawRect(tint, Offset(w * 0.58f, h * 0.58f), Size(w * 0.12f, h * 0.12f))
                    drawRect(tint, Offset(w * 0.74f, h * 0.74f), Size(w * 0.12f, h * 0.12f))
                    drawRect(tint, Offset(w * 0.74f, h * 0.58f), Size(w * 0.12f, h * 0.08f))
                    drawRect(tint, Offset(w * 0.58f, h * 0.74f), Size(w * 0.08f, h * 0.12f))
                }
                NivraIconKind.EYE -> {
                    val p = Path().apply {
                        moveTo(w * 0.12f, h * 0.5f)
                        cubicTo(w * 0.3f, h * 0.22f, w * 0.7f, h * 0.22f, w * 0.88f, h * 0.5f)
                        cubicTo(w * 0.7f, h * 0.78f, w * 0.3f, h * 0.78f, w * 0.12f, h * 0.5f)
                    }
                    drawPath(p, tint, style = stroke)
                    drawCircle(tint, w * 0.13f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                }
                NivraIconKind.EYE_OFF -> {
                    val p = Path().apply {
                        moveTo(w * 0.12f, h * 0.5f)
                        cubicTo(w * 0.3f, h * 0.24f, w * 0.7f, h * 0.24f, w * 0.88f, h * 0.5f)
                    }
                    drawPath(p, tint, style = stroke)
                    drawLine(tint, Offset(w * 0.18f, h * 0.2f), Offset(w * 0.82f, h * 0.82f), stroke.width, StrokeCap.Round)
                }
                NivraIconKind.REPEAT -> {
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
