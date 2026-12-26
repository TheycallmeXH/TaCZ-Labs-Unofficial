package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.hud.crosshair.Line;
import com.txttext.taczlabs.hud.render.CrosshairBatch;

import java.util.List;

public class ArcCrosshair extends AbstractCrosshair {
    @Override
    public float getMinRadius() {
        return HudConfig.arcCrosshairLength.get();
    }

    @Override
    public void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier) {
        float lineLength = HudConfig.arcCrosshairLength.get();
        float lineWidth = HudConfig.arcCrosshairWidth.get() * 0.5f;
        float tickLength = lineLength * 0.5f;
        float offset = spread + tickLength;

        List<Line> lines = List.of(
                // Left bracket [
                new Line(x - offset - lineWidth, y - lineLength - lineWidth, x - offset + lineWidth, y + lineLength + lineWidth),
                new Line(x - offset + lineWidth, y - lineLength - lineWidth, x - spread, y - lineLength + lineWidth),
                new Line(x - offset + lineWidth, y + lineLength - lineWidth, x - spread, y + lineLength + lineWidth),
                // Right bracket ]
                new Line(x + offset - lineWidth, y - lineLength - lineWidth, x + offset + lineWidth, y + lineLength + lineWidth),
                new Line(x + spread, y - lineLength - lineWidth, x + offset - lineWidth, y - lineLength + lineWidth),
                new Line(x + spread, y + lineLength - lineWidth, x + offset - lineWidth, y + lineLength + lineWidth)
        );

        drawLinesWithShadow(batch, lines, alphaMultiplier);
        drawDot(batch, x, y, alphaMultiplier);
    }
}
