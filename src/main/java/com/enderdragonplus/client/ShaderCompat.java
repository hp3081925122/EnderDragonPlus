package com.enderdragonplus.client;

import com.enderdragonplus.EdpConfig;
import com.enderdragonplus.EnderDragonPlus;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.hp.hpslib.render.vfx.HpsShaderCompat;

// 光影包兼容与安全渲染类型入口：开光影时走粒子着色器派生管线，配合专用透明遮罩避免纯白方块与 Bloom 过曝。
public final class ShaderCompat {
    public static final Identifier WHITE = HpsShaderCompat.WHITE_TEXTURE;
    public static final Identifier RADIAL = EnderDragonPlus.id("textures/vfx/radial.png");
    public static final Identifier STRIP = EnderDragonPlus.id("textures/vfx/strip.png");
    public static final Identifier RING = EnderDragonPlus.id("textures/vfx/ring.png");
    public static final Identifier RIFT = EnderDragonPlus.id("textures/vfx/rift.png");
    public static final Identifier SHIELD = EnderDragonPlus.id("textures/vfx/shield.png");
    public static final Identifier SCORCH = EnderDragonPlus.id("textures/vfx/scorch.png");
    public static final Identifier SCORCH_GLOW = EnderDragonPlus.id("textures/vfx/scorch_glow.png");
    public static final Identifier CRACK = EnderDragonPlus.id("textures/vfx/crack.png");
    public static final Identifier WARNING = EnderDragonPlus.id("textures/vfx/warning.png");
    public static final Identifier SAFE = EnderDragonPlus.id("textures/vfx/safe.png");
    public static final Identifier DANGER = EnderDragonPlus.id("textures/vfx/danger.png");

    private static final RenderPipeline ADDITIVE_PIPELINE = RenderPipelines.TRANSLUCENT_PARTICLE.toBuilder()
            .withLocation(Identifier.fromNamespaceAndPath("enderdragonplus", "pipeline/shader_particle_additive"))
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
            .build();

    private static final RenderPipeline TRANSLUCENT_PIPELINE = RenderPipelines.TRANSLUCENT_PARTICLE.toBuilder()
            .withLocation(Identifier.fromNamespaceAndPath("enderdragonplus", "pipeline/shader_particle_translucent"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
            .build();

    private static final RenderPipeline SOLID_PIPELINE = RenderPipelines.TRANSLUCENT_PARTICLE.toBuilder()
            .withLocation(Identifier.fromNamespaceAndPath("enderdragonplus", "pipeline/shader_particle_solid"))
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
            .build();

    private static final Function<Identifier, RenderType> ADDITIVE = Util.memoize(t -> RenderType.create(
            "enderdragonplus_shader_additive",
            RenderSetup.builder(ADDITIVE_PIPELINE)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                    .sortOnUpload()
                    .bufferSize(8192)
                    .createRenderSetup()));

    private static final Function<Identifier, RenderType> TRANSLUCENT = Util.memoize(t -> RenderType.create(
            "enderdragonplus_shader_translucent",
            RenderSetup.builder(TRANSLUCENT_PIPELINE)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                    .sortOnUpload()
                    .bufferSize(8192)
                    .createRenderSetup()));

    private static final Function<Identifier, RenderType> SOLID = Util.memoize(t -> RenderType.create(
            "enderdragonplus_shader_solid",
            RenderSetup.builder(SOLID_PIPELINE)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                    .bufferSize(8192)
                    .createRenderSetup()));

    private ShaderCompat() {
    }

    public static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(ADDITIVE_PIPELINE);
        event.registerPipeline(TRANSLUCENT_PIPELINE);
        event.registerPipeline(SOLID_PIPELINE);
    }

    public static boolean active() {
        return EdpConfig.SHADER_COMPAT_FALLBACK.get() && HpsShaderCompat.isShaderPackActive();
    }

    public static RenderType additive(Identifier texture) {
        return ADDITIVE.apply(texture);
    }

    public static RenderType translucent(Identifier texture) {
        return TRANSLUCENT.apply(texture);
    }

    public static RenderType solid(Identifier texture) {
        return SOLID.apply(texture);
    }
}
