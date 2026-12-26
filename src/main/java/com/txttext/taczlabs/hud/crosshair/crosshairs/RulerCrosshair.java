package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.hud.crosshair.Line;
import com.txttext.taczlabs.hud.render.CrosshairBatch;

import java.util.List;

public class RulerCrosshair extends AbstractCrosshair {
    @Override
    public void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier) {
        float lineLength = 10f;
        float lineWidth = 0.5f;
        float rulerLength = lineLength * 2.5f;
        float baseSpread = 2.0f;

        float tick1Y = y + baseSpread + lineLength * 0.6f;
        float tick2Y = y + baseSpread + lineLength * 1.3f;
        float tick3Y = y + baseSpread + lineLength * 2.0f;

        float w1 = lineLength * 0.6f;
        float w2 = lineLength * 0.4f;
        float w3 = lineLength * 0.2f;

        List<Line> lines = List.of(
                new Line(x - baseSpread - lineLength, y - lineWidth, x - baseSpread, y + lineWidth),
                new Line(x + baseSpread, y - lineWidth, x + baseSpread + lineLength, y + lineWidth),
                new Line(x - lineWidth, y + baseSpread, x + lineWidth, tick1Y - lineWidth),
                new Line(x - w1, tick1Y - lineWidth, x + w1, tick1Y + lineWidth),
                new Line(x - lineWidth, tick1Y + lineWidth, x + lineWidth, tick2Y - lineWidth),
                new Line(x - w2, tick2Y - lineWidth, x + w2, tick2Y + lineWidth),
                new Line(x - lineWidth, tick2Y + lineWidth, x + lineWidth, tick3Y - lineWidth),
                new Line(x - w3, tick3Y - lineWidth, x + w3, tick3Y + lineWidth),
                new Line(x - lineWidth, tick3Y + lineWidth, x + lineWidth, y + baseSpread + rulerLength)
        );

        drawLinesWithShadow(batch, lines, alphaMultiplier);
        drawDot(batch, x, y, alphaMultiplier);
    }
}
