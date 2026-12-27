package com.smokkych.glassdocs.core.ui

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asComposeColorFilter
import androidx.compose.ui.graphics.asComposeRenderEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * AGSL shaders inspired by Mochy Music's modular glass architecture:
 * 1) Liquid Glass rim refraction + chromatic edge dispersion + specular sheen
 * 2) Luminance-preserving Smart Dark shader for rendered PDF / LOK pages
 */
object GlassShaders {

    /**
     * Windows 11 Fluent 2 Acrylic shader:
     * Samples the blurred backdrop, mixes WinUI tint & luminosity, and overlays subtle
     * high-frequency luminance micro-noise grain (no bitmap textures needed).
     */
    const val FLUENT_ACRYLIC_AGSL = """
        uniform shader content;
        uniform float4 tintColor;
        uniform float noiseStrength;

        float hash21(float2 p) {
            p = fract(p * float2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        half4 main(float2 fragCoord) {
            half4 src = content.eval(fragCoord);
            half3 rgb = mix(src.rgb, half3(tintColor.rgb), half(tintColor.a));
            float grain = (hash21(floor(fragCoord)) - 0.5) * noiseStrength * 0.10;
            rgb = clamp(rgb + half3(grain), half3(0.0), half3(1.0));
            return half4(rgb, 1.0);
        }
    """

    /**
     * Unified iOS 26 / Liquid Glass SDF metaball shader fusing the floating navigation pill
     * and the translucent "+" glass orb with polynomial smooth-minimum (smin), continuous edge
     * refraction, optional RGB chromatic dispersion, and unbroken specular rim highlights.
     */
    const val LIQUID_DOCK_METABALL_AGSL = """
        uniform shader content;
        uniform float2 offset;
        uniform float2 barCenter;
        uniform float2 barHalfSize;
        uniform float barRadius;
        uniform float2 fabCenter;
        uniform float2 fabRadii;
        uniform float mergeK;
        uniform float refractionHeight;
        uniform float refractionAmount;
        uniform float chromaAmount;
        uniform float4 barTint;
        uniform float4 fabTint;
        uniform float4 rimColor;
        uniform float rimWidth;
        uniform float shadowAlpha;
        uniform float shadowRadius;

        float sdRoundedRect(float2 p, float2 halfSize, float r) {
            float cr = min(r, min(halfSize.x, halfSize.y));
            float2 q = abs(p) - (halfSize - float2(cr));
            return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - cr;
        }

        float sdEllipse(float2 p, float2 r) {
            float2 safeR = max(r, float2(1.0));
            float2 q = p / safeR;
            float k0 = length(q);
            if (k0 < 0.0001) return -min(safeR.x, safeR.y);
            float k1 = length(q / safeR);
            return k0 * (k0 - 1.0) / max(k1, 0.0001);
        }

        float2 sceneSdf(float2 p) {
            float dBar = sdRoundedRect(p - barCenter, barHalfSize, barRadius);
            float dFab = sdEllipse(p - fabCenter, fabRadii);
            if (mergeK <= 0.001) {
                return float2(min(dBar, dFab), (dFab < dBar) ? 1.0 : 0.0);
            }
            float h = clamp(0.5 + 0.5 * (dFab - dBar) / mergeK, 0.0, 1.0);
            float d = mix(dFab, dBar, h) - mergeK * h * (1.0 - h);
            return float2(d, 1.0 - h);
        }

        half4 main(float2 coord) {
            float2 p = coord + offset;
            float2 res = sceneSdf(p);
            float d = res.x;
            float blend = res.y;

            if (d > shadowRadius + 8.0) {
                return half4(0.0);
            }

            float shA = 0.0;
            if (shadowAlpha > 0.001 && d > -1.0) {
                float dSh = sceneSdf(p - float2(0.0, 4.0)).x;
                float shMask = smoothstep(shadowRadius, -2.0, dSh);
                shA = shMask * shMask * shadowAlpha;
            }

            if (d > 1.2) {
                return half4(0.0, 0.0, 0.0, half(shA));
            }

            float mask = smoothstep(0.85, -0.85, d);

            float eps = 1.5;
            float gx = sceneSdf(p + float2(eps, 0.0)).x - sceneSdf(p - float2(eps, 0.0)).x;
            float gy = sceneSdf(p + float2(0.0, eps)).x - sceneSdf(p - float2(0.0, eps)).x;
            float gLen = length(float2(gx, gy));
            float2 grad = (gLen > 0.0001) ? (float2(gx, gy) / gLen) : float2(0.0, -1.0);

            float sdClamped = min(d, 0.0);
            float2 sampleCoord = coord;
            float edgeNorm = 0.0;
            if (refractionHeight > 0.5 && -sdClamped < refractionHeight) {
                edgeNorm = clamp(1.0 - (-sdClamped) / refractionHeight, 0.0, 1.0);
                float disp = (1.0 - sqrt(max(0.0, 1.0 - edgeNorm * edgeNorm))) * refractionAmount;
                sampleCoord = coord - disp * grad;
            }

            half4 glassSample;
            if (chromaAmount > 0.05 && edgeNorm > 0.04) {
                float2 ca = grad * (chromaAmount * edgeNorm);
                half r = content.eval(sampleCoord + ca).r;
                half g = content.eval(sampleCoord).g;
                half b = content.eval(sampleCoord - ca).b;
                glassSample = half4(r, g, b, 1.0);
            } else {
                glassSample = content.eval(sampleCoord);
            }

            float4 tint = mix(barTint, fabTint, blend);
            half3 rgb = mix(glassSample.rgb, half3(tint.rgb), half(tint.a));

            float rimBand = smoothstep(rimWidth * 1.45, 0.0, abs(d + rimWidth * 0.45));
            float topLeftLight = clamp(dot(grad, float2(-0.62, -0.78)), 0.0, 1.0);
            float botRightBounce = clamp(dot(grad, float2(0.55, 0.83)), 0.0, 1.0) * 0.45;
            float neckBoost = 4.0 * blend * (1.0 - blend);
            float rimSpec = (0.30 + 0.70 * max(topLeftLight, botRightBounce) + 0.22 * neckBoost) * rimBand * rimColor.a;
            rgb = clamp(rgb + half3(rimColor.rgb) * half(rimSpec), half3(0.0), half3(1.0));

            float outA = mask + shA * (1.0 - mask);
            half3 outRgb = rgb * half(mask);
            return half4(outRgb, half(outA));
        }
    """

    /**
     * Luminance-inverting HSL shader for PDF / Office pages in Smart Dark mode:
     * White paper -> soft dark slate (#16161A), black ink -> off-white (#ECEEF4),
     * while preserving hues of photos and charts.
     */
    const val SMART_DARK_PAGE_AGSL = """
        uniform shader content;

        half4 main(float2 fragCoord) {
            half4 src = content.eval(fragCoord);
            if (src.a <= 0.001) {
                return half4(0.0);
            }
            float a = float(src.a);
            float3 rgb = clamp(float3(src.rgb) / a, 0.0, 1.0);

            float maxC = max(rgb.r, max(rgb.g, rgb.b));
            float minC = min(rgb.r, min(rgb.g, rgb.b));
            float delta = maxC - minC;
            float l = (maxC + minC) * 0.5;

            float s = (delta < 0.0001) ? 0.0 : delta / (1.0 - abs(2.0 * l - 1.0));
            float h = 0.0;
            if (delta >= 0.0001) {
                if (maxC == rgb.r) h = mod((rgb.g - rgb.b) / delta, 6.0);
                else if (maxC == rgb.g) h = ((rgb.b - rgb.r) / delta) + 2.0;
                else h = ((rgb.r - rgb.g) / delta) + 4.0;
                h /= 6.0;
                if (h < 0.0) h += 1.0;
            }

            // Invert lightness smoothly into comfortable dark-paper range [0.09 .. 0.92]
            float invL = mix(0.09, 0.92, 1.0 - l);
            float adjS = s * 0.92;

            float c = (1.0 - abs(2.0 * invL - 1.0)) * adjS;
            float x = c * (1.0 - abs(mod(h * 6.0, 2.0) - 1.0));
            float m = invL - c * 0.5;

            float3 outRgb;
            float h6 = h * 6.0;
            if (h6 < 1.0) outRgb = float3(c, x, 0.0);
            else if (h6 < 2.0) outRgb = float3(x, c, 0.0);
            else if (h6 < 3.0) outRgb = float3(0.0, c, x);
            else if (h6 < 4.0) outRgb = float3(0.0, x, c);
            else if (h6 < 5.0) outRgb = float3(x, 0.0, c);
            else outRgb = float3(c, 0.0, x);

            return half4(half3((outRgb + m) * a), src.a);
        }
    """

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createSmartDarkRenderEffect(): androidx.compose.ui.graphics.RenderEffect? = runCatching {
        val shader = RuntimeShader(SMART_DARK_PAGE_AGSL)
        RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }.getOrNull()

    fun smartDarkFallbackColorFilter(): ColorFilter {
        // Hue-preserving-ish smart inversion matrix for Android 10-12
        val matrix = ColorMatrix(
            floatArrayOf(
                -0.84f, 0f, 0f, 0f, 232f,
                0f, -0.84f, 0f, 0f, 232f,
                0f, 0f, -0.82f, 0f, 236f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        return ColorMatrixColorFilter(matrix).asComposeColorFilter()
    }

    fun sepiaColorFilter(): ColorFilter {
        val matrix = ColorMatrix(
            floatArrayOf(
                0.96f, 0.04f, 0.0f, 0f, 0f,
                0.02f, 0.91f, 0.0f, 0f, 0f,
                0.0f, 0.04f, 0.80f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        return ColorMatrixColorFilter(matrix).asComposeColorFilter()
    }
}

/**
 * Validates AGSL compilation off the main thread (Dispatchers.IO), matching Mochy Music's
 * centralized ActiveSkin/ActiveGlass pattern.
 */
data class ActiveGlassCapabilities(
    val agslReady: Boolean = false,
    val nativeBlurReady: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
)

@Composable
fun rememberActiveGlassCapabilities(): ActiveGlassCapabilities {
    var caps by remember { mutableStateOf(ActiveGlassCapabilities()) }
    LaunchedEffect(Unit) {
        val agslOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withContext(Dispatchers.IO) {
                runCatching {
                    RuntimeShader(GlassShaders.SMART_DARK_PAGE_AGSL)
                    true
                }.getOrDefault(false)
            }
        } else {
            false
        }
        caps = ActiveGlassCapabilities(
            agslReady = agslOk,
            nativeBlurReady = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        )
    }
    return caps
}
