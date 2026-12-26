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
import me.g255.arc.client.model.combat.SelfTrapAlwaysMiningMode;
import me.g255.arc.client.model.combat.SelfTrapNeverOnActivateMode;
import me.g255.arc.client.model.combat.SelfTrapOption;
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
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.HashMap;

public class SelfTrap extends Multitask {
   private static final List crystal44 = new ArrayList();
   private static final Set crystal46 = new LinkedHashSet();
   private static final Set crystal48 = new LinkedHashSet();
   private static final Set crystal49 = new LinkedHashSet();
   private static SelfTrap INSTANCE;
   Setting timing = this.registerSetting(new EnumSetting("Timing", "Timing for replacing blocks", SelfTrapOption.SELFTRAPOPTION, SelfTrapOption.values()));
   Setting explosions = this.registerSetting(new BooleanSetting("Explosions", "Pre places before explosions", false, this::isExplosionsVisible));
   Setting spawn = this.registerSetting(new BooleanSetting("Spawn", "Pre places before end crystal spawn", false, this::isSpawnVisible));
   Setting broke = this.registerSetting(new BooleanSetting("Broke", "Pre places when block broke", false, this::isBrokeVisible));
   Setting surround = this.registerSetting(new BooleanSetting("Surround", "Surround your self", true));
   Setting crystal53 = this.registerSetting(new BooleanSetting("Trap", "Trap your self", false));
   Setting standHead = this.registerSetting(new BooleanSetting("StandHead", "Trap your head when you standing", false));
   Setting crawlHead = this.registerSetting(new BooleanSetting("CrawlHead", "Trap your head when you crawling", false));
   Setting mineDownward = this.registerSetting(new BooleanSetting("MineDownward", "Allow you to mine down", false));
   Setting blocks = this.registerSetting(new BlockListSetting("Blocks", "What blocks to use for surround", Blocks.OBSIDIAN, Blocks.ENDER_CHEST));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay, in ticks, between placements", 0, 2, 20));
   Setting crystal47 = this.registerSetting(new NumberSetting("BPT", "in places, number of blocks", 1, 1, 8));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting center = this.registerSetting(new EnumSetting("Center", "Teleports you to the center of the block", SelfTrapNeverOnActivateMode.OnActivate, SelfTrapNeverOnActivateMode.values()));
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
   Setting multi = this.registerSetting(new BooleanSetting("Multi", "Allow multiple assignblocks", false, this::isMultiVisible));
   Setting extend = this.registerSetting(new EnumSetting("Extend", "Extends surround (Mining: if the block is being mined)", SelfTrapAlwaysMiningMode.Disable, SelfTrapAlwaysMiningMode.values()));
   Setting trapExtend = this.registerSetting(new EnumSetting("TrapExtend", "Extends trap (Mining: if the block is being mined)", SelfTrapAlwaysMiningMode.Disable, SelfTrapAlwaysMiningMode.values()));
   Setting groundOnly = this.registerSetting(new BooleanSetting("GroundOnly", "Works only when you are standing on blocks", false));
   Setting pauseOnFlying = this.registerSetting(new BooleanSetting("PauseOnFlying", "Pauses the current process while you are flying", false));
   Setting pauseInFluid = this.registerSetting(new BooleanSetting("PauseInFluid", "Pauses the current process while you are swimming", false));
   Setting disableOnYDiff = this.registerSetting(new BooleanSetting("DisableOnYDiff", "Automatically disables when your y level changes", false));
   Setting disableOnJump = this.registerSetting(new BooleanSetting("DisableOnJump", "Automatically disables when you jumping", true));
   Setting disableOnDeath = this.registerSetting(new BooleanSetting("DisableOnDeath", "Toggles off when you die", true));
   private int crystal41;
   private int crystal42;
   private int crystal43;
   private static final long crystal45 = 0L;
   private static final String[] crystal50 = null;
   private static final String[] crystal51 = null;
   private static final Map crystal52 = new HashMap();

   public SelfTrap() {
      super("SelfTrap", "Surrounds you in blocks to prevent massive crystal damage", ModuleCategory.COMBAT, 950);
      INSTANCE = this;
   }

   public static SelfTrap createCrystal13() {
      return INSTANCE;
   }

   @Override
   public void onDisable() {
      if (client.player != null) {
         if (this.center.getValue() == SelfTrapNeverOnActivateMode.OnActivate) {
            WorldUtils.setPacket();
         }

         this.crystal41 = 0;
         this.crystal42 = 0;
      }
   }

   @EventListener
   private void computeEvent49(TickEntitiesPreEvent tickEntitiesPreEvent) {
      this.createPacket30();
      if ((Boolean)this.disableOnYDiff.getValue() && client.player.prevY < client.player.getY()) {
         this.disable();
      } else if ((Boolean)this.disableOnJump.getValue() && client.player.input.jumping) {
         this.disable();
      } else if (this.crystal41 > 0) {
         this.crystal41--;
      } else {
         if ((Boolean)this.groundOnly.getValue() && !client.player.isOnGround()) {
            ClientWorld setting360 = client.world;
            BlockPos pos = client.player.getBlockPos();
            if (!(setting360.getBlockState(pos).getBlock() instanceof LadderBlock)) {
               return;
            }
         }

         if (!(Boolean)this.pauseOnFlying.getValue() || !client.player.isFallFlying()) {
            if (!(Boolean)this.pauseInFluid.getValue() || !client.player.isInFluid()) {
               if ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem()) {
                  if (!Blink.isSetting41()) {
                     if (this.center.getValue() == SelfTrapNeverOnActivateMode.Always) {
                        WorldUtils.setPacket();
                     }

                     this.crystal43 = 0;
                     Set set = crystal49;
                     final SelfTrap selfTrap = this;
                     Predicate predicate = new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return selfTrap.isPosition38((BlockPos)tickEntitiesPreEvent);
                        }
                     };
                     set.removeIf(predicate);
                     set = crystal48;
                     final char event800 = 11465;
                     final int event801 = 1641317894;
                     final SelfTrap selfTrap2 = this;
                     Predicate predicate2 = new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return selfTrap2.isSlot6(event801, event800, (BlockPos)tickEntitiesPreEvent);
                        }
                     };
                     set.removeIf(predicate2);
                     if (!crystal46.isEmpty()) {
                        set = crystal46;
                        final char event802 = 11465;
                        final int event803 = 1641317894;
                        final SelfTrap selfTrap3 = this;
                        Predicate predicate3 = new Predicate() {
                           @Override
                           public boolean test(Object tickEntitiesPreEvent) {
                              return selfTrap3.isSlot6(event803, event802, (BlockPos)tickEntitiesPreEvent);
                           }
                        };
                        set.removeIf(predicate3);
                        set = crystal49;
                        final SelfTrap selfTrap4 = this;
                        Predicate predicate4 = new Predicate() {
                           @Override
                           public boolean test(Object tickEntitiesPreEvent) {
                              return selfTrap4.isCrystal12((BlockPos)tickEntitiesPreEvent);
                           }
                        };
                        set.removeIf(predicate4);
                        set = crystal48;
                        final char event804 = 11465;
                        final int event805 = 1641317894;
                        final SelfTrap selfTrap5 = this;
                        Predicate predicate5 = new Predicate() {
                           @Override
                           public boolean test(Object tickEntitiesPreEvent) {
                              return selfTrap5.isSlot6(event805, event804, (BlockPos)tickEntitiesPreEvent);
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

   boolean isSlot6(int slot323, char slot324, BlockPos pos) {
      if (this.crystal43 < ((Integer)this.crystal47.getValue()).intValue() && this.isCrystal10(pos, false)) {
         this.crystal43++;
         this.crystal41 = ((Integer)this.delay.getValue()).intValue();
         return true;
      }

      return false;
   }

   private boolean isCrystal10(BlockPos pos, boolean isCrystal111) {
      BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(pos, (List)this.blocks.getValue(), (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
      PlayerBlockPosHelper playerBlockPosHelper = Managers.breakManager.computeDistance6(pos);
      boolean isCrystal112;
      if ((!(Boolean)this.assumeBreak.getValue() || playerBlockPosHelper == null || !playerBlockPosHelper.stopwatchImpl.hasElapsed((Double)this.breakTime.getValue() * 1000.0) && !playerBlockPosHelper.isPosition66) && !isCrystal111) {
         isCrystal112 = blockPosBlockItemHelper.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      } else {
         isCrystal112 = blockPosBlockItemHelper.isSlot16((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      }

      if ((Boolean)this.protect.getValue() && Managers.antiCheatManager.isEvent10() && (client.world.getBlockState(pos).isReplaceable() || playerBlockPosHelper != null)) {
         Box box = new Box(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1, pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object pos) {
               return SelfTrap.isCrystal11((Entity)pos);
            }
         };
         Iterator event806 = client.world.getOtherEntities((Entity)null, box, predicate).iterator();

         while (event806.hasNext()) {
            PlacementUtils.isYaw3((Entity)event806.next(), (Double)this.breakRange.getValue(), (Boolean)this.rotate.getValue());
         }
      }

      return isCrystal112;
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet event807 = channelRead0Event.getPacket();
         if (event807 instanceof BundleS2CPacket) {
            Iterator event808 = ((BundleS2CPacket)event807).getPackets().iterator();

            while (event808.hasNext()) {
               Packet event809 = (Packet)event808.next();
               this.createEvent33(event809);
            }
         } else {
            this.createEvent33(channelRead0Event.getPacket());
         }
      }
   }

   private void createEvent33(Packet event810) {
      if (this.timing.getValue() == SelfTrapOption.otherSELFTRAPOPTION) {
         MinecraftClient event811 = client;
         final Packet event812 = event810;
         final SelfTrap selfTrap = this;
         Runnable runnable = new Runnable() {
            @Override
            public void run() {
               selfTrap.setPacket2(event812);
            }
         };
         event811.execute(runnable);
      }
   }

   @EventListener
   private void onChannelRead02(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet event813 = channelRead0Event.getPacket();
         if (event813 instanceof DeathMessageS2CPacket) {
            ClientWorld event814 = client.world;
            int event815 = ((DeathMessageS2CPacket)event813).playerId();
            if (event814.getEntityById(event815) == client.player && (Boolean)this.disableOnDeath.getValue()) {
               this.disable();
            }
         }
      }
   }

   private void createPacket30() {
      List list;
      label131: {
         this.setPosition6();
         Iterator position218;
         if ((Boolean)this.standHead.getValue() && !client.player.isCrawling() || (Boolean)this.crawlHead.getValue() && client.player.isCrawling()) {
            BlockPos pos = new Mutable(client.player.getX(), client.player.getBoundingBox().getLengthY() + client.player.getY(), client.player.getZ()).up();
            crystal48.add(pos);
            if (this.isPosition36()) {
               this.computeSurroundBlock2(pos);
            }

            list = WorldUtils.createPosition10(client.player.getPos());
            position218 = list.iterator();

            while (true) {
               if (!position218.hasNext()) {
                  break label131;
               }

               BlockPos surroundBlock61 = (BlockPos)position218.next();
               if ((Boolean)this.surround.getValue()) {
                  Direction[] directions = BoxUtils.position9;
                  int surroundBlock62 = directions.length;
                  int surroundBlock63 = 0;

                  do {
                     Direction direction = directions[surroundBlock63];
                     BlockPos surroundBlock64 = surroundBlock61.offset(direction);
                     if (!list.contains(surroundBlock64)) {
                        this.setMineTarget(surroundBlock64, crystal48, true, false);
                     }
                  } while (++surroundBlock63 < 4);

                  List position219 = list;
                  BlockPos position220 = surroundBlock61.down();
                  if (!position219.contains(position220)) {
                     this.setMineTarget(surroundBlock61.down(), crystal49, false, false);
                  }
                  break;
               }

               List position221 = list;
               BlockPos position222 = surroundBlock61.down();
               if (!position221.contains(position222)) {
                  this.setMineTarget(surroundBlock61.down(), crystal49, false, false);
               }
            }
         } else {
            list = WorldUtils.createPosition10(client.player.getPos());
            position218 = list.iterator();
         }

         while (position218.hasNext()) {
            BlockPos surroundBlock65 = (BlockPos)position218.next();
            if ((Boolean)this.surround.getValue()) {
               Direction[] directions2 = BoxUtils.position9;
               int surroundBlock66 = directions2.length;
               int surroundBlock67 = 0;
               if (0 < 4) {
                  do {
                     Direction surroundBlock68 = directions2[surroundBlock67];
                     BlockPos surroundBlock69 = surroundBlock65.offset(surroundBlock68);
                     if (!list.contains(surroundBlock69)) {
                        this.setMineTarget(surroundBlock69, crystal48, true, false);
                     }
                  } while (++surroundBlock67 < 4);

                  List position223 = list;
                  BlockPos position224 = surroundBlock65.down();
                  if (!position223.contains(position224)) {
                     this.setMineTarget(surroundBlock65.down(), crystal49, false, false);
                  }
                  continue;
               }
            }

            List position225 = list;
            BlockPos position226 = surroundBlock65.down();
            if (!position225.contains(position226)) {
               this.setMineTarget(surroundBlock65.down(), crystal49, false, false);
            }
         }
      }

      if ((Boolean)this.crystal53.getValue()) {
         Iterator position227 = list.iterator();

         while (position227.hasNext()) {
            BlockPos position228 = (BlockPos)position227.next();
            Direction[] directions3 = BoxUtils.position9;
            int position229 = directions3.length;

            for (int index129 = 0; index129 < 4; index129++) {
               Direction position230 = directions3[index129];
               BlockPos position231 = position228.offset(position230);
               if (!list.contains(position231)) {
                  this.setMineTarget(position231.up(), crystal48, false, true);
               }
            }
         }
      }

      this.createSide2();
      int position232;
      if (this.crystal42 > 0) {
         position232 = this.crystal42 - 1;
      } else {
         position232 = (Integer)this.calcDelay.getValue();
      }

      this.crystal42 = position232;
   }

   private void setPosition6() {
      crystal48.clear();
      crystal46.clear();
      crystal49.clear();
      if (this.crystal42 <= 0) {
         crystal44.clear();
      }
   }

   private void setMineTarget(BlockPos pos, Set set, boolean isMineTarget6, boolean isMineTarget7) {
      set.add(pos);
      if (isMineTarget6) {
         if (this.extend.getValue() == SelfTrapAlwaysMiningMode.Always || Managers.breakManager.isDistance10(pos) && this.extend.getValue() == SelfTrapAlwaysMiningMode.Mining) {
            this.getMineTarget(pos);
         }
      } else if (isMineTarget7
         && (
            this.trapExtend.getValue() == SelfTrapAlwaysMiningMode.Always
               || Managers.breakManager.isDistance10(pos) && this.trapExtend.getValue() == SelfTrapAlwaysMiningMode.Mining
         )) {
         this.getMineTarget(pos);
      }

      if (this.isPosition36()) {
         this.computeSurroundBlock2(pos);
      }
   }

   private void getMineTarget(BlockPos pos) {
      Direction[] directions = BoxUtils.position9;
      int position233 = directions.length;
      int position234 = 0;

      do {
         Direction direction = directions[position234];
         BlockPos position235 = pos.offset(direction);
         this.setMineTarget(position235, crystal48, false, false);
      } while (++position234 < 4);

      this.setMineTarget(pos.up(), crystal48, false, false);
   }

   private boolean isPosition36() {
      boolean isSurroundBlock24;
      if (this.crystal42 <= 0 && (Integer)this.support.getValue() > 0) {
         isSurroundBlock24 = true;
      } else {
         isSurroundBlock24 = false;
      }

      return isSurroundBlock24;
   }

   private void computeSurroundBlock2(BlockPos pos) {
      if (client.world.getBlockState(pos).getBlock() != Blocks.BEDROCK) {
         if (PlacementUtils.computePosition3(pos, (Double)this.placeRange.getValue()) == null) {
            double surroundBlock70 = (Double)this.placeRange.getValue();
            int surroundBlock71 = (Integer)this.support.getValue();
            double surroundBlock72 = surroundBlock70;
            List list = PlacementUtils.createPosition4(pos, surroundBlock72, surroundBlock71);
            if (this.isPosition37(list)) {
               crystal44.add(list);
            }
         }
      }
   }

   private boolean isPosition37(List list) {
      boolean isPosition80;
      if (!list.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)list.getLast()).getPos())) {
         isPosition80 = true;
      } else {
         isPosition80 = false;
      }

      return isPosition80;
   }

   private void createSide2() {
      if (!crystal44.isEmpty()) {
         if ((Boolean)this.multi.getValue()) {
            Iterator side8 = crystal44.iterator();

            while (side8.hasNext()) {
               List list = (List)side8.next();
               Set side9 = crystal46;
               Stream side10 = list.stream();
               Function function2 = new Function() {
                  @Override
                  public Object apply(Object side11) {
                     return ((PosNeedPlaceSide)side11).getPos();
                  }
               };
               Stream stream2 = side10;
               side9 = side9;
               side10 = stream2.map(function2);
               Supplier supplier = HashSet::new;
               stream2 = side10;
               Set set = side9;
               Stream stream3 = stream2;
               Collector collector = Collectors.toCollection(supplier);
               Collection collection = (Collection)stream3.collect(collector);
               set.addAll(collection);
            }
         } else {
            Stream stream4 = crystal44.stream();
            ToIntFunction toIntFunction = new ToIntFunction() {
               @Override
               public int applyAsInt(Object index130) {
                  return ((List)index130).size();
               }
            };
            stream4 = stream4;
            Comparator comparator = Comparator.comparingInt(toIntFunction);
            Optional optional = stream4.min(comparator);
            Consumer consumer = new Consumer() {
               @Override
               public void accept(Object index131) {
                  SelfTrap.createSide3((List)index131);
               }
            };
            optional.ifPresent(consumer);
         }
      }
   }

   static void createSide3(List list) {
      Set side12 = crystal46;
      Stream side13 = list.stream();
      Function function2 = new Function() {
         @Override
         public Object apply(Object function2) {
            return ((PosNeedPlaceSide)function2).getPos();
         }
      };
      Stream stream2 = side13;
      side12 = side12;
      side13 = stream2.map(function2);
      Supplier supplier = HashSet::new;
      stream2 = side13;
      Set set = side12;
      Stream stream3 = stream2;
      Collector collector = Collectors.toCollection(supplier);
      Collection collection = (Collection)stream3.collect(collector);
      set.addAll(collection);
   }

   void setPacket2(Packet crystal379) {
      if (crystal379 instanceof BlockUpdateS2CPacket && (Boolean)this.broke.getValue()) {
         BlockPos pos = ((BlockUpdateS2CPacket)crystal379).getPos();
         if (crystal48.contains(pos) && ((BlockUpdateS2CPacket)crystal379).getState().isReplaceable()) {
            this.isCrystal10(pos, true);
         }
      }

      if (crystal379 instanceof ExplosionS2CPacket && (Boolean)this.explosions.getValue()) {
         BlockPos crystal380 = BlockPos.ofFloored(((ExplosionS2CPacket)crystal379).getX(), ((ExplosionS2CPacket)crystal379).getY(), ((ExplosionS2CPacket)crystal379).getZ());
         if (crystal48.contains(crystal380)) {
            this.isSlot6(1641317894, 'ⳉ', crystal380);
         }
      }

      if (crystal379 instanceof EntitySpawnS2CPacket && ((EntitySpawnS2CPacket)crystal379).getEntityType().equals(EntityType.END_CRYSTAL) && (Boolean)this.spawn.getValue()) {
         Iterator crystal381 = crystal48.iterator();

         while (crystal381.hasNext()) {
            BlockPos crystal382 = (BlockPos)crystal381.next();
            BlockPos crystal383 = crystal382;
            BlockPos crystal384 = BlockPos.ofFloored(((EntitySpawnS2CPacket)crystal379).getX(), ((EntitySpawnS2CPacket)crystal379).getY(), ((EntitySpawnS2CPacket)crystal379).getZ());
            if (crystal383.equals(crystal384) && this.isSlot6(1641317894, 'ⳉ', crystal382)) {
               break;
            }
         }
      }
   }

   static boolean isCrystal11(Entity crystal385) {
      boolean isCrystal113;
      if (crystal385 instanceof EndCrystalEntity && Vec3dEntityUtils.getConfig6(client.player, crystal385.getPos(), true) < WorldUtils.computeDamage()) {
         isCrystal113 = true;
      } else {
         isCrystal113 = false;
      }

      return isCrystal113;
   }

   boolean isCrystal12(BlockPos pos) {
      if ((Boolean)this.mineDownward.getValue()) {
         BlockPos position236 = WorldUtils.createPosition8(client.player, false).down();
         if (pos.equals(position236) && Managers.breakManager.isPosition22(pos)) {
            return false;
         }
      }

      return this.isSlot6(1641317894, 'ⳉ', pos);
   }

   boolean isPosition38(BlockPos pos) {
      if ((Boolean)this.mineDownward.getValue()) {
         BlockPos position237 = WorldUtils.createPosition8(client.player, false).down();
         if (pos.equals(position237) && Managers.breakManager.isPosition22(pos)) {
            return false;
         }
      }

      return this.isSlot6(1641317894, 'ⳉ', pos);
   }

   private Boolean isMultiVisible() {
      boolean isPosition81;
      if ((Integer)this.support.getValue() > 0) {
         isPosition81 = true;
      } else {
         isPosition81 = false;
      }

      return isPosition81;
   }

   private Boolean isCalcDelayVisible() {
      boolean targetIsDelay;
      if ((Integer)this.support.getValue() > 0) {
         targetIsDelay = true;
      } else {
         targetIsDelay = false;
      }

      return targetIsDelay;
   }

   private Boolean isBreakTimeVisible() {
      return (Boolean)this.assumeBreak.getValue();
   }

   private Boolean isBrokeVisible() {
      boolean isFlag115;
      if (this.timing.getValue() == SelfTrapOption.otherSELFTRAPOPTION) {
         isFlag115 = true;
      } else {
         isFlag115 = false;
      }

      return isFlag115;
   }

   private Boolean isSpawnVisible() {
      boolean isFlag116;
      if (this.timing.getValue() == SelfTrapOption.otherSELFTRAPOPTION) {
         isFlag116 = true;
      } else {
         isFlag116 = false;
      }

      return isFlag116;
   }

   private Boolean isExplosionsVisible() {
      boolean isFlag117;
      if (this.timing.getValue() == SelfTrapOption.otherSELFTRAPOPTION) {
         isFlag117 = true;
      } else {
         isFlag117 = false;
      }

      return isFlag117;
   }
}
