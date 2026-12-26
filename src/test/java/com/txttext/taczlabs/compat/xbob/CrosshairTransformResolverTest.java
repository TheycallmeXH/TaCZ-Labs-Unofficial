package com.txttext.taczlabs.compat.xbob;

import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CrosshairTransformResolverTest {
    private static final float CX = 427.0f;
    private static final float CY = 240.0f;
    private static final float EPS = 1e-3f;

    /**
     * Simulates CrosshairBobbingMod's exact PoseStack sequence:
     * translate(cx, cy) -> translate(dx, dy) -> rotateZ(angle) -> scale(s, s) -> translate(-cx, -cy).
     */
    private static Matrix4f createXbobMatrix(float dx, float dy, float angleDeg, float scale) {
        return new Matrix4f()
                .translate(CX, CY, 0.0f)
                .translate(dx, dy, 0.0f)
                .rotateZ((float) Math.toRadians(angleDeg))
                .scale(scale, scale, 1.0f)
                .translate(-CX, -CY, 0.0f);
    }

    @Test
    void translateOnlyExtractsExactOffsetAndFiltersSneakRotation() {
        Matrix4f incoming = createXbobMatrix(12.5f, -8.25f, -70.0f, 1.4f);

        Matrix4f resolved = CrosshairTransformResolver.resolve(
                incoming, CX, CY, CompatConfig.BobbingFollowMode.TRANSLATE_ONLY, 1.0f
        );

        // Screen center moves by exact (12.5, -8.25)
        Vector4f center = new Vector4f(CX, CY, 0.0f, 1.0f).mul(resolved);
        assertEquals(CX + 12.5f, center.x, EPS);
        assertEquals(CY - 8.25f, center.y, EPS);

        // An arm point 10px to the right stays strictly horizontal (no -70deg tilt, no 1.4x scale)
        Vector4f rightArm = new Vector4f(CX + 10.0f, CY, 0.0f, 1.0f).mul(resolved);
        assertEquals(CX + 12.5f + 10.0f, rightArm.x, EPS);
        assertEquals(CY - 8.25f, rightArm.y, EPS);
    }

    @Test
    void translateOnlyRespectsIntensityMultiplier() {
        Matrix4f incoming = createXbobMatrix(10.0f, -6.0f, -70.0f, 1.5f);

        Matrix4f half = CrosshairTransformResolver.resolve(
                incoming, CX, CY, CompatConfig.BobbingFollowMode.TRANSLATE_ONLY, 0.5f
        );
        Vector4f center = new Vector4f(CX, CY, 0.0f, 1.0f).mul(half);
        assertEquals(CX + 5.0f, center.x, EPS);
        assertEquals(CY - 3.0f, center.y, EPS);
    }

    @Test
    void fullModeAtUnitIntensityPreservesIncomingMatrix() {
        Matrix4f incoming = createXbobMatrix(9.0f, 4.0f, -45.0f, 1.3f);

        Matrix4f resolved = CrosshairTransformResolver.resolve(
                incoming, CX, CY, CompatConfig.BobbingFollowMode.FULL, 1.0f
        );

        Vector4f expected = new Vector4f(CX + 10.0f, CY - 5.0f, 0.0f, 1.0f).mul(incoming);
        Vector4f actual = new Vector4f(CX + 10.0f, CY - 5.0f, 0.0f, 1.0f).mul(resolved);
        assertEquals(expected.x, actual.x, EPS);
        assertEquals(expected.y, actual.y, EPS);
    }

    @Test
    void fullModeBlendsIntensitySmoothly() {
        Matrix4f incoming = createXbobMatrix(10.0f, -10.0f, -60.0f, 1.6f);

        Matrix4f half = CrosshairTransformResolver.resolve(
                incoming, CX, CY, CompatConfig.BobbingFollowMode.FULL, 0.5f
        );
        Matrix4f expectedHalf = createXbobMatrix(5.0f, -5.0f, -30.0f, 1.3f);

        Vector4f pExpected = new Vector4f(CX + 12.0f, CY + 3.0f, 0.0f, 1.0f).mul(expectedHalf);
        Vector4f pActual = new Vector4f(CX + 12.0f, CY + 3.0f, 0.0f, 1.0f).mul(half);
        assertEquals(pExpected.x, pActual.x, 1e-2f);
        assertEquals(pExpected.y, pActual.y, 1e-2f);
    }

    @Test
    void noneModeReturnsIdentity() {
        Matrix4f incoming = createXbobMatrix(20.0f, -15.0f, -70.0f, 2.0f);
        Matrix4f resolved = CrosshairTransformResolver.resolve(
                incoming, CX, CY, CompatConfig.BobbingFollowMode.NONE, 1.0f
        );
        Vector4f pt = new Vector4f(CX + 7.0f, CY + 3.0f, 0.0f, 1.0f).mul(resolved);
        assertEquals(CX + 7.0f, pt.x, EPS);
        assertEquals(CY + 3.0f, pt.y, EPS);
    }
}
