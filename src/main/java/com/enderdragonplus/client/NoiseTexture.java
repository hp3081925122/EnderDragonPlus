package com.enderdragonplus.client;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.hp.hpslib.render.screen.HpsNoiseTexture;

// 程序化三通道噪声纹理入口：复用 HPSlib 全局共享的 256x256 FBM+Voronoi 纹理，减少重复显存占用。
public final class NoiseTexture {
    private NoiseTexture() {
    }

    public static GpuTextureView textureView() {
        return HpsNoiseTexture.textureView();
    }
}
