package com.txttext.taczlabs.hud.crosshair.crosshairs;

import com.txttext.taczlabs.hud.render.CrosshairBatch;

public class PointCrosshair extends AbstractCrosshair {
    @Override
    public float getMinRadius() {
        return 0.0f;
    }

    @Override
    public void render(CrosshairBatch batch, float x, float y, float spread, float alphaMultiplier) {
        drawDot(batch, x, y, alphaMultiplier);
    }
}
