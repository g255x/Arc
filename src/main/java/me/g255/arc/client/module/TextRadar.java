package me.g255.arc.client.module;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.LeftRightMode;
import me.g255.arc.client.model.render.LeftMiddleMode;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.module.misc.PotionTracker;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.WorldUtils;

public class TextRadar extends RenderModule {
   private static TextRadar INSTANCE;
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Red", "", false));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Self", "", false));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("Health", "", true));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("Pops", "", true));
   Setting booleanSetting5 = this.registerSetting(new BooleanSetting("Distance", "", true));
   Setting colorSetting1_1 = this.registerSetting(new ColorSetting("Color", "The color for player", new Color(16777215), false, false));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false));
   Setting xLocation = this.registerSetting(new EnumSetting("X-Location", "", LeftRightMode.otherLEFTRIGHTMODE, LeftRightMode.values()));
   List list = new ArrayList();
   int setting27;

   public TextRadar() {
      super("TextRadar", "");
      INSTANCE = this;
   }

   @Override
   public void render(DrawContext context) {
      float offset7 = this.computeSetting21();
      float offset8 = this.add();
      float offset9 = RenderUtils.getTextWidth(" ");
      if (this.xLocation.getValue() == LeftRightMode.Right
         || this.xLocation.getValue() == LeftRightMode.otherLEFTRIGHTMODE
            && (
               this.getValue51() == LeftMiddleMode.RIGHT
                  || this.getValue51() == LeftMiddleMode.RIGHT_OFFSET
                  || this.getSetting27().isEmpty() && offset8 > client.getWindow().getScaledWidth() / 2.0
            )) {
         offset8 += this.setting27;

         for (Iterator offset10 = this.list.iterator(); offset10.hasNext(); offset7 += RenderUtils.getTextHeight()) {
            List offset11 = (List)offset10.next();
            float offset12 = 0.0F;
            Iterator offset13 = offset11.iterator();

            while (offset13.hasNext()) {
               Pair scale23 = (Pair)offset13.next();
               float amount107 = RenderUtils.getTextWidth(((String)scale23.getLeft()).trim());
               this.getColor16(context, ((String)scale23.getLeft()).trim(), offset8 - amount107 - offset12, offset7 + 1.0F, (Integer)scale23.getRight());
               offset12 += amount107 + offset9;
            }
         }
      } else {
         for (Iterator iterator7 = this.list.iterator(); iterator7.hasNext(); offset7 += RenderUtils.getTextHeight()) {
            List nextList = (List)iterator7.next();
            float amount108 = 0.0F;
            Iterator iterator8 = nextList.iterator();

            while (iterator8.hasNext()) {
               Pair value134 = (Pair)iterator8.next();
               float amount109 = RenderUtils.getTextWidth(((String)value134.getLeft()).trim());
               this.getColor16(context, ((String)value134.getLeft()).trim(), offset8 + amount108, offset7 + 1.0F, (Integer)value134.getRight());
               amount108 += amount109 + offset9;
            }
         }
      }
   }

   @Override
   public void onPreRender() {
      this.list.clear();
      this.setting27 = 0;
      ArrayList arrayList = new ArrayList(client.world.getPlayers());
      Comparator comparator = Comparator.comparingDouble(new ToDoubleFunction() {
         @Override
         public double applyAsDouble(Object setting835) {
            return TextRadar.getDistance3((AbstractClientPlayerEntity)setting835);
         }
      });
      arrayList.sort(comparator);
      Iterator setting836 = arrayList.iterator();

      while (setting836.hasNext()) {
         PlayerEntity friend100 = (PlayerEntity)setting836.next();
         if ((!(Boolean)this.ignoreNakeds.getValue() || !WorldUtils.isEntity2(friend100)) && (friend100 != client.player || (Boolean)this.booleanSetting2_1.getValue())) {
            ArrayList setting837 = new ArrayList();
            this.list.add(setting837);
            StringBuilder stringBuilder = new StringBuilder();
            if ((Boolean)this.booleanSetting3.getValue()) {
               Formatting formatting = computeDamage5(friend100);
               stringBuilder.append(formatting);
               DecimalFormat setting838 = module12;
               double setting839 = friend100.getHealth() + friend100.getAbsorptionAmount();
               String str = setting838.format(setting839);
               stringBuilder.append(str);
               stringBuilder.append(" ");
            }

            Formatting formatting2 = Formatting.RESET;
            stringBuilder.append(formatting2);
            String setting840 = friend100.getName().getString();
            stringBuilder.append(setting840);
            if ((Boolean)this.booleanSetting5.getValue()) {
               stringBuilder.append(" ");
               Formatting formatting3 = Formatting.WHITE;
               stringBuilder.append(formatting3);
               DecimalFormat decimalFormat = module12;
               double setting841 = client.player.distanceTo((Entity)friend100);
               String setting842 = decimalFormat.format(setting841);
               stringBuilder.append(setting842);
               stringBuilder.append("m");
            }

            if ((Boolean)this.booleanSetting4.getValue()) {
               int friend101 = Managers.entityEntityStatusS2CPacketManager.createEvent37(friend100);
               if (friend101 > 0) {
                  stringBuilder.append(" ");
                  Formatting formatting4 = this.getSetting22(friend101);
                  stringBuilder.append(formatting4);
                  stringBuilder.append("-");
                  stringBuilder.append(friend101);
               }
            }

            int friend102 = Managers.friendManager.isColor21(friend100) ? ColorHelper.createFriend4().computeSetting34().getRGB() : ((Color)this.colorSetting1_1.getValue()).getRGB();
            Pair friend103 = new Pair(stringBuilder.toString(), friend102);
            setting837.add(friend103);
            PotionTracker potionTracker = PotionTracker.createEvent12();
            if (potionTracker != null && potionTracker.isFlag15()) {
               List friend104 = (List)potionTracker.getMap2().get(friend100);
               if (friend104 != null && !friend104.isEmpty()) {
                  HashMap hashMap = new HashMap();
                  Iterator friend105 = friend104.iterator();

                  while (friend105.hasNext()) {
                     StatusEffectInstance statusEffectInstance = (StatusEffectInstance)friend105.next();
                     RegistryEntry registryEntry = statusEffectInstance.getEffectType();
                     StatusEffectInstance statusEffectInstance2 = (StatusEffectInstance)hashMap.get(registryEntry);
                     if (statusEffectInstance2 == null
                        || statusEffectInstance.getAmplifier() >= statusEffectInstance2.getAmplifier()
                           && (statusEffectInstance.getAmplifier() != statusEffectInstance2.getAmplifier() || statusEffectInstance.getDuration() >= statusEffectInstance2.getDuration())) {
                        RegistryEntry registryEntry2 = statusEffectInstance.getEffectType();
                        hashMap.put(registryEntry2, statusEffectInstance);
                     }
                  }

                  friend105 = hashMap.values().iterator();

                  while (friend105.hasNext()) {
                     StatusEffectInstance statusEffectInstance3 = (StatusEffectInstance)friend105.next();
                     StringBuilder color450 = new StringBuilder();
                     StatusEffect statusEffect = (StatusEffect)statusEffectInstance3.getEffectType().value();
                     color450.append(" ");
                     String color451 = statusEffect.getName().getString();
                     color450.append(color451);
                     color450.append(" ");
                     int color452 = statusEffectInstance3.getAmplifier() + 1;
                     color450.append(color452);
                     color450.append(" §7");
                     DecimalFormat decimalFormat2 = module12;
                     double color453 = statusEffectInstance3.getDuration() / 20.0;
                     String color454 = decimalFormat2.format(color453);
                     color450.append(color454);
                     stringBuilder.append(color450);
                     Pair color455 = new Pair(color450.toString(), ColorUtils.withAlpha(new Color(statusEffect.getColor()), 255).getRGB());
                     setting837.add(color455);
                  }
               }
            }

            this.setting27 = Math.max(this.setting27, RenderUtils.getTextWidth(stringBuilder.toString()));
         }
      }
   }

   @Override
   public float getCornerOffsetX() {
      return this.setting27 + super.getCornerOffsetX();
   }

   @Override
   public float getCornerOffsetY() {
      return this.list.size() * RenderUtils.getTextHeight() + super.getCornerOffsetY();
   }

   public static Formatting computeDamage5(PlayerEntity damage32) {
      double damage33 = damage32.getHealth() + damage32.getAbsorptionAmount();
      if (damage33 > 18.0) {
         return Formatting.GREEN;
      } else if (damage33 > 16.0) {
         return Formatting.DARK_GREEN;
      } else if (damage33 > 12.0) {
         return Formatting.YELLOW;
      } else if (damage33 > 8.0) {
         return Formatting.GOLD;
      } else {
         return damage33 > 4.0 ? Formatting.RED : Formatting.DARK_RED;
      }
   }

   public Formatting getSetting22(int setting843) {
      if ((Boolean)INSTANCE.booleanSetting1_1.getValue()) {
         return Formatting.RED;
      } else if (setting843 > 10) {
         return Formatting.DARK_RED;
      } else if (setting843 > 8) {
         return Formatting.RED;
      } else if (setting843 > 6) {
         return Formatting.GOLD;
      } else if (setting843 > 4) {
         return Formatting.YELLOW;
      } else {
         return setting843 > 2 ? Formatting.DARK_GREEN : Formatting.GREEN;
      }
   }

   static double getDistance3(AbstractClientPlayerEntity distance163) {
      return client.player.distanceTo((Entity)distance163);
   }
}
