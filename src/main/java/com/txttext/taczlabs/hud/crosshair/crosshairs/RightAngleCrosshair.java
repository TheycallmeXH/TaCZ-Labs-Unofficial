package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.hud.crosshair.Line;
import com.txttext.taczlabs.hud.render.CrosshairBatch;

import java.util.List;

import static com.txttext.taczlabs.config.fileconfig.HudConfig.rightAngleCrosshairWidth;

public class RightAngleCrosshair extends AbstractCrosshair {
    @Override
    public void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier) {
        float lineLength1 = 5.0f;
        float lineLength2 = 4.0f;
        float lineLength3 = 0.5f;
        float lineWidth = rightAngleCrosshairWidth.get() * 0.5f;

        List<Line> lines = List.of(
                new Line(x + spread + lineLength1, y, x + spread, y - lineWidth),
                new Line(x + spread + lineWidth, y + lineLength2, x + spread, y),
                new Line(x + lineLength3 + lineWidth, y + lineLength2, x + lineLength3, y + 1),
                new Line(x + lineLength3, y + lineWidth + 1, x - lineLength3, y + 1),
                new Line(x - lineLength3, y + lineLength2, x - lineLength3 - lineWidth, y + 1),
                new Line(x - spread, y + lineLength2, x - spread - lineWidth, y),
                new Line(x - spread, y, x - spread - lineLength1, y - lineWidth)
        );

        drawLinesWithShadow(batch, lines, alphaMultiplier);
    }
}
