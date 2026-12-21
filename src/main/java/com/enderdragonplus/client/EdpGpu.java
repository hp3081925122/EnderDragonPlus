package com.enderdragonplus.client;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DynamicGpuDataStorage;
import net.minecraft.client.renderer.DynamicGpuDataStorageMapped;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class EdpGpu {
    private static DynamicGpuDataStorageMapped<Params> uniforms;
    private static final java.util.List<GpuBuffer> VERTICES = new java.util.ArrayList<>();
    private static int nextBuffer;
    public static final Matrix4f MODEL_VIEW = new Matrix4f();
    private EdpGpu() {}
    private static DynamicGpuDataStorageMapped<Params> uniforms() {
        if (uniforms == null) {
            uniforms = new DynamicGpuDataStorageMapped<>("EDP uniforms", 48, GpuBuffer.USAGE_UNIFORM, 64);
        }
        return uniforms;
    }
    public static void beginFrame() {
        if (uniforms != null) uniforms.endFrame();
        nextBuffer = 0;
    }
    private record Params(Vector4f params, Vector4f tint, float width, float height, float time) implements DynamicGpuDataStorage.DynamicGpuData {
        public void write(ByteBuffer buffer) { Std140Builder.intoBuffer(buffer).putVec4(params).putVec4(tint).putVec2(width, height).putFloat(time); }
    }
    public static void draw(MeshData mesh, int pipeline, Vector4f params, Vector4f tint) {
        if (mesh == null) return;
        try (mesh) {
            var encoder = RenderSystem.getDevice().createCommandEncoder();
            int size = mesh.vertexBuffer().remaining();
            if (nextBuffer == VERTICES.size()) VERTICES.add(null);
            GpuBuffer vertices = VERTICES.get(nextBuffer);
            if (vertices == null || vertices.size() < size) {
                if (vertices != null) vertices.close();
                vertices = RenderSystem.getDevice().createBuffer(() -> "EDP vertices", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, java.lang.Math.max(4096, Integer.highestOneBit(size - 1) << 1));
                VERTICES.set(nextBuffer, vertices);
            }
            nextBuffer++;
            encoder.writeToBuffer(vertices.slice(0, size), mesh.vertexBuffer());
            drawBuffer(vertices, size, mesh.drawState(), pipeline, params, tint, MODEL_VIEW);
        }
    }

    static void drawBuffer(GpuBuffer vertices, int size, MeshData.DrawState state, int pipeline,
                           Vector4f params, Vector4f tint, Matrix4f modelView) {
        var mc = Minecraft.getInstance();
        var target = mc.gameRenderer.mainRenderTarget();
        var color = target.getColorTextureView();
        var depth = target.getDepthTextureView();
        float time = mc.level == null ? 0 : ((mc.level.getGameTime() % 24000L) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)) / 24000.0F;
        var custom = uniforms().writeData(new Params(params, tint, color.texture().getWidth(0), color.texture().getHeight(0), time));
        var transform = RenderSystem.getDynamicUniforms().writeTransform(modelView, new Vector4f(1), new Vector3f(), new Matrix4f());
        var indices = RenderSystem.getSequentialBuffer(state.primitiveTopology());
        var indexBuffer = indices.getBuffer(state.indexCount());
        var noise = NoiseTexture.textureView();
        try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Ender Dragon Plus", color, Optional.empty(), pipeline == 6 ? null : depth, OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(EdpShaders.pipeline(pipeline)));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transform);
            pass.setUniform("EdpUniforms", custom);
            if (pipeline >= 5) {
                pass.setUniform("Sampler0", SceneCopy.texture(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                if (pipeline == 5) pass.setUniform("Sampler1", noise, RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));
            } else pass.setUniform("Sampler0", noise, RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));
            pass.setVertexBuffer(0, vertices.slice(0, size));
            pass.setIndexBuffer(indexBuffer, indices.type());
            pass.drawIndexed(state.indexCount(), 1, 0, 0, 0);
        }
    }
}
