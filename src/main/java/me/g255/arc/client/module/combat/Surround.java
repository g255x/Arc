package me.g255.arc.client.module.combat;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos.Mutable;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.SurroundAlwaysMiningMode;
import me.g255.arc.client.model.combat.SurroundNeverOnActivateMode;
import me.g255.arc.client.model.combat.SurroundVanillaSequentialMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.world.PosNeedPlaceSide;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.utils.world.PlayerBlockPosHelper;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.util.ArrayList;
import java.util.HashMap;

public class Surround extends Multitask {
   private static final List crystal57 = new ArrayList();
   private static final Set crystal59 = new HashSet();
   private static final Set crystal61 = new HashSet();
   private static final Set crystal62 = new HashSet();
   private static Surround INSTANCE;
   Setting timing = this.registerSetting(new EnumSetting("Timing", "Timing for replacing blocks", SurroundVanillaSequentialMode.VANILLA, SurroundVanillaSequentialMode.values()));
   Setting explosions = this.registerSetting(new BooleanSetting("Explosions", "Pre places before explosions", false, this::isExplosionsVisible));
   Setting spawn = this.registerSetting(new BooleanSetting("Spawn", "Pre places before end crystal spawn", false, this::isSpawnVisible));
   Setting broke = this.registerSetting(new BooleanSetting("Broke", "Pre places when block broke", false, this::isBrokeVisible));
   Setting surround = this.registerSetting(new BooleanSetting("Surround", "Surround your self", true));
   Setting standHead = this.registerSetting(new BooleanSetting("StandHead", "Trap your head when you standing", false));
   Setting crawlHead = this.registerSetting(new BooleanSetting("CrawlHead", "Trap your head when you crawling", false));
   Setting mineDownward = this.registerSetting(new BooleanSetting("MineDownward", "Allow you to mine down", false));
   Setting blocks = this.registerSetting(new BlockListSetting("Blocks", "What blocks to use for surround", Blocks.OBSIDIAN, Blocks.ENDER_CHEST));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay, in ticks, between placements", 0, 2, 20));
   Setting crystal60 = this.registerSetting(new NumberSetting("BPT", "in places, number of blocks", 1, 1, 8));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting center = this.registerSetting(new EnumSetting("Center", "Teleports you to the center of the block", SurroundNeverOnActivateMode.Never, SurroundNeverOnActivateMode.values()));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the obsidian being placed", true));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0));
   Setting protect = this.registerSetting(new BooleanSetting("Protect", "Attempts to break crystals around surround positions to prevent surround break", true));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystals when placing blocks", true));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "The distance of your entity reach", 0.0, 3.0, 6.0));
   Setting assumeBreak = this.registerSetting(new BooleanSetting("AssumeBreak", "Assuming it has been broken", true));
   Setting breakTime = this.registerSetting(new NumberSetting("BreakTime", "Break time", 0.0, 0.7, 2.0, this::isBreakTimeVisible));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting support = this.registerSetting(new NumberSetting("Support", "The maximum number of blocks for helper can place", 0, 2, 8));
   Setting calcDelay = this.registerSetting(new NumberSetting("CalcDelay", "Delay, in ticks, between support calculations", 0, 3, 20, this::isCalcDelayVisible));
   Setting multi = this.registerSetting(new BooleanSetting("Multi", "Allow multiple assignblocks", true, this::isMultiVisible));
   Setting extend = this.registerSetting(new EnumSetting("Extend", "Extends surround (Mining: if the block is being mined)", SurroundAlwaysMiningMode.Disable, SurroundAlwaysMiningMode.values()));
   Setting groundOnly = this.registerSetting(new BooleanSetting("GroundOnly", "Works only when you are standing on blocks", false));
   Setting pauseOnFlying = this.registerSetting(new BooleanSetting("PauseOnFlying", "Pauses the current process while you are flying", false));
   Setting pauseInFluid = this.registerSetting(new BooleanSetting("PauseInFluid", "Pauses the current process while you are swimming", false));
   Setting disableOnYDiff = this.registerSetting(new BooleanSetting("DisableOnYDiff", "Automatically disables when your y level changes", false));
   Setting disableOnJump = this.registerSetting(new BooleanSetting("DisableOnJump", "Automatically disables when you jumping", true));
   Setting disableOnDeath = this.registerSetting(new BooleanSetting("DisableOnDeath", "Toggles off when you die", true));
   private int crystal54;
   private int crystal55;
   private int crystal56;
   private static final long crystal58 = 0L;
   private static final String[] crystal63 = null;
   private static final String[] crystal64 = null;
   private static final Map crystal65 = new HashMap();

   public Surround() {
      super("Surround", "Surrounds you in blocks to prevent massive crystal damage", ModuleCategory.COMBAT, 950);
      INSTANCE = this;
   }

   public static Surround createCrystal37() {
      return INSTANCE;
   }

   @Override
   public void onDisable() {
      if (this.center.getValue() == SurroundNeverOnActivateMode.OnActivate) {
         WorldUtils.setPacket();
      }

      this.crystal54 = 0;
      this.crystal55 = 0;
   }

   @EventListener
   private void computeSurroundBlock7(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!SelfTrap.createCrystal13().isEnabled()) {
         this.createPacket73();
         if ((Boolean)this.disableOnYDiff.getValue() && client.player.prevY < client.player.getY()) {
            this.disable();
         } else if ((Boolean)this.disableOnJump.getValue() && client.player.input.jumping) {
            this.disable();
         } else if (this.crystal54 > 0) {
            this.crystal54--;
         } else {
            if ((Boolean)this.groundOnly.getValue() && !client.player.isOnGround()) {
               ClientWorld surroundBlock73 = client.world;
               BlockPos pos = client.player.getBlockPos();
               if (!(surroundBlock73.getBlockState(pos).getBlock() instanceof LadderBlock)) {
                  return;
               }
            }

            if (!(Boolean)this.pauseOnFlying.getValue() || !client.player.isFallFlying()) {
               if (!(Boolean)this.pauseInFluid.getValue() || !client.player.isInFluid()) {
                  if ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem()) {
                     if (!Blink.isSetting41()) {
                        if (this.center.getValue() == SurroundNeverOnActivateMode.Always) {
                           WorldUtils.setPacket();
                        }

                        this.crystal56 = 0;
                        Set set = crystal62;
                        final Surround surround2 = this;
                        Predicate predicate = new Predicate() {
                           @Override
                           public boolean test(Object tickEntitiesPreEvent) {
                              return surround2.isPosition64((BlockPos)tickEntitiesPreEvent);
                           }
                        };
                        set.removeIf(predicate);
                        set = crystal61;
                        final Surround surround3 = this;
                        Predicate predicate2 = new Predicate() {
                           @Override
                           public boolean test(Object tickEntitiesPreEvent) {
                              return surround3.isPosition61((BlockPos)tickEntitiesPreEvent);
                           }
                        };
                        set.removeIf(predicate2);
                        if (!crystal59.isEmpty()) {
                           set = crystal59;
                           final Surround surround4 = this;
                           Predicate predicate3 = new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return surround4.isPosition61((BlockPos)tickEntitiesPreEvent);
                              }
                           };
                           set.removeIf(predicate3);
                           set = crystal62;
                           final Surround surround5 = this;
                           Predicate predicate4 = new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return surround5.isCrystal39((BlockPos)tickEntitiesPreEvent);
                              }
                           };
                           set.removeIf(predicate4);
                           set = crystal61;
                           final Surround surround6 = this;
                           Predicate predicate5 = new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return surround6.isPosition61((BlockPos)tickEntitiesPreEvent);
                              }
                           };
                           set.removeIf(predicate5);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   boolean isPosition61(BlockPos pos) {
      if (this.crystal56 >= (Integer)this.crystal60.getValue()) {
         return false;
      } else if (this.isCrystal37(pos, false)) {
         this.crystal56++;
         this.crystal54 = (Integer)this.delay.getValue();
         return true;
      } else {
         return false;
      }
   }

   private boolean isCrystal37(BlockPos pos, boolean isCrystal114) {
      BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(pos, (List)this.blocks.getValue(), (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
      PlayerBlockPosHelper playerBlockPosHelper = Managers.breakManager.computeDistance6(pos);
      boolean isCrystal115;
      if ((!(Boolean)this.assumeBreak.getValue() || playerBlockPosHelper == null || !playerBlockPosHelper.stopwatchImpl.hasElapsed((Double)this.breakTime.getValue() * 1000.0) && !playerBlockPosHelper.isPosition66) && !isCrystal114) {
         isCrystal115 = blockPosBlockItemHelper.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      } else {
         isCrystal115 = blockPosBlockItemHelper.isSlot16((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      }

      if ((Boolean)this.protect.getValue() && Managers.antiCheatManager.isEvent10() && (client.world.getBlockState(pos).isReplaceable() || playerBlockPosHelper != null)) {
         Box box = new Box(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1, pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object pos) {
               return Surround.isCrystal38((Entity)pos);
            }
         };
         Iterator surroundBlock74 = client.world.getOtherEntities((Entity)null, box, predicate).iterator();

         while (surroundBlock74.hasNext()) {
            PlacementUtils.isYaw3((Entity)surroundBlock74.next(), (Double)this.breakRange.getValue(), (Boolean)this.rotate.getValue());
         }
      }

      return isCrystal115;
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet event822 = channelRead0Event.getPacket();
         if (event822 instanceof BundleS2CPacket) {
            Iterator event823 = ((BundleS2CPacket)event822).getPackets().iterator();

            while (event823.hasNext()) {
               Packet surroundBlock75 = (Packet)event823.next();
               this.createSurroundBlock15(surroundBlock75);
            }
         } else {
            this.createSurroundBlock15(channelRead0Event.getPacket());
         }
      }
   }

   private void createSurroundBlock15(Packet surroundBlock76) {
      if (this.timing.getValue() == SurroundVanillaSequentialMode.SEQUENTIAL) {
         MinecraftClient surroundBlock77 = client;
         final Packet surroundBlock78 = surroundBlock76;
         final Surround surround2 = this;
         Runnable runnable = new Runnable() {
            @Override
            public void run() {
               surround2.setPacket8(surroundBlock78);
            }
         };
         surroundBlock77.execute(runnable);
      }
   }

   @EventListener
   private void onChannelRead02(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet surroundBlock79 = channelRead0Event.getPacket();
         if (surroundBlock79 instanceof DeathMessageS2CPacket) {
            ClientWorld event824 = client.world;
            int event825 = ((DeathMessageS2CPacket)surroundBlock79).playerId();
            if (event824.getEntityById(event825) == client.player && (Boolean)this.disableOnDeath.getValue()) {
               this.disable();
            }
         }
      }
   }

   private void createPacket73() {
      this.setPosition7();
      List list;
      Iterator position238;
      if ((Boolean)this.standHead.getValue() && !client.player.isCrawling() || (Boolean)this.crawlHead.getValue() && client.player.isCrawling()) {
         BlockPos pos = new Mutable(client.player.getX(), client.player.getBoundingBox().getLengthY() + client.player.getY(), client.player.getZ()).up();
         crystal61.add(pos);
         if (this.isPosition62()) {
            this.computeSurroundBlock8(pos);
         }

         list = WorldUtils.createPosition10(client.player.getPos());
         position238 = list.iterator();

         while (true) {
            if (!position238.hasNext()) {
               this.createSide5();
               int position239;
               if (this.crystal55 > 0) {
                  position239 = this.crystal55 - 1;
               } else {
                  position239 = (Integer)this.calcDelay.getValue();
               }

               this.crystal55 = position239;
               return;
            }

            BlockPos surroundBlock80 = (BlockPos)position238.next();
            if ((Boolean)this.surround.getValue()) {
               Direction[] directions = BoxUtils.position9;
               int surroundBlock81 = directions.length;
               int surroundBlock82 = 0;

               do {
                  Direction direction = directions[surroundBlock82];
                  BlockPos surroundBlock83 = surroundBlock80.offset(direction);
                  if (!list.contains(surroundBlock83)) {
                     this.setSurroundBlock3(surroundBlock83, crystal61, true);
                  }
               } while (++surroundBlock82 < 4);

               List position240 = list;
               BlockPos position241 = surroundBlock80.down();
               if (!position240.contains(position241)) {
                  this.setSurroundBlock3(surroundBlock80.down(), crystal62, false);
               }
               break;
            }

            List position242 = list;
            BlockPos position243 = surroundBlock80.down();
            if (!position242.contains(position243)) {
               this.setSurroundBlock3(surroundBlock80.down(), crystal62, false);
            }
         }
      } else {
         list = WorldUtils.createPosition10(client.player.getPos());
         position238 = list.iterator();
      }

      while (position238.hasNext()) {
         BlockPos surroundBlock84 = (BlockPos)position238.next();
         if ((Boolean)this.surround.getValue()) {
            Direction[] directions2 = BoxUtils.position9;
            int surroundBlock85 = directions2.length;
            int surroundBlock86 = 0;
            if (0 < 4) {
               do {
                  Direction surroundBlock87 = directions2[surroundBlock86];
                  BlockPos surroundBlock88 = surroundBlock84.offset(surroundBlock87);
                  if (!list.contains(surroundBlock88)) {
                     this.setSurroundBlock3(surroundBlock88, crystal61, true);
                  }
               } while (++surroundBlock86 < 4);

               List position244 = list;
               BlockPos position245 = surroundBlock84.down();
               if (!position244.contains(position245)) {
                  this.setSurroundBlock3(surroundBlock84.down(), crystal62, false);
               }
               continue;
            }
         }

         List position246 = list;
         BlockPos position247 = surroundBlock84.down();
         if (!position246.contains(position247)) {
            this.setSurroundBlock3(surroundBlock84.down(), crystal62, false);
         }
      }

      this.createSide5();
      int position248;
      if (this.crystal55 > 0) {
         position248 = this.crystal55 - 1;
      } else {
         position248 = (Integer)this.calcDelay.getValue();
      }

      this.crystal55 = position248;
   }

   private void setPosition7() {
      crystal61.clear();
      crystal59.clear();
      crystal62.clear();
      if (this.crystal55 <= 0) {
         crystal57.clear();
      }
   }

   private void setSurroundBlock3(BlockPos pos, Set set, boolean isSurroundBlock25) {
      set.add(pos);
      if (isSurroundBlock25
         && (this.extend.getValue() == SurroundAlwaysMiningMode.Always || Managers.breakManager.isDistance10(pos) && this.extend.getValue() == SurroundAlwaysMiningMode.Mining)) {
         this.getSurroundBlock(pos);
      }

      if (this.isPosition62()) {
         this.computeSurroundBlock8(pos);
      }
   }

   private void getSurroundBlock(BlockPos pos) {
      Direction[] directions = BoxUtils.position9;
      int position249 = directions.length;
      int position250 = 0;

      do {
         Direction direction = directions[position250];
         BlockPos position251 = pos.offset(direction);
         this.setSurroundBlock3(position251, crystal61, false);
      } while (++position250 < 4);

      this.setSurroundBlock3(pos.up(), crystal61, false);
   }

   private boolean isPosition62() {
      boolean isSurroundBlock26;
      if (this.crystal55 <= 0 && (Integer)this.support.getValue() > 0) {
         isSurroundBlock26 = true;
      } else {
         isSurroundBlock26 = false;
      }

      return isSurroundBlock26;
   }

   private void computeSurroundBlock8(BlockPos pos) {
      if (client.world.getBlockState(pos).getBlock() != Blocks.BEDROCK) {
         if (PlacementUtils.computePosition3(pos, (Double)this.placeRange.getValue()) == null) {
            double surroundBlock89 = (Double)this.placeRange.getValue();
            int surroundBlock90 = (Integer)this.support.getValue();
            double surroundBlock91 = surroundBlock89;
            List list = PlacementUtils.createPosition4(pos, surroundBlock91, surroundBlock90);
            if (this.isPosition63(list)) {
               crystal57.add(list);
            }
         }
      }
   }

   private boolean isPosition63(List list) {
      boolean isPosition82;
      if (!list.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)list.getLast()).getPos())) {
         isPosition82 = true;
      } else {
         isPosition82 = false;
      }

      return isPosition82;
   }

   private void createSide5() {
      if (!crystal57.isEmpty()) {
         if ((Boolean)this.multi.getValue()) {
            Iterator side14 = crystal57.iterator();

            while (side14.hasNext()) {
               List list = (List)side14.next();
               Set side15 = crystal59;
               Stream side16 = list.stream();
               Function function2 = new Function() {
                  @Override
                  public Object apply(Object side17) {
                     return ((PosNeedPlaceSide)side17).getPos();
                  }
               };
               Stream stream2 = side16;
               side15 = side15;
               side16 = stream2.map(function2);
               Supplier supplier = HashSet::new;
               stream2 = side16;
               Set set = side15;
               Stream stream3 = stream2;
               Collector collector = Collectors.toCollection(supplier);
               Collection collection = (Collection)stream3.collect(collector);
               set.addAll(collection);
            }
         } else {
            Stream stream4 = crystal57.stream();
            ToIntFunction toIntFunction = new ToIntFunction() {
               @Override
               public int applyAsInt(Object surroundBlock92) {
                  return ((List)surroundBlock92).size();
               }
            };
            stream4 = stream4;
            Comparator comparator = Comparator.comparingInt(toIntFunction);
            Optional optional = stream4.min(comparator);
            Consumer consumer = new Consumer() {
               @Override
               public void accept(Object surroundBlock93) {
                  Surround.createSurroundBlock16((List)surroundBlock93);
               }
            };
            optional.ifPresent(consumer);
         }
      }
   }

   static void createSurroundBlock16(List list) {
      Set surroundBlock94 = crystal59;
      Stream surroundBlock95 = list.stream();
      Function function2 = new Function() {
         @Override
         public Object apply(Object function2) {
            return ((PosNeedPlaceSide)function2).getPos();
         }
      };
      Stream stream2 = surroundBlock95;
      surroundBlock94 = surroundBlock94;
      surroundBlock95 = stream2.map(function2);
      Supplier supplier = HashSet::new;
      stream2 = surroundBlock95;
      Set set = surroundBlock94;
      Stream stream3 = stream2;
      Collector collector = Collectors.toCollection(supplier);
      Collection collection = (Collection)stream3.collect(collector);
      set.addAll(collection);
   }

   void setPacket8(Packet crystal386) {
      if (crystal386 instanceof BlockUpdateS2CPacket && (Boolean)this.broke.getValue()) {
         BlockPos pos = ((BlockUpdateS2CPacket)crystal386).getPos();
         if (crystal61.contains(pos) && ((BlockUpdateS2CPacket)crystal386).getState().isReplaceable()) {
            this.isCrystal37(pos, true);
         }
      }

      if (crystal386 instanceof ExplosionS2CPacket && (Boolean)this.explosions.getValue()) {
         BlockPos crystal387 = BlockPos.ofFloored(((ExplosionS2CPacket)crystal386).getX(), ((ExplosionS2CPacket)crystal386).getY(), ((ExplosionS2CPacket)crystal386).getZ());
         if (crystal61.contains(crystal387)) {
            this.isPosition61(crystal387);
         }
      }

      if (crystal386 instanceof EntitySpawnS2CPacket && ((EntitySpawnS2CPacket)crystal386).getEntityType().equals(EntityType.END_CRYSTAL) && (Boolean)this.spawn.getValue()) {
         Iterator crystal388 = crystal61.iterator();

         while (crystal388.hasNext()) {
            BlockPos crystal389 = (BlockPos)crystal388.next();
            BlockPos crystal390 = crystal389;
            BlockPos crystal391 = BlockPos.ofFloored(((EntitySpawnS2CPacket)crystal386).getX(), ((EntitySpawnS2CPacket)crystal386).getY(), ((EntitySpawnS2CPacket)crystal386).getZ());
            if (crystal390.equals(crystal391) && this.isPosition61(crystal389)) {
               break;
            }
         }
      }
   }

   static boolean isCrystal38(Entity crystal392) {
      boolean isCrystal116;
      if (crystal392 instanceof EndCrystalEntity && Vec3dEntityUtils.getConfig6(client.player, crystal392.getPos(), true) < WorldUtils.computeDamage()) {
         isCrystal116 = true;
      } else {
         isCrystal116 = false;
      }

      return isCrystal116;
   }

   boolean isCrystal39(BlockPos pos) {
      if ((Boolean)this.mineDownward.getValue()) {
         BlockPos position252 = WorldUtils.createPosition8(client.player, false).down();
         if (pos.equals(position252) && Managers.breakManager.isPosition22(pos)) {
            return false;
         }
      }

      return this.isPosition61(pos);
   }

   boolean isPosition64(BlockPos pos) {
      if ((Boolean)this.mineDownward.getValue()) {
         BlockPos position253 = WorldUtils.createPosition8(client.player, false).down();
         if (pos.equals(position253) && Managers.breakManager.isPosition22(pos)) {
            return false;
         }
      }

      return this.isPosition61(pos);
   }

   private Boolean isMultiVisible() {
      boolean isPosition83;
      if ((Integer)this.support.getValue() > 0) {
         isPosition83 = true;
      } else {
         isPosition83 = false;
      }

      return isPosition83;
   }

   private Boolean isCalcDelayVisible() {
      boolean prevIsDelay;
      if ((Integer)this.support.getValue() > 0) {
         prevIsDelay = true;
      } else {
         prevIsDelay = false;
      }

      return prevIsDelay;
   }

   private Boolean isBreakTimeVisible() {
      return (Boolean)this.assumeBreak.getValue();
   }

   private Boolean isBrokeVisible() {
      boolean isSurroundBlock27;
      if (this.timing.getValue() == SurroundVanillaSequentialMode.SEQUENTIAL) {
         isSurroundBlock27 = true;
      } else {
         isSurroundBlock27 = false;
      }

      return isSurroundBlock27;
   }

   private Boolean isSpawnVisible() {
      boolean isSurroundBlock28;
      if (this.timing.getValue() == SurroundVanillaSequentialMode.SEQUENTIAL) {
         isSurroundBlock28 = true;
      } else {
         isSurroundBlock28 = false;
      }

      return isSurroundBlock28;
   }

   private Boolean isExplosionsVisible() {
      boolean isSurroundBlock29;
      if (this.timing.getValue() == SurroundVanillaSequentialMode.SEQUENTIAL) {
         isSurroundBlock29 = true;
      } else {
         isSurroundBlock29 = false;
      }

      return isSurroundBlock29;
   }
}
