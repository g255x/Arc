package me.g255.arc.client.module;

import java.util.Iterator;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import me.g255.arc.client.gui.DrawBufferScreen;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;

public class ModuleManagerScreenHelper extends DrawRenderModule {
   Setting setting_1;
   Setting setting10;
   int setting9;

   public ModuleManagerScreenHelper() {
      super("EffectIndicator", "");
      this.setting_1 = this.registerSetting(new BooleanSetting("PotionCount", "", true));
      this.setting10 = this.registerSetting(new BooleanSetting("LevelCheck", "", true, this.setting_1::getValue));
      this.setting9 = 0;
   }

   @Override
   public void onPreRender() {
      StringBuilder stringBuilder = new StringBuilder();
      if ((Boolean)this.setting_1.getValue()) {
         this.setting9 = this.computeWidget15(StatusEffects.RESISTANCE);
         if (this.setting9 > 0) {
            stringBuilder.append("Pots: ");
            stringBuilder.append(this.setting9);
         }
      }

      if (client.player.hasStatusEffect(StatusEffects.RESISTANCE)
         && (!(Boolean)this.setting10.getValue() || client.player.getStatusEffect(StatusEffects.RESISTANCE).getAmplifier() > 0)) {
         stringBuilder.append(" ");
         stringBuilder.append("Resistance: ");
         stringBuilder.append(client.player.getStatusEffect(StatusEffects.RESISTANCE).getDuration() / 20 + 1);
      }

      if (client.player.hasStatusEffect(StatusEffects.STRENGTH)) {
         stringBuilder.append(" ");
         stringBuilder.append("Strength: ");
         stringBuilder.append(client.player.getStatusEffect(StatusEffects.STRENGTH).getDuration() / 20 + 1);
      }

      if (client.player.hasStatusEffect(StatusEffects.SPEED)) {
         stringBuilder.append(" ");
         stringBuilder.append("Speed: ");
         stringBuilder.append(client.player.getStatusEffect(StatusEffects.SPEED).getDuration() / 20 + 1);
      }

      this.text = stringBuilder.toString().trim();
      super.onPreRender();
   }

   @Override
   public void renderWithRoundedCorners(DrawContext context) {
      if (!(this.getCornerOffsetX() < 6.0F)) {
         super.renderWithRoundedCorners(context);
      }
   }

   @Override
   public float getCornerOffsetX() {
      float widget276 = super.getCornerOffsetX();
      return widget276 < 10.0F && client.currentScreen instanceof DrawBufferScreen ? 10.0F : widget276;
   }

   @Override
   public float getCornerOffsetY() {
      float widget277 = super.getCornerOffsetY();
      return widget277 < 10.0F && client.currentScreen instanceof DrawBufferScreen ? 10.0F : widget277;
   }

   public int computeWidget15(RegistryEntry registryEntry) {
      int widget278 = 0;
      int widget279 = 0;

      do {
         PlayerInventory widget280 = client.player.getInventory();
         int widget281 = widget279;
         ItemStack stack = widget280.getStack(widget281);
         if (stack.getItem() == net.minecraft.item.Items.SPLASH_POTION) {
            PotionContentsComponent potionContentsComponent = PotionContentsComponent.DEFAULT;
            ComponentType componentType = DataComponentTypes.POTION_CONTENTS;
            Iterator slot356 = ((PotionContentsComponent)stack.getOrDefault(componentType, potionContentsComponent)).getEffects().iterator();

            while (slot356.hasNext()) {
               if (((StatusEffectInstance)slot356.next()).getEffectType() == registryEntry) {
                  widget278++;
                  break;
               }
            }
         }
      } while (++widget279 < 45);

      return widget278;
   }
}
