package me.g255.arc.client.module;

import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.GameMode;
import me.g255.arc.client.event.render.RenderCrosshairEvent;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.LeftMiddleMode;
import me.g255.arc.client.model.render.TopMiddleMode;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Crosshair extends RenderModule {
   private final EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 100.0F, 496665058, '楚', Easing.LINEAR);
   Setting numberSetting1_1 = this.registerSetting(new NumberSetting("Length", "The crosshair length", 0.0F, 1.0F, 2.5F));
   Setting numberSetting2_1 = this.registerSetting(new NumberSetting("Thickness", "The crosshair thickness", 0.1F, 0.5F, 2.0F));
   Setting numberSetting3_1 = this.registerSetting(new NumberSetting("Gap", "The gap between the lines", 0, 2, 5));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Dynamic", "Indicates when the player is moving", false));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Outline", "Outlines the crosshair", true));
   Setting numberSetting4 = this.registerSetting(new NumberSetting("OutlineThickness", "The width of the outline", 0.1F, 0.3F, 0.5F, this::isNumberSetting4Visible));
   Setting numberSetting5 = this.registerSetting(new NumberSetting("Opacity", "The crosshair opacity", 0.1F, 1.0F, 1.0F));
   Setting color = this.registerSetting(new ColorSetting("Color", "The crosshair color", Color.WHITE));

   public Crosshair() {
      super("Crosshair", "Custom crosshairs");
      this.numberSetting1_1.setValue(0.0F);
      this.numberSetting2_1.setValue(0.0F);
      this.leftMiddleMode.setValue(LeftMiddleMode.MIDDLE);
      this.topMiddleMode.setValue(TopMiddleMode.MIDDLE);
   }

   @EventListener
   public void onRenderCrosshair(RenderCrosshairEvent renderCrosshairEvent) {
      renderCrosshairEvent.cancel();
   }

   @Override
   public float getCornerOffsetX() {
      return 6.0F;
   }

   @Override
   public float getCornerOffsetY() {
      return 6.0F;
   }

   @Override
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
      if (client.options.getPerspective().isFirstPerson() && client.interactionManager.getCurrentGameMode() != GameMode.SPECTATOR) {
         float setting372 = this.add() + 3.0F;
         float setting373 = this.computeSetting21() + 3.0F;
         float setting374 = (Float)this.numberSetting1_1.getValue() * 10.0F / 2.0F;
         float setting375 = (Float)this.numberSetting4.getValue();
         float setting376 = setting375 * 2.0F;
         float setting377 = setting375 * 3.0F;
         boolean isSetting144 = MovementUtils.isMovement3() || client.player.isSneaking() || client.player.isClimbing() || !client.player.isOnGround();
         double setting378 = ((Integer)this.numberSetting3_1.getValue()).intValue();
         if ((Boolean)this.booleanSetting1_1.getValue()) {
            this.unidentifiedHelper7.setReverse(isSetting144);
            setting378 += 2.0 * this.unidentifiedHelper7.getEasedProgress();
         }

         if ((Boolean)this.booleanSetting2_1.getValue()) {
            RenderUtils.renderMatrix30(
               context.getMatrices(),
               setting372 - setting374 - setting378 - setting376,
               setting373 - (Float)this.numberSetting2_1.getValue() - setting375,
               setting374 + setting377,
               (Float)this.numberSetting2_1.getValue() * 2.0F + setting376,
               ColorUtils.createColor42(Color.BLACK.getRGB(), (Float)this.numberSetting5.getValue())
            );
            RenderUtils.renderMatrix30(
               context.getMatrices(),
               setting372 + setting378 - setting376,
               setting373 - (Float)this.numberSetting2_1.getValue() - setting375,
               setting374 + setting377,
               (Float)this.numberSetting2_1.getValue() * 2.0F + setting376,
               ColorUtils.createColor42(Color.BLACK.getRGB(), (Float)this.numberSetting5.getValue())
            );
         }

         if ((Boolean)this.booleanSetting2_1.getValue()) {
            RenderUtils.renderMatrix30(
               context.getMatrices(),
               setting372 - (Float)this.numberSetting2_1.getValue() - setting375,
               setting373 - setting374 - setting378 - setting375,
               (Float)this.numberSetting2_1.getValue() * 2.0F + setting376,
               setting374 + setting377,
               ColorUtils.createColor42(Color.BLACK.getRGB(), (Float)this.numberSetting5.getValue())
            );
            RenderUtils.renderMatrix30(
               context.getMatrices(),
               setting372 - (Float)this.numberSetting2_1.getValue() - setting375,
               setting373 + setting378 - setting375,
               (Float)this.numberSetting2_1.getValue() * 2.0F + setting376,
               setting374 + setting377,
               ColorUtils.createColor42(Color.BLACK.getRGB(), (Float)this.numberSetting5.getValue())
            );
         }

         RenderUtils.renderMatrix30(
            context.getMatrices(),
            setting372 - setting374 - setting378,
            setting373 - (Float)this.numberSetting2_1.getValue(),
            setting374,
            (Float)this.numberSetting2_1.getValue() * 2.0F,
            ColorUtils.createColor42(((Color)this.color.getValue()).getRGB(), (Float)this.numberSetting5.getValue())
         );
         RenderUtils.renderMatrix30(
            context.getMatrices(),
            setting372 + setting378,
            setting373 - (Float)this.numberSetting2_1.getValue(),
            setting374,
            (Float)this.numberSetting2_1.getValue() * 2.0F,
            ColorUtils.createColor42(((Color)this.color.getValue()).getRGB(), (Float)this.numberSetting5.getValue())
         );
         RenderUtils.renderMatrix30(
            context.getMatrices(),
            setting372 - (Float)this.numberSetting2_1.getValue(),
            setting373 - setting374 - setting378,
            (Float)this.numberSetting2_1.getValue() * 2.0F,
            setting374,
            ColorUtils.createColor42(((Color)this.color.getValue()).getRGB(), (Float)this.numberSetting5.getValue())
         );
         RenderUtils.renderMatrix30(
            context.getMatrices(),
            setting372 - (Float)this.numberSetting2_1.getValue(),
            setting373 + setting378,
            (Float)this.numberSetting2_1.getValue() * 2.0F,
            setting374,
            ColorUtils.createColor42(((Color)this.color.getValue()).getRGB(), (Float)this.numberSetting5.getValue())
         );
      }
   }

   private Boolean isNumberSetting4Visible() {
      return (Boolean)this.booleanSetting2_1.getValue();
   }
}
