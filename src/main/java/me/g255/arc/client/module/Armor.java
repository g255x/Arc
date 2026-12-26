package me.g255.arc.client.module;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.ColorUtils;

public class Armor extends RenderModule {
   Setting postEffect = this.registerSetting(new BooleanSetting("Durability", "Displays player equipped armor durability", false));
   Setting durability = this.registerSetting(new BooleanSetting("AutoPositioning", "Yes.", true));

   public Armor() {
      super("Armor", "");
   }

   @Override
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
      Entity tempDamage = client.player.getVehicle();
      int slot35;
      int slot36;
      if ((Boolean)this.durability.getValue()) {
         slot35 = client.getWindow().getScaledWidth() / 2 + 11;
         slot36 = client.getWindow().getScaledHeight();
         int newDamage = client.player.getMaxAir();
         int oldDamage = Math.min(client.player.getAir(), newDamage);
         TagKey tagKey = FluidTags.WATER;
         if (client.player.isSubmergedIn(tagKey) || oldDamage < newDamage) {
            slot36 -= 65;
         } else if (tempDamage instanceof LivingEntity) {
            slot36 -= 45 + (int)Math.ceil((((LivingEntity)tempDamage).getMaxHealth() - 1.0F) / 20.0F) * 10;
         } else if (client.player.isCreative()) {
            slot36 -= 45;
         } else {
            slot36 -= 55;
         }
      } else {
         slot35 = (int)this.add();
         slot36 = (int)this.computeSetting21();
      }

      int slot37 = 3;

      do {
         int slot38 = slot37;
         ItemStack stack = (ItemStack)client.player.getInventory().armor.get(slot38);
         int color100 = stack.getMaxDamage();
         int color101 = stack.getDamage();
         context.drawItem(stack, slot35, slot36);
         TextRenderer textRenderer2 = client.textRenderer;
         context.drawItemInSlot(textRenderer2, stack, slot35, slot36);
         if ((Boolean)this.postEffect.getValue() && !stack.isEmpty() && stack.isDamageable()) {
            String str = String.valueOf((int)Math.floor((float)(color100 - color101) / color100 * 100.0F));
            this.getColor16(
               context,
               str,
               slot35 + 8.0F - RenderUtils.getTextWidth(str) / 2.0F,
               slot36 - 8.0F,
               ColorUtils.createColor46((float)(color100 - color101) / color100 * 120.0F, 100.0F, 50.0F, 1.0F).getRGB()
            );
         }

         slot35 += 20;
      } while (--slot37 >= 0);
   }

   @Override
   public void createSetting5(DrawContext context) {
      if (!(Boolean)this.durability.getValue()) {
         super.createSetting5(context);
      }
   }

   @Override
   public float getCornerOffsetX() {
      return 78.0F + super.getCornerOffsetX();
   }

   @Override
   public float getCornerOffsetY() {
      return 16.0F + super.getCornerOffsetY();
   }
}
