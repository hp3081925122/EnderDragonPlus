package com.enderdragonplus.client.vfx;

import com.enderdragonplus.EdpConfig;
import com.enderdragonplus.client.Draw;
import com.enderdragonplus.client.VfxInstance;
import com.enderdragonplus.dragon.EdpMath;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.culling.Frustum;

public final class ShockwaveVfx extends VfxInstance {
    private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
    private final Vec3 pos;
    private final AABB bounds;
    private final float radius;
    private final int color;
    private final boolean sphere;

    public ShockwaveVfx(Vec3 pos, float radius, int duration, int color, boolean sphere) {
        super(duration);
        this.pos = pos;
        this.radius = radius;
        this.color = color;
        this.sphere = sphere;
        // 同时覆盖最外侧扭曲环和朝向相机的闪光四边形。
        double extent = Math.max(radius * 1.1 + 2.0, 1.0 + (radius * 0.8 + 2.0) * 0.708);
        this.bounds = new AABB(pos.x - extent, pos.y - extent, pos.z - extent,
                pos.x + extent, pos.y + extent, pos.z + extent);
    }

    @Override
    public boolean visible(Frustum frustum) {
        return frustum == null || frustum.isVisible(this.bounds);
    }

    private int detail(int value) {
        return this.radius <= 2.5F ? value : heavyDetail(value);
    }

    private float progress(float partialTick) {
        return Math.min(1.0F, this.time(partialTick) / this.lifetime);
    }

    @Override
    public boolean distorts() {
        return true;
    }

    @Override
    public void renderDistortion(float partialTick) {
        float k = this.progress(partialTick);
        float r = this.radius * EdpMath.easeOut(k);
        if (Draw.begin(Draw.Material.DISTORT)) {
            Draw.ring(this.pos.add(0.0, 0.3, 0.0), UP, r * 0.8F, r * 1.08F, this.detail(48), this.color, 1.0F - k, 1.0F - k, 1.0F);
            Draw.end(0.035F, Draw.DISTORT_BAND, 2.0F, 0.4F);
        }
    }

    @Override
    public void render(float partialTick) {
        float k = this.progress(partialTick);
        float r = this.radius * EdpMath.easeOut(k);
        float a = 1.0F - k;
        Vec3 base = this.pos.add(0.0, 0.15, 0.0);
        if (Draw.begin(Draw.Material.ENERGY)) {
            Draw.ring(base, UP, Math.max(0.0F, r - 1.6F - this.radius * 0.08F), r, this.detail(64), this.color, a, a, 6.0F);
            if (this.radius <= 2.5F || !EdpConfig.OPTIMIZE_HEAVY_EFFECTS.get()) {
                Draw.ring(base.add(0.0, 0.05, 0.0), UP, Math.max(0.0F, r * 0.55F - 0.8F), r * 0.55F, 48, Draw.mix(this.color, 0xFFFFFF, 0.4F), a * 0.6F, a * 0.6F, 4.0F);
            }
            Draw.end(1.4F, 3.0F, 1.5F, Draw.MODE_RING);
        }
        float height = this.radius * 0.18F * (1.0F - k) + 0.5F;
        if (Draw.begin(Draw.Material.SPHERE)) {
            Draw.cylinder(this.pos, this.pos.add(0.0, height, 0.0), r, this.detail(48), this.color, a * 0.8F, 2.0F);
            Draw.end(Draw.SPHERE_SHELL, 2.5F, 2.0F, 0.6F);
        }
        if (this.sphere) {
            Draw.spherePass(Draw.Material.SPHERE, this.pos, r * 0.7F, this.detail(16), this.detail(32), this.color, a * 0.7F,
                    Draw.SPHERE_SHELL, 2.5F, 2.0F, 0.6F);
        }
        if (k < 0.3F && Draw.begin(Draw.Material.ENERGY)) {
            Draw.billboard(this.pos.add(0.0, 1.0, 0.0), this.radius * 0.8F * (1.0F - k / 0.3F) + 2.0F, this.color, 1.0F - k / 0.3F);
            Draw.end(0.5F, 2.0F, 2.0F, Draw.MODE_RADIAL);
        }
    }
}
