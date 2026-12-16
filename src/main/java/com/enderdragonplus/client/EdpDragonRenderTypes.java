package com.enderdragonplus.client;

import com.enderdragonplus.EnderDragonPlus;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.function.Function;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class EdpDragonRenderTypes {
    public static final RenderPipeline EYES = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withLocation(EnderDragonPlus.id("pipeline/dragon_eyes"))
        .withVertexShader("core/entity").withFragmentShader(EnderDragonPlus.id("core/edp_dragon_glow"))
        .withShaderDefine("EMISSIVE").withShaderDefine("NO_OVERLAY").withShaderDefine("NO_CARDINAL_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0).withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
        .withVertexBinding(0, DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)).build();
    private static final Function<Identifier, RenderType> TYPES = Util.memoize(texture -> RenderType.create("edp_dragon_eyes", RenderSetup.builder(EYES).withTexture("Sampler0", texture).sortOnUpload().createRenderSetup()));
    private EdpDragonRenderTypes() {}
    public static RenderType eyes(Identifier texture) { return TYPES.apply(texture); }
}
