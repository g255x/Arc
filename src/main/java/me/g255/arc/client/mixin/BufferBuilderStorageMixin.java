package me.g255.arc.client.mixin;

import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BufferBuilderStorage.class)
public interface BufferBuilderStorageMixin {
   @Accessor("entityVertexConsumers")
   @Mutable
   void hookSetEntityVertexConsumers(Immediate entity10);
}
