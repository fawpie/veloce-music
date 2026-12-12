package com.metrolist.android.veloce

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer

private const val LIQUID_GLASS_AGSL = """
uniform shader content;
uniform float4 rect0;
uniform float4 rect1;
uniform float4 rect2;
uniform float radius0;
uniform float radius1;
uniform float radius2;
uniform float refraction;
uniform float blurPx;

float sdRoundBox(float2 p, float2 halfSize, float r) {
    float2 q = abs(p) - halfSize + float2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

float4 sampleBox(float2 uv, float4 rBounds, float radius) {
    float2 center = 0.5 * (rBounds.xy + rBounds.zw);
    float2 halfSize = 0.5 * (rBounds.zw - rBounds.xy);
    float2 p = uv - center;
    float d = sdRoundBox(p, halfSize, radius);
    if (d > 0.0) {
        return float4(0.0, 0.0, 0.0, -1.0);
    }

    float edgeZone = max(radius * 1.25, 22.0);
    float edgeT = clamp(1.0 + d / edgeZone, 0.0, 1.0);
    float bend = pow(edgeT, 2.1) * refraction * 22.0;

    float2 eps = float2(1.5, 0.0);
    float gx = sdRoundBox(p + eps.xy, halfSize, radius) - sdRoundBox(p - eps.xy, halfSize, radius);
    float gy = sdRoundBox(p + eps.yx, halfSize, radius) - sdRoundBox(p - eps.yx, halfSize, radius);
    float2 normal = normalize(float2(gx, gy) + float2(0.0001));

    float2 refractedUv = uv - normal * bend;
    float stepPx = clamp(blurPx * 0.14, 0.8, 3.0);

    // Dense 5x5 (25-tap) 2D Gaussian-weighted kernel for smooth, ghost-free optical blur
    float3 acc = float3(0.0);
    float wSum = 0.0;
    for (int ix = -2; ix <= 2; ix++) {
        float fx = float(ix);
        float wx = (ix == 0) ? 4.0 : ((ix == -1 || ix == 1) ? 2.5 : 1.0);
        for (int iy = -2; iy <= 2; iy++) {
            float fy = float(iy);
            float wy = (iy == 0) ? 4.0 : ((iy == -1 || iy == 1) ? 2.5 : 1.0);
            float w = wx * wy;
            acc += content.eval(refractedUv + float2(fx * stepPx, fy * stepPx)).rgb * w;
            wSum += w;
        }
    }
    float3 blurred = acc / max(wSum, 1.0);

    float chroma = edgeT * refraction * 1.8;
    float rCh = content.eval(refractedUv + normal * chroma).r;
    float bCh = content.eval(refractedUv - normal * chroma).b;
    float3 finalRgb = mix(blurred, float3(rCh, blurred.g, bCh), 0.30 * edgeT);
    finalRgb = mix(finalRgb, float3(0.04, 0.05, 0.08), 0.22);
    finalRgb += float3(0.09, 0.11, 0.15) * pow(edgeT, 3.0) * refraction;

    return float4(finalRgb, 1.0);
}

half4 main(float2 fragCoord) {
    if (rect0.z > rect0.x) {
        float4 s0 = sampleBox(fragCoord, rect0, radius0);
        if (s0.a > 0.5) return half4(s0.rgb, 1.0);
    }
    if (rect1.z > rect1.x) {
        float4 s1 = sampleBox(fragCoord, rect1, radius1);
        if (s1.a > 0.5) return half4(s1.rgb, 1.0);
    }
    if (rect2.z > rect2.x) {
        float4 s2 = sampleBox(fragCoord, rect2, radius2);
        if (s2.a > 0.5) return half4(s2.rgb, 1.0);
    }
    return content.eval(fragCoord);
}
"""

fun Modifier.veloceLiquidGlassBackdrop(
    rect0: Rect,
    radius0Px: Float,
    rect1: Rect,
    radius1Px: Float,
    rect2: Rect = Rect.Zero,
    radius2Px: Float = 0f,
    blurRadiusPx: Float,
    refractionStrength: Float,
    enabled: Boolean,
): Modifier =
    composed {
        if (!enabled ||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            refractionStrength <= 0.01f ||
            (rect0.isEmpty && rect1.isEmpty && rect2.isEmpty)
        ) {
            return@composed this
        }

        val shader = remember { RuntimeShader(LIQUID_GLASS_AGSL) }
        this.graphicsLayer {
            shader.setFloatUniform(
                "rect0",
                rect0.left,
                rect0.top,
                rect0.right,
                rect0.bottom,
            )
            shader.setFloatUniform(
                "rect1",
                rect1.left,
                rect1.top,
                rect1.right,
                rect1.bottom,
            )
            shader.setFloatUniform(
                "rect2",
                rect2.left,
                rect2.top,
                rect2.right,
                rect2.bottom,
            )
            shader.setFloatUniform("radius0", radius0Px.coerceAtLeast(4f))
            shader.setFloatUniform("radius1", radius1Px.coerceAtLeast(4f))
            shader.setFloatUniform("radius2", radius2Px.coerceAtLeast(4f))
            shader.setFloatUniform("refraction", refractionStrength.coerceIn(0f, 1.2f))
            shader.setFloatUniform("blurPx", blurRadiusPx.coerceIn(0f, 40f))
            renderEffect =
                RenderEffect
                    .createRuntimeShaderEffect(shader, "content")
                    .asComposeRenderEffect()
        }
    }
