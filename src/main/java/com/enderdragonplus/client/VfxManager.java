package com.enderdragonplus.client;

import com.enderdragonplus.EdpConfig;
import com.enderdragonplus.client.vfx.BarrageVfx;
import com.enderdragonplus.client.vfx.BreathBeamVfx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

public final class VfxManager {
    private static final List<VfxInstance> INSTANCES = new ArrayList<>();
    private static final List<VfxInstance> PENDING = new ArrayList<>();
    private static final List<VfxInstance> VISIBLE = new ArrayList<>();
    private static ClientLevel lastLevel;

    private VfxManager() {
    }

    public static void add(VfxInstance instance) {
        PENDING.add(instance);
    }

    public static void clear() {
        EffectMesh.clear();
        VISIBLE.clear();
        INSTANCES.clear();
        PENDING.clear();
        BarrageVfx.clearAll();
        BreathBeamVfx.clearAll();
        DragonStageClient.clear();
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            clear();
            CameraShake.clear();
            ScreenFx.clear();
        }
        if (mc.level == null || mc.isPaused()) {
            return;
        }
        INSTANCES.addAll(PENDING);
        PENDING.clear();
        INSTANCES.removeIf(instance -> !instance.tick());
        INSTANCES.addAll(PENDING);
        PENDING.clear();
        CameraShake.tick();
        ScreenFx.tick();
    }

    public static void renderShader(SubmitCustomGeometryEvent event) {
        if (!ShaderCompat.active() || INSTANCES.isEmpty()) {
            return;
        }
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Draw.setup(event.getLevelRenderState().cameraRenderState);
        VISIBLE.clear();
        for (VfxInstance instance : INSTANCES) {
            if (!EdpConfig.OPTIMIZE_HEAVY_EFFECTS.get() || instance.visible(event.getLevelRenderState().cameraRenderState.cullFrustum)) {
                VISIBLE.add(instance);
            }
        }
        Draw.beginShaderFrame(event.getSubmitNodeCollector(), event.getPoseStack());
        for (VfxInstance instance : VISIBLE) {
            instance.render(partialTick);
        }
        Draw.endShaderFrame();
    }

    public static void render(RenderLevelStageEvent.AfterLevel event) {
        if (ShaderCompat.active() || INSTANCES.isEmpty()) {
            return;
        }
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Draw.setup(event.getLevelRenderState().cameraRenderState);
        EdpGpu.MODEL_VIEW.set(event.getModelViewMatrix());
        VISIBLE.clear();
        for (VfxInstance instance : INSTANCES) {
            if (!EdpConfig.OPTIMIZE_HEAVY_EFFECTS.get() || instance.visible(event.getLevelRenderState().cameraRenderState.cullFrustum)) {
                VISIBLE.add(instance);
            }
        }
        SceneCopy.invalidate();
        if (EdpConfig.ENABLE_DISTORTION.get()) {
            boolean any = false;
            for (VfxInstance instance : VISIBLE) {
                if (instance.distorts()) {
                    any = true;
                    break;
                }
            }
            if (any) {
                SceneCopy.capture();
                for (VfxInstance instance : VISIBLE) {
                    if (instance.distorts()) {
                        instance.renderDistortion(partialTick);
                    }
                }
            }
        }
        for (VfxInstance instance : VISIBLE) {
            instance.render(partialTick);
        }

    }
}
