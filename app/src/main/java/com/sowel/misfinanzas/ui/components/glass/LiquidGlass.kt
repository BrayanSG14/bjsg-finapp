package com.sowel.misfinanzas.ui.components.glass

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.ui.theme.Motion
import com.sowel.misfinanzas.ui.theme.Radius
import com.sowel.misfinanzas.ui.theme.glass
import com.sowel.misfinanzas.ui.theme.pressable
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.abs

/**
 * Óptica de una lámina de vidrio. El color sale siempre del tema ([MaterialTheme.glass]).
 *
 * @property blurRadius desenfoque del contenido que pasa por debajo.
 * @property lensBand ancho del canto que curva la luz.
 * @property lensBend cuánto se desplaza la imagen justo en el borde. Por debajo de un tercio de
 * [lensBand] el canto comprime la imagen; por encima la invierte y llama la atención.
 * @property chroma separación de color en el canto, como fracción de [lensBend].
 * @property rimWidth grosor del borde especular.
 * @property gloss intensidad del brillo en reposo; al presionar sube a 1.
 */
@Immutable
data class GlassMaterial(
    val blurRadius: Dp,
    val lensBand: Dp,
    val lensBend: Dp,
    val chroma: Float,
    val rimWidth: Dp,
    val gloss: Float
)

object GlassDefaults {
    /** Barra inferior y selector. */
    val chrome = GlassMaterial(
        blurRadius = 22.dp,
        lensBand = 16.dp,
        lensBend = 5.dp,
        chroma = 0.10f,
        rimWidth = 0.75.dp,
        gloss = 0.75f
    )

    /** Tarjeta hero: no flota, así que solo aporta borde y brillo. */
    val hero = GlassMaterial(
        blurRadius = 0.dp,
        lensBand = 0.dp,
        lensBend = 0.dp,
        chroma = 0f,
        rimWidth = 0.75.dp,
        gloss = 0.80f
    )

    /** Alto que ocupan las piezas flotantes, sin contar las barras del sistema. */
    val topBarSpace: Dp = 56.dp
    val bottomBarSpace: Dp = 84.dp

    @Composable
    fun hazeStyle(material: GlassMaterial = chrome, veil: Color = MaterialTheme.glass.veil): HazeStyle {
        val background = MaterialTheme.colorScheme.background
        return remember(veil, background, material) {
            HazeStyle(
                backgroundColor = background,
                tints = listOf(HazeTint(veil)),
                blurRadius = material.blurRadius,
                noiseFactor = 0f,
                // Sin blur disponible, el velo solo no basta para leer encima.
                fallbackTint = HazeTint(background.copy(alpha = 0.94f))
            )
        }
    }
}

/** Distancia al borde y su normal; la comparten la lente y el brillo. */
private const val ROUNDED_RECT_AGSL = """
uniform float2 uSize;
uniform float uRadius;
uniform float uBand;

// xy: normal hacia fuera. z: distancia al borde, negativa dentro.
float3 edgeOf(float2 p) {
    float2 c = p - uSize * 0.5;
    float2 q = abs(c) - uSize * 0.5 + uRadius;
    float d = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - uRadius;
    float2 n = (q.x > 0.0 && q.y > 0.0)
        ? normalize(q)
        : (q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0));
    float2 s = float2(c.x < 0.0 ? -1.0 : 1.0, c.y < 0.0 ? -1.0 : 1.0);
    return float3(n * s, d);
}
"""

/** Refracción: solo el canto dobla lo que hay debajo; el centro queda intacto y legible. */
private const val LENS_AGSL = """
uniform shader content;
uniform float uBend;
uniform float uChroma;
""" + ROUNDED_RECT_AGSL + """
half4 main(float2 p) {
    float3 e = edgeOf(p);
    float t = clamp(1.0 + e.z / uBand, 0.0, 1.0);
    if (t <= 0.0) return content.eval(p);

    float2 shift = e.xy * uBend * t * t * t;
    float2 uv = p - shift;
    half4 c = content.eval(uv);
    float2 split = shift * uChroma;
    c.r = content.eval(uv + split).r;
    c.b = content.eval(uv - split).b;
    return c;
}
"""

/**
 * Brillo: un filo de luz en el canto que mira al foco, su eco enfrente y una claridad amplia junto a
 * la esquina iluminada. El tramado final evita las bandas visibles sobre negro OLED.
 */
private const val SHEEN_AGSL = """
uniform float2 uLight;
layout(color) uniform float4 uColor;
""" + ROUNDED_RECT_AGSL + """
half4 main(float2 p) {
    float3 e = edgeOf(p);
    float t = clamp(1.0 + e.z / uBand, 0.0, 1.0);
    float edge = t * t * t;
    float facing = dot(e.xy, uLight);
    float front = max(facing, 0.0);
    float back = max(-facing, 0.0);
    float rim = edge * (0.10 + 0.90 * front * front + 0.30 * back * back);

    float reach = max(uSize.x, uSize.y) * 0.85;
    float bloom = clamp(1.0 - length(p - uSize * float2(0.10, -0.10)) / reach, 0.0, 1.0);

    float a = (rim * 0.65 + bloom * bloom * 0.45) * uColor.a;
    float dither = fract(sin(dot(p, float2(12.9898, 78.233))) * 43758.5453) - 0.5;
    a = clamp(a + dither / 255.0, 0.0, 1.0);
    return half4(half3(uColor.rgb) * a, a);
}
"""

/** La luz viene de arriba y un poco de la izquierda, igual en toda la app. */
private val LightDirection = Offset(-0.5f, -0.866f)

private fun compiles(source: String): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            runCatching { RuntimeShader(source) }.isSuccess

private val lensAvailable: Boolean by lazy { compiles(LENS_AGSL) }
private val sheenAvailable: Boolean by lazy { compiles(SHEEN_AGSL) }

private fun CornerBasedShape.radiusPx(size: Size, density: Density): Float =
    topStart.toPx(size, density).coerceAtMost(size.minDimension / 2f)

/** Degradado orientado según [LightDirection] que cubre [size] de extremo a extremo. */
private fun directionalBrush(size: Size, vararg stops: Pair<Float, Color>): Brush {
    val reach = (abs(LightDirection.x) * size.width + abs(LightDirection.y) * size.height) / 2f
    val centre = Offset(size.width / 2f, size.height / 2f)
    return Brush.linearGradient(
        *stops,
        start = centre + LightDirection * reach,
        end = centre - LightDirection * reach
    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun lensEffect(
    shader: RuntimeShader,
    size: Size,
    radius: Float,
    density: Density,
    material: GlassMaterial
): RenderEffect = with(density) {
    shader.setFloatUniform("uSize", size.width, size.height)
    shader.setFloatUniform("uRadius", radius)
    shader.setFloatUniform("uBand", material.lensBand.toPx().coerceIn(1f, size.minDimension / 2f))
    shader.setFloatUniform("uBend", material.lensBend.toPx())
    shader.setFloatUniform("uChroma", material.chroma)
    AndroidRenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
}

/** Refracta en el canto todo lo que se dibuje después. No hace nada antes de Android 13. */
@Composable
private fun Modifier.liquidLens(shape: CornerBasedShape, material: GlassMaterial): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    if (!lensAvailable || material.lensBend <= 0.dp) return this
    val shader = remember { RuntimeShader(LENS_AGSL) }
    return graphicsLayer {
        renderEffect = if (size.minDimension >= 2f) {
            lensEffect(shader, size, shape.radiusPx(size, this), this, material)
        } else {
            null
        }
    }
}

/** Brillo óptico para superficies y controles activos. Antes de Android 13 usa un degradado. */
@Composable
fun Modifier.glassSheen(shape: CornerBasedShape): Modifier {
    val color = MaterialTheme.glass.sheen
    // Se compila una sola vez: el indicador de la barra cambia de tamaño en cada cuadro.
    val cachedShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && sheenAvailable) RuntimeShader(SHEEN_AGSL) else null
    }
    return drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val shader = cachedShader.takeIf { size.minDimension >= 2f }
        val brush = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null) {
            shader.setFloatUniform("uSize", size.width, size.height)
            shader.setFloatUniform("uRadius", shape.radiusPx(size, this))
            shader.setFloatUniform("uBand", 22.dp.toPx().coerceIn(1f, size.minDimension / 2f))
            shader.setFloatUniform("uLight", LightDirection.x, LightDirection.y)
            shader.setColorUniform(
                "uColor",
                android.graphics.Color.valueOf(color.red, color.green, color.blue, color.alpha)
            )
            ShaderBrush(shader)
        } else {
            directionalBrush(
                size,
                0f to color.copy(alpha = color.alpha * 0.45f),
                0.55f to color.copy(alpha = 0f),
                1f to color.copy(alpha = 0f)
            )
        }
        onDrawBehind { drawOutline(outline, brush) }
    }
}

/**
 * Borde especular: la luz entra por arriba a la izquierda y se apaga hacia el lado opuesto. Se
 * dibuja por dentro, así el recorte no se come la mitad del trazo.
 */
@Composable
fun Modifier.glassRim(shape: CornerBasedShape, width: Dp = 0.75.dp): Modifier {
    val colors = MaterialTheme.glass
    return drawWithCache {
        val stroke = width.toPx()
        fun inset(by: Float) = shape.createOutline(
            Size((size.width - by * 2f).coerceAtLeast(0f), (size.height - by * 2f).coerceAtLeast(0f)),
            layoutDirection,
            this
        )

        val rimInset = stroke / 2f
        val bevelInset = stroke * 1.5f
        val rim = inset(rimInset)
        val bevel = inset(bevelInset)
        val rimBrush = directionalBrush(
            size,
            0f to colors.rimLight,
            0.45f to colors.rimMid,
            1f to colors.rimShade
        )
        val bevelBrush = directionalBrush(
            size,
            0f to colors.bevel,
            0.5f to colors.bevel.copy(alpha = 0f),
            1f to colors.bevel.copy(alpha = colors.bevel.alpha * 0.4f)
        )
        onDrawWithContent {
            drawContent()
            if (colors.bevel.alpha > 0f) {
                translate(bevelInset, bevelInset) { drawOutline(bevel, bevelBrush, style = Stroke(stroke)) }
            }
            translate(rimInset, rimInset) { drawOutline(rim, rimBrush, style = Stroke(stroke)) }
        }
    }
}

/**
 * Lámina de vidrio.
 *
 * Con [hazeState] flota: desenfoca y refracta el contenido marcado con `hazeSource`, y proyecta una
 * sombra tenue en claro. Sin él es una superficie apoyada en la página, con relleno sólido.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    shape: CornerBasedShape = Radius.pill,
    material: GlassMaterial = GlassDefaults.chrome,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = MaterialTheme.glass
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val gloss by animateFloatAsState(
        targetValue = if (pressed) 1f else material.gloss,
        animationSpec = Motion.press(),
        label = "glassGloss"
    )

    val press = if (onClick != null) {
        Modifier.pressable(shape = shape, interactionSource = interactionSource, onClick = onClick)
    } else {
        Modifier
    }
    val shadow = if (hazeState != null && colors.shadow.alpha > 0f) {
        Modifier.dropShadow(shape) {
            radius = 20.dp.toPx()
            offset = Offset(0f, 6.dp.toPx())
            color = colors.shadow
        }
    } else {
        Modifier
    }

    Box(modifier = modifier.then(press).then(shadow)) {
        val backdrop = if (hazeState != null) {
            Modifier
                .liquidLens(shape, material)
                .hazeEffect(state = hazeState, style = GlassDefaults.hazeStyle(material))
        } else {
            Modifier.background(colors.solid)
        }
        Box(Modifier.matchParentSize().clip(shape).then(backdrop))
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { alpha = gloss.coerceIn(0f, 1f) }
                .glassSheen(shape)
        )
        Box(Modifier.matchParentSize().glassRim(shape, material.rimWidth))
        content()
    }
}
