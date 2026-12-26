package me.g255.arc.client.module.movement;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.AxisDirection;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockCollisionSpliterator;
import net.minecraft.world.BlockView;
import net.minecraft.world.CollisionView;
import net.minecraft.world.World;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.movement.IsPushedByFluidsEvent;
import me.g255.arc.client.event.movement.PushAwayFromEvent;
import me.g255.arc.client.event.movement.PushOutOfBlocksEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.mixin.BundlePacketMixin;
import me.g255.arc.client.mixin.ClientWorldMixin2;
import me.g255.arc.client.mixin.EntityVelocityUpdateS2CPacketMixin;
import me.g255.arc.client.mixin.ExplosionS2CPacketMixin;
import me.g255.arc.client.model.DefaultDegreesMode;
import me.g255.arc.client.model.movement.VelocityNormalGrimMode;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.movement.MovementRotation;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Velocity extends Module5 {
   private static final int[] setting88 = new int[]{1, 0, -1};
   private static final double[] setting89 = new double[]{0.3, -0.3};
   private static final double setting90 = 0.001;
   private static Velocity INSTANCE;
   Setting knockback = this.registerSetting(new BooleanSetting("Knockback", "Removes player knockback velocity", true));
   Setting explosion = this.registerSetting(new BooleanSetting("Explosion", "Removes player explosion velocity", true));
   Setting mode = this.registerSetting(new EnumSetting("Mode", "The mode for velocity", VelocityNormalGrimMode.NORMAL, VelocityNormalGrimMode.values()));
   Setting horizontal = this.registerSetting(new NumberSetting("Horizontal", "How much horizontal knock-back to take", 0.0F, 0.0F, 100.0F, DefaultDegreesMode.PERCENT, this::isHorizontalVisible));
   Setting vertical = this.registerSetting(new NumberSetting("Vertical", "How much vertical knock-back to take", 0.0F, 0.0F, 100.0F, DefaultDegreesMode.PERCENT, this::isVerticalVisible));
   Setting resetVelocity = this.registerSetting(new BooleanSetting("ResetVelocity", "Reset velocity when get knockback velocity", false, this::isResetVelocityVisible));
   Setting staticSetting = this.registerSetting(new BooleanSetting("Static", "Works when you static", true, this::isStaticSettingVisible));
   Setting grimPacket = this.registerSetting(new BooleanSetting("GrimPacket", "Magic", false, this::isGrimPacketVisible));
   Setting allowLag = this.registerSetting(new BooleanSetting("AllowLag", "Allow use the lag back to prevents velocity", false, this::isAllowLagVisible));
   Setting lagPause = this.registerSetting(new NumberSetting("LagPause", "How long does velocity pause during lag", 0, 50, 200, this::isLagPauseVisible));
   Setting pearlPass = this.registerSetting(new NumberSetting("PearlPass", "How long does velocity work during phase", 0, 100, 500, this::isPearlPassVisible));
   Setting onlyPhased = this.registerSetting(new BooleanSetting("OnlyPhased", "Only prevents velocity in walls", false));
   Setting groundOnly = this.registerSetting(new BooleanSetting("GroundOnly", "Only applies velocity in walls while on ground", false, this::isGroundOnlyVisible));
   Setting trapped = this.registerSetting(new BooleanSetting("Trapped", "Applies velocity while player head is trapped", false, this::isTrappedVisible));
   Setting noRotation = this.registerSetting(new BooleanSetting("NoRotation", "Fix your head", false, this::isNoRotationVisible));
   Setting noPushEntities = this.registerSetting(new BooleanSetting("NoPush-Entities", "Prevents being pushed away from entities", true));
   Setting noPushBlocks = this.registerSetting(new BooleanSetting("NoPush-Blocks", "Prevents being pushed out of blocks", true));
   Setting noPushLiquids = this.registerSetting(new BooleanSetting("NoPush-Liquids", "Prevents being pushed by flowing liquids", true));
   Setting noPushFishhook = this.registerSetting(new BooleanSetting("NoPush-Fishhook", "Prevents being pulled by fishing rod hooks", true));
   private boolean isSetting78;
   private boolean x;
   public Stopwatch stopwatch = new StopwatchImpl();

   public Velocity() {
      super("Velocity", "Reduces the amount of player knockback velocity", ModuleCategory.MOVEMENT, 60);
      INSTANCE = this;
   }

   public static Velocity createSetting76() {
      return INSTANCE;
   }

   public static boolean isVelocity2() {
      return isVelocity3(client.player, client.player.getBoundingBox());
   }

   public static boolean isVelocity3(Entity velocity100, Box box) {
      BlockCollisionSpliterator blockCollisionSpliterator = createVelocity(client.world, velocity100, box, new BiFunction() {
         @Override
         public Object apply(Object box, Object var2x) {
            return Velocity.getEvent40((Mutable)box, (VoxelShape)var2x);
         }
      });

      while (blockCollisionSpliterator.hasNext()) {
         if (!((VoxelShape)blockCollisionSpliterator.next()).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public String getModuleInfo() {
      if (this.mode.getValue() == VelocityNormalGrimMode.NORMAL) {
         Object[] setting587 = new Object[2];
         Setting setting588 = this.horizontal;
         DecimalFormat decimalFormat = module12;
         Object[] setting589 = setting587;
         setting587 = setting587;
         Object[] setting590 = setting589;
         DecimalFormat setting591 = decimalFormat;
         Object setting592 = setting588.getValue();
         setting590[0] = setting591.format(setting592);
         setting588 = this.vertical;
         decimalFormat = module12;
         setting589 = setting587;
         Object[] setting593 = setting587;
         setting587 = setting589;
         DecimalFormat setting594 = decimalFormat;
         Object setting595 = setting588.getValue();
         setting587[1] = setting594.format(setting595);
         return String.format("H:%s%%, V:%s%%", setting593);
      } else {
         return DirectionUtils.getWorld2((Enum)this.mode.getValue());
      }
   }

   @Override
   public void enable() {
      if (this.isSetting78) {
         if (this.mode.getValue() == VelocityNormalGrimMode.VELOCITY) {
            ServerManager packet296 = Managers.serverManager;
            Full packet297 = new Full(
               client.player.getX(), client.player.getY(), client.player.getZ(), client.player.lastYaw, client.player.lastPitch, client.player.isOnGround()
            );
            packet296.sendPacket('\uf560', packet297);
            BlockPos pos = this.createEvent45();
            if (pos != null) {
               PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, client.player.getHorizontalFacing().getOpposite());
               client.getNetworkHandler().sendPacket((Packet)playerActionC2SPacket);
            }
         }

         this.isSetting78 = false;
      }
   }

   public boolean isPacket16(ExplosionS2CPacket explosionS2CPacket) {
      if ((Boolean)this.explosion.getValue()) {
         if (explosionS2CPacket.getPlayerVelocityX() == 0.0F
            && explosionS2CPacket.getPlayerVelocityZ() == 0.0F
            && (explosionS2CPacket.getPlayerVelocityY() == 0.0F || explosionS2CPacket.getPlayerVelocityY() < 0.0F && client.player.isOnGround())) {
            return false;
         }

         if ((Boolean)this.onlyPhased.getValue() && !isVelocity2()) {
            return false;
         }

         int setting596;
         if ((setting596 = ((VelocityNormalGrimMode)this.mode.getValue()).ordinal()) != 0) {
            if (setting596 == 1) {
               if (!Managers.antiCheatManager.isPosition30(((Integer)this.lagPause.getValue()).intValue())) {
                  return false;
               }

               if (isVelocity2() || this.createEvent45() != null || (Boolean)this.staticSetting.getValue() && isVelocity5()) {
                  if (!this.x) {
                     this.isSetting78 = true;
                  }

                  return true;
               }

               return false;
            }
         } else {
            if ((Float)this.horizontal.getValue() == 0.0F && (Float)this.vertical.getValue() == 0.0F) {
               return true;
            }

            ((ExplosionS2CPacketMixin)explosionS2CPacket).setPlayerVelocityX(explosionS2CPacket.getPlayerVelocityX() * ((Float)this.horizontal.getValue() / 100.0F));
            ((ExplosionS2CPacketMixin)explosionS2CPacket).setPlayerVelocityY(explosionS2CPacket.getPlayerVelocityY() * ((Float)this.vertical.getValue() / 100.0F));
            ((ExplosionS2CPacketMixin)explosionS2CPacket).setPlayerVelocityZ(explosionS2CPacket.getPlayerVelocityZ() * ((Float)this.horizontal.getValue() / 100.0F));
         }
      }

      return false;
   }

   public boolean isPacket17(EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket) {
      if (!(Boolean)this.knockback.getValue()) {
         return false;
      }

      if (entityVelocityUpdateS2CPacket.getEntityId() != client.player.getId()) {
         return false;
      }

      if (entityVelocityUpdateS2CPacket.getVelocityX() != 0.0
         || entityVelocityUpdateS2CPacket.getVelocityZ() != 0.0
         || entityVelocityUpdateS2CPacket.getVelocityY() != 0.0 && (!(entityVelocityUpdateS2CPacket.getVelocityY() < 0.0) || !client.player.isOnGround())) {
         if ((Boolean)this.onlyPhased.getValue()) {
            if (!isVelocity2() && (!(Boolean)this.trapped.getValue() || !this.isPosition47())) {
               return false;
            }

            if ((Boolean)this.groundOnly.getValue() && !client.player.isOnGround()) {
               return false;
            }
         }

         int setting597;
         if ((setting597 = ((VelocityNormalGrimMode)this.mode.getValue()).ordinal()) != 0) {
            if (setting597 != 1) {
               return false;
            }

            if (!Managers.antiCheatManager.isPosition30(((Integer)this.lagPause.getValue()).intValue()) && this.stopwatch.hasElapsed((Number)this.pearlPass.getValue())) {
               return false;
            }

            if (isVelocity2() || this.createEvent45() != null || (Boolean)this.staticSetting.getValue() && isVelocity5()) {
               if (!this.x) {
                  this.isSetting78 = true;
               }

               if ((Boolean)this.resetVelocity.getValue()) {
                  ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityX(0);
                  ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityY(0);
                  ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityZ(0);
                  return false;
               } else {
                  return true;
               }
            } else {
               return false;
            }
         } else {
            if ((Float)this.horizontal.getValue() != 0.0F || (Float)this.vertical.getValue() != 0.0F) {
               ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityX((int)(entityVelocityUpdateS2CPacket.getVelocityX() * ((Float)this.horizontal.getValue() / 100.0F)));
               ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityY((int)(entityVelocityUpdateS2CPacket.getVelocityY() * ((Float)this.vertical.getValue() / 100.0F)));
               ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityZ((int)(entityVelocityUpdateS2CPacket.getVelocityZ() * ((Float)this.horizontal.getValue() / 100.0F)));
               return false;
            }

            if (!(Boolean)this.resetVelocity.getValue()) {
               return true;
            }

            ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityX(0);
            ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityY(0);
            ((EntityVelocityUpdateS2CPacketMixin)entityVelocityUpdateS2CPacket).setVelocityZ(0);
            return false;
         }
      } else {
         return !(Boolean)this.resetVelocity.getValue();
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet event1291 = channelRead0Event.getPacket();
         if (event1291 instanceof EntityVelocityUpdateS2CPacket) {
            if (this.isPacket17((EntityVelocityUpdateS2CPacket)event1291)) {
               channelRead0Event.cancel();
            }
         } else {
            event1291 = channelRead0Event.getPacket();
            if (event1291 instanceof ExplosionS2CPacket) {
               if (this.isPacket16((ExplosionS2CPacket)event1291)) {
                  MinecraftClient event1292 = client;
                  final ExplosionS2CPacket explosionS2CPacket = (ExplosionS2CPacket)event1291;
                  Runnable runnable = new Runnable() {
                     @Override
                     public void run() {
                        Velocity.computeEvent60(explosionS2CPacket);
                     }
                  };
                  event1292.executeSync(runnable);
                  channelRead0Event.cancel();
               }
            } else {
               event1291 = channelRead0Event.getPacket();
               if (event1291 instanceof EntityStatusS2CPacket && ((EntityStatusS2CPacket)event1291).getStatus() == 31 && (Boolean)this.noPushFishhook.getValue()) {
                  EntityStatusS2CPacket entityStatusS2CPacket = (EntityStatusS2CPacket)event1291;
                  ClientWorld world2 = client.world;
                  Entity event1293 = entityStatusS2CPacket.getEntity((World)world2);
                  if (event1293 instanceof FishingBobberEntity && ((FishingBobberEntity)event1293).getHookedEntity() == client.player) {
                     channelRead0Event.cancel();
                  }
               } else {
                  event1291 = channelRead0Event.getPacket();
                  if (event1291 instanceof BundleS2CPacket) {
                     BundleS2CPacket bundleS2CPacket = (BundleS2CPacket)event1291;
                     ArrayList arrayList = new ArrayList();
                     Iterator event1294 = bundleS2CPacket.getPackets().iterator();

                     while (event1294.hasNext()) {
                        Packet event1295 = (Packet)event1294.next();
                        if (event1295 instanceof EntityVelocityUpdateS2CPacket) {
                           if (this.isPacket17((EntityVelocityUpdateS2CPacket)event1295)) {
                              continue;
                           }
                        } else if (event1295 instanceof ExplosionS2CPacket && this.isPacket16((ExplosionS2CPacket)event1295)) {
                           MinecraftClient client2 = client;
                           final ExplosionS2CPacket explosionS2CPacket2 = (ExplosionS2CPacket)event1295;
                           Runnable runnable2 = new Runnable() {
                              @Override
                              public void run() {
                                 Velocity.computeEvent59(explosionS2CPacket2);
                              }
                           };
                           client2.executeSync(runnable2);
                           continue;
                        }

                        arrayList.add(event1295);
                     }

                     ((BundlePacketMixin)bundleS2CPacket).setIterable(arrayList);
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void setEvent15(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if ((Boolean)this.onlyPhased.getValue() && (Boolean)this.noRotation.getValue() && isVelocity2()) {
         Managers.movementTracker.computeMouse(new MovementRotation(999, client.player.lastYaw, 89.0F));
      }

      if (this.isSetting78) {
         if (this.mode.getValue() == VelocityNormalGrimMode.VELOCITY && (Boolean)this.grimPacket.getValue()) {
            ServerManager event1296 = Managers.serverManager;
            Full event1297 = new Full(
               client.player.getX(), client.player.getY(), client.player.getZ(), client.player.lastYaw, client.player.lastPitch, client.player.isOnGround()
            );
            event1296.sendPacket('\uf560', event1297);
            BlockPos pos = this.createEvent45();
            if (pos != null) {
               PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, client.player.getHorizontalFacing().getOpposite());
               client.getNetworkHandler().sendPacket((Packet)playerActionC2SPacket);
            }
         }

         this.isSetting78 = false;
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         this.x = false;
         this.createPosition30(client.player.getX() - client.player.getWidth() * 0.35, client.player.getZ() + client.player.getWidth() * 0.35);
         this.createPosition30(client.player.getX() - client.player.getWidth() * 0.35, client.player.getZ() - client.player.getWidth() * 0.35);
         this.createPosition30(client.player.getX() + client.player.getWidth() * 0.35, client.player.getZ() - client.player.getWidth() * 0.35);
         this.createPosition30(client.player.getX() + client.player.getWidth() * 0.35, client.player.getZ() + client.player.getWidth() * 0.35);
      }
   }

   @EventListener
   public void onPushAwayFrom(PushAwayFromEvent pushAwayFromEvent) {
      if ((Boolean)this.noPushEntities.getValue()) {
         Entity event1298 = pushAwayFromEvent.getEntity();
         ClientPlayerEntity event1299 = client.player;
         if (event1298.equals(event1299)) {
            pushAwayFromEvent.cancel();
         }
      }
   }

   @EventListener
   public void onPushOutOfBlocks(PushOutOfBlocksEvent pushOutOfBlocksEvent) {
      if ((Boolean)this.noPushBlocks.getValue()) {
         pushOutOfBlocksEvent.cancel();
      }
   }

   @EventListener
   public void onIsPushedByFluids(IsPushedByFluidsEvent isPushedByFluidsEvent) {
      if ((Boolean)this.noPushLiquids.getValue()) {
         isPushedByFluidsEvent.cancel();
      }
   }

   private BlockPos createEvent45() {
      if (!(Boolean)this.grimPacket.getValue()) {
         return null;
      }

      Box box = client.player.getBoundingBox().expand(0.001);
      Mutable mutable = new Mutable();
      double[] packet298 = setting89;
      int packet299 = packet298.length;
      int packet300 = 0;
      double packet301 = packet298[0];
      double[] packet302 = setting89;
      packet299 = packet302.length;
      int box40 = 0;

      while (true) {
         double index189 = packet302[box40];
         Mutable mutable2 = mutable;
         double index190 = client.player.getX() + packet301;
         double index191 = client.player.getZ() + index189;
         double position333 = client.player.getY();
         double position334 = index190;
         mutable2.set(position334, position333, index191);
         byte position335;
         if ((Boolean)this.allowLag.getValue()) {
            position335 = -1;
         } else {
            position335 = 0;
         }

         for (int position336 = position335; position336 <= 2; position336++) {
            BlockPos pos = this.createPosition26(mutable, position336, box);
            if (pos != null) {
               return pos;
            }
         }

         box40++;

         while (box40 >= 2) {
            if (++packet300 >= 2) {
               return null;
            }

            packet301 = packet298[packet300];
            packet302 = setting89;
            packet299 = packet302.length;
            box40 = 0;
         }
      }
   }

   private BlockPos createPosition26(BlockPos pos, int position337, Box box) {
      Mutable mutable = new Mutable();
      int[] position338 = setting88;
      int position339 = position338.length;
      int position340 = 0;
      int position341 = position338[0];
      int[] position342 = setting88;
      position339 = position342.length;
      int position343 = 0;

      while (true) {
         int position344 = position342[position343];
         Mutable mutable2 = mutable;
         int position345 = pos.getX() + position341;
         int position346 = pos.getY() + position337;
         int position347 = pos.getZ() + position344;
         int position348 = position346;
         int position349 = position345;
         mutable2.set(position349, position348, position347);
         if (this.isPosition46(mutable, box)) {
            return mutable.toImmutable();
         }

         position343++;

         while (position343 >= 3) {
            if (++position340 >= 3) {
               return null;
            }

            position341 = position338[position340];
            position342 = setting88;
            position339 = position342.length;
            position343 = 0;
         }
      }
   }

   private boolean isPosition46(BlockPos pos, Box box) {
      if (!client.world.isAir(pos) && (new Box(pos)).intersects(box)) {
         BlockState position350 = client.world.getBlockState(pos);
         ClientWorld world2 = client.world;
         if (position350.isFullCube((BlockView)world2, pos) && !BlockUtils.isPosition24(pos)) {
            return true;
         }
      }

      return false;
   }

   private boolean isPosition47() {
      BlockPos pos = client.player.getBlockPos();
      int position351 = client.player.isCrawling() ? 1 : 2;
      BlockPos position352 = pos.up(position351);
      if (client.world.getBlockState(position352).isReplaceable()) {
         return false;
      }

      Predicate predicate = position353 -> isVelocity6((BlockPos)position353);
      return this.createPosition27(client.player).stream().noneMatch(predicate);
   }

   public List createPosition27(PlayerEntity position354) {
      return this.createPosition28(position354);
   }

   public List createPosition28(PlayerEntity position355) {
      ArrayList arrayList = new ArrayList();
      List list = this.createPosition29(position355);
      Iterator position356 = list.iterator();

      while (position356.hasNext()) {
         BlockPos pos = (BlockPos)position356.next();
         Direction[] directions = Direction.values();
         int position357 = directions.length;

         for (int index192 = 0; index192 < position357; index192++) {
            Direction direction = directions[index192];
            if (direction.getAxis().isHorizontal()) {
               BlockPos position358 = pos.offset(direction);
               if (!arrayList.contains(position358) && !list.contains(position358)) {
                  arrayList.add(position358);
               }
            }
         }
      }

      return arrayList;
   }

   public List createPosition29(PlayerEntity position359) {
      BlockPos pos = WorldUtils.createPosition8(position359, false);
      return new ArrayList(BoxUtils.createPosition44(position359.getBoundingBox(), pos));
   }

   private void createPosition30(double position360, double position361) {
      BlockPos pos = BlockPos.ofFloored(position360, client.player.getY(), position361);
      if (this.isVelocity4(pos)) {
         double position362 = position360 - pos.getX();
         double position363 = position361 - pos.getZ();
         Direction[] directions = new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH};
         int position364 = directions.length;

         for (int index193 = 0; index193 < position364; index193++) {
            Direction direction = directions[index193];
            double position365 = direction.getAxis().choose(position362, 0.0, position363);
            double position366;
            if (direction.getDirection() == AxisDirection.POSITIVE) {
               position366 = 1.0 - position365;
            } else {
               position366 = position365;
            }

            if (position366 < Double.MAX_VALUE && !this.isVelocity4(pos.offset(direction))) {
               label38:
               while (true) {
                  double position367 = position366;
                  Direction position368 = direction;

                  while (++index193 < position364) {
                     direction = directions[index193];
                     position365 = direction.getAxis().choose(position362, 0.0, position363);
                     if (direction.getDirection() == AxisDirection.POSITIVE) {
                        position366 = 1.0 - position365;
                     } else {
                        position366 = position365;
                     }

                     if (position366 < position367 && !this.isVelocity4(pos.offset(direction))) {
                        continue label38;
                     }
                  }

                  if (position368 != null) {
                     this.x = true;
                  }

                  return;
               }
            }
         }
      }
   }

   private boolean isVelocity4(BlockPos pos) {
      Box box = client.player.getBoundingBox();
      Box velocity101 = (new Box(pos.getX(), box.minY, pos.getZ(), pos.getX() + 1.0, box.maxY, pos.getZ() + 1.0)).contract(1.0E-7);
      World velocity102 = client.player.getWorld();
      ClientPlayerEntity velocity103 = client.player;
      return velocity102.canCollide((Entity)velocity103, velocity101);
   }

   public static boolean isVelocity5() {
      boolean currentIsVelocity;
      if (client.player.getVelocity().getX() == 0.0 && client.player.isOnGround() && client.player.getVelocity().getZ() == 0.0) {
         currentIsVelocity = true;
      } else {
         currentIsVelocity = false;
      }

      return currentIsVelocity;
   }

   static boolean isVelocity6(BlockPos pos) {
      ClientWorld velocity104 = client.world;
      boolean isPosition92 = client.player.isCrawling();
      ClientWorld world2 = velocity104;
      ClientWorld world3;
      BlockPos position369;
      if (isPosition92) {
         velocity104 = world2;
         position369 = pos;
         world3 = velocity104;
      } else {
         velocity104 = world2;
         position369 = pos.up();
         world3 = velocity104;
      }

      velocity104 = world3;
      BlockPos event1300 = position369;
      return velocity104.getBlockState(event1300).isReplaceable();
   }

   static void computeEvent59(ExplosionS2CPacket explosionS2CPacket) {
      ClientWorldMixin2 event1301 = (ClientWorldMixin2)client.world;
      double event1302 = explosionS2CPacket.getX();
      double event1303 = explosionS2CPacket.getY();
      double event1304 = explosionS2CPacket.getZ();
      Reference reference = SoundEvents.ENTITY_GENERIC_EXPLODE;
      double event1305 = event1304;
      double event1306 = event1303;
      double event1307 = event1302;
      event1301 = event1301;
      SoundEvent event1308 = (SoundEvent)reference.value();
      Random random = random2;
      SoundCategory soundCategory = SoundCategory.BLOCKS;
      SoundEvent soundEvent = event1308;
      event1305 = event1305;
      event1306 = event1306;
      event1307 = event1307;
      ClientWorldMixin2 clientWorldMixin2 = event1301;
      float event1309 = (1.0F + (random.nextFloat() - random2.nextFloat()) * 0.2F) * 0.7F;
      long event1310 = random2.nextLong();
      float event1311 = event1309;
      event1305 = event1305;
      event1306 = event1306;
      event1307 = event1307;
      clientWorldMixin2.hookPlaySound(event1307, event1306, event1305, soundEvent, soundCategory, 4.0F, event1311, false, event1310);
   }

   static void computeEvent60(ExplosionS2CPacket explosionS2CPacket) {
      ClientWorldMixin2 event1312 = (ClientWorldMixin2)client.world;
      double event1313 = explosionS2CPacket.getX();
      double event1314 = explosionS2CPacket.getY();
      double event1315 = explosionS2CPacket.getZ();
      Reference reference = SoundEvents.ENTITY_GENERIC_EXPLODE;
      double event1316 = event1315;
      double event1317 = event1314;
      double event1318 = event1313;
      event1312 = event1312;
      SoundEvent event1319 = (SoundEvent)reference.value();
      Random random = random2;
      SoundCategory soundCategory = SoundCategory.BLOCKS;
      SoundEvent soundEvent = event1319;
      event1316 = event1316;
      event1317 = event1317;
      event1318 = event1318;
      ClientWorldMixin2 clientWorldMixin2 = event1312;
      float event1320 = (1.0F + (random.nextFloat() - random2.nextFloat()) * 0.2F) * 0.7F;
      long event1321 = random2.nextLong();
      float event1322 = event1320;
      event1316 = event1316;
      event1317 = event1317;
      event1318 = event1318;
      clientWorldMixin2.hookPlaySound(event1318, event1317, event1316, soundEvent, soundCategory, 4.0F, event1322, false, event1321);
   }

   static VoxelShape getEvent40(Mutable mutable, VoxelShape voxelShape) {
      return voxelShape;
   }

   private Boolean isNoRotationVisible() {
      return (Boolean)this.onlyPhased.getValue();
   }

   private Boolean isTrappedVisible() {
      return (Boolean)this.onlyPhased.getValue();
   }

   private Boolean isGroundOnlyVisible() {
      return (Boolean)this.onlyPhased.getValue();
   }

   private Boolean isPearlPassVisible() {
      boolean lastIsVelocity;
      if (this.mode.getValue() == VelocityNormalGrimMode.VELOCITY) {
         lastIsVelocity = true;
      } else {
         lastIsVelocity = false;
      }

      return lastIsVelocity;
   }

   private Boolean isLagPauseVisible() {
      boolean firstIsVelocity;
      if (this.mode.getValue() == VelocityNormalGrimMode.VELOCITY) {
         firstIsVelocity = true;
      } else {
         firstIsVelocity = false;
      }

      return firstIsVelocity;
   }

   private Boolean isAllowLagVisible() {
      boolean isPacket60;
      if (this.mode.getValue() == VelocityNormalGrimMode.VELOCITY && (Boolean)this.grimPacket.getValue()) {
         isPacket60 = true;
      } else {
         isPacket60 = false;
      }

      return isPacket60;
   }

   private Boolean isGrimPacketVisible() {
      boolean isSetting167;
      if (this.mode.getValue() == VelocityNormalGrimMode.VELOCITY) {
         isSetting167 = true;
      } else {
         isSetting167 = false;
      }

      return isSetting167;
   }

   private Boolean isStaticSettingVisible() {
      boolean isSetting168;
      if (this.mode.getValue() == VelocityNormalGrimMode.VELOCITY) {
         isSetting168 = true;
      } else {
         isSetting168 = false;
      }

      return isSetting168;
   }

   private Boolean isResetVelocityVisible() {
      boolean tempIsVelocity;
      if (((Float)this.horizontal.getValue() != 0.0F || (Float)this.vertical.getValue() != 0.0F) && this.mode.getValue() != VelocityNormalGrimMode.VELOCITY) {
         tempIsVelocity = false;
      } else {
         tempIsVelocity = true;
      }

      return tempIsVelocity;
   }

   private Boolean isVerticalVisible() {
      boolean newIsVelocity;
      if (this.mode.getValue() == VelocityNormalGrimMode.NORMAL) {
         newIsVelocity = true;
      } else {
         newIsVelocity = false;
      }

      return newIsVelocity;
   }

   private Boolean isHorizontalVisible() {
      boolean oldIsVelocity;
      if (this.mode.getValue() == VelocityNormalGrimMode.NORMAL) {
         oldIsVelocity = true;
      } else {
         oldIsVelocity = false;
      }

      return oldIsVelocity;
   }

   private static BlockCollisionSpliterator createVelocity(CollisionView collisionView, Entity velocity105, Box box, BiFunction biFunction) {
      return new BlockCollisionSpliterator(collisionView, velocity105, box, false, biFunction);
   }
}
