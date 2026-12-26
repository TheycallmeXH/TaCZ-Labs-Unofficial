package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.hud.crosshair.DotStyle;
import com.txttext.taczlabs.hud.crosshair.Line;
import com.txttext.taczlabs.hud.render.CrosshairBatch;

import java.util.List;

import static com.txttext.taczlabs.config.fileconfig.HudConfig.color;
import static com.txttext.taczlabs.config.fileconfig.HudConfig.shadowAlpha;
import static com.txttext.taczlabs.config.fileconfig.HudConfig.shadowOffset;

/**
 * Base class for all batched vector crosshairs.
 */
public abstract class AbstractCrosshair {
    private static final float DEFAULT_MIN_RADIUS = 1.0f;

    public float getMinRadius() {
        return DEFAULT_MIN_RADIUS;
    }

    public abstract void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier);

    /**
     * Emits shadows first and foreground rects second into the shared {@link CrosshairBatch}
     * so shadows never overlap foreground bars and everything draws in a single GL call.
     */
    public static void drawLinesWithShadow(CrosshairBatch batch, List<Line> lines, float alphaMultiplier) {
        int sAlpha = shadowAlpha.get() & 0xFF;
        float offset = shadowOffset.get() * 0.5f;
        if (sAlpha > 0 && offset > 0f) {
            int shadowColor = sAlpha << 24;
            for (Line l : lines) {
                batch.rect(l.x1() + offset, l.y1() + offset, l.x2() + offset, l.y2() + offset, shadowColor, alphaMultiplier);
            }
        }
        int mainColor = color.get();
        for (Line l : lines) {
            batch.rect(l.x1(), l.y1(), l.x2(), l.y2(), mainColor, alphaMultiplier);
        }
    }

    public static void drawDot(CrosshairBatch batch, float x, float y, float alphaMultiplier) {
        if (HudConfig.dotStyle.get() == DotStyle.RECT) {
            drawDotRect(batch, x, y, alphaMultiplier);
        } else {
            drawDotCircle(batch, x, y, alphaMultiplier);
        }
    }

    public static void drawDotRect(CrosshairBatch batch, float x, float y, float alphaMultiplier) {
        drawLinesWithShadow(batch, List.of(
                new Line(x - 0.5F, y - 0.5F, x + 0.5F, y + 0.5F)
        ), alphaMultiplier);
    }

    public static void drawDotCircle(CrosshairBatch batch, float x, float y, float alphaMultiplier) {
        drawLinesWithShadow(batch, List.of(
                new Line(x - 0.5F, y - 1.0F, x + 0.5F, y + 1.0F),
                new Line(x - 1.0F, y - 0.5F, x + 1.0F, y + 0.5F)
        ), alphaMultiplier);
    }
}
