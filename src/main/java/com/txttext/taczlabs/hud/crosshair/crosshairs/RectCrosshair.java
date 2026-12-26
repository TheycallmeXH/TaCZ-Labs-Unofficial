package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.hud.crosshair.Line;
import com.txttext.taczlabs.hud.render.CrosshairBatch;

import java.util.List;

import static com.txttext.taczlabs.config.fileconfig.HudConfig.rectCrosshairLength;
import static com.txttext.taczlabs.config.fileconfig.HudConfig.rectCrosshairWidth;

public class RectCrosshair extends AbstractCrosshair {
    @Override
    public float getMinRadius() {
        return HudConfig.rectCrosshairLength.get();
    }

    @Override
    public void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier) {
        float lineLength = rectCrosshairLength.get();
        float lineWidth = rectCrosshairWidth.get();
        List<Line> lines = List.of(
                // Top & bottom
                new Line(x - lineLength, y - spread, x + lineLength, y - spread + lineWidth),
                new Line(x - lineLength, y + spread - lineWidth, x + lineLength, y + spread),
                // Left & right
                new Line(x - spread, y - lineLength, x - spread + lineWidth, y + lineLength),
                new Line(x + spread - lineWidth, y - lineLength, x + spread, y + lineLength)
        );
        drawLinesWithShadow(batch, lines, alphaMultiplier);
        drawDot(batch, x, y, alphaMultiplier);
    }
}
