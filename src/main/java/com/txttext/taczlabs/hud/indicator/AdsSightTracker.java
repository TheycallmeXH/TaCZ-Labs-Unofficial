package com.txttext.taczlabs.hud.indicator;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentVariantIndex;
import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import com.txttext.taczlabs.mixin.crosshair.FirstPersonRenderGunEventAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

/**
 * Tracks the live 3D screen-space position of the gun's active optic / iron-sight reticle during ADS.
 * <p>
 * Captured right inside {@code GunItemRendererWrapper.cacheMuzzlePosition} where the first-person
 * {@link PoseStack} and active hand projection matrix ALREADY include:
 * <ul>
 *   <li>TaCZ ADS alignment, scope mount offsets, canted/multi-view switching, recoil animations & sway</li>
 *   <li>TaCZ Additions FreeAim, custom gun sway/drag/roll, and visual recoil kick</li>
 *   <li>FPS Recoil Curves and any other recoil/viewmodel addon transforms</li>
 * </ul>
 */
public final class AdsSightTracker {
    private static final long STALE_THRESHOLD_MS = 120L;
    private static final float MAX_NDC_CLAMP = 0.55f;
    private static final float MAX_REASONABLE_ORIGIN_OFFSET = 0.75f;

    private static volatile float lastNdcX = 0.0f;
    private static volatile float lastNdcY = 0.0f;
    private static volatile long lastCaptureMs = -1L;

    // Optional TaCZ 1.2.0 scope mount offset reflection cache (safely skipped on TaCZ 1.1.x)
    private static volatile boolean mountOffsetChecked = false;
    private static Method getScopeMountOffsetMethod = null;

    private AdsSightTracker() {
    }

    public static void reset() {
        lastNdcX = 0.0f;
        lastNdcY = 0.0f;
        lastCaptureMs = -1L;
    }

    /**
     * Captures the exact screen-space NDC offset of the active sight/optic during first-person gun rendering.
     */
    public static void captureFromGunRender(PoseStack poseStack, BedrockGunModel gunModel) {
        if (!IndicatorConfig.adsTrackTrueSight.get() || poseStack == null || gunModel == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !mc.options.getCameraType().isFirstPerson()) {
            reset();
            return;
        }

        ItemStack gunStack = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gunStack);
        if (iGun == null) {
            reset();
            return;
        }

        float aimProgress = IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(mc.getFrameTime());
        if (aimProgress <= 0.05f) {
            lastNdcX = 0.0f;
            lastNdcY = 0.0f;
            lastCaptureMs = -1L;
            return;
        }

        Matrix4f sightViewMatrix = computeActiveSightViewMatrix(poseStack, gunModel, iGun, gunStack);
        if (sightViewMatrix == null) {
            return;
        }

        // Guard against malformed gunpack bone hierarchies producing huge uncalibrated offsets at full ADS
        if (aimProgress > 0.90f
                && (Math.abs(sightViewMatrix.m30()) > MAX_REASONABLE_ORIGIN_OFFSET
                || Math.abs(sightViewMatrix.m31()) > MAX_REASONABLE_ORIGIN_OFFSET)) {
            lastNdcX = 0.0f;
            lastNdcY = 0.0f;
            lastCaptureMs = System.currentTimeMillis();
            return;
        }

        // poseStack during GameRenderer.renderItemInHand is already in hand view space;
        // do NOT multiply by RenderSystem.getModelViewMatrix() (which shader mods like Oculus may alter).
        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        float focalDistance = IndicatorConfig.adsSightProjectionDistance.get().floatValue();

        float[] ndc = projectSightToNdc(sightViewMatrix, projection, focalDistance);
        if (ndc != null) {
            lastNdcX = ndc[0];
            lastNdcY = ndc[1];
            lastCaptureMs = System.currentTimeMillis();
        }
    }

    /**
     * Walks the exact active sight bone hierarchy (scope or iron sights) on a pushed copy of {@code poseStack}.
     * Matches TaCZ's {@code AttachmentRender.renderAttachment} by applying {@code translate(0, -1.5, 0)}
     * right before walking a scope attachment model's root path.
     */
    private static Matrix4f computeActiveSightViewMatrix(
            PoseStack poseStack,
            BedrockGunModel gunModel,
            IGun iGun,
            ItemStack gunStack
    ) {
        ResourceLocation scopeId = iGun.getAttachmentId(gunStack, AttachmentType.SCOPE);
        if (DefaultAssets.isEmptyAttachmentId(scopeId)) {
            scopeId = iGun.getBuiltInAttachmentId(gunStack, AttachmentType.SCOPE);
        }

        poseStack.pushPose();
        try {
            if (!DefaultAssets.isEmptyAttachmentId(scopeId) && gunModel.getScopePosPath() != null) {
                for (BedrockPart part : gunModel.getScopePosPath()) {
                    part.translateAndRotateAndScale(poseStack);
                }

                ItemStack scopeStack = iGun.getAttachment(gunStack, AttachmentType.SCOPE);
                Optional<ClientAttachmentVariantIndex> variantOpt = TimelessAPI.getClientAttachmentVariantIndex(scopeStack);
                Optional<ClientAttachmentIndex> indexOpt = TimelessAPI.getClientAttachmentIndex(scopeId);

                Vector3f mountOffset = resolveScopeMountOffset(gunStack, scopeId, variantOpt);
                if (mountOffset != null && (mountOffset.x != 0f || mountOffset.y != 0f || mountOffset.z != 0f)) {
                    poseStack.translate(mountOffset.x / 16.0f, -mountOffset.y / 16.0f, mountOffset.z / 16.0f);
                }

                if (indexOpt.isPresent()) {
                    ClientAttachmentIndex index = indexOpt.get();
                    BedrockAttachmentModel scopeModel = variantOpt
                            .map(ClientAttachmentVariantIndex::getAttachmentModel)
                            .orElseGet(index::getAttachmentModel);
                    int[] views = variantOpt
                            .map(ClientAttachmentVariantIndex::getViews)
                            .orElseGet(index::getViews);

                    int viewIndex = FirstPersonRenderGunEventAccessor.taczlabs$getCurrentViewIndex();
                    if (viewIndex < 0) {
                        CompoundTag tag = iGun.getAttachmentTag(gunStack, AttachmentType.SCOPE);
                        int zoomNumber = AttachmentItemDataAccessor.getZoomNumberFromTag(tag);
                        viewIndex = (views != null && views.length > 0)
                                ? Math.max(0, views[Math.floorMod(zoomNumber, views.length)] - 1)
                                : 0;
                    }

                    if (scopeModel != null) {
                        List<BedrockPart> viewPath = scopeModel.getScopeViewPath(viewIndex);
                        if (viewPath != null && !viewPath.isEmpty()) {
                            // CRITICAL: AttachmentRender.renderAttachment always translates (0, -1.5, 0)
                            // to cancel the Bedrock attachment root's 24px (1.5 block) origin offset!
                            if (viewPath.get(0).getParent() == null) {
                                poseStack.translate(0.0, -1.5, 0.0);
                            }
                            for (BedrockPart part : viewPath) {
                                part.translateAndRotateAndScale(poseStack);
                            }
                        }
                    }
                }
                return new Matrix4f(poseStack.last().pose());
            }

            List<BedrockPart> ironSightPath = gunModel.getIronSightPath();
            if (ironSightPath != null && !ironSightPath.isEmpty()) {
                for (BedrockPart part : ironSightPath) {
                    part.translateAndRotateAndScale(poseStack);
                }
                return new Matrix4f(poseStack.last().pose());
            }

            List<BedrockPart> muzzlePath = gunModel.getMuzzleFlashPosPath();
            if (muzzlePath != null && !muzzlePath.isEmpty()) {
                for (BedrockPart part : muzzlePath) {
                    part.translateAndRotateAndScale(poseStack);
                }
                return new Matrix4f(poseStack.last().pose());
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        } finally {
            poseStack.popPose();
        }
    }

    private static Vector3f resolveScopeMountOffset(
            ItemStack gunStack,
            ResourceLocation scopeId,
            Optional<ClientAttachmentVariantIndex> variantOpt
    ) {
        if (!mountOffsetChecked) {
            synchronized (AdsSightTracker.class) {
                if (!mountOffsetChecked) {
                    try {
                        Class<?> cls = Class.forName("com.tacz.guns.client.event.FirstPersonRenderGunEvent");
                        Method m = cls.getDeclaredMethod("getScopeMountOffset", ItemStack.class, ResourceLocation.class, Optional.class);
                        m.setAccessible(true);
                        getScopeMountOffsetMethod = m;
                    } catch (Throwable ignored) {
                        getScopeMountOffsetMethod = null;
                    } finally {
                        mountOffsetChecked = true;
                    }
                }
            }
        }
        if (getScopeMountOffsetMethod == null) {
            return null;
        }
        try {
            Object res = getScopeMountOffsetMethod.invoke(null, gunStack, scopeId, variantOpt);
            return res instanceof Vector3f v ? v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Pure projection math: projects the sight's optical focal point {@code O + F * focalDistance}
     * through {@code projectionMatrix} into clamped OpenGL NDC {@code [ndcX, ndcY]}.
     */
    public static float[] projectSightToNdc(Matrix4f sightViewMatrix, Matrix4f projectionMatrix, float focalDistance) {
        if (sightViewMatrix == null || projectionMatrix == null || focalDistance <= 0.01f) {
            return null;
        }
        float ox = sightViewMatrix.m30();
        float oy = sightViewMatrix.m31();
        float oz = sightViewMatrix.m32();

        Vector3f forward = new Vector3f(sightViewMatrix.m20(), sightViewMatrix.m21(), sightViewMatrix.m22());
        float lenSq = forward.lengthSquared();
        if (lenSq < 1e-8f) {
            return null;
        }
        forward.mul((float) (1.0 / Math.sqrt(lenSq)));
        if (forward.z > 0.0f) {
            forward.negate();
        }

        float px = ox + forward.x * focalDistance;
        float py = oy + forward.y * focalDistance;
        float pz = oz + forward.z * focalDistance;

        if (pz >= -0.02f) {
            return null;
        }

        Vector4f clip = new Vector4f(px, py, pz, 1.0f).mul(projectionMatrix);
        if (!Float.isFinite(clip.w) || clip.w <= 1e-4f) {
            return null;
        }

        float ndcX = clip.x / clip.w;
        float ndcY = clip.y / clip.w;
        if (!Float.isFinite(ndcX) || !Float.isFinite(ndcY)) {
            return null;
        }

        ndcX = Math.max(-MAX_NDC_CLAMP, Math.min(MAX_NDC_CLAMP, ndcX));
        ndcY = Math.max(-MAX_NDC_CLAMP, Math.min(MAX_NDC_CLAMP, ndcY));
        return new float[]{ndcX, ndcY};
    }

    /**
     * Smooth ADS blend weight (0 in hipfire, smoothly ramps 0 -> 1 over aimProgress 0.30..0.88).
     */
    public static float computeAdsBlendWeight(float aimProgress) {
        if (aimProgress <= 0.30f) {
            return 0.0f;
        }
        if (aimProgress >= 0.88f) {
            return 1.0f;
        }
        float t = (aimProgress - 0.30f) / (0.88f - 0.30f);
        return t * t * (3.0f - 2.0f * t);
    }

    public static boolean hasFreshProjection(long nowMs) {
        return lastCaptureMs > 0 && nowMs >= lastCaptureMs && (nowMs - lastCaptureMs) <= STALE_THRESHOLD_MS;
    }

    public static float[] getAdsGuiOffset(float guiWidth, float guiHeight, float strength, long nowMs) {
        if (!hasFreshProjection(nowMs) || strength <= 1e-4f) {
            return new float[]{0.0f, 0.0f};
        }
        return ndcToGuiOffset(lastNdcX, lastNdcY, guiWidth, guiHeight, strength);
    }

    public static float[] ndcToGuiOffset(float ndcX, float ndcY, float guiWidth, float guiHeight, float strength) {
        float dx = ndcX * (guiWidth * 0.5f) * strength;
        float dy = -ndcY * (guiHeight * 0.5f) * strength;
        return new float[]{dx, dy};
    }
}
