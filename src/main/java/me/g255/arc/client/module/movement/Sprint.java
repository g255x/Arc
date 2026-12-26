package me.g255.arc.client.module.movement;

import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.combat.AttackEvent2;
import me.g255.arc.client.event.movement.Jump_getYawEvent;
import me.g255.arc.client.event.movement.SetSprintingEvent;
import me.g255.arc.client.event.movement.TickMovementEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.SprintLegitRageMode;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Sprint extends Module5 {
   private static Sprint INSTANCE;
   public static boolean isSetting75;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "Sprinting mode. Rage allows for multi-directional sprinting.", SprintLegitRageMode.LEGIT, SprintLegitRageMode.values()));
   Setting jumpFix = this.registerSetting(new BooleanSetting("JumpFix", "Fixes jumping slowdown in Rage sprint", true, this::isJumpFixVisible));
   Setting webFix = this.registerSetting(new BooleanSetting("WebFix", "Stop sprinting when you in web", true));
   Setting keepSprint = this.registerSetting(new BooleanSetting("KeepSprint", "Removes sprint reset when attacking", false));
   public static boolean isSetting76;

   public Sprint() {
      super("Sprint", "Automatically sprints", ModuleCategory.MOVEMENT, 110);
      INSTANCE = this;
   }

   public static Sprint createSetting123() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return DirectionUtils.getWorld2((Enum)this.mode.getValue());
   }

   @EventListener
   public void onAttackEvent2(AttackEvent2 attackEvent2) {
      if ((Boolean)this.keepSprint.getValue()) {
         attackEvent2.cancel();
      } else {
         isSetting75 = true;
      }
   }

   @EventListener
   public void onTickMovement(TickMovementEvent tickMovementEvent) {
      if (isSetting75) {
         isSetting75 = false;
         if (!(Boolean)this.keepSprint.getValue()) {
            client.player.setSprinting(false);
            return;
         }
      }

      if (this.isEvent29(false)) {
         float event1265 = this.getMovement5(client.player.getYaw());
         if (this.isSprint2(event1265)) {
            return;
         }

         client.player.setSprinting(true);
      }
   }

   @EventListener
   public void onSetSprinting(SetSprintingEvent setSprintingEvent) {
      if (isSetting75 && !(Boolean)this.keepSprint.getValue()) {
         return;
      }

      if (this.isEvent29(false)) {
         float event1266 = this.getMovement5(client.player.getYaw());
         if (this.isSprint2(event1266)) {
            return;
         }

         setSprintingEvent.cancel();
      }
   }

   @EventListener
   public void setEvent20(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (this.isEvent29(true) && (this.mode.getValue() == SprintLegitRageMode.RAGE_STRICT || this.mode.getValue() == SprintLegitRageMode.otherSPRINT)) {
         this.getMovement2(this.getMovement5(client.player.getYaw()), client.player.getPitch());
      }
   }

   @EventListener
   public void onJump_getYaw(Jump_getYawEvent jumpgetYawEvent) {
      if ((Boolean)this.jumpFix.getValue() && (this.mode.getValue() == SprintLegitRageMode.SPRINT || this.mode.getValue() == SprintLegitRageMode.RAGE_STRICT)) {
         float event1267 = jumpgetYawEvent.computeEvent34();
         float event1268 = Math.signum(client.player.input.movementForward);
         float event1269 = 90.0F * Math.signum(client.player.input.movementSideways);
         if (event1268 != 0.0F) {
            event1269 *= event1268 * 0.5F;
         }

         event1267 -= event1269;
         if (event1268 < 0.0F) {
            event1267 -= 180.0F;
         }

         jumpgetYawEvent.cancel();
         jumpgetYawEvent.computeEvent35(event1267);
      }
   }

   private boolean isEvent29(boolean isEvent228) {
      if (this.mode.getValue() == SprintLegitRageMode.nextSPRINT) {
         return false;
      }

      if ((Boolean)this.webFix.getValue() && WorldUtils.isKey(0.3)) {
         return false;
      }

      boolean currentIsSprint;
      if (isEvent228) {
         currentIsSprint = MovementUtils.isSlot17();
      } else {
         if (MovementUtils.isMovement3()
            && !client.player.isSneaking()
            && !client.player.isRiding()
            && !client.player.isFallFlying()
            && !client.player.isTouchingWater()
            && !client.player.isInLava()
            && !client.player.isHoldingOntoLadder()) {
            RegistryEntry registryEntry = StatusEffects.BLINDNESS;
            if (!client.player.hasStatusEffect(registryEntry) && client.player.getHungerManager().getFoodLevel() > 6.0F) {
               currentIsSprint = true;
               return currentIsSprint;
            }
         }

         currentIsSprint = false;
      }

      return currentIsSprint;
   }

   private boolean isSprint2(float nextSprint) {
      if (this.mode.getValue() == SprintLegitRageMode.RAGE_STRICT) {
         boolean lastIsSprint;
         if (MathHelper.angleBetween(nextSprint, Managers.movementTracker.computePlayer2()) > 0.0F) {
            lastIsSprint = true;
         } else {
            lastIsSprint = false;
         }

         return lastIsSprint;
      } else {
         if (this.mode.getValue() != SprintLegitRageMode.otherSPRINT && this.mode.getValue() != SprintLegitRageMode.LEGIT) {
            return false;
         }

         boolean firstIsSprint;
         if (!(client.player.input.movementForward <= 1.0E-5F) && (!client.player.horizontalCollision || client.player.collidedSoftly)) {
            firstIsSprint = false;
         } else {
            firstIsSprint = true;
         }

         return firstIsSprint;
      }
   }

   public float getMovement5(float movement83) {
      boolean isFlag137 = client.options.forwardKey.isPressed();
      boolean isFlag138 = client.options.backKey.isPressed();
      boolean isFlag139 = client.options.leftKey.isPressed();
      boolean isFlag140 = client.options.rightKey.isPressed();
      if (isFlag137 && !isFlag138) {
         if (isFlag139 && !isFlag140) {
            movement83 -= 45.0F;
         } else if (isFlag140 && !isFlag139) {
            movement83 += 45.0F;
         }
      } else if (isFlag138 && !isFlag137) {
         movement83 += 180.0F;
         if (isFlag139 && !isFlag140) {
            movement83 += 45.0F;
         } else if (isFlag140 && !isFlag139) {
            movement83 -= 45.0F;
         }
      } else if (isFlag139 && !isFlag140) {
         movement83 -= 90.0F;
      } else if (isFlag140 && !isFlag139) {
         movement83 += 90.0F;
      }

      return MathHelper.wrapDegrees(movement83 - client.player.getYaw()) + client.player.getYaw();
   }

   private Boolean isJumpFixVisible() {
      boolean tempIsSprint;
      if (this.mode.getValue() != SprintLegitRageMode.SPRINT && this.mode.getValue() != SprintLegitRageMode.RAGE_STRICT) {
         tempIsSprint = false;
      } else {
         tempIsSprint = true;
      }

      return tempIsSprint;
   }
}
