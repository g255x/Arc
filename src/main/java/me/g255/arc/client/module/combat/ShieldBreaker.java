package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.handler.EntityHandler;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.ShieldBreakerSwitchRandomMode;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.model.world.EntityInteractType;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.movement.Sprint;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ShieldBreaker extends Multitask {
   private static ShieldBreaker shieldBreaker;
   private final List list = new ArrayList();
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the target", true));
   Setting swingMode = this.registerSetting(new EnumSetting("Swing", "Swing side for attack", SwingMode.Normal, SwingMode.values()));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting sortPriority = this.registerSetting(new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting maxTargets = this.registerSetting(new NumberSetting("MaxTargets", "How many entities to target at once", 1, 1, 10));
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", ShieldBreakerSwitchRandomMode.Switch, ShieldBreakerSwitchRandomMode.values(), this::isModeVisible));
   Setting range = this.registerSetting(new NumberSetting("Range", "The maximum range the entity can be to attack it", 0.0, 3.0, 6.0));
   Setting wallsRange = this.registerSetting(new NumberSetting("WallsRange", "The maximum range the entity can be attacked through walls", 0.0, 3.0, 6.0));
   Setting hitDelay = this.registerSetting(new NumberSetting("HitDelay", "How fast you hit the entity", 0.0F, 11.0F, 60.0F));
   boolean oldIsSetting;
   StopwatchImpl stopwatchImpl = new StopwatchImpl();
   int setting48;

   public ShieldBreaker() {
      super("ShieldBreaker", "Attacks specified entities around you", ModuleCategory.COMBAT, 700);
      shieldBreaker = this;
   }

   public static ShieldBreaker createSetting50() {
      return shieldBreaker;
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @EventListener
   public void createSetting51(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (TargetUtils.computeTarget(client.player) != GameMode.SPECTATOR) {
         if ((Boolean)this.breakSetting.getValue() || !this.isFriend(true)) {
            if (!Blink.isSetting41()) {
               this.list.clear();
               final ShieldBreaker shieldBreaker2 = this;
               TargetUtils.createTarget7(this.list, new Predicate() {
                  @Override
                  public boolean test(Object tickEntitiesPreEvent) {
                     return shieldBreaker2.isEvent12((Entity)tickEntitiesPreEvent);
                  }
               }, (TargetPriority)this.sortPriority.getValue(), (Integer)this.maxTargets.getValue());
               if (!this.list.isEmpty()) {
                  if (this.isSetting18()) {
                     StackSlotHelper stackSlotHelper = new StackSlotHelper(new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return ShieldBreaker.isTarget3((ItemStack)tickEntitiesPreEvent);
                        }
                     }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                     int event816 = Managers.inventoryTracker.getSelectedSlot();
                     if (stackSlotHelper.isSlotValid()) {
                        stackSlotHelper.swapToSlot(event816);
                        this.computeSlot16();
                        stackSlotHelper.swapToSlotWithMode(event816);
                     }
                  }
               }
            }
         }
      }
   }

   private void computeSlot16() {
      this.oldIsSetting = true;
      if (this.list.size() > 1) {
         switch ((ShieldBreakerSwitchRandomMode)this.mode.getValue()) {
            case Switch:
               if (this.setting48 >= this.list.size()) {
                  this.setting48 = 0;
               }

               int index132 = this.setting48;
               this.computeSetting18((Entity)this.list.get(index132));
               this.setting48++;
               break;
            case Random:
               List index133 = this.list;
               Random index134 = random2;
               int index135 = this.list.size();
               int index136 = index134.nextInt(index135);
               this.computeSetting18((Entity)index133.get(index136));
               break;
            case Multi:
               List index137 = this.list;
               final ShieldBreaker shieldBreaker2 = this;
               Consumer consumer = new Consumer() {
                  @Override
                  public void accept(Object index138) {
                     shieldBreaker2.computeSetting18((Entity)index138);
                  }
               };
               index137.forEach(consumer);
         }
      } else {
         List entity41 = this.list;
         final ShieldBreaker shieldBreaker3 = this;
         Consumer consumer2 = new Consumer() {
            @Override
            public void accept(Object event817) {
               shieldBreaker3.computeSetting18((Entity)event817);
            }
         };
         entity41.forEach(consumer2);
      }

      this.oldIsSetting = false;
   }

   @EventListener(priority = 999999)
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (this.oldIsSetting) {
         Packet event818 = sendImmediatelyEvent.getPacket();
         if (event818 instanceof EntityHandler && ((EntityHandler)event818).createPacket() == EntityInteractType.ATTACK) {
            ((EntityHandler)event818).createPacket2();
         }
      }
   }

   boolean isEvent12(Entity friend35) {
      ClientPlayerEntity event819 = client.player;
      if (!friend35.equals(event819)) {
         Entity event820 = client.cameraEntity;
         if (!friend35.equals(event820)) {
            if ((!(friend35 instanceof LivingEntity) || !((LivingEntity)friend35).isDead()) && friend35.isAlive()) {
               Vec3d vec = BoxUtils.createVector22(client.player.getEyePos(), friend35.getBoundingBox());
               if (client.player.getEyePos().distanceTo(vec) > (Double)this.range.getValue()) {
                  return false;
               }

               if (!WorldUtils.isVector3(friend35) && client.player.getEyePos().distanceTo(vec) > (Double)this.wallsRange.getValue()) {
                  return false;
               }

               if (friend35 instanceof PlayerEntity) {
                  if (((PlayerEntity)friend35).isCreative()) {
                     return false;
                  }

                  if (!((PlayerEntity)friend35).isUsingItem()) {
                     return false;
                  }

                  if (Managers.friendManager.isColor21((PlayerEntity)friend35)) {
                     return false;
                  }

                  return ((PlayerEntity)friend35).getActiveItem().getItem() instanceof ShieldItem;
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

   private boolean isSetting18() {
      return this.stopwatchImpl.hasElapsed((Float)this.hitDelay.getValue() * 50.0F);
   }

   void computeSetting18(Entity setting361) {
      Vec3d vec = BoxUtils.createVector23(setting361.getBoundingBox());
      if (!(client.player.getEyePos().distanceTo(vec) > (Double)this.range.getValue())) {
         if ((Boolean)this.booleanSetting1_1.getValue()) {
            float[] setting362 = RotationUtils.createVector24(vec);
            RotationUtils.getModule9(setting362[0], setting362[1]);
         }

         if (PlacementUtils.isSurroundBlock12) {
            ClientPlayNetworkHandler setting363 = client.player.networkHandler;
            boolean isSetting143 = client.player.isSneaking();
            PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(setting361, isSetting143);
            setting363.sendPacket((Packet)playerInteractEntityC2SPacket);
            client.player.resetLastAttackedTicks();
         } else {
            ClientPlayerEntity setting364 = client.player;
            client.interactionManager.attackEntity((PlayerEntity)setting364, setting361);
         }

         Sprint.isSetting75 = true;
         ((SwingMode)this.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
         if ((Boolean)this.booleanSetting1_1.getValue()) {
            Managers.movementTracker.setPlayer();
         }

         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
      }
   }

   public Entity computeSetting19() {
      return !this.list.isEmpty() ? (Entity)this.list.getFirst() : null;
   }

   @Override
   public String getModuleInfo() {
      return !this.list.isEmpty() ? this.computeSetting19().getName().getString() : super.getModuleInfo();
   }

   static boolean isTarget3(ItemStack stack) {
      return stack.getItem() instanceof AxeItem;
   }

   private Boolean isModeVisible() {
      boolean currentIsTarget;
      if ((Integer)this.maxTargets.getValue() > 1) {
         currentIsTarget = true;
      } else {
         currentIsTarget = false;
      }

      return currentIsTarget;
   }
}
