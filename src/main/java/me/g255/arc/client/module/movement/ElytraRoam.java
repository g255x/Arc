package me.g255.arc.client.module.movement;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickEvent4;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.UnknownEvent7;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.ElytraRoamBouncePitch40Mode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.movement.MovementState;
import me.g255.arc.client.utils.movement.MovementRotation;
import me.g255.arc.client.utils.movement.BaritoneUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ElytraRoam extends ClientModule {
   private static ElytraRoam elytraRoam;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode.", ElytraRoamBouncePitch40Mode.Bounce, ElytraRoamBouncePitch40Mode.values()));
   Setting packetArmor = this.registerSetting(new BooleanSetting("PacketArmor", "Allow you glide with armor", false));
   Setting pitch = this.registerSetting(new NumberSetting("Pitch", "Pitch", -90.0F, 90.0F, 90.0F, this::isPitchVisible));
   Setting autoForward = this.registerSetting(new BooleanSetting("AutoForward", "Press W", true, this::isAutoForwardVisible));
   Setting lagBoost = this.registerSetting(new BooleanSetting("LagBoost", "Exploit", false, this::isLagBoostVisible));
   Setting maxSpeed = this.registerSetting(new NumberSetting("MaxSpeed", "Max glide speed", 50.0F, 150.0F, 170.0F, this::isMaxSpeedVisible));
   Setting minSpeed = this.registerSetting(new NumberSetting("MinSpeed", "Min glide speed", 10.0F, 25.0F, 70.0F, this::isMinSpeedVisible));
   Setting height = this.registerSetting(new NumberSetting("Height", "The altitude you are at", -50.0F, 300.0F, 500.0F, this::isHeightVisible));
   Setting obstaclePasser = new BooleanSetting("ObstaclePasser", "Passes obstacles and resets fly using Baritone", false);
   private boolean isSetting62;
   private boolean isSetting63;
   private int setting73;
   private boolean isSetting64;
   private float setting74;
   private Vec3d vec;
   public static boolean isSetting61;

   public ElytraRoam() {
      super("ElytraRoam", "", ModuleCategory.MOVEMENT);
      elytraRoam = this;
      if (Bootstrap.isMouse()) {
         this.registerSetting(this.obstaclePasser);
      }
   }

   public static ElytraRoam getSetting20() {
      return elytraRoam;
   }

   @Override
   public void enable() {
      if ((Boolean)this.obstaclePasser.getValue() && Bootstrap.isMouse()) {
         BaritoneUtils.setSetting9();
      }
   }

   @Override
   protected void onDisable() {
      if (client.player != null) {
         this.isSetting63 = client.player.isOnGround();
      } else {
         this.isSetting63 = true;
      }
   }

   @EventListener
   public void onTickEvent4(TickEvent4 tickEvent4) {
      if ((Boolean)this.packetArmor.getValue()) {
         tickEvent4.cancel();
      }
   }

   @Override
   public String getModuleInfo() {
      return ((ElytraRoamBouncePitch40Mode)this.mode.getValue()).name();
   }

   @EventListener(priority = -100)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Bounce) {
         client.player.input.jumping = false;
         if ((Boolean)this.autoForward.getValue() && !this.isSetting63) {
            client.player.input.movementForward = 1.0F;
            client.player.input.movementSideways = 0.0F;
         }
      }
   }

   @EventListener
   public void computeEvent47(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (client.player != null && client.world != null && (!Bootstrap.isMouse() || !BaritoneUtils.isMovement7())) {
         if (Bootstrap.isMouse() && (Boolean)this.obstaclePasser.getValue()) {
            if (!BaritoneUtils.isSetting43()) {
               ChatUtils.sendMessageWithId(Formatting.RED + "Please enable FreeLook in Baritone to use ObstaclePasser!", 5005);
               return;
            }

            if (client.player.horizontalCollision) {
               this.isSetting63 = client.player.isOnGround();
               Vec3d event1114 = client.player.getPos();
               Vec3d chat75 = RotationUtils.createVector30(0.0F, client.player.getYaw());
               int chat76 = 3;

               BlockPos pos;
               label136: {
                  do {
                     double yaw69 = chat75.x * chat76;
                     double yaw70 = chat75.z * chat76;
                     double yaw71 = yaw69;
                     BlockPos yaw72 = BlockPos.ofFloored((Position)event1114.add(yaw71, 0.0, yaw70));
                     if (client.world.getBlockState(yaw72).isAir()) {
                        ClientWorld world2 = client.world;
                        BlockPos position283 = yaw72.up();
                        if (world2.getBlockState(position283).isAir()) {
                           pos = yaw72;
                           if (yaw72 != null) {
                              break label136;
                           }
                           break;
                        }
                     }
                  } while (++chat76 < 64);

                  double movement71 = chat75.x * 200.0;
                  double movement72 = chat75.z * 200.0;
                  double movement73 = movement71;
                  pos = BlockPos.ofFloored((Position)event1114.add(movement73, 0.0, movement72));
               }

               BaritoneUtils.setSetting10(pos.getX(), pos.getY(), pos.getZ());
               return;
            }
         }

         Managers.movementTracker.isModule11 = true;
         int speed4;
         if ((speed4 = ((ElytraRoamBouncePitch40Mode)this.mode.getValue()).ordinal()) != 0) {
            if (speed4 == 1 && this.vec != null) {
               double speed5 = Math.hypot(client.player.getX() - this.vec.getX(), client.player.getZ() - this.vec.getZ()) * 72.0;
               if (!(client.player.getY() < ((Float)this.height.getValue()).floatValue())) {
                  this.isSetting64 = true;
               } else if (!(speed5 < ((Float)this.minSpeed.getValue()).floatValue())) {
                  if (speed5 > ((Float)this.maxSpeed.getValue()).floatValue()) {
                     this.isSetting64 = false;
                  }
               } else {
                  this.isSetting64 = true;
               }

               if (!this.isSetting64) {
                  this.setting74 -= 3.0F;
               } else {
                  this.setting74 += 3.0F;
               }

               this.setting74 = MathHelper.clamp(this.setting74, -40.0F, 40.0F);
               if (!Follower.createSetting104().isSprint() && client.player.isFallFlying()) {
                  Managers.movementTracker.computeMouse(new MovementRotation(114514, client.player.getYaw(),this.setting74));
               }

               if (!client.player.isTouchingWater() && !client.player.isOnGround()) {
                  EquipmentSlot equipmentSlot = EquipmentSlot.CHEST;
                  ItemStack packet227 = client.player.getEquippedStack(equipmentSlot);
                  Item packet228 = Items.ELYTRA;
                  if (!packet227.isOf(packet228)) {
                     if ((Boolean)this.packetArmor.getValue()) {
                        int packet229 = this.computeSlot17();
                        if (packet229 != -1) {
                           if (!Follower.createSetting104().isSprint()) {
                              Managers.movementTracker.computeMouse(new MovementRotation(114514, client.player.getYaw(),this.setting74));
                           }

                           this.computeWidget8(packet229);
                        }
                     }
                  } else if (!client.player.isFallFlying()) {
                     if (!Follower.createSetting104().isSprint()) {
                        Managers.movementTracker.computeMouse(new MovementRotation(114514, client.player.getYaw(),this.setting74));
                     }

                     ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING);
                     client.getNetworkHandler().sendPacket((Packet)clientCommandC2SPacket);
                     client.player.startFallFlying();
                  }
               }
            }
         } else {
            if (!Follower.createSetting104().isSprint()) {
               Managers.movementTracker.computeMouse(new MovementRotation(114514, client.player.getYaw(),(Float)this.pitch.getValue()));
            }

            if (!client.player.isOnGround()) {
               this.setting73++;
            } else {
               this.setting73 = 0;
            }

            if (this.isSetting63) {
               if (client.player.isOnGround()) {
                  client.player.jump();
                  return;
               }

               this.isSetting63 = false;
            }

            if (this.isSetting62) {
               ClientCommandC2SPacket clientCommandC2SPacket2 = new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING);
               client.getNetworkHandler().sendPacket((Packet)clientCommandC2SPacket2);
               this.isSetting62 = false;
            }

            if (client.player.getHungerManager().getFoodLevel() > 6.0F) {
               client.player.setSprinting(true);
            }

            if (!client.player.isTouchingWater()) {
               EquipmentSlot equipmentSlot2 = EquipmentSlot.CHEST;
               ItemStack stack = client.player.getEquippedStack(equipmentSlot2);
               Item packet230 = Items.ELYTRA;
               if (!stack.isOf(packet230)) {
                  if ((Boolean)this.packetArmor.getValue()) {
                     int packet231 = this.computeSlot17();
                     if (packet231 != -1) {
                        if (client.player.isOnGround()) {
                           client.player.jump();
                        }

                        this.computeWidget8(packet231);
                     }
                  }
               } else {
                  if (client.player.isOnGround()) {
                     client.player.jump();
                  }

                  if (!client.player.isFallFlying()) {
                     if (client.player.isOnGround()) {
                        this.isSetting62 = true;
                     } else {
                        ClientCommandC2SPacket clientCommandC2SPacket3 = new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING);
                        client.getNetworkHandler().sendPacket((Packet)clientCommandC2SPacket3);
                     }

                     client.player.startFallFlying();
                  }
               }
            }
         }
      }
   }

   private int computeSlot17() {
      int slot361 = 0;

      do {
         PlayerInventory slot362 = client.player.getInventory();
         int slot363 = slot361;
         if (slot362.getStack(slot363).getItem() instanceof ElytraItem) {
            return slot361;
         }
      } while (++slot361 < 36);

      return -1;
   }

   private void computeWidget8(int widget288) {
      if (!client.player.isFallFlying()) {
         if (widget288 >= 9) {
            ClientPlayerEntity widget289 = client.player;
            SlotActionType slotActionType = SlotActionType.SWAP;
            int widget290 = client.player.currentScreenHandler.syncId;
            client.interactionManager.clickSlot(widget290, widget288, 8, slotActionType, (PlayerEntity)widget289);
            ClientPlayerEntity packet232 = client.player;
            SlotActionType slotActionType2 = SlotActionType.SWAP;
            int packet233 = client.player.currentScreenHandler.syncId;
            client.interactionManager.clickSlot(packet233, 6, 8, slotActionType2, (PlayerEntity)packet232);
         } else {
            ClientPlayerEntity packet234 = client.player;
            SlotActionType slotActionType3 = SlotActionType.SWAP;
            int packet235 = client.player.currentScreenHandler.syncId;
            client.interactionManager.clickSlot(packet235, 6, widget288, slotActionType3, (PlayerEntity)packet234);
         }

         ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING);
         client.getNetworkHandler().sendPacket((Packet)clientCommandC2SPacket);
         client.player.startFallFlying();
         if (widget288 >= 9) {
            ClientPlayerEntity packet236 = client.player;
            SlotActionType slotActionType4 = SlotActionType.SWAP;
            int packet237 = client.player.currentScreenHandler.syncId;
            client.interactionManager.clickSlot(packet237, 6, 8, slotActionType4, (PlayerEntity)packet236);
            ClientPlayerEntity packet238 = client.player;
            SlotActionType slotActionType5 = SlotActionType.SWAP;
            int event1115 = client.player.currentScreenHandler.syncId;
            client.interactionManager.clickSlot(event1115, widget288, 8, slotActionType5, (PlayerEntity)packet238);
         } else {
            ClientPlayerEntity event1116 = client.player;
            SlotActionType slotActionType6 = SlotActionType.SWAP;
            int event1117 = client.player.currentScreenHandler.syncId;
            client.interactionManager.clickSlot(event1117, 6, widget288, slotActionType6, (PlayerEntity)event1116);
         }
      }
   }

   @EventListener(priority = -1)
   public void createEvent32(MovementState unidentifiedHelper20) {
      this.vec = new Vec3d(client.player.lastX, client.player.lastBaseY, client.player.lastZ);
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Bounce && !this.isSetting63 && (Boolean)this.lagBoost.getValue() && this.setting73 > 1 && !client.player.isTouchingWater()) {
         double event1118 = client.player.getY() - client.player.prevY;
         if ((!(event1118 > 0.3) || !(event1118 < 0.5)) && (!(event1118 >= 0.0) || !(event1118 < 0.1))) {
            unidentifiedHelper20.getValue67();
            unidentifiedHelper20.getValue58(unidentifiedHelper20.getAmount27() + 2.5 * (client.player.age % 3 + 1));
         }
      }
   }

   @EventListener
   public void computeEvent48(UnknownEvent7 unknownEvent7) {
      if ((Boolean)this.packetArmor.getValue()) {
         unknownEvent7.cancel();
      }
   }

   private Boolean isHeightVisible() {
      boolean isEvent219;
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Pitch40) {
         isEvent219 = true;
      } else {
         isEvent219 = false;
      }

      return isEvent219;
   }

   private Boolean isMinSpeedVisible() {
      boolean firstIsSpeed;
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Pitch40) {
         firstIsSpeed = true;
      } else {
         firstIsSpeed = false;
      }

      return firstIsSpeed;
   }

   private Boolean isMaxSpeedVisible() {
      boolean tempIsSpeed;
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Pitch40) {
         tempIsSpeed = true;
      } else {
         tempIsSpeed = false;
      }

      return tempIsSpeed;
   }

   private Boolean isLagBoostVisible() {
      boolean isFlag131;
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Bounce) {
         isFlag131 = true;
      } else {
         isFlag131 = false;
      }

      return isFlag131;
   }

   private Boolean isAutoForwardVisible() {
      boolean isFlag132;
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Bounce) {
         isFlag132 = true;
      } else {
         isFlag132 = false;
      }

      return isFlag132;
   }

   private Boolean isPitchVisible() {
      boolean isFlag133;
      if (this.mode.getValue() == ElytraRoamBouncePitch40Mode.Bounce) {
         isFlag133 = true;
      } else {
         isFlag133 = false;
      }

      return isFlag133;
   }
}
