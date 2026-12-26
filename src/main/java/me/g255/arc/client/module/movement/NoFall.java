package me.g255.arc.client.module.movement;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.mixin.PlayerMoveC2SPacketMixin;
import me.g255.arc.client.model.movement.NoFallAntiLimitMode;
import me.g255.arc.client.model.movement.KeyBindingResetAccess;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.PacketFly;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementState;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoFall extends ClientModule {
   Setting mode = this.registerSetting(new EnumSetting("Mode", "The mode to prevent fall damage", NoFallAntiLimitMode.prevPACKET, NoFallAntiLimitMode.values()));
   Setting fallDistance = this.registerSetting(new NumberSetting("FallDistance", "Min fall distance for triggering", 0, 3, 20));
   Setting groundSpoof = this.registerSetting(new BooleanSetting("GroundSpoof", "More secure, but more lag", false, this::isGroundSpoofVisible));
   Setting timeout = this.registerSetting(new NumberSetting("Timeout", "Anti fall failed time (tick)", 0, 30, 60, this::isTimeoutVisible));
   private double module83;
   private int module84;
   private double module85 = 0.0;
   private boolean isModule54 = false;
   private boolean isModule55 = false;
   private boolean isModule56;
   private int setting78;

   public NoFall() {
      super("NoFall", "Prevents all fall damage", ModuleCategory.MOVEMENT);
   }

   @Override
   public String getModuleInfo() {
      return DirectionUtils.getWorld2((Enum)this.mode.getValue());
   }

   @Override
   public void enable() {
      this.isModule56 = false;
      this.setting78 = 0;
   }

   @EventListener(priority = -1)
   public void getEvent50(MovementState unidentifiedHelper20) {
      if (this.mode.getValue() == NoFallAntiLimitMode.GRIM_JUMP) {
         if (!client.player.isTouchingWater()) {
            if (!unidentifiedHelper20.isFlag35()) {
               this.setting78 = !(client.player.fallDistance > ((Integer)this.fallDistance.getValue()).intValue()) ? 0 : ++this.setting78;
            }

            if (unidentifiedHelper20.isFlag35() && this.setting78 > 0 && !this.isModule56) {
               unidentifiedHelper20.getValue58(unidentifiedHelper20.getAmount27() + 10.0);
               unidentifiedHelper20.getValue67();
               this.isModule56 = true;
            }
         } else {
            this.setting78 = 0;
            this.isModule56 = false;
         }
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (this.mode.getValue() == NoFallAntiLimitMode.GRIM_JUMP && sendImmediatelyEvent.getPacket() instanceof PlayerMoveC2SPacket && this.isModule56 && this.setting78 == 0) {
         sendImmediatelyEvent.cancel();
      }
   }

   @EventListener(priority = -100)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (this.isModule55) {
         client.player.input.movementSideways = 0.0F;
         client.player.input.movementForward = 0.0F;
      }

      if (this.isModule56 && tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         client.player.input.jumping = true;
         this.isModule56 = false;
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (this.mode.getValue() != NoFallAntiLimitMode.GRIM_LATEST) {
            if (this.isPacket19()) {
               if (this.mode.getValue() != NoFallAntiLimitMode.LIMIT) {
                  if (this.mode.getValue() == NoFallAntiLimitMode.currentPACKET) {
                     ServerManager event1164 = Managers.serverManager;
                     Full event1165 = new Full(
                        client.player.getX(), client.player.getY() + 1.0E-9, client.player.getZ(), client.player.getYaw(), client.player.getPitch(), false
                     );
                     event1164.sendPacket('\uf560', event1165);
                     client.player.onLanding();
                  }
               } else {
                  if (client.world.getRegistryKey() != World.NETHER) {
                     ServerManager serverManager2 = Managers.serverManager;
                     PositionAndOnGround positionAndOnGround = new PositionAndOnGround(0.0, 64.0, 0.0, true);
                     serverManager2.sendPacket('\uf560', positionAndOnGround);
                  } else {
                     ServerManager serverManager3 = Managers.serverManager;
                     PositionAndOnGround positionAndOnGround2 = new PositionAndOnGround(client.player.getX(), 0.0, client.player.getZ(), true);
                     serverManager3.sendPacket('\uf560', positionAndOnGround2);
                  }

                  client.player.onLanding();
               }
            }
         } else if (!this.isModule55) {
            if (!client.player.isTouchingWater()) {
               this.module85 = client.player.fallDistance;
            } else {
               this.module85 = 0.0;
            }
         } else {
            if (client.player.isOnGround()) {
               client.player.jump();
               this.module83 = client.player.getY();
            }

            this.module84++;
            if (client.player.getY() - 1.0 > this.module83 || this.module84 > (Integer)this.timeout.getValue()) {
               this.isModule55 = false;
               this.module84 = 0;
               this.isModule54 = true;
               KeyBinding[] keyBindings = new KeyBinding[]{
                  client.options.jumpKey, client.options.forwardKey, client.options.backKey, client.options.rightKey, client.options.leftKey
               };
               int event1166 = keyBindings.length;

               for (int index177 = 0; index177 < event1166; index177++) {
                  ((KeyBindingResetAccess)keyBindings[index177]).setKey();
               }
            }
         }
      }
   }

   @EventListener
   public void onSendImmediately2(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null) {
         if (this.mode.getValue() != NoFallAntiLimitMode.GRIM_LATEST) {
            if (this.isPacket19()) {
               Packet event1167 = sendImmediatelyEvent.getPacket();
               if (event1167 instanceof PlayerMoveC2SPacket) {
                  if (this.mode.getValue() != NoFallAntiLimitMode.PACKET) {
                     if (this.mode.getValue() != NoFallAntiLimitMode.prevPACKET) {
                        if (this.mode.getValue() == NoFallAntiLimitMode.STRICT
                           && this.isBox7()
                           && client.player.fallDistance >= ((Integer)this.fallDistance.getValue()).intValue()) {
                           Managers.playerStateManager.setEvent22(0.0);
                           ((PlayerMoveC2SPacketMixin)event1167).hookSetY(this.module83);
                           client.player.fallDistance = 0.0F;
                        }
                     } else {
                        double event1168 = client.player.getY();
                        double event1169 = ((PlayerMoveC2SPacket)event1167).getY(event1168);
                        ((PlayerMoveC2SPacketMixin)event1167).hookSetY(event1169 + 0.1F);
                     }
                  } else {
                     ((PlayerMoveC2SPacketMixin)event1167).hookSetOnGround(true);
                  }
               }
            }
         } else {
            Packet event1170 = sendImmediatelyEvent.getPacket();
            if (event1170 instanceof PlayerMoveC2SPacket && !client.player.isTouchingWater()) {
               if (!this.isModule54 && ((PlayerMoveC2SPacket)event1170).isOnGround() && this.module85 > ((Integer)this.fallDistance.getValue()).intValue()) {
                  double event1171 = this.module83;
                  this.module83 = ((PlayerMoveC2SPacket)event1170).getY(event1171);
                  Managers.serverManager.computePacket7(new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING));
                  if (!client.player.isSneaking()) {
                     ServerManager event1172 = Managers.serverManager;
                     ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.PRESS_SHIFT_KEY);
                     event1172.sendPacket('\uf560', clientCommandC2SPacket);
                     event1172 = Managers.serverManager;
                     clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.RELEASE_SHIFT_KEY);
                     event1172.sendPacket('\uf560', clientCommandC2SPacket);
                  }

                  this.isModule55 = true;
                  if ((Boolean)this.groundSpoof.getValue()) {
                     ((PlayerMoveC2SPacketMixin)event1170).hookSetOnGround(false);
                  }
               } else {
                  this.isModule54 = ((PlayerMoveC2SPacket)event1170).isOnGround();
               }
            }
         }
      }
   }

   public double createPacket45() {
      for (int packet271 = (int)Math.round(client.player.getY()); packet271 > 0; packet271--) {
         Box box = client.player.getBoundingBox();
         Box packet272 = new Box(box.minX, packet271 - 1.0, box.minZ, box.maxX, packet271, box.maxZ);
         if (client.world.isSpaceEmpty(packet272) && !(packet272.minY > client.player.getY())) {
            return packet271;
         }
      }

      return 0.0;
   }

   public boolean isBox7() {
      this.module83 = this.createPacket45() - 0.1;
      boolean targetIsPlayer;
      if (client.player.getY() - this.module83 < 3.0) {
         targetIsPlayer = true;
      } else {
         targetIsPlayer = false;
      }

      return targetIsPlayer;
   }

   private boolean isPacket19() {
      boolean isPacket56;
      if (client.player.fallDistance > ((Integer)this.fallDistance.getValue()).intValue()
         && !client.player.isOnGround()
         && !client.player.isFallFlying()
         && !Flight.getMovement().isEnabled()
         && !PacketFly.getPacket4().isEnabled()) {
         isPacket56 = true;
      } else {
         isPacket56 = false;
      }

      return isPacket56;
   }

   private Boolean isTimeoutVisible() {
      boolean isPacket57;
      if (this.mode.getValue() == NoFallAntiLimitMode.GRIM_LATEST) {
         isPacket57 = true;
      } else {
         isPacket57 = false;
      }

      return isPacket57;
   }

   private Boolean isGroundSpoofVisible() {
      boolean isFlag135;
      if (this.mode.getValue() == NoFallAntiLimitMode.GRIM_LATEST) {
         isFlag135 = true;
      } else {
         isFlag135 = false;
      }

      return isFlag135;
   }
}
