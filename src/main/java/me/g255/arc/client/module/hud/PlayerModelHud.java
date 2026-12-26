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
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
      if (client.player == null) {
         return;
      }

      float widget219 = ((Number)this.modelSize.getValue()).floatValue();
      int widget220 = (int)this.add();
      int widget221 = (int)this.computeSetting21();
      int widget222 = widget220 + (int)(widget219 * 2.0F);
      int widget223 = widget221 + (int)(widget219 * 2.0F);
      int mouse2 = client.getWindow().getWidth();
      int mouse3 = client.getWindow().getHeight();
      if (mouse2 <= 0 || mouse3 <= 0) {
         return;
      }

      double mouse4 = client.getWindow().getScaledWidth();
      double mouse5 = client.getWindow().getScaledHeight();
      float mouse6 = (float)((double)((float)(widget220 + widget222) / 2.0F) - (double)client.mouse.getX() * mouse4 / (double)mouse2);
      float mouse7 = (float)((double)((float)(widget221 + widget223) / 2.0F) - (double)client.mouse.getY() * mouse5 / (double)mouse3);
      if (!Float.isFinite(mouse6) || !Float.isFinite(mouse7)) {
         return;
      }

      this.rotationX = smooth(this.rotationX, mouse6);
      this.rotationY = smooth(this.rotationY, mouse7);
      if (!Float.isFinite(this.rotationX) || !Float.isFinite(this.rotationY)) {
         this.rotationX = 0.0F;
         this.rotationY = 0.0F;
         return;
      }

      context.getMatrices().push();
      context.getMatrices().translate(0.0F, 0.0F, 1000.0F);
      InventoryScreen.drawEntity(context, widget220, widget221, widget222, widget223, (int)widget219, 0.0625F, this.rotationX, this.rotationY, client.player);
      context.getMatrices().pop();
   }

   @Override
   public float getCornerOffsetX() {
      return ((Number)this.modelSize.getValue()).floatValue() * 2.0F;
   }

   @Override
   public float getCornerOffsetY() {
      return ((Number)this.modelSize.getValue()).floatValue() * 2.0F;
   }

   private static float smooth(float amount82, float amount83) {
      float amount84 = amount83 - amount82;
      return Math.abs(amount84) < 0.05F ? amount83 : amount82 + amount84 * 0.18F;
   }
}
