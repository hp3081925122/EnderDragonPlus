package com.enderdragonplus.mixin;

import com.enderdragonplus.EdpConfig;
import com.enderdragonplus.dragon.DragonBrainHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class DragonLootMixin {
    @Inject(method = "getLootTable", at = @At("HEAD"), cancellable = true)
    private void edp$enhancedLootTable(CallbackInfoReturnable<ResourceKey<LootTable>> cir) {
        if ((Object) this instanceof EnderDragon dragon && ((DragonBrainHolder) dragon).edp$getBrain().active()) {
            cir.setReturnValue(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(EdpConfig.ENHANCED_LOOT_TABLE.get())));
        }
    }
}
