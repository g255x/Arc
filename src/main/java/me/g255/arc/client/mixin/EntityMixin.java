package me.g255.arc.client.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityMixin {
   @Invoker("unsetRemoved")
   void hookUnsetRemoved();

   @Invoker("setFlag")
   void hookSetFlag(int entity11, boolean nextIsEntity);
}
