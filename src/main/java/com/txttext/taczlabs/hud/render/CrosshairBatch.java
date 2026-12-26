package com.txttext.taczlabs.hud.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

/**
 * Single-draw-call batched 2D vector renderer that strictly respects {@link Matrix4f}
 * transforms (such as CrosshairBobbingMod's PoseStack) and restores OpenGL state on close.
 * <p>
 * Uses a dedicated private {@link BufferBuilder} with lazy {@code begin()} and guaranteed
 * {@code endOrDiscardIfEmpty()} cleanup so it can never leak building state into Minecraft's
 * global {@code Tesselator} or collide with mods like EnhancedVisuals, Oculus, or Embeddium.
 */
public final class CrosshairBatch implements AutoCloseable {
    private static final BufferBuilder LOCAL_BUFFER = new BufferBuilder(4096);

    private final Matrix4f matrix;
    private final BufferBuilder buffer;
    private boolean started = false;
    private boolean hasVertices = false;
    private boolean closed = false;

    private CrosshairBatch(Matrix4f matrix) {
        this.matrix = matrix;
        this.buffer = LOCAL_BUFFER;
    }

    public static CrosshairBatch begin(Matrix4f matrix) {
        return new CrosshairBatch(matrix);
    }

    private void ensureStarted() {
        if (started) {
            return;
        }
        if (buffer.building()) {
            BufferBuilder.RenderedBuffer stale = buffer.endOrDiscardIfEmpty();
            if (stale != null) {
                stale.release();
            }
        }
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        started = true;
    }

    private void emitQuad(
            float x0, float y0, float r0, float g0, float b0, float a0,
            float x1, float y1, float r1, float g1, float b1, float a1,
            float x2, float y2, float r2, float g2, float b2, float a2,
            float x3, float y3, float r3, float g3, float b3, float a3
    ) {
        buffer.vertex(matrix, x0, y0, 0.0f).color(r0, g0, b0, a0).endVertex();
        buffer.vertex(matrix, x1, y1, 0.0f).color(r1, g1, b1, a1).endVertex();
        buffer.vertex(matrix, x2, y2, 0.0f).color(r2, g2, b2, a2).endVertex();
        buffer.vertex(matrix, x3, y3, 0.0f).color(r3, g3, b3, a3).endVertex();
        hasVertices = true;
    }

    /**
     * Emits an axis-aligned rectangle quad in transformed GUI coordinates.
     */
    public void rect(float x1, float y1, float x2, float y2, int argb, float alphaMultiplier) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f * alphaMultiplier;
        if (a <= 0.002f) {
            return;
        }
        ensureStarted();
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        float left = Math.min(x1, x2);
        float right = Math.max(x1, x2);
        float top = Math.min(y1, y2);
        float bottom = Math.max(y1, y2);

        emitQuad(
                left, bottom, r, g, b, a,
                right, bottom, r, g, b, a,
                right, top, r, g, b, a,
                left, top, r, g, b, a
        );
    }

    /**
     * Emits an arbitrary oriented segment quad from (x1, y1) to (x2, y2) with uniform thickness.
     */
    public void segment(float x1, float y1, float x2, float y2, float thickness, int argb, float alphaMultiplier) {
        segmentTapered(x1, y1, x2, y2, thickness, thickness, argb, alphaMultiplier);
    }

    /**
     * Emits an arbitrary oriented tapered segment quad.
     */
    public void segmentTapered(
            float x1, float y1,
            float x2, float y2,
            float startThickness,
            float endThickness,
            int argb,
            float alphaMultiplier
    ) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f * alphaMultiplier;
        if (a <= 0.002f) {
            return;
        }
        float dx = x2 - x1;
        float dy = y2 - y1;
        float lenSq = dx * dx + dy * dy;
        if (lenSq < 1e-6f) {
            return;
        }
        ensureStarted();
        float invLen = (float) (1.0 / Math.sqrt(lenSq));
        float nx = -dy * invLen;
        float ny = dx * invLen;

        float hs1 = startThickness * 0.5f;
        float hs2 = endThickness * 0.5f;

        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        emitQuad(
                x1 - nx * hs1, y1 - ny * hs1, r, g, b, a,
                x1 + nx * hs1, y1 + ny * hs1, r, g, b, a,
                x2 + nx * hs2, y2 + ny * hs2, r, g, b, a,
                x2 - nx * hs2, y2 - ny * hs2, r, g, b, a
        );
    }

    /**
     * Emits a Rainbow Six Siege style diagonal blade starting at {@code innerDist} along unit vector {@code (ux, uy)}
     * with length {@code length}:
     * <ul>
     *   <li>When {@code sharpOuterTip} is true, the blade widens slightly to a crisp shoulder (~26% along length)
     *       and tapers cleanly to a razor-sharp pointed outer corner tip.</li>
     *   <li>When {@code edgeSoftness > 0}, a GPU-interpolated alpha-to-zero feather skirt wraps the entire blade
     *       (both flanks and both tips) for silky anti-aliasing and subtle R6S crimson edge softness.</li>
     * </ul>
     */
    public void featheredBlade(
            float cx, float cy,
            float ux, float uy,
            float innerDist,
            float length,
            float thickness,
            float edgeSoftness,
            boolean sharpOuterTip,
            int argb,
            float alphaMultiplier
    ) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f * alphaMultiplier;
        if (a <= 0.002f || length <= 0.05f) {
            return;
        }
        ensureStarted();
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        // Perpendicular unit normal
        float nx = -uy;
        float ny = ux;

        float d0 = innerDist;
        float d1 = innerDist + length * 0.26f;
        float d2 = innerDist + length;

        float h0 = sharpOuterTip ? thickness * 0.38f : thickness * 0.46f;
        float h1 = sharpOuterTip ? thickness * 0.54f : thickness * 0.50f;
        float h2 = sharpOuterTip ? Math.min(0.10f, thickness * 0.05f) : thickness * 0.50f;

        // Core stations
        float p0x = cx + ux * d0, p0y = cy + uy * d0;
        float p1x = cx + ux * d1, p1y = cy + uy * d1;
        float p2x = cx + ux * d2, p2y = cy + uy * d2;

        float p0Lx = p0x - nx * h0, p0Ly = p0y - ny * h0;
        float p0Rx = p0x + nx * h0, p0Ry = p0y + ny * h0;
        float p1Lx = p1x - nx * h1, p1Ly = p1y - ny * h1;
        float p1Rx = p1x + nx * h1, p1Ry = p1y + ny * h1;
        float p2Lx = p2x - nx * h2, p2Ly = p2y - ny * h2;
        float p2Rx = p2x + nx * h2, p2Ry = p2y + ny * h2;

        // 1. Optional soft feathered perimeter halo (alpha -> 0 outward)
        if (edgeSoftness > 0.02f) {
            float f = edgeSoftness;
            float fa = a * 0.68f; // smooth edge transition without bloating the core silhouette

            float q0x = p0x - ux * (f * 0.65f), q0y = p0y - uy * (f * 0.65f);
            float q2x = p2x + ux * (f * (sharpOuterTip ? 1.15f : 0.70f)), q2y = p2y + uy * (f * (sharpOuterTip ? 1.15f : 0.70f));

            float q0Lx = q0x - nx * (h0 + f), q0Ly = q0y - ny * (h0 + f);
            float q0Rx = q0x + nx * (h0 + f), q0Ry = q0y + ny * (h0 + f);
            float q1Lx = p1x - nx * (h1 + f), q1Ly = p1y - ny * (h1 + f);
            float q1Rx = p1x + nx * (h1 + f), q1Ry = p1y + ny * (h1 + f);
            float q2Lx = q2x - nx * (h2 + f * (sharpOuterTip ? 0.45f : 0.90f)), q2Ly = q2y - ny * (h2 + f * (sharpOuterTip ? 0.45f : 0.90f));
            float q2Rx = q2x + nx * (h2 + f * (sharpOuterTip ? 0.45f : 0.90f)), q2Ry = q2y + ny * (h2 + f * (sharpOuterTip ? 0.45f : 0.90f));

            // Left flank (inner->shoulder & shoulder->outer)
            emitQuad(
                    p0Lx, p0Ly, r, g, b, fa,
                    q0Lx, q0Ly, r, g, b, 0f,
                    q1Lx, q1Ly, r, g, b, 0f,
                    p1Lx, p1Ly, r, g, b, fa
            );
            emitQuad(
                    p1Lx, p1Ly, r, g, b, fa,
                    q1Lx, q1Ly, r, g, b, 0f,
                    q2Lx, q2Ly, r, g, b, 0f,
                    p2Lx, p2Ly, r, g, b, fa
            );
            // Right flank (inner->shoulder & shoulder->outer)
            emitQuad(
                    p0Rx, p0Ry, r, g, b, fa,
                    p1Rx, p1Ry, r, g, b, fa,
                    q1Rx, q1Ry, r, g, b, 0f,
                    q0Rx, q0Ry, r, g, b, 0f
            );
            emitQuad(
                    p1Rx, p1Ry, r, g, b, fa,
                    p2Rx, p2Ry, r, g, b, fa,
                    q2Rx, q2Ry, r, g, b, 0f,
                    q1Rx, q1Ry, r, g, b, 0f
            );
            // Inner cap feather
            emitQuad(
                    p0Lx, p0Ly, r, g, b, fa,
                    p0Rx, p0Ry, r, g, b, fa,
                    q0Rx, q0Ry, r, g, b, 0f,
                    q0Lx, q0Ly, r, g, b, 0f
            );
            // Outer sharp tip feather
            emitQuad(
                    p2Lx, p2Ly, r, g, b, fa,
                    q2Lx, q2Ly, r, g, b, 0f,
                    q2Rx, q2Ry, r, g, b, 0f,
                    p2Rx, p2Ry, r, g, b, fa
            );
        }

        // 2. Crisp opaque core blade
        emitQuad(
                p0Lx, p0Ly, r, g, b, a,
                p0Rx, p0Ry, r, g, b, a,
                p1Rx, p1Ry, r, g, b, a,
                p1Lx, p1Ly, r, g, b, a
        );
        emitQuad(
                p1Lx, p1Ly, r, g, b, a,
                p1Rx, p1Ry, r, g, b, a,
                p2Rx, p2Ry, r, g, b, a,
                p2Lx, p2Ly, r, g, b, a
        );
    }

    /**
     * Emits a feathered anti-aliased arc band in transformed GUI coordinates.
     */
    public void arc(
            float cx, float cy,
            float radius,
            float thickness,
            float startAngleDeg,
            float endAngleDeg,
            int segments,
            int argb,
            float alphaMultiplier
    ) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f * alphaMultiplier;
        if (a <= 0.002f || segments <= 0) {
            return;
        }
        ensureStarted();
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        float feather = 0.75f;
        float mainOuter = radius;
        float mainInner = Math.max(0.0f, radius - thickness);
        float outFringe = mainOuter + feather;
        float inFringe = Math.max(0.0f, mainInner - feather);

        for (int i = 0; i < segments; i++) {
            float angle1 = startAngleDeg + (endAngleDeg - startAngleDeg) * i / segments;
            float angle2 = startAngleDeg + (endAngleDeg - startAngleDeg) * (i + 1) / segments;

            double rad1 = Math.toRadians(angle1);
            double rad2 = Math.toRadians(angle2);

            float cos1 = (float) Math.cos(rad1);
            float sin1 = (float) Math.sin(rad1);
            float cos2 = (float) Math.cos(rad2);
            float sin2 = (float) Math.sin(rad2);

            float x1OutF = cx + cos1 * outFringe;
            float y1OutF = cy + sin1 * outFringe;
            float x1MainO = cx + cos1 * mainOuter;
            float y1MainO = cy + sin1 * mainOuter;
            float x1MainI = cx + cos1 * mainInner;
            float y1MainI = cy + sin1 * mainInner;
            float x1InF = cx + cos1 * inFringe;
            float y1InF = cy + sin1 * inFringe;

            float x2OutF = cx + cos2 * outFringe;
            float y2OutF = cy + sin2 * outFringe;
            float x2MainO = cx + cos2 * mainOuter;
            float y2MainO = cy + sin2 * mainOuter;
            float x2MainI = cx + cos2 * mainInner;
            float y2MainI = cy + sin2 * mainInner;
            float x2InF = cx + cos2 * inFringe;
            float y2InF = cy + sin2 * inFringe;

            emitQuad(
                    x1OutF, y1OutF, r, g, b, 0f,
                    x1MainO, y1MainO, r, g, b, a,
                    x2MainO, y2MainO, r, g, b, a,
                    x2OutF, y2OutF, r, g, b, 0f
            );
            emitQuad(
                    x1MainO, y1MainO, r, g, b, a,
                    x1MainI, y1MainI, r, g, b, a,
                    x2MainI, y2MainI, r, g, b, a,
                    x2MainO, y2MainO, r, g, b, a
            );
            emitQuad(
                    x1MainI, y1MainI, r, g, b, a,
                    x1InF, y1InF, r, g, b, 0f,
                    x2InF, y2InF, r, g, b, 0f,
                    x2MainI, y2MainI, r, g, b, a
            );
        }
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        if (!started) {
            return;
        }

        BufferBuilder.RenderedBuffer rendered = null;
        try {
            if (buffer.building()) {
                rendered = buffer.endOrDiscardIfEmpty();
            }
        } finally {
            started = false;
        }

        if (!hasVertices || rendered == null) {
            if (rendered != null) {
                rendered.release();
            }
            return;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        try {
            BufferUploader.drawWithShader(rendered);
        } finally {
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.defaultBlendFunc();
        }
    }
}
