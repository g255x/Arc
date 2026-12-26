package me.g255.arc.client.module.movement;

import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ElytraItem;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.math.Vec2f;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.FastSwimVanillaNormalMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.player.EnchantmentUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class FastSwim extends ClientModule {
   Setting mode = this.registerSetting(new EnumSetting("Mode", "The mode for swimming", FastSwimVanillaNormalMode.VANILLA, FastSwimVanillaNormalMode.values()));
   Setting waterSpeed = this.registerSetting(new NumberSetting("WaterSpeed", "Base speed for moving through water", 0.1F, 1.0F, 10.0F));
   Setting lavaSpeed = this.registerSetting(new NumberSetting("LavaSpeed", "Base speed for moving through lava", 0.1F, 1.0F, 10.0F));
   Setting vertical = this.registerSetting(new BooleanSetting("Vertical", "Allows moving vertically", true));
   Setting elytra = this.registerSetting(new BooleanSetting("Elytra", "Applies elytra speed when moving through liquids", false));
   Setting elytraSpeed = this.registerSetting(new NumberSetting("ElytraSpeed", "Base speed for moving through lava", 0.1F, 1.0F, 10.0F, this::isElytraSpeedVisible));
   Setting depthStrider = this.registerSetting(new BooleanSetting("DepthStrider", "Prefers depth strider", false));
   public static boolean isModule53;

   public FastSwim() {
      super("FastSwim", "Move faster in liquids", ModuleCategory.MOVEMENT);
   }

   @EventListener
   public void onMove(MoveEvent moveEvent) {
      if (!(Boolean)this.depthStrider.getValue()) {
         EquipmentSlot equipmentSlot = EquipmentSlot.FEET;
         if (EnchantmentUtils.computeItemStack4(client.player.getEquippedStack(equipmentSlot), Enchantments.DEPTH_STRIDER) > 0) {
            return;
         }
      }

      TagKey tagKey = FluidTags.WATER;
      if (!client.player.isSubmergedIn(tagKey)) {
         TagKey tagKey2 = FluidTags.LAVA;
         if (!client.player.isSubmergedIn(tagKey2)) {
            return;
         }
      }

      moveEvent.cancel();
      EquipmentSlot equipmentSlot2 = EquipmentSlot.CHEST;
      if (client.player.getEquippedStack(equipmentSlot2).getItem() instanceof ElytraItem && (Boolean)this.elytra.getValue()) {
         moveEvent.createVector42(moveEvent.createMovement32() * ((Float)this.elytraSpeed.getValue()).floatValue());
         moveEvent.getValue99(moveEvent.getAmount49() * ((Float)this.elytraSpeed.getValue()).floatValue());
         if ((Boolean)this.vertical.getValue()) {
            if (client.options.jumpKey.isPressed()) {
               moveEvent.getValue98(moveEvent.getAmount48() + 0.16);
               Managers.playerStateManager.setEvent22(moveEvent.getAmount48() + 0.16);
            } else if (client.options.sneakKey.isPressed()) {
               moveEvent.getValue98(moveEvent.getAmount48() - 0.12);
               Managers.playerStateManager.setEvent22(moveEvent.getAmount48() - 0.12);
            }
         }
      } else {
         TagKey tagKey3 = FluidTags.WATER;
         Float floatValue2;
         if (client.player.isSubmergedIn(tagKey3)) {
            floatValue2 = (Float)this.waterSpeed.getValue();
         } else {
            floatValue2 = (Float)this.lavaSpeed.getValue();
         }

         float event1139 = floatValue2;
         switch ((FastSwimVanillaNormalMode)this.mode.getValue()) {
            case VANILLA:
               moveEvent.createVector42(moveEvent.createMovement32() * event1139);
               moveEvent.getValue99(moveEvent.getAmount49() * event1139);
               break;
            case NORMAL:
               Vec2f vec2f = Speed.getSpeed3().computeEvent82(event1139 / 10.0F);
               moveEvent.createVector42(vec2f.x);
               moveEvent.getValue99(vec2f.y);
         }

         if ((Boolean)this.vertical.getValue()) {
            if (client.options.jumpKey.isPressed()) {
               moveEvent.getValue98(moveEvent.getAmount48() + 0.16);
               Managers.playerStateManager.setEvent22(moveEvent.getAmount48() + 0.16);
            } else if (client.options.sneakKey.isPressed()) {
               moveEvent.getValue98(moveEvent.getAmount48() - 0.12);
               Managers.playerStateManager.setEvent22(moveEvent.getAmount48() - 0.12);
            }
         }
      }
   }

   private Boolean isElytraSpeedVisible() {
      return (Boolean)this.elytra.getValue();
   }
}
