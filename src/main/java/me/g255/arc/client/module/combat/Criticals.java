package me.g255.arc.client.module.combat;

import java.util.Iterator;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.BlockView;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.network.SendImmediately_2Event;
import me.g255.arc.client.handler.EntityHandler;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.mixin.PlayerMoveC2SPacketMixin;
import me.g255.arc.client.model.combat.CriticalsPacketPacketStrictMode;
import me.g255.arc.client.model.world.EntityInteractType;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.movement.Velocity;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.player.StackPlayerUtils2;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;
import me.g255.arc.client.module.combat.AutoCrystal;
import me.g255.arc.client.module.combat.AutoTrap;
import me.g255.arc.client.module.combat.AutoXP;
import me.g255.arc.client.utils.movement.MovementUtils;

public class Criticals extends ClientModule {
   private static final double[] crystal26 = new double[]{0.3, -0.3};
   private static final int[] crystal27 = new int[]{1, 0, -1};
   private static final double crystal28 = 2.0E-4;
   private static Criticals INSTANCE;
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting multitask = this.registerSetting(new BooleanSetting("Multitask", "Allows crits when other combat modules are enabled", true));
   Setting packetPacketStrictMode = this.registerSetting(new EnumSetting("Mode", "Mode for critical attack modifier", CriticalsPacketPacketStrictMode.PACKET, CriticalsPacketPacketStrictMode.values()));
   private final Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("MovingDisable", "Automatically disables when you are moving", true, this::isBooleanSetting1Visible));
   private final Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("CrawlingDisable", "Automatically disables when you are crawling", true, this::isBooleanSetting2Visible));
   private final Setting booleanSetting3 = this.registerSetting(new BooleanSetting("BlinkingDisable", "Automatically disables when you are blinking", true, this::isBooleanSetting3Visible));
   private final Setting booleanSetting4 = this.registerSetting(new BooleanSetting("WebDisable", "Automatically disables when you in web", true, this::isBooleanSetting4Visible));
   private final Setting booleanSetting5 = this.registerSetting(new BooleanSetting("AutoJump", "Automatically jump once when enabled", true, this::isBooleanSetting5Visible));
   private final Setting booleanSetting6 = this.registerSetting(new BooleanSetting("OnlyTrapped", "Only jump when you are trapped (to prevent jumping out of the block)", true, this::isBooleanSetting6Visible));
   private final Setting booleanSetting7 = this.registerSetting(new BooleanSetting("LowJump", "Use mini jumps (to prevent you from jumping out of blocks)", true, this::isBooleanSetting7Visible));
   private final Setting booleanSetting8 = this.registerSetting(new BooleanSetting("1.21+", "Applicable minijump bypass 1.21+ grim server", false, this::isBooleanSetting8Visible));
   private final Setting booleanSetting9 = this.registerSetting(new BooleanSetting("Static", "Keep you static in the air", true, this::isBooleanSetting9Visible));
   private final Setting booleanSetting10 = this.registerSetting(new BooleanSetting("GroundSpoof", "Set all move packet on ground to false", false, this::isBooleanSetting10Visible));
   Setting booleanSetting11 = this.registerSetting(new BooleanSetting("BoatKiller", "Crit boat", true));
   Setting booleanSetting12 = this.registerSetting(new BooleanSetting("StopSprint", "Stop sprinting (Sprinting cant crit)", false));
   Setting booleanSetting13 = this.registerSetting(new BooleanSetting("PhasedOnly", "Only attempts criticals when phased", false, this::isBooleanSetting13Visible));
   Setting booleanSetting14 = this.registerSetting(new BooleanSetting("WallsOnly", "Only attempts criticals in walls", false, this::isBooleanSetting14Visible));
   Setting booleanSetting15 = this.registerSetting(new BooleanSetting("MoveFix", "Pauses crits when moving", false, this::isBooleanSetting15Visible));
   Setting booleanSetting16 = this.registerSetting(new BooleanSetting("CrawlPause", "Only attempts criticals when standing", false, this::isBooleanSetting16Visible));
   private boolean newIsSetting;
   private boolean x;
   private boolean y;
   public static boolean tempIsSetting;

   public Criticals() {
      super("Criticals", "Modifies attacks to always land critical hits", ModuleCategory.COMBAT);
      INSTANCE = this;
   }

   public static Criticals getPacket8() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return DirectionUtils.getWorld2((Enum)this.packetPacketStrictMode.getValue());
   }

   @Override
   public void enable() {
      this.newIsSetting = false;
      this.x = false;
   }

   @Override
   protected void onDisable() {
      this.y = true;
   }

   @EventListener
   public void setSetting8(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         if ((Boolean)this.booleanSetting2_1.getValue() && client.player.isCrawling()) {
            this.disable();
         } else if (!(Boolean)this.booleanSetting1_1.getValue() || client.player.input.movementForward == 0.0F && client.player.input.movementSideways == 0.0F) {
            if ((Boolean)this.booleanSetting3.getValue() && Blink.createSetting100().isEnabled()) {
               this.disable();
            } else if (!WorldUtils.isKey(0.0)) {
               if ((Boolean)this.booleanSetting9.getValue() && client.player.fallDistance > 0.0F) {
                  client.player.setVelocity(0.0, 0.0, 0.0);
                  this.y = false;
               } else if ((Boolean)this.booleanSetting5.getValue()) {
                  if (!(Boolean)this.booleanSetting7.getValue() || (Boolean)this.booleanSetting8.getValue() && this.createMovement19() == null) {
                     if (!(Boolean)this.booleanSetting6.getValue() || this.isSetting42()) {
                        client.player.jump();
                        this.y = false;
                     }
                  } else if (client.player.isOnGround() && (Boolean)this.booleanSetting5.getValue() && ((Boolean)this.booleanSetting9.getValue() || this.y)) {
                     Vec3d vec = client.player.getVelocity();
                     if (vec.y < 0.05) {
                        double setting323 = vec.z;
                        double setting324 = vec.x;
                        client.player.setVelocity(setting324, 0.05, setting323);
                        this.y = false;
                     }
                  }
               }
            } else if ((Boolean)this.booleanSetting4.getValue()) {
               this.disable();
            }
         } else {
            this.disable();
         }
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null
         && client.world != null
         && !AutoCrystal.createCrystal23().isEvent35()
         && !AutoCrystal.createCrystal23().isCrystal33()
         && ((Boolean)this.multitask.getValue() || !AutoTrap.of().isFlag57() && !AutoXP.createModule3().isEnabled())) {
         Packet crystal281 = sendImmediatelyEvent.getPacket();
         if (!(crystal281 instanceof EntityHandler) || ((EntityHandler)crystal281).createPacket() != EntityInteractType.ATTACK) {
            crystal281 = sendImmediatelyEvent.getPacket();
            if (crystal281 instanceof PlayerMoveC2SPacket
               && this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID
               && (Boolean)this.booleanSetting10.getValue()) {
               ((PlayerMoveC2SPacketMixin)crystal281).hookSetOnGround(false);
            }
         } else if (!client.player.isRiding()
            && !client.player.isFallFlying()
            && !client.player.isTouchingWater()
            && !client.player.isInLava()
            && !client.player.isHoldingOntoLadder()) {
            RegistryEntry registryEntry = StatusEffects.BLINDNESS;
            if (!client.player.hasStatusEffect(registryEntry) && !StackPlayerUtils2.isSlot7()) {
               Entity setting325 = ((EntityHandler)crystal281).computePacket();
               if (setting325 != null && setting325.isAlive() && setting325 instanceof LivingEntity) {
                  if (!BoxEntityUtils.isEntity19(setting325)) {
                     this.x = (Boolean)this.booleanSetting12.getValue() && client.player.isSprinting();
                     if (this.x) {
                        ServerManager setting326 = Managers.serverManager;
                        ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(client.player, Mode.STOP_SPRINTING);
                        setting326.sendPacket('\uf560', clientCommandC2SPacket);
                     }

                     this.getPacket9(setting325);
                  } else if ((Boolean)this.booleanSetting11.getValue()) {
                     int setting327 = 0;

                     do {
                        ServerManager serverManager2 = Managers.serverManager;
                        boolean isSetting120 = Managers.vec3dPlayerHelper.isPosition5();
                        serverManager2.computePacket7(PlayerInteractEntityC2SPacket.attack(setting325, isSetting120));
                        serverManager2 = Managers.serverManager;
                        HandSwingC2SPacket handSwingC2SPacket = new HandSwingC2SPacket(Hand.MAIN_HAND);
                        serverManager2.sendPacket('\uf560', handSwingC2SPacket);
                     } while (++setting327 < 5);
                  }
               }
            }
         }
      }
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public void getPacket9(Entity entity) {
       double packet120 = Managers.vec3dPlayerHelper.getAmount();
       double packet121 = Managers.vec3dPlayerHelper.computePosition();
       double packet122 = Managers.vec3dPlayerHelper.computePosition2();
       int packet123 = ((CriticalsPacketPacketStrictMode)((Object)this.packetPacketStrictMode.getValue())).ordinal();
       if (packet123 != 0) {
           if (packet123 != 1) {
               if (packet123 == 2) return;
               if (packet123 != 3) {
                   if (packet123 != 4) {
                       if (packet123 != 5) {
                           if (packet123 != 6) {
                               return;
                           }
                           Managers.playerStateManager.setEvent22(0.3425);
                           return;
                       }
                       if (((Boolean)this.booleanSetting13.getValue()).booleanValue()) {
                           if (!((Boolean)this.booleanSetting14.getValue()).booleanValue()) {
                               if (!this.isMovement6()) return;
                           } else if (!this.isMovement5()) return;
                       }
                       if (((Boolean)this.booleanSetting15.getValue()).booleanValue()) {
                           if (MovementUtils.isMovement3()) return;
                       }
                       if (((Boolean)this.booleanSetting16.getValue()).booleanValue()) {
                           if (Criticals.client.player.isCrawling()) return;
                       }
                       if (!Criticals.client.player.isOnGround()) {
                           return;
                       }
                       PlayerMoveC2SPacket.PositionAndOnGround positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121, packet122, true);
                       Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
                       positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + 0.0625, packet122, false);
                       Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
                       positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + (double)0.04535f, packet122, false);
                       Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
                       return;
                   }
                   if (((Boolean)this.booleanSetting13.getValue()).booleanValue()) {
                       if (!((Boolean)this.booleanSetting14.getValue()).booleanValue()) {
                           if (!this.isMovement6()) return;
                       } else if (!this.isMovement5()) return;
                   }
                   if (((Boolean)this.booleanSetting15.getValue()).booleanValue()) {
                       if (MovementUtils.isMovement3()) return;
                   }
                   if (((Boolean)this.booleanSetting16.getValue()).booleanValue()) {
                       if (Criticals.client.player.isCrawling()) return;
                   }
                   if (!this.stopwatch.hasElapsed(250)) {
                       return;
                   }
                   if (!Criticals.client.player.isOnGround()) {
                       return;
                   }
                   float setting328 = Managers.movementTracker.computePlayer2();
                   float setting329 = Managers.movementTracker.computeEvent33();
                   PlayerMoveC2SPacket.Full packet124 = new PlayerMoveC2SPacket.Full(packet120, packet121 + 0.0625, packet122, setting328, setting329, false);
                   Managers.serverManager.sendPacket('\uf560', (Packet)packet124);
                   packet124 = new PlayerMoveC2SPacket.Full(packet120, packet121 + 0.0625013579, packet122, setting328, setting329, false);
                   Managers.serverManager.sendPacket('\uf560', (Packet)packet124);
                   packet124 = new PlayerMoveC2SPacket.Full(packet120, packet121 + 1.3579E-6, packet122, setting328, setting329, false);
                   Managers.serverManager.sendPacket('\uf560', (Packet)packet124);
                   this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                   return;
               }
               if (!Criticals.client.player.isOnGround()) {
                   return;
               }
               if (Criticals.client.player.input.jumping) {
                   return;
               }
               int packet125 = !random2.nextBoolean() ? 43 : 34;
               double packet126 = 1.0E-7 + 1.0E-7 * (1.0 + (double)random2.nextInt(packet125));
               PlayerMoveC2SPacket.PositionAndOnGround positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + (double)0.1016f + packet126 * 3.0, packet122, false);
               Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
               positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + (double)0.0202f + packet126 * 2.0, packet122, false);
               Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
               positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + 3.239E-4 + packet126, packet122, false);
               Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
               Criticals.client.player.addCritParticles(entity);
               return;
           }
           if (!this.stopwatch.hasElapsed(500)) {
               return;
           }
           if (!Criticals.client.player.isOnGround()) {
               return;
           }
           if (Criticals.client.player.input.jumping) {
               return;
           }
           PlayerMoveC2SPacket.PositionAndOnGround positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + (double)1.1E-7f, packet122, false);
           Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
           positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + (double)1.0E-8f, packet122, false);
           Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
           this.newIsSetting = true;
           this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
           return;
       }
       if (!Criticals.client.player.isOnGround()) {
           return;
       }
       if (Criticals.client.player.input.jumping) {
           return;
       }
       PlayerMoveC2SPacket.PositionAndOnGround positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121 + 0.0625, packet122, false);
       Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
       positionAndOnGround = new PlayerMoveC2SPacket.PositionAndOnGround(packet120, packet121, packet122, false);
       Managers.serverManager.sendPacket('\uf560', (Packet)positionAndOnGround);
       Criticals.client.player.addCritParticles(entity);
   }

   @EventListener
   public void onSendImmediately_2(SendImmediately_2Event sendImmediately2Event) {
      if (client.player != null) {
         if (sendImmediately2Event.getPacket() instanceof PlayerInteractEntityC2SPacket) {
            if (this.newIsSetting) {
               Managers.serverManager.sendPacket('\uf560', createPacket47(client.player.getX(), client.player.getY(), client.player.getZ()));
               this.newIsSetting = false;
            }

            if (this.x) {
               Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.START_SPRINTING));
               this.x = false;
            }
         }
      }
   }

   public boolean isPacket20(int packet127, short packet128, int packet129) {
      if (packet127 > 0) {
         if (packet128 >= 0 && packet127 >= 0) {
            if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.otherPACKET) {
               if (packet127 > 0) {
                  if (packet127 > 0) {
                     boolean isPacket42 = true;
                     if (packet129 >= 0 && packet127 > 0) {
                        return isPacket42;
                     }

                     return false;
                  }

                  if (packet129 >= 0) {
                     return false;
                  }
               }

               if (packet128 >= 0) {
               }
            } else if ((packet129 >= 0 || packet128 >= 0) && packet128 >= 0) {
               boolean isFlag113 = false;
               if (packet127 >= 0 && packet127 >= 0) {
                  return isFlag113;
               }
            }
         }
      } else if (packet127 >= 0) {
      }

      return false;
   }

   public boolean isMovement5() {
      Iterator movement45 = BoxUtils.createPosition44(client.player.getBoundingBox(), client.player.getBlockPos()).iterator();

      while (movement45.hasNext()) {
         BlockPos pos = (BlockPos)movement45.next();
         BlockState state = client.world.getBlockState(pos);
         ClientWorld movement46 = client.world;
         BlockPos movement47 = pos.up();
         BlockState state2 = movement46.getBlockState(movement47);
         if (state.blocksMovement() && state2.blocksMovement()) {
            return true;
         }
      }

      return false;
   }

   public boolean isMovement6() {
      Iterator movement48 = BoxUtils.createPosition45(client.player.getBoundingBox()).iterator();

      while (movement48.hasNext()) {
         BlockPos pos = (BlockPos)movement48.next();
         if (client.world.getBlockState(pos).blocksMovement()) {
            return true;
         }
      }

      return false;
   }

   public BlockPos createMovement19() {
      Box box = client.player.getBoundingBox().expand(2.0E-4);
      double[] movement49 = crystal26;
      int position155 = movement49.length;
      int position156 = 0;
      double position157 = movement49[0];
      double[] position158 = crystal26;
      position155 = position158.length;
      int position159 = 0;
      double position160 = position158[0];
      Mutable mutable = new Mutable(client.player.getX() + position157, client.player.getY(), client.player.getZ() + position160);
      int box18 = 1;
      int[] index110;
      int index111;
      if (1 <= 2) {
         index110 = crystal27;
         position155 = index110.length;
         index111 = 0;
         int position161 = index110[0];
         int[] position162 = crystal27;
         position155 = position162.length;
         int position163 = 0;

         do {
            int position164 = position162[position163];
            BlockPos pos = mutable.add(position161, 0, position164).up(1);
            if (!client.world.isAir(pos) && (new Box(pos)).intersects(box)) {
               BlockState state = client.world.getBlockState(pos);
               ClientWorld world2 = client.world;
               if (state.isFullCube((BlockView)world2, pos)) {
                  return pos;
               }
            }
         } while (++position163 < 3);

         index111++;
      } else {
         do {
            position159++;

            while (position159 >= 2) {
               if (++position156 >= 2) {
                  return null;
               }

               position157 = movement49[position156];
               position158 = crystal26;
               position155 = position158.length;
               position159 = 0;
            }

            position160 = position158[position159];
            mutable = new Mutable(client.player.getX() + position157, client.player.getY(), client.player.getZ() + position160);
            box18 = 1;
         } while (1 > 2);

         index110 = crystal27;
         position155 = index110.length;
         index111 = 0;
      }

      while (true) {
         while (index111 >= 3) {
            if (++box18 <= 2) {
               index110 = crystal27;
               position155 = index110.length;
               index111 = 0;
            } else {
               do {
                  position159++;

                  while (position159 >= 2) {
                     if (++position156 >= 2) {
                        return null;
                     }

                     position157 = movement49[position156];
                     position158 = crystal26;
                     position155 = position158.length;
                     position159 = 0;
                  }

                  position160 = position158[position159];
                  mutable = new Mutable(client.player.getX() + position157, client.player.getY(), client.player.getZ() + position160);
                  box18 = 1;
               } while (1 > 2);

               index110 = crystal27;
               position155 = index110.length;
               index111 = 0;
            }
         }

         int position165 = index110[index111];
         int[] position166 = crystal27;
         position155 = position166.length;
         int position167 = 0;
         if (0 < 3) {
            do {
               int position168 = position166[position167];
               BlockPos position169 = mutable.add(position165, 0, position168);
               int position170 = box18;
               BlockPos position171 = position169.up(position170);
               if (!client.world.isAir(position171) && (new Box(position171)).intersects(box)) {
                  BlockState state2 = client.world.getBlockState(position171);
                  ClientWorld world3 = client.world;
                  if (state2.isFullCube((BlockView)world3, position171)) {
                     return position171;
                  }
               }
            } while (++position167 < 3);

            index111++;
         } else {
            index111++;
         }
      }
   }

   private boolean isSetting42() {
      Vec3d vec = client.player.getEyePos();
      return Velocity.isVelocity3(client.player, new Box(vec.x - 0.3, vec.y + 0.5, vec.z - 0.3, vec.x + 0.3, vec.y + 1.0, vec.z + 0.3));
   }

   private Boolean isBooleanSetting16Visible() {
      boolean isSetting121;
      if (this.packetPacketStrictMode.getValue() != CriticalsPacketPacketStrictMode.GRIM_V3
         && this.packetPacketStrictMode.getValue() != CriticalsPacketPacketStrictMode.otherPACKET) {
         isSetting121 = false;
      } else {
         isSetting121 = true;
      }

      return isSetting121;
   }

   private Boolean isBooleanSetting15Visible() {
      boolean isSetting122;
      if (this.packetPacketStrictMode.getValue() != CriticalsPacketPacketStrictMode.GRIM_V3
         && this.packetPacketStrictMode.getValue() != CriticalsPacketPacketStrictMode.otherPACKET) {
         isSetting122 = false;
      } else {
         isSetting122 = true;
      }

      return isSetting122;
   }

   private Boolean isBooleanSetting14Visible() {
      boolean isSetting123;
      if ((
            this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.GRIM_V3
               || this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.otherPACKET
         )
         && (Boolean)this.booleanSetting13.getValue()) {
         isSetting123 = true;
      } else {
         isSetting123 = false;
      }

      return isSetting123;
   }

   private Boolean isBooleanSetting13Visible() {
      boolean isSetting124;
      if (this.packetPacketStrictMode.getValue() != CriticalsPacketPacketStrictMode.GRIM_V3
         && this.packetPacketStrictMode.getValue() != CriticalsPacketPacketStrictMode.otherPACKET) {
         isSetting124 = false;
      } else {
         isSetting124 = true;
      }

      return isSetting124;
   }

   private Boolean isBooleanSetting10Visible() {
      boolean isSetting125;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting125 = true;
      } else {
         isSetting125 = false;
      }

      return isSetting125;
   }

   private Boolean isBooleanSetting9Visible() {
      boolean isSetting126;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting126 = true;
      } else {
         isSetting126 = false;
      }

      return isSetting126;
   }

   private Boolean isBooleanSetting8Visible() {
      boolean isSetting127;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID && (Boolean)this.booleanSetting7.getValue()) {
         isSetting127 = true;
      } else {
         isSetting127 = false;
      }

      return isSetting127;
   }

   private Boolean isBooleanSetting7Visible() {
      boolean isSetting128;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting128 = true;
      } else {
         isSetting128 = false;
      }

      return isSetting128;
   }

   private Boolean isBooleanSetting6Visible() {
      boolean isSetting129;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting129 = true;
      } else {
         isSetting129 = false;
      }

      return isSetting129;
   }

   private Boolean isBooleanSetting5Visible() {
      boolean isSetting130;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting130 = true;
      } else {
         isSetting130 = false;
      }

      return isSetting130;
   }

   private Boolean isBooleanSetting4Visible() {
      boolean isSetting131;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting131 = true;
      } else {
         isSetting131 = false;
      }

      return isSetting131;
   }

   private Boolean isBooleanSetting3Visible() {
      boolean isSetting132;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting132 = true;
      } else {
         isSetting132 = false;
      }

      return isSetting132;
   }

   private Boolean isBooleanSetting2Visible() {
      boolean isSetting133;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting133 = true;
      } else {
         isSetting133 = false;
      }

      return isSetting133;
   }

   private Boolean isBooleanSetting1Visible() {
      boolean isSetting134;
      if (this.packetPacketStrictMode.getValue() == CriticalsPacketPacketStrictMode.RIGID) {
         isSetting134 = true;
      } else {
         isSetting134 = false;
      }

      return isSetting134;
   }

   private static PositionAndOnGround createPacket47(double packet130, double packet131, double packet132) {
      return new PositionAndOnGround(packet130, packet131, packet132, false);
   }
}
