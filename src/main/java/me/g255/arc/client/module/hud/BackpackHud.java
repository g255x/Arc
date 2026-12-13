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
   public void adb() {
   }

   @Override
   public void adc(DrawContext context) {
      if (client.player == null) {
         return;
      }

      float f = ((Number)this.scale.atx()).floatValue();
      if (f <= 0.001F) {
         f = 0.1F;
      }

      boolean flag = (Boolean)this.border.atx();
      int n = flag ? 2 : 0;
      context.getMatrices().push();
      context.getMatrices().translate((double)this.add(), (double)this.ade(), 0.0);
      context.getMatrices().scale(f, f, 1.0F);
      if (flag) {
         int n2 = -n;
         int n3 = 170 + 2 * n;
         int n4 = 56 + 2 * n;
         int n5 = -2013265920;
         context.fill(n2, n2, n2 + n3, n2 + 1, n5);
         context.fill(n2, n2 + n4 - 1, n2 + n3, n2 + n4, n5);
         context.fill(n2, n2, n2 + 1, n2 + n4, n5);
         context.fill(n2 + n3 - 1, n2, n2 + n3, n2 + n4, n5);
      }

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            ItemStack itemStack = client.player.getInventory().getStack(9 + i * 9 + j);
            if (itemStack.isEmpty()) {
               continue;
            }

            int n6 = j * 19;
            int n7 = i * 19;
            context.drawItem(itemStack, n6, n7);
            if ((Boolean)this.showCount.atx()) {
               context.drawItemInSlot(client.textRenderer, itemStack, n6, n7);
            }
         }
      }

      context.getMatrices().pop();
   }

   @Override
   public float adl() {
      float f = ((Number)this.scale.atx()).floatValue();
      if (f <= 0.001F) {
         f = 0.1F;
      }

      int n = (Boolean)this.border.atx() ? 2 : 0;
      return Math.max(1.0F, (170.0F + 2 * n) * f);
   }

   @Override
   public float adm() {
      float f = ((Number)this.scale.atx()).floatValue();
      if (f <= 0.001F) {
         f = 0.1F;
      }

      int n = (Boolean)this.border.atx() ? 2 : 0;
      return Math.max(1.0F, (56.0F + 2 * n) * f);
   }
}
