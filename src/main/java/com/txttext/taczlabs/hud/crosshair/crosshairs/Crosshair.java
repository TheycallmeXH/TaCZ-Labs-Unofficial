package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.hud.crosshair.Line;
import com.txttext.taczlabs.hud.render.CrosshairBatch;

import java.util.List;

import static com.txttext.taczlabs.config.fileconfig.HudConfig.crosshairLength;
import static com.txttext.taczlabs.config.fileconfig.HudConfig.crosshairWidth;

public class Crosshair extends AbstractCrosshair {
    @Override
    public void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier) {
        float lineLength = crosshairLength.get();
        float lineWidth = crosshairWidth.get() * 0.5f;

        List<Line> lines = List.of(
                // Top & bottom vertical bars
                new Line(x - lineWidth, y + spread, x + lineWidth, y + spread + lineLength),
                new Line(x - lineWidth, y - spread - lineLength, x + lineWidth, y - spread),
                // Left & right horizontal bars
                new Line(x - lineLength - spread, y - lineWidth, x - spread, y + lineWidth),
                new Line(x + spread, y - lineWidth, x + lineLength + spread, y + lineWidth)
        );

        drawLinesWithShadow(batch, lines, alphaMultiplier);
        drawDot(batch, x, y, alphaMultiplier);
    }
}
