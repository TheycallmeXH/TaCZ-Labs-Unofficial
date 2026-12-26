package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.hud.crosshair.Line;
import com.txttext.taczlabs.hud.render.CrosshairBatch;

import java.util.List;

public class BracketCrosshair extends AbstractCrosshair {
    @Override
    public float getMinRadius() {
        return HudConfig.crosshairLength.get();
    }

    @Override
    public void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier) {
        float lineLength = HudConfig.crosshairLength.get();
        float lineWidth = HudConfig.crosshairWidth.get() * 0.5f;
        float tickLength = lineLength * 0.5f;
        float offset = spread + tickLength;

        List<Line> lines = List.of(
                new Line(x - offset - lineWidth, y - lineLength, x - offset + lineWidth, y + lineLength),
                new Line(x - offset, y - lineLength - lineWidth, x - spread, y - lineLength + lineWidth),
                new Line(x - offset, y + lineLength - lineWidth, x - spread, y + lineLength + lineWidth),
                new Line(x + offset - lineWidth, y - lineLength, x + offset + lineWidth, y + lineLength),
                new Line(x + spread, y - lineLength - lineWidth, x + offset, y - lineLength + lineWidth),
                new Line(x + spread, y + lineLength - lineWidth, x + offset, y + lineLength + lineWidth)
        );

        drawLinesWithShadow(batch, lines, alphaMultiplier);
        drawDot(batch, x, y, alphaMultiplier);
    }
}
