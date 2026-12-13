package me.g255.arc.client.module.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;

/**
 * HUD 元素：玩家模型（移植自 Arc_1 PlayerModel）。
 *
 * <p>位置不再用 X/Y 滑块，而是交给 hachimi 的 HUD 编辑器（DrawBufferScreen）拖拽，
 * 由 {@link RenderModule} 的 X-Position / Y-Position / 锚点设置持久化。
 */
public class PlayerModelHud extends RenderModule {
   private final Setting modelSize = this.registerSetting(new NumberSetting("ModelSize", "The size of the player model", 5.0F, 36.0F, 200.0F));
   private float rotationX;
   private float rotationY;

   public PlayerModelHud() {
      super("PlayerModel", "Render your own player model on screen");
   }

   @Override
   public void adb() {
   }

   @Override
   public void adc(DrawContext context) {
      if (client.player == null) {
         return;
      }

      float f = ((Number)this.modelSize.atx()).floatValue();
      int n = (int)this.add();
      int n2 = (int)this.ade();
      int n3 = n + (int)(f * 2.0F);
      int n4 = n2 + (int)(f * 2.0F);
      int n5 = client.getWindow().getWidth();
      int n6 = client.getWindow().getHeight();
      if (n5 <= 0 || n6 <= 0) {
         return;
      }

      double d = client.getWindow().getScaledWidth();
      double d2 = client.getWindow().getScaledHeight();
      float f2 = (float)((double)((float)(n + n3) / 2.0F) - (double)client.mouse.getX() * d / (double)n5);
      float f3 = (float)((double)((float)(n2 + n4) / 2.0F) - (double)client.mouse.getY() * d2 / (double)n6);
      if (!Float.isFinite(f2) || !Float.isFinite(f3)) {
         return;
      }

      this.rotationX = smooth(this.rotationX, f2);
      this.rotationY = smooth(this.rotationY, f3);
      if (!Float.isFinite(this.rotationX) || !Float.isFinite(this.rotationY)) {
         this.rotationX = 0.0F;
         this.rotationY = 0.0F;
         return;
      }

      context.getMatrices().push();
      context.getMatrices().translate(0.0F, 0.0F, 1000.0F);
      InventoryScreen.drawEntity(context, n, n2, n3, n4, (int)f, 0.0625F, this.rotationX, this.rotationY, client.player);
      context.getMatrices().pop();
   }

   @Override
   public float adl() {
      return ((Number)this.modelSize.atx()).floatValue() * 2.0F;
   }

   @Override
   public float adm() {
      return ((Number)this.modelSize.atx()).floatValue() * 2.0F;
   }

   private static float smooth(float f, float f2) {
      float f3 = f2 - f;
      return Math.abs(f3) < 0.05F ? f2 : f + f3 * 0.18F;
   }
}
