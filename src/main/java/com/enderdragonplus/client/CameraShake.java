package com.enderdragonplus.client;

import com.enderdragonplus.EdpConfig;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.hp.hpslib.camera.HpsCameraShake;

// 镜头震动入口：委托 HPSlib 全局统一屏震引擎处理，保留本模组配置倍率与跨模组上限封顶。
public final class CameraShake {
    private static final float STRENGTH_TO_HPS = 0.65F;

    private CameraShake() {
    }

    public static void add(float intensity, int duration) {
        float scale = EdpConfig.CAMERA_SHAKE.get().floatValue();
        if (intensity <= 0.001F || duration <= 0 || scale <= 0.001F) {
            return;
        }
        HpsCameraShake.shake(intensity * scale * STRENGTH_TO_HPS, duration);
    }

    public static void addAt(Vec3 pos, float intensity, float range, int duration) {
        float scale = EdpConfig.CAMERA_SHAKE.get().floatValue();
        if (pos == null || intensity <= 0.001F || range <= 0.001F || duration <= 0 || scale <= 0.001F) {
            return;
        }
        HpsCameraShake.shakeAt(pos, range, intensity * scale * STRENGTH_TO_HPS, duration);
    }

    public static void clear() {
        // 切世界与登出清理已由 HPSlib 统一维护，避免单个模组误清其他模组的震源。
    }

    public static void tick() {
        // 震源衰减已由 HPSlib 客户端全局 tick 统一驱动。
    }

    public static void apply(ViewportEvent.ComputeCameraAngles event) {
        // 镜头角度偏移已由 HPSlib 统一注入，避免多个模组重复叠加 ComputeCameraAngles。
    }
}
