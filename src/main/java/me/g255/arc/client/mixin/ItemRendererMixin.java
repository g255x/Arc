package me.g255.arc.client.mixin;

import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemRenderer.class)
public interface ItemRendererMixin {
   @Accessor("builtinModelItemRenderer")
   BuiltinModelItemRenderer hookGetBuiltinModelItemRenderer();

   @Accessor("colors")
   ItemColors hookGetItemColors();

   @Invoker("renderBakedItemModel")
   void hookRenderBakedItemModel(BakedModel matrix168, ItemStack matrix169, int matrix170, int matrix171, MatrixStack matrix172, VertexConsumer matrix173);
}
