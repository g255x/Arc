package me.g255.arc.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import me.g255.arc.client.model.render.GlCapabilityState;

@Mixin(targets = "com/mojang/blaze3d/platform/GlStateManager$CapabilityTracker")
public abstract class GlCapabilityTrackerMixin implements GlCapabilityState {
   @Shadow
   private boolean state;

   @Shadow
   public abstract void setState(boolean otherIsTarget);

   @Override
   public boolean isTarget() {
      return this.state;
   }

   @Override
   public void setValue2(boolean isFlag85) {
      this.setState(isFlag85);
   }
}
