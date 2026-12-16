package com.enderdragonplus.client;

import com.enderdragonplus.EnderDragonPlus;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class EdpShaders {
    private static final BindGroupLayout EDP_UNIFORMS = BindGroupLayout.builder()
        .withUniform("EdpUniforms", UniformType.UNIFORM_BUFFER)
        .build();
    private static final RenderPipeline[] PIPELINES = new RenderPipeline[7];
    static {
        String[] fragments = {"energy", "ground", "ground", "sphere", "sphere", "distort", "screen"};
        for (int i = 0; i < fragments.length; i++) {
            boolean screen = i == 6;
            boolean normal = i >= 3 && !screen;
            // 26.2 启用 Reverse-Z 深度缓冲，非全屏特效需使用 GREATER_THAN_OR_EQUAL 深度测试
            var builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withLocation(EnderDragonPlus.id("pipeline/edp_" + i))
                .withVertexShader(EnderDragonPlus.id("core/edp_" + (screen ? "screen" : normal ? "normal" : "tex")))
                .withFragmentShader(EnderDragonPlus.id("core/edp_" + fragments[i]))
                .withVertexBinding(0, screen ? DefaultVertexFormat.POSITION_TEX : normal ? DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL : DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withBindGroupLayout(EDP_UNIFORMS)
                .withBindGroupLayout(i == 5 ? BindGroupLayouts.SAMPLER0_SAMPLER1 : BindGroupLayouts.SAMPLER0)
                .withDepthStencilState(screen ? java.util.Optional.empty() : java.util.Optional.of(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)))
                .withCull(false);
            builder.withColorTargetState(screen ? ColorTargetState.DEFAULT : new ColorTargetState(i == 0 || i == 1 || i == 3 ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT));
            PIPELINES[i] = builder.build();
        }
    }
    private EdpShaders() {}
    public static void register(RegisterRenderPipelinesEvent event) {
        for (var pipeline : PIPELINES) event.registerPipeline(pipeline);
    }
    public static RenderPipeline pipeline(int index) { return PIPELINES[index]; }
}
