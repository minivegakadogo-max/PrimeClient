package dev.prime.immortalityloop.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityCooldownAccessor {
    @Accessor("damageCooldownTime")
    void immortalityLoop$setDamageCooldownTime(int ticks);
}
