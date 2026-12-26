package me.g255.arc.client.mixin;

import net.minecraft.client.render.RenderPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderPhase.class)
public interface RenderPhaseMixin2 {
   @Mutable
   @Accessor("beginAction")
   void hookSetBeginAction(Runnable otherAction);

   @Mutable
   @Accessor("endAction")
   void hookSetEndAction(Runnable nextAction);
}
