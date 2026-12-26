package me.g255.arc.client.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;

public class Glint extends ClientModule {
   private static Glint INSTANCE;
   Setting color = this.registerSetting(createColorSetting("Color", "The color of the enchantment glint", createSetting7()));
   Setting strength = this.registerSetting(new NumberSetting("Strength", "The strength/intensity of the enchantment glint", 0.0F, 0.75F, 5.0F));
   Setting entityStrength = this.registerSetting(new NumberSetting("EntityStrength", "The strength/intensity of the enchantment glint", 0.0F, 0.75F, 5.0F));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The animation speed of the enchantment glint", 0.0, 0.75, 5.0));
   Setting override = this.registerSetting(new BooleanSetting("Override", "Override the vanilla texture", true));
   private static final Identifier module113 = Identifier.of("arc", "textures/enchanted_glint_entity.png");
   private static final Identifier module114 = Identifier.of("arc", "textures/enchanted_glint_item.png");

   public Glint() {
      super("Glint", "Custom glint", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static boolean isSetting8() {
      boolean isSetting226;
      if (INSTANCE != null && INSTANCE.isEnabled()) {
         isSetting226 = true;
      } else {
         isSetting226 = false;
      }

      return isSetting226;
   }

   public static void setTexture3(boolean isTexture3) {
      if (isSetting8()) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         if (client2 != null && client2.getTextureManager() != null) {
            if ((Boolean)INSTANCE.override.getValue()) {
               if (isTexture3) {
                  TextureManager shader47 = client2.getTextureManager();
                  Identifier id = module113;
                  AbstractTexture abstractTexture = shader47.getTexture(id);
                  if (abstractTexture != null) {
                     abstractTexture.setFilter(true, false);
                  }

                  RenderSystem.setShaderTexture(0, module113);
               } else {
                  TextureManager textureManager = client2.getTextureManager();
                  Identifier shader48 = module114;
                  AbstractTexture abstractTexture2 = textureManager.getTexture(shader48);
                  if (abstractTexture2 != null) {
                     abstractTexture2.setFilter(true, false);
                  }

                  RenderSystem.setShaderTexture(0, module114);
               }
            }

            Color shader49 = (Color)INSTANCE.color.getValue();
            RenderSystem.setShaderColor(shader49.getRed() / 255.0F, shader49.getGreen() / 255.0F, shader49.getBlue() / 255.0F, shader49.getAlpha() / 255.0F);
            Float floatValue;
            if (isTexture3) {
               floatValue = (Float)INSTANCE.entityStrength.getValue();
            } else {
               floatValue = (Float)INSTANCE.strength.getValue();
            }

            RenderSystem.setShaderGlintAlpha(floatValue);
         }
      }
   }

   public static void setSetting2() {
      if (isSetting8()) {
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderGlintAlpha(1.0F);
      }
   }

   public static double createSetting36() {
      return (Double)INSTANCE.speed.getValue();
   }

   private static ColorSetting createColorSetting(String str, String setting739, Color setting740) {
      return new ColorSetting(str, setting739, setting740, true, true);
   }

   private static Color createSetting7() {
      return new Color(0, 0, 0, 255);
   }
}
