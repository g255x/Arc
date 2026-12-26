package me.g255.arc.client.module.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;

/** HUD 元素：背包物品网格（移植自 Arc_1 BackPackHUD），位置交给 HUD 编辑器拖拽。 */
public class BackpackHud extends RenderModule {
   private final Setting scale = this.registerSetting(new NumberSetting("Scale", "Backpack scale", 0.1F, 1.0F, 3.0F));
   private final Setting showCount = this.registerSetting(new BooleanSetting("ShowCount", "Show item counts", true));
   private final Setting border = this.registerSetting(new BooleanSetting("Border", "Draw a border around the backpack", true));

   public BackpackHud() {
      super("Backpack", "Render your inventory as a 3x9 grid");
   }

   @Override
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
      if (client.player == null) {
         return;
      }

      float scale3 = ((Number)this.scale.getValue()).floatValue();
      if (scale3 <= 0.001F) {
         scale3 = 0.1F;
      }

      boolean prevIsScale = (Boolean)this.border.getValue();
      int scale4 = prevIsScale ? 2 : 0;
      context.getMatrices().push();
      context.getMatrices().translate((double)this.add(), (double)this.computeSetting21(), 0.0);
      context.getMatrices().scale(scale3, scale3, 1.0F);
      if (prevIsScale) {
         int scale5 = -scale4;
         int slot331 = 170 + 2 * scale4;
         int slot332 = 56 + 2 * scale4;
         int slot333 = -2013265920;
         context.fill(scale5, scale5, scale5 + slot331, scale5 + 1, slot333);
         context.fill(scale5, scale5 + slot332 - 1, scale5 + slot331, scale5 + slot332, slot333);
         context.fill(scale5, scale5, scale5 + 1, scale5 + slot332, slot333);
         context.fill(scale5 + slot331 - 1, scale5, scale5 + slot331, scale5 + slot332, slot333);
      }

      for (int index149 = 0; index149 < 3; index149++) {
         for (int index150 = 0; index150 < 9; index150++) {
            ItemStack itemStack = client.player.getInventory().getStack(9 + index149 * 9 + index150);
            if (itemStack.isEmpty()) {
               continue;
            }

            int slot334 = index150 * 19;
            int slot335 = index149 * 19;
            context.drawItem(itemStack, slot334, slot335);
            if ((Boolean)this.showCount.getValue()) {
               context.drawItemInSlot(client.textRenderer, itemStack, slot334, slot335);
            }
         }
      }

      context.getMatrices().pop();
   }

   @Override
   public float getCornerOffsetX() {
      float slot336 = ((Number)this.scale.getValue()).floatValue();
      if (slot336 <= 0.001F) {
         slot336 = 0.1F;
      }

      int scale6 = (Boolean)this.border.getValue() ? 2 : 0;
      return Math.max(1.0F, (170.0F + 2 * scale6) * slot336);
   }

   @Override
   public float getCornerOffsetY() {
      float scale7 = ((Number)this.scale.getValue()).floatValue();
      if (scale7 <= 0.001F) {
         scale7 = 0.1F;
      }

      int scale8 = (Boolean)this.border.getValue() ? 2 : 0;
      return Math.max(1.0F, (56.0F + 2 * scale8) * scale7);
   }
}
