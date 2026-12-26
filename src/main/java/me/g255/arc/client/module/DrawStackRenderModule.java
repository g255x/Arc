package me.g255.arc.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.utils.player.StackPlayerUtils2;

public class DrawStackRenderModule extends RenderModule {
   private static final long otherTotem = 0L;
   private static final String nextTotem = "Totem";

   public DrawStackRenderModule() {
      super(nextTotem, "");
   }

   @Override
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
      int totem45 = (int)this.add();
      int totem46 = (int)this.computeSetting21();
      ItemStack stack = new ItemStack(net.minecraft.item.Items.TOTEM_OF_UNDYING);
      context.drawItem(stack, totem45, totem46);
      String str = String.valueOf(StackPlayerUtils2.computeSlot20(net.minecraft.item.Items.TOTEM_OF_UNDYING));
      context.getMatrices().translate(0.0F, 0.0F, 200.0F);
      this.getColor16(context, str, totem45 + 17 - RenderUtils.getTextWidth(str), totem46 + 9, -1);
   }

   @Override
   public float getCornerOffsetX() {
      return 16.0F + super.getCornerOffsetX();
   }

   @Override
   public float getCornerOffsetY() {
      return 16.0F + super.getCornerOffsetY();
   }
}
