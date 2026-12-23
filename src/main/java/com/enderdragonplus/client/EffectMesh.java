package com.enderdragonplus.client;

import com.enderdragonplus.EnderDragonPlus;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.blaze3d.vertex.MeshData;
import org.joml.Vector4f;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.joml.Matrix4f;

import java.util.Arrays;
import java.util.LinkedHashMap;

// 网格保留原有细分，世界位置、颜色和动画参数仍逐次更新。
final class EffectMesh {
    private static final Long2ObjectOpenHashMap<EffectMesh> CACHE = new Long2ObjectOpenHashMap<>();
    private final GpuBuffer buffer;
    private final MeshData.DrawState state;
    private final int bytes;

    static EffectMesh sphere(int rings, int segments) {
        return get(rings, segments);
    }

    static EffectMesh plane(int cells) {
        return get(0, cells);
    }

    private record Site(double x, double y, double z, int cells) {}

    private static final class Surface {
        final double[] samples;
        long frame;
        float half;
        EffectMesh mesh;

        Surface(int count) {
            samples = new double[count];
        }

        void release() {
            if (mesh != null) {
                mesh.buffer.close();
                mesh = null;
            }
        }
    }

    // 只为连续采样一致的大网格分配显存。正在扩散的印记和变化中的地形仍走逐格绘制。
    private static final LinkedHashMap<Site, Surface> SURFACES = new LinkedHashMap<>(64, 0.75F, true);

    static EffectMesh surface(double x, double y, double z, float half, int cells, double[] heights, long frame) {
        Site site = new Site(x, y, z, cells);
        int count = (cells + 1) * (cells + 1);
        Surface surface = SURFACES.get(site);
        if (surface == null) {
            if (SURFACES.size() >= 64) {
                var entries = SURFACES.values().iterator();
                Surface oldest = entries.next();
                if (oldest.frame == frame) {
                    return null;
                }
                entries.remove();
                oldest.release();
            }
            surface = new Surface(count);
            SURFACES.put(site, surface);
        }
        boolean same = surface.half == half && Arrays.equals(surface.samples, 0, count, heights, 0, count);
        if (surface.frame == frame) {
            return same ? surface.mesh : null;
        }
        surface.frame = frame;
        if (!same) {
            surface.release();
            surface.half = half;
            System.arraycopy(heights, 0, surface.samples, 0, count);
            return null;
        }
        if (surface.mesh == null) {
            // 完全位于高度下限之外时不创建空缓冲区。
            for (int i = 0; i < cells; i++) {
                for (int j = 0; j < cells; j++) {
                    if (visibleCell(heights, i, j, cells + 1, y - 16.0)) {
                        surface.mesh = new EffectMesh(0, cells, heights, y, half);
                        EnderDragonPlus.LOGGER.debug("Cached terrain mesh with cells={}", cells);
                        return surface.mesh;
                    }
                }
            }
        }
        return surface.mesh;
    }

    private static boolean visibleCell(double[] heights, int i, int j, int n, double floor) {
        int k = i * n + j;
        double h00 = heights[k];
        double h01 = heights[k + 1];
        double h10 = heights[k + n];
        double h11 = heights[k + n + 1];
        if (h00 < floor || h01 < floor || h10 < floor || h11 < floor) {
            return false;
        }
        double minH = Math.min(Math.min(h00, h01), Math.min(h10, h11));
        double maxH = Math.max(Math.max(h00, h01), Math.max(h10, h11));
        return maxH - minH <= 3.5;
    }

    private static EffectMesh get(int rings, int segments) {
        long key = ((long) rings << 32) | (segments & 0xffffffffL);
        EffectMesh mesh = CACHE.get(key);
        if (mesh == null) {
            mesh = new EffectMesh(rings, segments, null, 0.0, 1.0F);
            CACHE.put(key, mesh);
            EnderDragonPlus.LOGGER.debug("Cached effect mesh with rings={} segments={}", rings, segments);
        }
        return mesh;
    }

    private EffectMesh(int rings, int segments, double[] heights, double originY, float half) {
        boolean plane = rings == 0;
        BufferBuilder builder = Draw.beginBuffer(plane ? DefaultVertexFormat.POSITION_TEX_COLOR
                : DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        int rows = plane ? segments : rings;
        float[] points = plane ? null : Draw.sphereMesh(rings, segments);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < segments; j++) {
                if (heights != null && !visibleCell(heights, i, j, segments + 1, originY - 16.0)) {
                    continue;
                }
                // 地表和球体使用不同的绕序，保留各自原有的三角形对角线和纹理接缝。
                corner(builder, points, heights, originY, half, i, j, rows, segments);
                corner(builder, points, heights, originY, half, plane ? i : i + 1, plane ? j + 1 : j, rows, segments);
                corner(builder, points, heights, originY, half, i + 1, j + 1, rows, segments);
                corner(builder, points, heights, originY, half, plane ? i + 1 : i, plane ? j : j + 1, rows, segments);
            }
        }
        try (MeshData data = builder.buildOrThrow()) {
            state = data.drawState();
            bytes = data.vertexBuffer().remaining();
            buffer = RenderSystem.getDevice().createBuffer(() -> "EDP effect mesh",
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, bytes);
            try {
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(0, bytes), data.vertexBuffer());
            } catch (RuntimeException | Error ex) {
                buffer.close();
                throw ex;
            }
        }
    }

    private static void corner(BufferBuilder builder, float[] points, double[] heights, double originY, float half,
                               int i, int j, int rows, int segments) {
        float u = i / (float) rows;
        float v = j / (float) segments;
        if (points == null) {
            float elevation = heights == null ? 0.0F : (float) ((heights[i * (segments + 1) + j] - originY) / half);
            builder.addVertex(2 * u - 1, elevation, 2 * v - 1).setUv(u, v).setColor(255, 255, 255, 255);
            return;
        }
        int index = (i * (segments + 1) + j) * 3;
        float x = points[index], y = points[index + 1], z = points[index + 2];
        builder.addVertex(x, y, z).setUv(v, u).setColor(255, 255, 255, 255).setNormal(x, y, z);
    }

    void draw(Matrix4f modelView, Draw.Material material, Vector4f params, Vector4f tint) {
        EdpGpu.drawBuffer(buffer, bytes, state, material.ordinal(), params, tint, modelView);
    }

    static void clear() {
        for (EffectMesh mesh : CACHE.values()) {
            mesh.buffer.close();
        }
        CACHE.clear();
        for (Surface surface : SURFACES.values()) {
            surface.release();
        }
        SURFACES.clear();
    }
}
