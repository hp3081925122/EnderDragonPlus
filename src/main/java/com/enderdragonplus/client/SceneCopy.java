package com.enderdragonplus.client;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.hp.hpslib.render.screen.HpsSceneCopy;

// 主帧缓冲色彩快照入口：复用 HPSlib 共享单帧快照，避免多模组重复分配全分辨率离屏纹理。
public final class SceneCopy {
    private SceneCopy() {
    }

    public static void capture() {
        HpsSceneCopy.capture();
    }

    public static boolean ready() {
        return HpsSceneCopy.isReady();
    }

    public static void invalidate() {
        HpsSceneCopy.invalidate();
    }

    public static GpuTextureView texture() {
        return HpsSceneCopy.textureView();
    }
}
