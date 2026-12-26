package com.txttext.taczlabs.hud.indicator;

import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdsSightTrackerTest {
    private static final float EPS = 1e-3f;

    private static Matrix4f standardProjection() {
        return new Matrix4f().perspective((float) Math.toRadians(70.0), 16.0f / 9.0f, 0.05f, 100.0f);
    }

    @Test
    void steadyCenteredAdsSightProjectsToZeroNdc() {
        Matrix4f sightView = new Matrix4f().rotateZ((float) Math.PI);
        float[] ndc = AdsSightTracker.projectSightToNdc(sightView, standardProjection(), 0.85f);

        assertNotNull(ndc);
        assertEquals(0.0f, ndc[0], EPS);
        assertEquals(0.0f, ndc[1], EPS);
    }

    @Test
    void fullTaCZScopedBoneChainWithAttachmentMinus1Point5OffsetCentersExactly() {
        // Simulate arbitrary gun & scope bone positions (in Bedrock pixels)
        float gunRootY = 24.0f, gunRootZ = 2.0f;
        float scopePosY = -6.0f, scopePosZ = -3.0f;
        float scopeRootY = 20.0f, scopeRootZ = 1.0f;
        float scopeViewY = -4.5f, scopeViewZ = -2.5f;

        // 1. TaCZ FirstPersonRenderGunEvent.getPositioningNodeInverse(scopePosPath + scopeViewPath)
        Matrix4f mInv = new Matrix4f()
                .translate(0f, -scopeViewY / 16f, -scopeViewZ / 16f)
                .translate(0f, 1.5f - scopeRootY / 16f, -scopeRootZ / 16f)
                .translate(0f, -scopePosY / 16f, -scopePosZ / 16f)
                .translate(0f, 1.5f - gunRootY / 16f, -gunRootZ / 16f);

        // 2. GunItemRendererWrapper + applyFirstPersonPositioningTransform at full ADS
        Matrix4f poseAtCache = new Matrix4f()
                .translate(0f, 1.5f, 0f)
                .rotateZ((float) Math.PI)
                .translate(0f, 1.5f, 0f)
                .mul(mInv)
                .translate(0f, -1.5f, 0f);

        // 3. AdsSightTracker forward walk: scopePosPath -> AttachmentRender(-1.5f) -> scopeViewPath
        Matrix4f sightView = new Matrix4f(poseAtCache)
                .translate(0f, gunRootY / 16f, gunRootZ / 16f)
                .translate(0f, scopePosY / 16f, scopePosZ / 16f)
                .translate(0f, -1.5f, 0f)
                .translate(0f, scopeRootY / 16f, scopeRootZ / 16f)
                .translate(0f, scopeViewY / 16f, scopeViewZ / 16f);

        assertEquals(0.0f, sightView.m30(), EPS);
        assertEquals(0.0f, sightView.m31(), EPS);
        assertEquals(0.0f, sightView.m32(), EPS);

        float[] ndc = AdsSightTracker.projectSightToNdc(sightView, standardProjection(), 0.85f);
        assertNotNull(ndc);
        assertEquals(0.0f, ndc[0], EPS);
        assertEquals(0.0f, ndc[1], EPS);
    }

    @Test
    void recoilPitchUpMovesIndicatorUpInGuiCoordinates() {
        Matrix4f sightView = new Matrix4f()
                .rotateX((float) Math.toRadians(4.0))
                .rotateZ((float) Math.PI);
        float[] ndc = AdsSightTracker.projectSightToNdc(sightView, standardProjection(), 0.85f);

        assertNotNull(ndc);
        assertEquals(0.0f, ndc[0], EPS);
        assertTrue(ndc[1] > 0.05f, "Pitch-up recoil must yield positive OpenGL NDC Y");

        float[] guiOffset = AdsSightTracker.ndcToGuiOffset(ndc[0], ndc[1], 854.0f, 480.0f, 1.0f);
        assertTrue(guiOffset[1] < -10.0f, "Positive NDC Y must map to negative GUI Y offset (upward on screen)");
    }

    @Test
    void freeAimYawRightMovesIndicatorRightInGuiCoordinates() {
        Matrix4f sightView = new Matrix4f()
                .rotateY((float) Math.toRadians(-5.0))
                .rotateZ((float) Math.PI);
        float[] ndc = AdsSightTracker.projectSightToNdc(sightView, standardProjection(), 0.85f);

        assertNotNull(ndc);
        assertTrue(ndc[0] > 0.05f, "Right FreeAim yaw must yield positive OpenGL NDC X");
        assertEquals(0.0f, ndc[1], EPS);

        float[] guiOffset = AdsSightTracker.ndcToGuiOffset(ndc[0], ndc[1], 854.0f, 480.0f, 1.0f);
        assertTrue(guiOffset[0] > 15.0f, "Positive NDC X must map to positive GUI X offset (rightward on screen)");
    }

    @Test
    void adsBlendWeightSmoothlyRampsFromHipfireToFullAds() {
        assertEquals(0.0f, AdsSightTracker.computeAdsBlendWeight(0.0f), EPS);
        assertEquals(0.0f, AdsSightTracker.computeAdsBlendWeight(0.30f), EPS);
        float mid = AdsSightTracker.computeAdsBlendWeight(0.59f);
        assertTrue(mid > 0.45f && mid < 0.55f);
        assertEquals(1.0f, AdsSightTracker.computeAdsBlendWeight(0.90f), EPS);
        assertEquals(1.0f, AdsSightTracker.computeAdsBlendWeight(1.0f), EPS);
    }
}
