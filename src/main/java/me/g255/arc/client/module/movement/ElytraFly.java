package me.g255.arc.client.module.movement;

import java.util.Iterator;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.RecastOnLandEvent;
import me.g255.arc.client.event.RunEvent;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickEvent4;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.event.movement.TravelHeadEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.mixin.FireworkRocketEntityMixin;
import me.g255.arc.client.model.DefaultDegreesMode;
import me.g255.arc.client.model.movement.ElytraFlyControlVanillaMode;
import me.g255.arc.client.model.movement.ElytraFlyStaticTimerMode;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.combat.AutoSpear;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.utils.movement.ElytraFlyUtils;
import me.g255.arc.client.utils.movement.MovementRotation;
import me.g255.arc.client.utils.movement.BaritoneUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import me.g255.arc.client.module.movement.Follower;
import me.g255.arc.client.module.movement.Sprint;

public class ElytraFly extends Module5 {
   private static ElytraFly INSTANCE;
   private final TickStopwatch unidentifiedHelper22 = new TickStopwatch();
   private final TickStopwatch unidentifiedHelper222 = new TickStopwatch();
   private final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   public boolean isModule50;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "The mode for elytra flight", ElytraFlyControlVanillaMode.CONTROL, ElytraFlyControlVanillaMode.values()));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The horizontal flight speed", 0.1F, 2.5F, 10.0F, this::isSpeedVisible));
   Setting noMove = this.registerSetting(new BooleanSetting("NoMove", "Prevent move check", false, this::isNoMoveVisible));
   Setting noAnimation = this.registerSetting(new BooleanSetting("NoAnimation", "No elytra fly animation", false));
   Setting sneakingFix = this.registerSetting(new BooleanSetting("SneakingFix", "Fix the sneaking bug", true));
   Setting swapAlternative = this.registerSetting(new BooleanSetting("SwapAlternative", "Uses inventory swap for swapping", false));
   Setting freeze = this.registerSetting(new BooleanSetting("Freeze", "Freeze when you not moving", false, ElytraFly::isFreezeVisible));
   Setting freezeMode = this.registerSetting(new EnumSetting("FreezeMode", "Freeze mode", ElytraFlyStaticTimerMode.Static, ElytraFlyStaticTimerMode.values(), this::isFreezeModeVisible));
   Setting noRotation = this.registerSetting(new BooleanSetting("NoRotation", "No rotation when you freeze", true, this::isNoRotationVisible));
   Setting packet = this.registerSetting(new BooleanSetting("Packet", "Uses packet to fly", false));
   Setting grimV3 = this.registerSetting(new BooleanSetting("GrimV3", "Bypass the packet elytra fly on 2b2t.org", false, this::isGrimV3Visible));
   Setting grimDelay = this.registerSetting(new NumberSetting("GrimDelay", "", 0.0F, 5.0F, 20.0F, this::isGrimDelayVisible));
   Setting autoJump = this.registerSetting(new BooleanSetting("AutoJump", "Auto jump when you on ground", false, ElytraFly::isAutoJumpVisible));
   Setting autoFly = this.registerSetting(new BooleanSetting("AutoFly", "Auto start flying", false, ElytraFly::isAutoFlyVisible));
   Setting fireworks = this.registerSetting(new BooleanSetting("Fireworks", "Uses fireworks when flying", false, ElytraFly::isFireworksVisible));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay to use fireworks in ticks", 1.0F, 4.0F, 40.0F, DefaultDegreesMode.DEFAULT, this::isDelayVisible));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotates the player when moving", false, ElytraFly::isRotateVisible));
   Setting flyPitch = this.registerSetting(new NumberSetting("FlyPitch", "Pitch", -90.0F, 0.0F, 90.0F, this::isFlyPitchVisible));
   Setting rotateHold = this.registerSetting(new NumberSetting("RotateHold", "Rotates hold ticks", 0, 0, 20, this::isRotateHoldVisible));
   boolean x;
   private float y;
   private float z;
   private boolean isSetting59;
   private boolean isSetting60;

   public ElytraFly() {
      super("ElytraFly", "Allows you to fly freely using an elytra", ModuleCategory.MOVEMENT, 3000);
      INSTANCE = this;
   }

   public static ElytraFly getMovement4() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return DirectionUtils.getWorld2((Enum)this.mode.getValue());
   }

   @Override
   public void onDisable() {
      this.x = false;
   }

   @Override
   public void enable() {
      if (this.isSetting60) {
         Managers.entityManager.computeEvent95(1.0F);
      }

      if (this.isModule50) {
         if ((Integer)this.rotateHold.getValue() > 0) {
            ElytraFlyUtils.module154 = (Integer)this.rotateHold.getValue();
            EventBusImpl.INSTANCE.computeEvent4(ElytraFlyUtils.class);
         }

         this.isModule50 = false;
      }

      if (client.player != null && (Boolean)this.sneakingFix.getValue()) {
         ClientPlayNetworkHandler event1112 = client.player.networkHandler;
         ClientCommandC2SPacket clientCommandC2SPacket2 = new ClientCommandC2SPacket(client.player, Mode.RELEASE_SHIFT_KEY);
         event1112.sendPacket((Packet)clientCommandC2SPacket2);
      }
   }

   @EventListener
   public void createEvent56(RecastOnLandEvent recastOnLandEvent) {
      if (!Bootstrap.isMouse() || !BaritoneUtils.isMovement7()) {
         if (this.isModule50 && this.isPacket21() && !this.isPacket22()) {
            recastOnLandEvent.getEvent69();
            recastOnLandEvent.cancel();
         }
      }
   }

   @EventListener
   public void onTickEvent4(TickEvent4 tickEvent4) {
      if ((Boolean)this.noAnimation.getValue()) {
         tickEvent4.cancel();
      }
   }

   @EventListener(priority = -50)
   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public void computeEvent71(TickEntitiesPreEvent tickEntitiesPreEvent) {
       block16: {
           int event1113;
           block15: {
               block18: {
                   block17: {
                       Item item;
                       this.isModule50 = false;
                       this.x = false;
                       if (ElytraFly.client.player.hasVehicle() || ElytraFly.client.player.isClimbing() || ElytraFly.client.player.isTouchingWater()) break block16;
                       EquipmentSlot equipmentSlot = EquipmentSlot.CHEST;
                       ItemStack itemStack = ElytraFly.client.player.getEquippedStack(equipmentSlot);
                       if (itemStack.isOf(item = Items.ELYTRA) && ElytraItem.isUsable((ItemStack)itemStack)) break block17;
                       if (!this.isPacket21()) break block16;
                       event1113 = 0;
                       if (((Boolean)this.swapAlternative.getValue()).booleanValue()) break block18;
                       break block18;
                   }
                   if (!ElytraFly.client.player.isOnGround()) {
                       if (((Boolean)this.autoFly.getValue()).booleanValue() && !ElytraFly.client.player.isFallFlying() && ElytraFly.client.player.checkFallFlying()) {
                           ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket((Entity)ElytraFly.client.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING);
                           ElytraFly.client.player.networkHandler.sendPacket((Packet)clientCommandC2SPacket);
                       }
                       break block16;
                   } else if (((Boolean)this.autoJump.getValue()).booleanValue()) {
                       ElytraFly.client.player.jump();
                   }
                   break block16;
               }
               do {
                   int packet220 = event1113++;
                   if (ElytraFly.client.player.getInventory().getStack(packet220).getItem() instanceof ElytraItem) break block15;
               } while (event1113 < ((Boolean)this.swapAlternative.getValue() == false ? 9 : 36));
               break block16;
           }
           int slot357 = event1113;
           if (slot357 != -1) {
               if (!ElytraFly.client.player.isOnGround()) {
                   if (((Boolean)this.rotate.getValue()).booleanValue()) {
                       this.getSlot6();
                   }
                   if (((Boolean)this.grimV3.getValue()).booleanValue()) {
                       if (!this.stopwatchImpl.hasElapsed(Float.valueOf(((Float)this.grimDelay.getValue()).floatValue() * 50.0f))) {
                           return;
                       }
                       this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                   }
                   if (slot357 >= 9) {
                       ClientPlayerEntity clientPlayerEntity = ElytraFly.client.player;
                       SlotActionType slotActionType = SlotActionType.SWAP;
                       int widget282 = slot357;
                       int widget283 = ElytraFly.client.player.currentScreenHandler.syncId;
                       ElytraFly.client.interactionManager.clickSlot(widget283, widget282, 8, slotActionType, (PlayerEntity)clientPlayerEntity);
                       ClientPlayerEntity clientPlayerEntity2 = ElytraFly.client.player;
                       SlotActionType slotActionType2 = SlotActionType.SWAP;
                       int packet221 = ElytraFly.client.player.currentScreenHandler.syncId;
                       ElytraFly.client.interactionManager.clickSlot(packet221, 6, 8, slotActionType2, (PlayerEntity)clientPlayerEntity2);
                   } else {
                       ClientPlayerEntity clientPlayerEntity = ElytraFly.client.player;
                       SlotActionType slotActionType = SlotActionType.SWAP;
                       int packet222 = slot357;
                       int packet223 = ElytraFly.client.player.currentScreenHandler.syncId;
                       ElytraFly.client.interactionManager.clickSlot(packet223, 6, packet222, slotActionType, (PlayerEntity)clientPlayerEntity);
                   }
                   ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket((Entity)ElytraFly.client.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING);
                   client.getNetworkHandler().sendPacket((Packet)clientCommandC2SPacket);
                   if (((Boolean)this.grimV3.getValue()).booleanValue()) {
                       ElytraFly.client.player.startFallFlying();
                   }
                   this.isModule50 = true;
                   this.computeEvent72();
                   if (slot357 >= 9) {
                       ClientPlayerEntity clientPlayerEntity = ElytraFly.client.player;
                       SlotActionType slotActionType = SlotActionType.SWAP;
                       int packet224 = ElytraFly.client.player.currentScreenHandler.syncId;
                       ElytraFly.client.interactionManager.clickSlot(packet224, 6, 8, slotActionType, (PlayerEntity)clientPlayerEntity);
                       ClientPlayerEntity clientPlayerEntity3 = ElytraFly.client.player;
                       SlotActionType slotActionType3 = SlotActionType.SWAP;
                       int widget284 = slot357;
                       int widget285 = ElytraFly.client.player.currentScreenHandler.syncId;
                       ElytraFly.client.interactionManager.clickSlot(widget285, widget284, 8, slotActionType3, (PlayerEntity)clientPlayerEntity3);
                       return;
                   }
                   ClientPlayerEntity clientPlayerEntity = ElytraFly.client.player;
                   SlotActionType slotActionType = SlotActionType.SWAP;
                   int widget286 = slot357;
                   int widget287 = ElytraFly.client.player.currentScreenHandler.syncId;
                   ElytraFly.client.interactionManager.clickSlot(widget287, 6, widget286, slotActionType, (PlayerEntity)clientPlayerEntity);
                   return;
               }
               if (!((Boolean)this.autoJump.getValue()).booleanValue()) {
                   return;
               }
               ElytraFly.client.player.jump();
               return;
           }
       }
       this.computeEvent72();
   }

   @EventListener(priority = -100)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (!Bootstrap.isMouse() || !BaritoneUtils.isMovement7()) {
         if (this.mode.getValue() == ElytraFlyControlVanillaMode.VANILLA && (Boolean)this.noMove.getValue() && this.isEntity15()) {
            client.player.input.movementSideways = 0.0F;
            client.player.input.movementForward = 0.0F;
         }
      }
   }

   private void computeEvent72() {
      if (!this.isEntity15()) {
         this.z = client.player.getYaw();
         this.y = 0.0F;
         return;
      }

      if ((Boolean)this.rotate.getValue()) {
         this.getSlot6();
      }

      if ((Boolean)this.freeze.getValue()
         && !client.options.forwardKey.isPressed()
         && !client.options.backKey.isPressed()
         && !client.options.leftKey.isPressed()
         && !client.options.rightKey.isPressed()) {
         boolean isSlot28 = client.options.jumpKey.isPressed();
         boolean isSlot29 = client.options.sneakKey.isPressed();
         if (isSlot28 == isSlot29 && !Follower.createSetting104().isSprint() && !AutoSpear.isEntity16()) {
            return;
         }
      }

      if ((Boolean)this.fireworks.getValue() && !this.isEntity14() && this.unidentifiedHelper222.hasElapsed((Number)this.delay.getValue())) {
         int slot358 = -1;
         int slot359 = (Boolean)this.swapAlternative.getValue() ? 36 : 9;

         for (int index176 = 0; index176 < slot359; index176++) {
            if (client.player.getInventory().getStack(index176).getItem() instanceof FireworkRocketItem) {
               slot358 = index176;
               break;
            }
         }

         if (slot358 != -1) {
            if (slot358 >= 9) {
               Managers.inventoryTracker.computeSlot6(slot358, Managers.inventoryTracker.getSelectedSlot());
               Managers.serverManager.sendSequencedPacket(ElytraFly::createPacket55);
               Managers.inventoryTracker.computeSlot6(slot358, Managers.inventoryTracker.getSelectedSlot());
            } else {
               int slot360 = Managers.inventoryTracker.getSelectedSlot();
               Managers.inventoryTracker.createEvent22(slot358);
               Managers.serverManager.sendSequencedPacket(ElytraFly::createPacket56);
               Managers.inventoryTracker.createEvent22(slot360);
            }

            this.unidentifiedHelper222.resetStopwatch(29432, 5265492, (byte)40);
         }
      }
   }

   public void getSlot6() {
      label115: {
         if (!client.options.forwardKey.isPressed()
            && !client.options.backKey.isPressed()
            && !client.options.leftKey.isPressed()
            && !client.options.rightKey.isPressed()) {
            boolean otherIsJump = client.options.jumpKey.isPressed();
            boolean nextIsJump = client.options.sneakKey.isPressed();
            if (this.mode.getValue() == ElytraFlyControlVanillaMode.VANILLA) {
               if (otherIsJump && !nextIsJump) {
                  this.y = -89.0F;
               } else if (nextIsJump && !otherIsJump) {
                  this.y = 89.0F;
               } else {
                  boolean targetIsJump;
                  if ((Boolean)this.freeze.getValue() && !Follower.createSetting104().isSprint() && !AutoSpear.isEntity16()) {
                     targetIsJump = true;
                  } else {
                     targetIsJump = false;
                  }

                  this.isSetting59 = targetIsJump;
               }
               break label115;
            }

            if ((!otherIsJump || nextIsJump) && (!nextIsJump || otherIsJump)) {
               return;
            }
         } else {
            boolean otherIsSprint = client.options.jumpKey.isPressed();
            boolean nextIsSprint = client.options.sneakKey.isPressed();
            if (this.mode.getValue() == ElytraFlyControlVanillaMode.VANILLA) {
               if (otherIsSprint && !nextIsSprint) {
                  this.y = -45.0F;
               } else if (nextIsSprint && !otherIsSprint) {
                  this.y = 45.0F;
               } else {
                  this.y = (Float)this.flyPitch.getValue();
               }

               this.z = Sprint.createSetting123().getMovement5(client.player.getYaw());
               break label115;
            }
         }

         boolean targetIsSprint;
         if ((Boolean)this.freeze.getValue() && !Follower.createSetting104().isSprint() && !AutoSpear.isEntity16()) {
            targetIsSprint = true;
         } else {
            targetIsSprint = false;
         }

         this.isSetting59 = targetIsSprint;
         return;
      }

      if (this.isSetting59) {
         if ((Boolean)this.noRotation.getValue()) {
            Managers.movementTracker.computeMouse(new MovementRotation(50, this.z, this.y));
         }
      } else {
         this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
         this.getMovement2(this.z, this.y);
      }
   }

   @EventListener
   public void onRun(RunEvent runEvent) {
      if ((Boolean)this.freeze.getValue() && this.freezeMode.getValue() == ElytraFlyStaticTimerMode.Timer) {
         if (!client.options.forwardKey.isPressed()
            && !client.options.backKey.isPressed()
            && !client.options.leftKey.isPressed()
            && !client.options.rightKey.isPressed()) {
            boolean isEvent217 = client.options.jumpKey.isPressed();
            boolean isEvent218 = client.options.sneakKey.isPressed();
            if (!isEvent217 && !isEvent218 && !Follower.createSetting104().isSprint()) {
               return;
            }
         } else {
            client.options.jumpKey.isPressed();
            client.options.sneakKey.isPressed();
         }

         if (this.isSetting60) {
            Managers.entityManager.computeEvent95(1.0F);
            this.isSetting60 = false;
         }
      }
   }

   @EventListener
   public void onMove(MoveEvent moveEvent) {
      if (this.isSetting60) {
         Managers.entityManager.computeEvent95(1.0F);
         this.isSetting60 = false;
      }

      if (!Bootstrap.isMouse() || !BaritoneUtils.isMovement7()) {
         if (this.isSetting59) {
            this.isSetting59 = false;
            if (this.freezeMode.getValue() == ElytraFlyStaticTimerMode.Timer) {
               Managers.entityManager.computeEvent95(0.1F);
               this.isSetting60 = true;
            }
         }
      }
   }

   @EventListener
   public void onTravelHead(TravelHeadEvent travelHeadEvent) {
      if (client.player != null && client.world != null) {
         if (!Bootstrap.isMouse() || !BaritoneUtils.isMovement7()) {
            if (this.isSetting59) {
               if (this.freezeMode.getValue() == ElytraFlyStaticTimerMode.targetMOVEMENT) {
                  this.isSetting59 = false;
                  if (this.unidentifiedHelper22.hasElapsed(20)) {
                     this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                  } else {
                     travelHeadEvent.cancel();
                  }

                  return;
               }

               if (this.freezeMode.getValue() == ElytraFlyStaticTimerMode.Static) {
                  this.isSetting59 = false;
                  travelHeadEvent.cancel();
                  return;
               }
            }

            if (this.mode.getValue() == ElytraFlyControlVanillaMode.CONTROL) {
            }
         }
      }
   }

   private boolean isEntity14() {
      Iterator entity63 = client.world.getEntities().iterator();

      while (entity63.hasNext()) {
         Entity entity64 = (Entity)entity63.next();
         if (entity64 instanceof FireworkRocketEntity
            && ((FireworkRocketEntityMixin)entity64).hookWasShotByEntity()
            && ((FireworkRocketEntityMixin)entity64).hookGetShooter() == client.player) {
            return true;
         }
      }

      return false;
   }

   public boolean isEntity15() {
      boolean isPacket54;
      if (!this.isModule50 && !client.player.isFallFlying()) {
         isPacket54 = false;
      } else {
         isPacket54 = true;
      }

      return isPacket54;
   }

   public boolean isPacket21() {
      return (Boolean)this.packet.getValue();
   }

   public boolean isPacket22() {
      return (Boolean)this.grimV3.getValue();
   }

   private static Packet createPacket55(int packet225) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet225, client.player.getYaw(), client.player.getPitch());
   }

   private static Packet createPacket56(int packet226) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet226, client.player.getYaw(), client.player.getPitch());
   }

   private Boolean isRotateHoldVisible() {
      return (Boolean)this.rotate.getValue();
   }

   private Boolean isFlyPitchVisible() {
      return (Boolean)this.rotate.getValue();
   }

   private static Boolean isRotateVisible() {
      return true;
   }

   private Boolean isDelayVisible() {
      return (Boolean)this.fireworks.getValue();
   }

   private static Boolean isFireworksVisible() {
      return true;
   }

   private static Boolean isAutoFlyVisible() {
      return true;
   }

   private static Boolean isAutoJumpVisible() {
      return true;
   }

   private Boolean isGrimDelayVisible() {
      boolean prevIsJump;
      if (this.isPacket21() && (Boolean)this.grimV3.getValue()) {
         prevIsJump = true;
      } else {
         prevIsJump = false;
      }

      return prevIsJump;
   }

   private Boolean isGrimV3Visible() {
      return this.isPacket21();
   }

   private Boolean isNoRotationVisible() {
      return (Boolean)this.freeze.getValue();
   }

   private Boolean isFreezeModeVisible() {
      return (Boolean)this.freeze.getValue();
   }

   private static Boolean isFreezeVisible() {
      return true;
   }

   private Boolean isNoMoveVisible() {
      boolean currentIsSpeed;
      if (this.mode.getValue() == ElytraFlyControlVanillaMode.VANILLA) {
         currentIsSpeed = true;
      } else {
         currentIsSpeed = false;
      }

      return currentIsSpeed;
   }

   private Boolean isSpeedVisible() {
      boolean lastIsSpeed;
      if (this.mode.getValue() == ElytraFlyControlVanillaMode.CONTROL) {
         lastIsSpeed = true;
      } else {
         lastIsSpeed = false;
      }

      return lastIsSpeed;
   }
}
