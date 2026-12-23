package com.enderdragonplus.client;

import com.enderdragonplus.EdpConfig;
import com.enderdragonplus.EnderDragonPlus;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.hp.hpslib.render.vfx.HpsShaderCompat;

// 光影包兼容与安全渲染类型入口：开光影时走粒子着色器（gbuffers_textured_lit），配合专用透明遮罩避免纯白方块与 Bloom 过曝。
public final class ShaderCompat extends RenderType {
    public static final ResourceLocation WHITE = HpsShaderCompat.WHITE_TEXTURE;
    public static final ResourceLocation RADIAL = EnderDragonPlus.id("textures/vfx/radial.png");
    public static final ResourceLocation STRIP = EnderDragonPlus.id("textures/vfx/strip.png");
    public static final ResourceLocation RING = EnderDragonPlus.id("textures/vfx/ring.png");
    public static final ResourceLocation RIFT = EnderDragonPlus.id("textures/vfx/rift.png");
    public static final ResourceLocation SHIELD = EnderDragonPlus.id("textures/vfx/shield.png");
    public static final ResourceLocation SCORCH = EnderDragonPlus.id("textures/vfx/scorch.png");
    public static final ResourceLocation SCORCH_GLOW = EnderDragonPlus.id("textures/vfx/scorch_glow.png");
    public static final ResourceLocation CRACK = EnderDragonPlus.id("textures/vfx/crack.png");
    public static final ResourceLocation WARNING = EnderDragonPlus.id("textures/vfx/warning.png");
    public static final ResourceLocation SAFE = EnderDragonPlus.id("textures/vfx/safe.png");
    public static final ResourceLocation DANGER = EnderDragonPlus.id("textures/vfx/danger.png");

    private static final ShaderStateShard PARTICLE_VFX_SHADER = new ShaderStateShard(GameRenderer::getParticleShader);

    private static final Function<ResourceLocation, RenderType> ADDITIVE = Util.memoize(t -> create(
            "enderdragonplus_shader_additive", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 8192, false, true,
            CompositeState.builder()
                    .setShaderState(PARTICLE_VFX_SHADER)
                    .setTextureState(new TextureStateShard(t, true, false))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(PARTICLES_TARGET)
                    .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> TRANSLUCENT = Util.memoize(t -> create(
            "enderdragonplus_shader_translucent", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 8192, false, true,
            CompositeState.builder()
                    .setShaderState(PARTICLE_VFX_SHADER)
                    .setTextureState(new TextureStateShard(t, true, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(PARTICLES_TARGET)
                    .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> SOLID = Util.memoize(t -> create(
            "enderdragonplus_shader_solid", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 8192, true, false,
            CompositeState.builder()
                    .setShaderState(PARTICLE_VFX_SHADER)
                    .setTextureState(new TextureStateShard(t, true, false))
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(PARTICLES_TARGET)
                    .createCompositeState(false)));

    private ShaderCompat() {
        super("", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {});
    }

    public static boolean active() {
        return EdpConfig.SHADER_COMPAT_FALLBACK.get() && HpsShaderCompat.isShaderPackActive();
    }

    public static RenderType additive(ResourceLocation texture) {
        return ADDITIVE.apply(texture);
    }

    public static RenderType translucent(ResourceLocation texture) {
        return TRANSLUCENT.apply(texture);
    }

    public static RenderType solid(ResourceLocation texture) {
        return SOLID.apply(texture);
    }
}
