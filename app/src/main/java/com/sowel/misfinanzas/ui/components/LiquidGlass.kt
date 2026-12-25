package com.sowel.misfinanzas.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader as AndroidShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.ui.theme.AppSurfaceStyle
import com.sowel.misfinanzas.ui.theme.LocalSurfaceStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin


@Immutable
data class GlassMaterial(
    val blurRadius: Dp = 2.3.dp,
    val tintAlpha: Float = 0.07f,
    val edgeIntensity: Float = 0.010f,
    val outlineIntensity: Float = 0.020f,
    val baseIntensity: Float = 0.013f,
    val edgeDistance: Float = 0.100f,
    val outlineDistance: Float = 0.40f,
    val baseDistance: Float = 0.110f,
    val cornerBoost: Float = 0.050f,
    val ripple: Float = 0.05f,
    val strength: Float = 2.0f,
    val chromatic: Float = 0.20f,
    val magnify: Float = 0.4f,
    val specularAlpha: Float = 0f,
    val fresnel: Float = 0.11f,
    val ambientLift: Float = 0.012f,
    val absorption: Float = 0.03f,
    val rimAlpha: Float = 0.2f,
    val rimWidth: Dp = 0.1.dp,
    val bevel: Dp = 0.dp,
    val gloss: Float = 0.1f,
    val elevation: Dp = 24.dp,
    val shadowAlpha: Float = 0.35f,
    val noiseFactor: Float = 0.002f
)

object GlassDefaults {

    val cardShape = RoundedCornerShape(30.dp)
    val pillShape = RoundedCornerShape(percent = 50)
    val shadowColor = Color(0xFF001020)
    val filmColor = Color(0xFFCFE2F2)

    /** Elevación de las tarjetas en modo Claro/Oscuro. */
    val flatElevation: Dp = 2.dp

    /** Alpha de la sombra en modo Claro/Oscuro. */
    const val FLAT_SHADOW_ALPHA = 0.10f

    val clearMaterial = GlassMaterial()

    val regularMaterial = GlassMaterial(
        blurRadius = 1.dp,
        tintAlpha = 0.14f,
        absorption = 0.05f,
        rimAlpha = 0.52f,
        gloss = 0.26f,
        specularAlpha = 0.90f
    )

    val thinMaterial = GlassMaterial(
        blurRadius = 0.dp,
        tintAlpha = 0.08f,
        edgeIntensity = 0.012f,
        outlineIntensity = 0.020f,
        baseIntensity = 0.010f,
        outlineDistance = 0.560f,
        chromatic = 0.10f,
        magnify = 0.22f,
        bevel = 7.dp,
        rimAlpha = 0.58f,
        rimWidth = 1.3.dp,
        gloss = 0.28f,
        absorption = 0.03f,
        elevation = 8.dp,
        shadowAlpha = 0.16f
    )

    val chromeMaterial = GlassMaterial(
        blurRadius = 2.dp,
        tintAlpha = 0.12f,
        edgeIntensity = 0.011f,
        outlineIntensity = 0.018f,
        baseIntensity = 0.010f,
        outlineDistance = 0.500f,
        chromatic = 0.08f,
        magnify = 0.20f,
        bevel = 8.dp,
        rimAlpha = 0.60f,
        rimWidth = 1.3.dp,
        gloss = 0.30f,
        absorption = 0.05f,
        elevation = 16.dp,
        shadowAlpha = 0.20f
    )

    val bottomBarSpace: Dp = 88.dp
    val topBarSpace: Dp = 68.dp
}

private fun Color.asFilmColor(): Color =
    if (this == Color.White) GlassDefaults.filmColor else this

private const val LIQUID_GLASS_AGSL = """
uniform shader content;

uniform float2 uCenter;
uniform float2 uHalf;
uniform float  uRadius;
uniform float2 uEdge;
uniform float2 uOutline;
uniform float2 uBase;
uniform float  uCorner;
uniform float  uRipple;
uniform float  uZoom;
uniform float  uChroma;
uniform float2 uLight;
uniform float  uSpecular;
uniform float  uFresnel;
uniform float  uAmbient;
uniform float  uAbsorb;
uniform float4 uTint;
uniform float  uAA;

float sdRR(float2 p, float2 h, float r) {
    float2 q = abs(p) - h + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float falloff(float t, float d) {
    float x = clamp(t / max(d, 1.0), 0.0, 1.0);
    float f = 1.0 - x;
    return f * f * (3.0 - 2.0 * f) * f;
}

half4 main(float2 coord) {
    float2 p = coord - uCenter;
    float d = sdRR(p, uHalf, uRadius);

    float cov = clamp(0.5 - d / max(uAA, 0.001), 0.0, 1.0);
    if (cov <= 0.0) {
        return half4(0.0);
    }

    float2 g = float2(
        sdRR(p + float2(1.0, 0.0), uHalf, uRadius) - sdRR(p - float2(1.0, 0.0), uHalf, uRadius),
        sdRR(p + float2(0.0, 1.0), uHalf, uRadius) - sdRR(p - float2(0.0, 1.0), uHalf, uRadius)
    );
    float2 n2 = normalize(g + float2(1e-6, 1e-6));

    float t = max(-d, 0.0);

    float2 q = abs(p) - uHalf + uRadius;
    float corner = smoothstep(0.0, max(uRadius, 1.0) * 0.75, min(q.x, q.y));

    float fe = falloff(t, uEdge.y);
    float fo = falloff(t, uOutline.y);
    float fb = falloff(t, uBase.y);

    float wave = 1.0 + uRipple * sin(t / max(uEdge.y, 1.0) * 9.4248);
    float disp = (uEdge.x * fe + uOutline.x * fo + uBase.x * fb) * (1.0 + uCorner * corner) * wave;

    float2 uv = uCenter + (coord - uCenter) * (1.0 - uZoom) - n2 * disp;
    half4 c = content.eval(uv);

    if (uChroma > 0.0) {
        float2 s = n2 * disp * uChroma;
        c = half4(content.eval(uv - s).r, c.g, content.eval(uv + s).b, c.a);
    }

    c.rgb = mix(c.rgb, half3(uTint.rgb), half(uTint.a));

    float slope = clamp(fe + fo * 0.45, 0.0, 1.0);
    float3 N = normalize(float3(n2 * slope * 1.7, max(1.0 - slope, 0.10)));
    float3 V = float3(0.0, 0.0, 1.0);
    float3 L = normalize(float3(uLight, 0.55));
    float3 H = normalize(L + V);
    float3 H2 = normalize(normalize(float3(-uLight, 0.45)) + V);

    float mask = clamp(fe + fo * 0.5, 0.0, 1.0);
    float spec = pow(max(dot(N, H), 0.0), 44.0) * uSpecular;
    float glint = pow(max(dot(N, H2), 0.0), 22.0) * uSpecular * 0.35;
    float fres = pow(1.0 - max(dot(N, V), 0.0), 3.0) * uFresnel;
    float sky = clamp(dot(N.xy, float2(0.0, -1.0)), 0.0, 1.0);
    float env = sky * sky * uFresnel * 0.55 * mask;
    float absorb = uAbsorb * mask * (1.0 - max(dot(N, V), 0.0));

    float lift = uAmbient + spec + glint + fres + env;
    c.rgb = c.rgb * half(1.0 - absorb) + half3(lift) * c.a;

    return c * half(cov);
}
"""

private val shaderPathSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

private val glassShaderCompiles: Boolean by lazy {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            runCatching { RuntimeShader(LIQUID_GLASS_AGSL) }.isSuccess
}

private fun GlassMaterial.totalIntensity(): Float =
    edgeIntensity + outlineIntensity + baseIntensity

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun buildGlassEffect(
    shader: RuntimeShader,
    density: Density,
    paneSize: Size,
    pad: Float,
    cornerRadiusPx: Float,
    material: GlassMaterial,
    tint: Color,
    lightAngleDeg: Float,
    highlight: Float
): androidx.compose.ui.graphics.RenderEffect {
    with(density) {
        val ref = paneSize.minDimension
        val scale = ref * material.strength
        val rad = (lightAngleDeg * PI / 180f).toFloat()

        shader.setFloatUniform("uCenter", pad + paneSize.width / 2f, pad + paneSize.height / 2f)
        shader.setFloatUniform("uHalf", paneSize.width / 2f, paneSize.height / 2f)
        shader.setFloatUniform("uRadius", cornerRadiusPx)
        shader.setFloatUniform(
            "uEdge",
            material.edgeIntensity * scale,
            (material.edgeDistance * ref).coerceAtLeast(2f)
        )
        shader.setFloatUniform(
            "uOutline",
            material.outlineIntensity * scale,
            (material.outlineDistance * ref).coerceAtLeast(2f)
        )
        shader.setFloatUniform(
            "uBase",
            material.baseIntensity * scale,
            (material.baseDistance * ref).coerceAtLeast(2f)
        )
        shader.setFloatUniform("uCorner", material.cornerBoost * 6f)
        shader.setFloatUniform("uRipple", material.ripple * 2.5f)
        shader.setFloatUniform("uZoom", material.magnify * 0.05f)
        shader.setFloatUniform("uChroma", material.chromatic)
        shader.setFloatUniform("uLight", -cos(rad), -sin(rad))
        shader.setFloatUniform("uSpecular", material.specularAlpha * highlight)
        shader.setFloatUniform("uFresnel", material.fresnel * highlight)
        shader.setFloatUniform("uAmbient", material.ambientLift)
        shader.setFloatUniform("uAbsorb", material.absorption)
        shader.setFloatUniform("uTint", tint.red, tint.green, tint.blue, material.tintAlpha)
        shader.setFloatUniform("uAA", 1.2f)

        val refraction = AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
        val blurPx = material.blurRadius.toPx()
        val chained = if (blurPx >= 0.5f) {
            AndroidRenderEffect.createChainEffect(
                refraction,
                AndroidRenderEffect.createBlurEffect(blurPx, blurPx, AndroidShader.TileMode.CLAMP)
            )
        } else {
            refraction
        }
        return chained.asComposeRenderEffect()
    }
}

private fun DrawScope.drawGlassEdge(
    outline: Outline,
    innerOutline: Outline,
    inset: Float,
    material: GlassMaterial,
    lightAngleDeg: Float,
    highlight: Float,
    sheen: Float
) {
    val rad = (lightAngleDeg * PI / 180f).toFloat()
    val dir = Offset(cos(rad), sin(rad))
    val centre = Offset(size.width / 2f, size.height / 2f)
    val reach = size.maxDimension * 0.80f
    val lightPoint = centre - dir * reach
    val darkPoint = centre + dir * reach
    val rim = material.rimAlpha * highlight
    val gloss = material.gloss * highlight

    drawOutline(
        outline = outline,
        brush = Brush.verticalGradient(
            0.00f to Color.White.copy(alpha = gloss),
            0.08f to Color.White.copy(alpha = gloss * 0.28f),
            0.30f to Color.Transparent,
            0.86f to Color.Transparent,
            1.00f to Color.White.copy(alpha = gloss * 0.55f)
        ),
        blendMode = BlendMode.Plus
    )

    drawOutline(
        outline = outline,
        brush = Brush.linearGradient(
            0.00f to Color.White.copy(alpha = rim * 0.34f),
            0.32f to Color.White.copy(alpha = rim * 0.07f),
            0.68f to Color.White.copy(alpha = rim * 0.05f),
            1.00f to Color.White.copy(alpha = rim * 0.26f),
            start = lightPoint,
            end = darkPoint
        ),
        style = Stroke(width = material.bevel.toPx()),
        blendMode = BlendMode.Plus
    )

    drawOutline(
        outline = outline,
        brush = Brush.linearGradient(
            0.00f to Color.White.copy(alpha = (rim * 1.7f).coerceAtMost(0.98f)),
            0.16f to Color.White.copy(alpha = rim * 0.95f),
            0.48f to Color.White.copy(alpha = rim * 0.30f),
            0.80f to Color.White.copy(alpha = rim * 0.85f),
            1.00f to Color.White.copy(alpha = (rim * 1.5f).coerceAtMost(0.94f)),
            start = lightPoint,
            end = darkPoint
        ),
        style = Stroke(width = material.rimWidth.toPx()),
        blendMode = BlendMode.Plus
    )

    if (material.chromatic > 0f) {
        drawOutline(
            outline = outline,
            brush = Brush.linearGradient(
                0.00f to Color(0xFFB8ECFF).copy(alpha = material.chromatic * 0.55f),
                0.28f to Color.Transparent,
                0.72f to Color.Transparent,
                1.00f to Color(0xFFFFC2E6).copy(alpha = material.chromatic * 0.40f),
                start = lightPoint,
                end = darkPoint
            ),
            style = Stroke(width = material.rimWidth.toPx() * 0.55f),
            blendMode = BlendMode.Plus
        )
    }

    translate(left = inset, top = inset) {
        drawOutline(
            outline = innerOutline,
            brush = Brush.linearGradient(
                0.00f to Color.White.copy(alpha = rim * 0.38f),
                0.40f to Color.White.copy(alpha = rim * 0.04f),
                1.00f to Color.White.copy(alpha = rim * 0.20f),
                start = lightPoint,
                end = darkPoint
            ),
            style = Stroke(width = 0.9.dp.toPx()),
            blendMode = BlendMode.Plus
        )
    }

    if (sheen >= 0f) {
        val p = sheen * 1.5f - 0.25f
        drawOutline(
            outline = outline,
            brush = Brush.linearGradient(
                (p - 0.08f).coerceIn(0f, 1f) to Color.Transparent,
                p.coerceIn(0f, 1f) to Color.White.copy(alpha = 0.055f * highlight),
                (p + 0.08f).coerceIn(0f, 1f) to Color.Transparent,
                start = lightPoint,
                end = darkPoint
            ),
            blendMode = BlendMode.Plus
        )
    }
}

@Composable
fun rememberGlassSheen(periodMillis: Int = 7_000): Float {
    val transition = rememberInfiniteTransition(label = "glassSheen")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing)),
        label = "glassSheenPhase"
    )
    return value
}

@Composable
fun GlassSurface(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = GlassDefaults.cardShape,
    material: GlassMaterial = GlassDefaults.clearMaterial,
    tint: Color = Color.White,
    lightAngleDeg: Float = 45f,
    refraction: Boolean = true,
    animatedSheen: Boolean = false,
    chrome: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val style = LocalSurfaceStyle.current
    val isGlass = style == AppSurfaceStyle.Glass

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val interactive = onClick != null

    val pressSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.975f else 1f,
        animationSpec = pressSpec,
        label = "glassScale"
    )
    val highlight by animateFloatAsState(
        targetValue = if (isPressed && interactive) 1.45f else 1f,
        animationSpec = pressSpec,
        label = "glassHighlight"
    )
    val baseElevation = if (isGlass) material.elevation else GlassDefaults.flatElevation
    val elevation by animateDpAsState(
        targetValue = if (isPressed && interactive) baseElevation * 0.4f else baseElevation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassElevation"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && interactive) 1.5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassPressOffset"
    )

    val filmColor = remember(tint) { tint.asFilmColor() }
    val backdrop = if (chrome) LocalGlassChromeBackdrop.current else LocalGlassBackdrop.current
    val useShader = isGlass && backdrop != null && refraction &&
            shaderPathSupported && glassShaderCompiles
    val sheenPhase = if (isGlass && animatedSheen) rememberGlassSheen() else -1f

    val flatSurface = MaterialTheme.colorScheme.surface
    val flatOutline = MaterialTheme.colorScheme.outlineVariant
    val shadowTone = if (isGlass) GlassDefaults.shadowColor else Color.Black
    val shadowStrength = if (isGlass) material.shadowAlpha else GlassDefaults.FLAT_SHADOW_ALPHA

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = pressOffset.toPx()
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowTone.copy(alpha = shadowStrength),
                spotColor = shadowTone.copy(alpha = (shadowStrength * 1.4f).coerceAtMost(1f)),
                clip = false
            )
            .then(if (useShader) Modifier else Modifier.clip(shape))
            .then(
                if (interactive) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick!!
                    )
                } else Modifier
            )
    ) {
        when {
            !isGlass -> {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(flatSurface, shape)
                        .border(1.dp, flatOutline, shape)
                )
            }

            useShader -> {
                GlassShaderBackdrop(
                    backdrop = backdrop!!,
                    shape = shape,
                    material = material,
                    tint = filmColor,
                    lightAngleDeg = lightAngleDeg,
                    highlight = highlight,
                    modifier = Modifier.matchParentSize()
                )
            }

            else -> {
                val hazeStyle = remember(material, filmColor) {
                    HazeStyle(
                        tints = listOf(HazeTint(filmColor.copy(alpha = material.tintAlpha * 0.5f))),
                        blurRadius = material.blurRadius,
                        noiseFactor = material.noiseFactor
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .hazeEffect(state = hazeState, style = hazeStyle)
                )
            }
        }

        if (isGlass) {
            GlassEdgeOverlay(
                shape = shape,
                material = material,
                lightAngleDeg = lightAngleDeg,
                highlight = highlight,
                sheen = sheenPhase,
                modifier = Modifier.matchParentSize()
            )
        }

        content()
    }
}

@Composable
private fun GlassEdgeOverlay(
    shape: CornerBasedShape,
    material: GlassMaterial,
    lightAngleDeg: Float,
    highlight: Float,
    sheen: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val inset = material.bevel.toPx().coerceAtMost(size.minDimension / 6f)
            val innerSize = Size(
                (size.width - inset * 2f).coerceAtLeast(1f),
                (size.height - inset * 2f).coerceAtLeast(1f)
            )
            val innerOutline = shape.createOutline(innerSize, layoutDirection, this)
            onDrawBehind {
                drawGlassEdge(
                    outline = outline,
                    innerOutline = innerOutline,
                    inset = inset,
                    material = material,
                    lightAngleDeg = lightAngleDeg,
                    highlight = highlight,
                    sheen = sheen
                )
            }
        }
    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun GlassShaderBackdrop(
    backdrop: Backdrop,
    shape: CornerBasedShape,
    material: GlassMaterial,
    tint: Color,
    lightAngleDeg: Float,
    highlight: Float,
    modifier: Modifier = Modifier
) {
    val glassLayer = rememberGraphicsLayer()
    val shader = remember { RuntimeShader(LIQUID_GLASS_AGSL) }
    var origin by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .onGloballyPositioned { origin = it.positionInRoot() }
            .drawWithCache {
                val density = this
                val ref = size.minDimension
                val blurPx = material.blurRadius.toPx()
                val maxDisp = material.totalIntensity() * ref * material.strength *
                        (1f + material.cornerBoost * 6f) + ref * material.magnify * 0.05f
                val pad = (blurPx * 3f + maxDisp + 6f).coerceIn(0f, 240f)
                val cornerRadiusPx = shape.topStart
                    .toPx(size, density)
                    .coerceAtMost(min(size.width, size.height) / 2f)
                val paddedSize = IntSize(
                    (size.width + pad * 2f).roundToInt().coerceAtLeast(1),
                    (size.height + pad * 2f).roundToInt().coerceAtLeast(1)
                )

                onDrawBehind {
                    if (size.minDimension < 1f) return@onDrawBehind

                    @Suppress("UNUSED_VARIABLE")
                    val version = backdrop.version

                    glassLayer.record(size = paddedSize) {
                        drawBackdropAligned(backdrop, origin, pad)
                    }
                    glassLayer.renderEffect = buildGlassEffect(
                        shader = shader,
                        density = density,
                        paneSize = size,
                        pad = pad,
                        cornerRadiusPx = cornerRadiusPx,
                        material = material,
                        tint = tint,
                        lightAngleDeg = lightAngleDeg,
                        highlight = highlight
                    )
                    translate(left = -pad, top = -pad) {
                        drawLayer(glassLayer)
                    }
                }
            }
    )
}