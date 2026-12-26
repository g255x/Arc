package me.g255.arc.client.module.movement;

import java.util.Iterator;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickEvent4;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.UnknownEvent7;
import me.g255.arc.client.event.movement.TravelHeadEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.MovementTracker;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.mixin.FireworkRocketEntityMixin;
import me.g255.arc.client.model.movement.FakeFlyOption;
import me.g255.arc.client.model.movement.FakeFlyTickableForceMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.combat.AutoSpear;
import me.g255.arc.client.module.player.Freecam;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.movement.MovementRotation;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class FakeFly extends ClientModule {
   private static FakeFly fakeFly;
   private final Setting mode = this.registerSetting(new EnumSetting("Mode", "mode.", FakeFlyOption.prevMOVEMENT, FakeFlyOption.values()));
   Setting swapAlternative = this.registerSetting(new BooleanSetting("SwapAlternative", "Uses inventory swap for swapping", false));
   Setting autoBoost = this.registerSetting(new BooleanSetting("AutoBoost", "Auto release firework when you flying", true));
   Setting grimFix = this.registerSetting(new BooleanSetting("GrimFix", "Fix sneak state (useless)", false));
   Setting rocketDelay = this.registerSetting(new NumberSetting("RocketDelay", "Delay for release rocket", 0.0F, 0.5F, 5.0F, this::isRocketDelayVisible));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotates the player when moving", true));
   Setting pitch = this.registerSetting(new NumberSetting("Pitch", "Pitch", -90.0F, 0.0F, 90.0F, this::isPitchVisible));
   Setting freeze = this.registerSetting(new EnumSetting("Freeze", "Freeze when not moving", FakeFlyTickableForceMode.Tickable, FakeFlyTickableForceMode.values()));
   Setting time = this.registerSetting(new NumberSetting("Time", "Time to tick", 0, 1000, 5000));
   Setting autoJump = this.registerSetting(new BooleanSetting("AutoJump", "I dont know.", true));
   Setting highPriority = this.registerSetting(new BooleanSetting("HighPriority", "Rotation priority.", true, this::isHighPriorityVisible));
   private final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   private final StopwatchImpl stopwatchImpl2 = new StopwatchImpl();
   private final StopwatchImpl stopwatchImpl3 = new StopwatchImpl();
   float setting75;
   float setting76;
   boolean isSetting66;
   public static boolean isSetting65;

   public FakeFly() {
      super("FakeFly", "", ModuleCategory.MOVEMENT);
      fakeFly = this;
   }

   public static FakeFly getEvent67() {
      return fakeFly;
   }

   @EventListener
   public void onTickEvent4(TickEvent4 tickEvent4) {
      tickEvent4.cancel();
   }

   @Override
   public String getModuleInfo() {
      return ((FakeFlyOption)this.mode.getValue()).name();
   }

   @Override
   protected void onDisable() {
      if (client.player != null) {
         this.isSetting66 = false;
         this.setting75 = client.player.getYaw();
         this.setting76 = client.player.getPitch();
      }
   }

   @EventListener(priority = -999999)
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         label132: {
            label115: {
               label129: {
                  if (client.options.forwardKey.isPressed() && !client.options.backKey.isPressed()) {
                     if (client.options.backKey.isPressed() && !client.options.forwardKey.isPressed()) {
                     }
                  } else if (!client.options.backKey.isPressed() || client.options.forwardKey.isPressed()) {
                     if (!client.options.leftKey.isPressed() || client.options.rightKey.isPressed()) {
                        if (!client.options.rightKey.isPressed() || client.options.leftKey.isPressed()) {
                           boolean isEvent220 = client.options.jumpKey.isPressed();
                           boolean isPitch = client.options.sneakKey.isPressed();
                           if ((isEvent220 || isPitch || Follower.createSetting104().isSprint() || AutoSpear.isEntity16()) && !Freecam.createSetting110().isEnabled()) {
                              this.isSetting66 = false;
                              float pitch9;
                              if (isEvent220) {
                                 pitch9 = -89.0F;
                              } else if (isPitch) {
                                 pitch9 = 89.0F;
                              } else {
                                 pitch9 = (Float)this.pitch.getValue();
                              }

                              this.setting76 = pitch9;
                              break label132;
                           }

                           this.isSetting66 = true;
                           break label132;
                        }
                        break label115;
                     }
                     break label129;
                  }

                  if (client.options.leftKey.isPressed() && !client.options.rightKey.isPressed()) {
                  }
               }

               if (client.options.rightKey.isPressed() && !client.options.leftKey.isPressed()) {
               }
            }

            boolean currentIsJump = client.options.jumpKey.isPressed();
            boolean lastIsJump = client.options.sneakKey.isPressed();
            if (!currentIsJump && !lastIsJump) {
            }

            if (Freecam.createSetting110().isEnabled()) {
               this.isSetting66 = true;
            } else {
               this.isSetting66 = false;
               float pitch10;
               if (currentIsJump) {
                  pitch10 = -89.0F;
               } else if (lastIsJump) {
                  pitch10 = 89.0F;
               } else {
                  pitch10 = (Float)this.pitch.getValue();
               }

               this.setting76 = pitch10;
               if (currentIsJump || lastIsJump) {
                  if (currentIsJump) {
                     pitch10 = -45.0F;
                  } else {
                     pitch10 = 45.0F;
                  }

                  this.setting76 = pitch10;
               }
            }

            this.setting75 = Sprint.createSetting123().getMovement5(client.player.getYaw());
         }

         if ((Boolean)this.rotate.getValue() && !Follower.createSetting104().isSprint() && !AutoSpear.isEntity16()) {
            if (this.isSetting66) {
               Managers.movementTracker.computeMouse(new MovementRotation(50, this.setting75, this.setting76));
            } else {
               Managers.movementTracker.computeMouse(new MovementRotation((Boolean)this.highPriority.getValue() ? 99999 : 200, this.setting75, this.setting76));
            }
         }
      }
   }

   @EventListener(priority = -100)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if ((Boolean)this.autoJump.getValue() && client.player.isOnGround() && tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         client.player.input.jumping = true;
      }
   }

   @EventListener
   public void onTravelHead(TravelHeadEvent travelHeadEvent) {
      if (!this.isSetting66
         || Follower.createSetting104().isSprint()
         || AutoSpear.isEntity16()
         || this.freeze.getValue() != FakeFlyTickableForceMode.Force
            && (this.freeze.getValue() != FakeFlyTickableForceMode.Tickable || this.stopwatchImpl3.hasElapsed((Number)this.time.getValue()))) {
         this.stopwatchImpl3.resetStopwatch(29432, 5265492, (byte)40);
      } else {
         travelHeadEvent.cancel();
      }
   }

   @EventListener
   public void computeEvent93(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (client.player != null && client.world != null) {
         EquipmentSlot equipmentSlot = EquipmentSlot.CHEST;
         ItemStack event1132 = client.player.getEquippedStack(equipmentSlot);
         Item event1133 = Items.ELYTRA;
         if (!event1132.isOf(event1133)) {
            int event1134 = 0;

            do {
               PlayerInventory playerInventory = client.player.getInventory();
               int event1135 = event1134;
               if (playerInventory.getStack(event1135).getItem() instanceof ElytraItem) {
                  int slot364 = event1134;
                  if (slot364 != -1
                     && (
                        !client.player.isFallFlying()
                           || this.stopwatchImpl.hasElapsed(250)
                              && (Boolean)this.autoBoost.getValue()
                              && !this.isEvent34()
                              && this.stopwatchImpl2.hasElapsed((Float)this.rocketDelay.getValue() * 1000.0F)
                     )
                     && !client.player.isOnGround()
                     && !client.player.isTouchingWater()
                     && !this.isSetting66) {
                     this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                     if (slot364 >= 9) {
                        ClientPlayerEntity widget291 = client.player;
                        SlotActionType slotActionType = SlotActionType.SWAP;
                        int widget292 = slot364;
                        int widget293 = client.player.currentScreenHandler.syncId;
                        client.interactionManager.clickSlot(widget293, widget292, 8, slotActionType, (PlayerEntity)widget291);
                        ClientPlayerEntity widget294 = client.player;
                        SlotActionType slotActionType2 = SlotActionType.SWAP;
                        int packet243 = client.player.currentScreenHandler.syncId;
                        client.interactionManager.clickSlot(packet243, 6, 8, slotActionType2, (PlayerEntity)widget294);
                     } else {
                        ClientPlayerEntity packet244 = client.player;
                        SlotActionType slotActionType3 = SlotActionType.SWAP;
                        int packet245 = slot364;
                        int packet246 = client.player.currentScreenHandler.syncId;
                        client.interactionManager.clickSlot(packet246, 6, packet245, slotActionType3, (PlayerEntity)packet244);
                     }

                     ServerManager serverManager2 = Managers.serverManager;
                     ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING);
                     serverManager2.sendPacket('\uf560', clientCommandC2SPacket);
                     if ((Boolean)this.grimFix.getValue() && !client.player.isSneaking()) {
                        ServerManager serverManager3 = Managers.serverManager;
                        clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.PRESS_SHIFT_KEY);
                        serverManager3.sendPacket('\uf560', clientCommandC2SPacket);
                        ServerManager serverManager4 = Managers.serverManager;
                        clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.RELEASE_SHIFT_KEY);
                        serverManager4.sendPacket('\uf560', clientCommandC2SPacket);
                     }

                     client.player.startFallFlying();
                     this.createPacket67();
                     if (slot364 >= 9) {
                        ClientPlayerEntity packet247 = client.player;
                        SlotActionType slotActionType4 = SlotActionType.SWAP;
                        int packet248 = client.player.currentScreenHandler.syncId;
                        client.interactionManager.clickSlot(packet248, 6, 8, slotActionType4, (PlayerEntity)packet247);
                        ClientPlayerEntity packet249 = client.player;
                        SlotActionType slotActionType5 = SlotActionType.SWAP;
                        int widget295 = slot364;
                        int widget296 = client.player.currentScreenHandler.syncId;
                        client.interactionManager.clickSlot(widget296, widget295, 8, slotActionType5, (PlayerEntity)packet249);
                     } else {
                        ClientPlayerEntity packet250 = client.player;
                        SlotActionType slotActionType6 = SlotActionType.SWAP;
                        int packet251 = slot364;
                        int packet252 = client.player.currentScreenHandler.syncId;
                        client.interactionManager.clickSlot(packet252, 6, packet251, slotActionType6, (PlayerEntity)packet250);
                     }
                  }
                  break;
               }
            } while (++event1134 < 36);
         } else if (!client.player.isFallFlying() && !client.player.isOnGround() && !client.player.isTouchingWater()) {
            ClientCommandC2SPacket clientCommandC2SPacket2 = new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING);
            client.getNetworkHandler().sendPacket((Packet)clientCommandC2SPacket2);
            client.player.startFallFlying();
            this.createPacket67();
         } else if (client.player.isFallFlying()) {
            this.createPacket67();
         }
      }
   }

   private void createPacket67() {
      if ((Boolean)this.autoBoost.getValue() && !this.isSetting66 && !this.isEvent34() && this.stopwatchImpl2.hasElapsed((Float)this.rocketDelay.getValue() * 1000.0F)) {
         int slot365 = 0;
         if ((Boolean)this.swapAlternative.getValue()) {
            if (client.player.getInventory().getStack(0).getItem() instanceof FireworkRocketItem) {
               slot365 = Managers.inventoryTracker.getSelectedSlot();
               Managers.inventoryTracker.createEvent22(0);
               Managers.serverManager.sendSequencedPacket(FakeFly::createPacket66);
               Managers.inventoryTracker.createEvent22(slot365);
               this.stopwatchImpl2.resetStopwatch(29432, 5265492, (byte)40);
               return;
            }

            slot365++;
            byte slot366;
            if ((Boolean)this.swapAlternative.getValue()) {
               slot366 = 36;
            } else {
               slot366 = 9;
            }

            if (slot365 >= slot366) {
               return;
            }
         }

         byte slot367;
         do {
            PlayerInventory slot368 = client.player.getInventory();
            int slot369 = slot365;
            if (slot368.getStack(slot369).getItem() instanceof FireworkRocketItem) {
               int slot370 = slot365;
               if (slot370 != -1) {
                  slot365 = Managers.inventoryTracker.getSelectedSlot();
                  if (slot370 < 9) {
                     Managers.inventoryTracker.createEvent22(slot370);
                     Managers.serverManager.sendSequencedPacket(FakeFly::createPacket66);
                     Managers.inventoryTracker.createEvent22(slot365);
                  } else {
                     Managers.inventoryTracker.computeSlot6(slot370, slot365);
                     Managers.serverManager.sendSequencedPacket(FakeFly::createPacket65);
                     Managers.inventoryTracker.computeSlot6(slot370, slot365);
                  }

                  this.stopwatchImpl2.resetStopwatch(29432, 5265492, (byte)40);
               }

               return;
            }

            slot365++;
            if ((Boolean)this.swapAlternative.getValue()) {
               slot367 = 36;
            } else {
               slot367 = 9;
            }
         } while (slot365 < slot367);
      }
   }

   @EventListener
   public void computeEvent94(UnknownEvent7 unknownEvent7) {
      if (client.player != null && !client.player.isOnGround()) {
         unknownEvent7.cancel();
      }
   }

   private boolean isEvent34() {
      Iterator event1136 = client.world.getEntities().iterator();

      while (event1136.hasNext()) {
         Entity event1137 = (Entity)event1136.next();
         if (event1137 instanceof FireworkRocketEntity
            && ((FireworkRocketEntityMixin)event1137).hookWasShotByEntity()
            && ((FireworkRocketEntityMixin)event1137).hookGetShooter() == client.player) {
            return true;
         }
      }

      return false;
   }

   private static Packet createPacket65(int packet253) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet253, client.player.getYaw(), client.player.getPitch());
   }

   private static Packet createPacket66(int packet254) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet254, client.player.getYaw(), client.player.getPitch());
   }

   private Boolean isHighPriorityVisible() {
      return (Boolean)this.rotate.getValue();
   }

   private Boolean isPitchVisible() {
      return (Boolean)this.rotate.getValue();
   }

   private Boolean isRocketDelayVisible() {
      return (Boolean)this.autoBoost.getValue();
   }
}
