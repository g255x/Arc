package me.g255.arc.client.module.movement;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.shape.VoxelShape;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.network.SendMovementPacketsTailEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.LongJumpNormalGlideMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.PacketFly;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class LongJump extends ClientModule {
   private static LongJump INSTANCE;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "The mode for long jump", LongJumpNormalGlideMode.NORMAL, LongJumpNormalGlideMode.values()));
   Setting boost = this.registerSetting(new NumberSetting("Boost", "The jump boost speed", 0.1F, 4.5F, 10.0F, this::isBoostVisible));
   Setting autoDisable = this.registerSetting(new BooleanSetting("AutoDisable", "Automatically disables when rubberband is detected", true));
   private int module78;
   private double module79;
   private double module80;
   private int module81;
   private int module82;

   public LongJump() {
      super("LongJump", "Allows the player to jump farther", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static LongJump getJump2() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return DirectionUtils.getWorld2((Enum)this.mode.getValue());
   }

   @Override
   public void onDisable() {
      this.module82 = 0;
   }

   @Override
   public void enable() {
      this.module78 = 0;
      this.module79 = 0.0;
   }

   @EventListener
   public void onMove(MoveEvent moveEvent) {
      if (this.mode.getValue() == LongJumpNormalGlideMode.NORMAL) {
         if (client.player == null || client.world == null || Flight.getMovement().isEnabled() || PacketFly.getPacket4().isEnabled() || !MovementUtils.isSlot17()) {
            return;
         }

         double event1150 = 1.0;
         double event1151 = 1.0;
         RegistryEntry registryEntry = StatusEffects.SPEED;
         if (client.player.hasStatusEffect(registryEntry)) {
            RegistryEntry registryEntry2 = StatusEffects.SPEED;
            double packet267 = client.player.getStatusEffect(registryEntry2).getAmplifier();
            event1150 = 1.0 + 0.2 * (packet267 + 1.0);
         }

         RegistryEntry registryEntry3 = StatusEffects.SLOWNESS;
         if (client.player.hasStatusEffect(registryEntry3)) {
            RegistryEntry registryEntry4 = StatusEffects.SLOWNESS;
            double event1152 = client.player.getStatusEffect(registryEntry4).getAmplifier();
            event1151 = 1.0 + 0.2 * (event1152 + 1.0);
         }

         double event1153 = 0.2873F * event1150 / event1151;
         if (this.module78 == 0) {
            this.module78 = 1;
            this.module80 = ((Float)this.boost.getValue()).floatValue() * event1153 - 0.01;
         } else if (this.module78 == 1) {
            this.module78 = 2;
            Managers.playerStateManager.setEvent22(0.42);
            moveEvent.getValue98(0.42);
            this.module80 *= 2.149;
         } else if (this.module78 == 2) {
            this.module78 = 3;
            double event1154 = 0.66 * (this.module79 - event1153);
            this.module80 = this.module79 - event1154;
         } else {
            ClientWorld event1155 = client.world;
            ClientPlayerEntity event1156 = client.player;
            Box event1157 = client.player.getBoundingBox();
            ClientPlayerEntity event1158 = client.player;
            Box box = event1157;
            ClientPlayerEntity velocity35 = event1156;
            ClientWorld world2 = event1155;
            double event1159 = event1158.getVelocity().getY();
            event1155 = world2;
            Box event1160 = box.offset(0.0, event1159, 0.0);
            if (!event1155.isSpaceEmpty((Entity)velocity35, event1160) || client.player.verticalCollision) {
               this.module78 = 0;
            }

            this.module80 = this.module79 - this.module79 / 159.0;
         }

         this.module80 = Math.max(this.module80, event1153);
         moveEvent.cancel();
         Vec2f vec2f = Speed.getSpeed3().computeEvent82((float)this.module80);
         moveEvent.createVector42(vec2f.x);
         moveEvent.getValue99(vec2f.y);
      }
   }

   @EventListener
   public void onSendMovementPacketsTail(SendMovementPacketsTailEvent sendMovementPacketsTailEvent) {
      if (sendMovementPacketsTailEvent.getEventPhase() != EventPhase.EVENT) {
         return;
      }

      if (this.mode.getValue() != LongJumpNormalGlideMode.GLIDE) {
         return;
      }

      if (Flight.getMovement().isEnabled() || client.player.isFallFlying() || client.player.isHoldingOntoLadder() || client.player.isTouchingWater()) {
         return;
      }

      if (client.player.isOnGround()) {
         this.module79 = 0.0;
      }

      float speed8 = client.player.getYaw();
      speed8 += client.player.forwardSpeed < 0.0F ? 180 : 0;
      float speed9 = 0.0F;
      if (client.player.sidewaysSpeed > 0.0F) {
         float speed10;
         if (client.player.forwardSpeed < 0.0F) {
            speed10 = -0.5F;
         } else if (client.player.forwardSpeed > 0.0F) {
            speed10 = 0.5F;
         } else {
            speed10 = 1.0F;
         }

         speed9 = -90.0F * speed10;
      }

      speed8 += speed9;
      float speed11 = 0.0F;
      if (client.player.sidewaysSpeed < 0.0F) {
         float speed12;
         if (client.player.forwardSpeed < 0.0F) {
            speed12 = -0.5F;
         } else if (client.player.forwardSpeed > 0.0F) {
            speed12 = 0.5F;
         } else {
            speed12 = 1.0F;
         }

         speed11 = -90.0F * speed12;
      }

      float packet268 = speed8 - speed11;
      float packet269 = (float)Math.cos((packet268 + 90.0F) * Math.PI / 180.0);
      float packet270 = (float)Math.sin((packet268 + 90.0F) * Math.PI / 180.0);
      if (!client.player.verticalCollision) {
         this.module81++;
         if (client.player.input.sneaking) {
            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(0.0, 2.147483647E9, 0.0, false));
         }

         this.module82 = 0;
         if (!client.player.verticalCollision) {
            if (client.player.getVelocity().y == -0.07190068807140403) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.35F);
            }

            if (client.player.getVelocity().y == -0.10306193759436909) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.55F);
            }

            if (client.player.getVelocity().y == -0.13395038817442878) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.67F);
            }

            if (client.player.getVelocity().y == -0.16635183030382) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.69F);
            }

            if (client.player.getVelocity().y == -0.19088711097794803) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.71F);
            }

            if (client.player.getVelocity().y == -0.21121925191528862) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.2F);
            }

            if (client.player.getVelocity().y == -0.11979897632390576) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.93F);
            }

            if (client.player.getVelocity().y == -0.18758479151225355) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.72F);
            }

            if (client.player.getVelocity().y == -0.21075983825251726) {
               Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.76F);
            }

            if (this.computeEvent97(client.player, 70.0) < 0.5) {
               if (client.player.getVelocity().y == -0.23537393014173347) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.03F);
               }

               if (client.player.getVelocity().y == -0.08531999505205401) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * -0.5);
               }

               if (client.player.getVelocity().y == -0.03659320313669756) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * -0.1F);
               }

               if (client.player.getVelocity().y == -0.07481386749524899) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * -0.07F);
               }

               if (client.player.getVelocity().y == -0.0732677700939672) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * -0.05F);
               }

               if (client.player.getVelocity().y == -0.07480988066790395) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * -0.04F);
               }

               if (client.player.getVelocity().y == -0.0784000015258789) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.1F);
               }

               if (client.player.getVelocity().y == -0.08608320193943977) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.1F);
               }

               if (client.player.getVelocity().y == -0.08683615560584318) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.05F);
               }

               if (client.player.getVelocity().y == -0.08265497329678266) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.05F);
               }

               if (client.player.getVelocity().y == -0.08245009535659828) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.05F);
               }

               if (client.player.getVelocity().y == -0.08244005633718426) {
                  Managers.playerStateManager.setEvent22(-0.08243956442521608);
               }

               if (client.player.getVelocity().y == -0.08243956442521608) {
                  Managers.playerStateManager.setEvent22(-0.08244005590677261);
               }

               if (client.player.getVelocity().y > -0.1 && client.player.getVelocity().y < -0.08 && !client.player.isOnGround() && client.player.input.pressingForward) {
                  Managers.playerStateManager.setEvent22(-1.0E-4F);
               }
            } else {
               if (client.player.getVelocity().y < -0.2 && client.player.getVelocity().y > -0.24) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.7);
               }

               if (client.player.getVelocity().y < -0.25 && client.player.getVelocity().y > -0.32) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.8);
               }

               if (client.player.getVelocity().y < -0.35 && client.player.getVelocity().y > -0.8) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.98);
               }

               if (client.player.getVelocity().y < -0.8 && client.player.getVelocity().y > -1.6) {
                  Managers.playerStateManager.setEvent22(client.player.getVelocity().y * 0.99);
               }
            }
         }

         Managers.entityManager.computeEvent95(0.85F);
         double[] velocity36 = new double[]{
            0.420606, 0.417924, 0.415258, 0.412609, 0.409977, 0.407361, 0.404761, 0.402178, 0.399611, 0.39706,
            0.394525, 0.392, 0.3894, 0.38644, 0.383655, 0.381105, 0.37867, 0.37625, 0.37384, 0.37145,
            0.369, 0.3666, 0.3642, 0.3618, 0.35945, 0.357, 0.354, 0.351, 0.348, 0.345,
            0.342, 0.339, 0.336, 0.333, 0.33, 0.327, 0.324, 0.321, 0.318, 0.315,
            0.312, 0.309, 0.307, 0.305, 0.303, 0.3, 0.297, 0.295, 0.293, 0.291,
            0.289, 0.287, 0.285, 0.283, 0.281, 0.279, 0.277, 0.275, 0.273, 0.271,
            0.269, 0.267, 0.265, 0.263, 0.261, 0.259, 0.257, 0.255, 0.253, 0.251,
            0.249, 0.247, 0.245, 0.243, 0.241, 0.239, 0.237
         };
         if (client.player.input.pressingForward) {
            try {
               Managers.playerStateManager.setEvent23(packet269 * velocity36[this.module81 - 1] * 3.0, packet270 * velocity36[this.module81 - 1] * 3.0);
            } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
            }
         } else {
            Managers.playerStateManager.setEvent23(0.0, 0.0);
         }
      } else {
         Managers.entityManager.computeEvent95(1.0F);
         this.module81 = 0;
         this.module82++;
         Managers.playerStateManager.setEvent23(client.player.getVelocity().x / 13.0, client.player.getVelocity().z / 13.0);
         if (this.module82 == 1) {
            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(client.player.getX(), client.player.getY(), client.player.getZ(), client.player.isOnGround()));
            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(client.player.getX() + 0.0624, client.player.getY(), client.player.getZ(), client.player.isOnGround()));
            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(client.player.getX(), client.player.getY() + 0.419, client.player.getZ(), client.player.isOnGround()));
            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(client.player.getX() + 0.0624, client.player.getY(), client.player.getZ(), client.player.isOnGround()));
            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(client.player.getX(), client.player.getY() + 0.419, client.player.getZ(), client.player.isOnGround()));
         }

         if (this.module82 > 2) {
            this.module82 = 0;
            Managers.playerStateManager.setEvent23(packet269 * 0.3, packet270 * 0.3);
            Managers.playerStateManager.setEvent22(0.424F);
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null && !(client.currentScreen instanceof DownloadingTerrainScreen)) {
         if (channelRead0Event.getPacket() instanceof PlayerPositionLookS2CPacket && (Boolean)this.autoDisable.getValue()) {
            this.disable();
         }
      }
   }

   private double computeEvent97(PlayerEntity event1161, double event1162) {
      ClientWorld event1163 = client.world;
      Box box = event1161.getBoundingBox().expand(0.0, -70.0, 0.0);
      ArrayList arrayList = Lists.newArrayList(event1163.getCollisions((Entity)event1161, box));
      if (arrayList.isEmpty()) {
         return 0.0;
      }

      event1162 = 0.0;
      Iterator box32 = arrayList.iterator();

      while (box32.hasNext()) {
         Box tempJump = ((VoxelShape)box32.next()).getBoundingBox();
         if (!(tempJump.maxY <= event1162)) {
            event1162 = tempJump.maxY;
         }
      }

      return event1161.getY() - event1162;
   }

   private Boolean isBoostVisible() {
      boolean firstIsJump;
      if (this.mode.getValue() == LongJumpNormalGlideMode.NORMAL) {
         firstIsJump = true;
      } else {
         firstIsJump = false;
      }

      return firstIsJump;
   }
}
