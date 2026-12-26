package me.g255.arc.client.mixin;

import net.minecraft.entity.LimbAnimator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LimbAnimator.class)
public interface LimbAnimatorMixin2 {
   @Accessor("pos")
   void hookSetPos(float targetSpeed);

   @Accessor("speed")
   void hookSetSpeed(float prevSpeed);
}
