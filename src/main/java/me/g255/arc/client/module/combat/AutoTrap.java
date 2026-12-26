package me.g255.arc.client.module.combat;

import com.google.common.collect.Lists;
import java.io.UnsupportedEncodingException;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.invoke.MethodHandles.Lookup;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.spec.InvalidKeySpecException;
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
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Box;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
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
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.utils.world.PlayerBlockPosHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.HashMap;

public final class AutoTrap extends Multitask {
   private static final List currentSurroundBlock = new ArrayList();
   private static final Set lastSurroundBlock = new LinkedHashSet();
   private static final Set crystal21 = new LinkedHashSet();
   private static final Set crystal22 = new LinkedHashSet();
   private static final Set crystal23 = new LinkedHashSet();
   private static AutoTrap INSTANCE;
   Setting multitask = this.registerSetting(new BooleanSetting("Multitask", "Allows placing while eating", true));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay, in ticks, between placements", 0, 2, 20));
   Setting crystal20 = this.registerSetting(new NumberSetting("BPT", "in places, number of blocks", 1, 1, 8));
   Setting blocks = this.registerSetting(new BlockListSetting("Blocks", "What blocks to use for trap", Blocks.OBSIDIAN));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotates to block before placing", false));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystals when placing blocks", true));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "The distance of your entity reach", 0.0, 3.0, 6.0));
   Setting assumeBreak = this.registerSetting(new BooleanSetting("AssumeBreak", "Assuming it has been broken", true));
   Setting breakTime = this.registerSetting(new NumberSetting("BreakTime", "Break time", 0.0, 0.7, 2.0, this::isBreakTimeVisible));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting protect = this.registerSetting(new BooleanSetting("Protect", "Attempts to break crystals around surround positions to prevent surround break", true));
   Setting support = this.registerSetting(new NumberSetting("Support", "The maximum number of blocks for helper can place", 0, 2, 8));
   Setting calcDelay = this.registerSetting(new NumberSetting("CalcDelay", "Delay, in ticks, between support calculations", 0, 3, 20, this::isCalcDelayVisible));
   Setting multi = this.registerSetting(new BooleanSetting("Multi", "Allow multiple assignblocks", true, this::isMultiVisible));
   Setting standHead = this.registerSetting(new BooleanSetting("StandHead", "Place a block at targets head", true));
   Setting crawlHead = this.registerSetting(new BooleanSetting("CrawlHead", "Place a block at targets head", true));
   Setting crystal24 = this.registerSetting(new BooleanSetting("Feet", "Place a block at targets feet", true));
   Setting chest = this.registerSetting(new BooleanSetting("Chest", "Place a block at targets chest", true));
   Setting antiStep = this.registerSetting(new BooleanSetting("AntiStep", "Prevents target from stepping out of the trap", false));
   Setting floor = this.registerSetting(new BooleanSetting("Floor", "Place a block at targets floor", false));
   int crystal19;
   private int setting36;
   private int setting37;
   private static final long setting38 = 0L;
   private static final String[] setting39 = null;
   private static final String[] setting40 = null;
   private static final Map setting41 = new HashMap();

   public AutoTrap() {
      super("AutoTrap", "Fully traps enemies with blocks", ModuleCategory.COMBAT, 900);
      INSTANCE = this;
   }

   public static AutoTrap of() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      this.setting37 = 0;
   }

   @EventListener
   public void computeEvent87(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!Blink.isSetting41()) {
         if ((Boolean)this.multitask.getValue() || !client.player.isUsingItem()) {
            PlayerEntity event769 = this.createRange6();
            if (event769 != null) {
               this.createPosition49(event769.getBoundingBox(), event769);
               if (this.setting37 > 0) {
                  this.setting37--;
               } else {
                  this.setting37 = (Integer)this.delay.getValue();
                  this.crystal19 = 0;
                  Set event770 = crystal22;
                  final AutoTrap autoTrap = this;
                  Predicate predicate = new Predicate() {
                     @Override
                     public boolean test(Object tickEntitiesPreEvent) {
                        return autoTrap.isPacket24((BlockPos)tickEntitiesPreEvent);
                     }
                  };
                  event770.removeIf(predicate);
                  event770 = crystal23;
                  final AutoTrap autoTrap2 = this;
                  Predicate predicate2 = new Predicate() {
                     @Override
                     public boolean test(Object tickEntitiesPreEvent) {
                        return autoTrap2.isPacket24((BlockPos)tickEntitiesPreEvent);
                     }
                  };
                  event770.removeIf(predicate2);
                  event770 = crystal21;
                  final AutoTrap autoTrap3 = this;
                  Predicate predicate3 = new Predicate() {
                     @Override
                     public boolean test(Object tickEntitiesPreEvent) {
                        return autoTrap3.isPacket24((BlockPos)tickEntitiesPreEvent);
                     }
                  };
                  event770.removeIf(predicate3);
                  if (!lastSurroundBlock.isEmpty()) {
                     event770 = lastSurroundBlock;
                     final AutoTrap autoTrap4 = this;
                     Predicate predicate4 = new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return autoTrap4.isPacket24((BlockPos)tickEntitiesPreEvent);
                        }
                     };
                     event770.removeIf(predicate4);
                     event770 = crystal22;
                     final AutoTrap autoTrap5 = this;
                     Predicate predicate5 = new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return autoTrap5.isPacket24((BlockPos)tickEntitiesPreEvent);
                        }
                     };
                     event770.removeIf(predicate5);
                     event770 = crystal23;
                     final AutoTrap autoTrap6 = this;
                     Predicate predicate6 = new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return autoTrap6.isPacket24((BlockPos)tickEntitiesPreEvent);
                        }
                     };
                     event770.removeIf(predicate6);
                     event770 = crystal21;
                     final AutoTrap autoTrap7 = this;
                     Predicate predicate7 = new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return autoTrap7.isPacket24((BlockPos)tickEntitiesPreEvent);
                        }
                     };
                     event770.removeIf(predicate7);
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet event771 = channelRead0Event.getPacket();
         if (event771 instanceof BundleS2CPacket) {
            Iterator event772 = ((BundleS2CPacket)event771).getPackets().iterator();

            while (event772.hasNext()) {
               Packet event773 = (Packet)event772.next();
               this.computeEvent88(event773);
            }
         } else {
            this.computeEvent88(channelRead0Event.getPacket());
         }
      }
   }

   private void computeEvent88(Packet event774) {
      if (event774 instanceof BlockUpdateS2CPacket) {
         BlockState state = ((BlockUpdateS2CPacket)event774).getState();
         BlockPos pos = ((BlockUpdateS2CPacket)event774).getPos();
         if ((crystal23.contains(pos) || crystal21.contains(pos)) && state.isReplaceable()) {
            this.isCrystal23(pos, true);
         }
      }
   }

   boolean isPacket24(BlockPos pos) {
      if (this.crystal19 >= (Integer)this.crystal20.getValue()) {
         return false;
      } else if (this.isCrystal23(pos, false)) {
         this.crystal19++;
         return true;
      } else {
         return false;
      }
   }

   private boolean isCrystal23(BlockPos pos, boolean isCrystal99) {
      BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(pos, (List)this.blocks.getValue(), (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
      PlayerBlockPosHelper playerBlockPosHelper = Managers.breakManager.computeDistance6(pos);
      boolean isCrystal100;
      if ((!(Boolean)this.assumeBreak.getValue() || playerBlockPosHelper == null || !playerBlockPosHelper.stopwatchImpl.hasElapsed((Double)this.breakTime.getValue() * 1000.0) && !playerBlockPosHelper.isPosition66) && !isCrystal99) {
         isCrystal100 = blockPosBlockItemHelper.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      } else {
         isCrystal100 = blockPosBlockItemHelper.isSlot16((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      }

      if ((Boolean)this.protect.getValue() && Managers.antiCheatManager.isEvent10() && (client.world.getBlockState(pos).isReplaceable() || playerBlockPosHelper != null)) {
         Box box = new Box(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1, pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object pos) {
               return AutoTrap.isCrystal24((Entity)pos);
            }
         };
         Iterator range12 = client.world.getOtherEntities((Entity)null, box, predicate).iterator();

         while (range12.hasNext()) {
            PlacementUtils.isYaw3((Entity)range12.next(), (Double)this.breakRange.getValue(), (Boolean)this.rotate.getValue());
         }
      }

      return isCrystal100;
   }

   private PlayerEntity createRange6() {
      Stream range13 = Lists.newArrayList(client.world.getEntities()).stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object entity35) {
            return AutoTrap.isFriend9((Entity)entity35);
         }
      };
      range13 = range13.filter(predicate);
      final AutoTrap autoTrap = this;
      predicate = new Predicate() {
         @Override
         public boolean test(Object entity36) {
            return autoTrap.isSetting46((Entity)entity36);
         }
      };
      range13 = range13.filter(predicate);
      ToDoubleFunction toDoubleFunction = new ToDoubleFunction() {
         @Override
         public double applyAsDouble(Object box12) {
            return AutoTrap.getSetting38((Entity)box12);
         }
      };
      range13 = range13;
      Comparator comparator = Comparator.comparingDouble(toDoubleFunction);
      return (PlayerEntity)range13.min(comparator).orElse(null);
   }

   private void createPosition49(Box box, PlayerEntity position134) {
      this.or();
      List list = WorldUtils.createPosition10(position134.getPos());
      Iterator position135 = list.iterator();

      while (position135.hasNext()) {
         BlockPos pos = (BlockPos)position135.next();
         if ((Boolean)this.standHead.getValue() && !position134.isCrawling() || (Boolean)this.crawlHead.getValue() && position134.isCrawling()) {
            BlockPos position136 = new Mutable((double)pos.getX(), box.getLengthY() + (double)pos.getY(), (double)pos.getZ()).up();
            this.on(position136, crystal22);
            if ((Boolean)this.antiStep.getValue()) {
               this.on(position136.up(), crystal22);
            }

            if (this.isSide3()) {
               this.setSurroundBlock2(position136);
            }
         }

         if ((Boolean)this.floor.getValue() && !list.contains(pos.down())) {
            this.on(pos.down(), crystal23);
         }

         if ((Boolean)this.crystal24.getValue()) {
            Direction[] directions = BoxUtils.position9;

            for (int index94 = 0; index94 < directions.length; index94++) {
               BlockPos position137 = pos.offset(directions[index94]);
               if (!list.contains(position137)) {
                  this.on(position137, crystal21);
               }
            }
         }

         if ((Boolean)this.chest.getValue()) {
            Direction[] directions2 = BoxUtils.position9;

            for (int index95 = 0; index95 < directions2.length; index95++) {
               BlockPos position138 = pos.offset(directions2[index95]);
               if (!list.contains(position138)) {
                  this.on(position138.up(), crystal21);
               }
            }
         }
      }

      this.createValue62();
      this.setting36 = this.setting36 > 0 ? this.setting36 - 1 : (Integer)this.calcDelay.getValue();
   }

   private void on(BlockPos pos, Set set) {
      set.add(pos);
      if (this.isSide3()) {
         this.setSurroundBlock2(pos);
      }
   }

   private void setSurroundBlock2(BlockPos pos) {
      if (client.world.getBlockState(pos).getBlock() != Blocks.BEDROCK) {
         if (PlacementUtils.computePosition3(pos, (Double)this.placeRange.getValue()) == null) {
            double surroundBlock49 = (Double)this.placeRange.getValue();
            int surroundBlock50 = (Integer)this.support.getValue();
            double surroundBlock51 = surroundBlock49;
            List list = PlacementUtils.createPosition4(pos, surroundBlock51, surroundBlock50);
            if (this.isPosition53(list)) {
               currentSurroundBlock.add(list);
            }
         }
      }
   }

   private boolean isPosition53(List list) {
      boolean isPosition77;
      if (!list.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)list.getLast()).getPos())) {
         isPosition77 = true;
      } else {
         isPosition77 = false;
      }

      return isPosition77;
   }

   private boolean isSide3() {
      boolean otherIsSide;
      if (this.setting36 <= 0 && (Integer)this.support.getValue() > 0) {
         otherIsSide = true;
      } else {
         otherIsSide = false;
      }

      return otherIsSide;
   }

   private void or() {
      crystal21.clear();
      lastSurroundBlock.clear();
      crystal23.clear();
      crystal22.clear();
      if (this.setting36 <= 0) {
         currentSurroundBlock.clear();
      }
   }

   private void createValue62() {
      if (!currentSurroundBlock.isEmpty()) {
         if ((Boolean)this.multi.getValue()) {
            Iterator side2 = currentSurroundBlock.iterator();

            while (side2.hasNext()) {
               List list = (List)side2.next();
               Set side3 = lastSurroundBlock;
               Stream side4 = list.stream();
               Function function2 = new Function() {
                  @Override
                  public Object apply(Object side5) {
                     return ((PosNeedPlaceSide)side5).getPos();
                  }
               };
               Stream stream2 = side4;
               side3 = side3;
               side4 = stream2.map(function2);
               Supplier supplier = HashSet::new;
               stream2 = side4;
               Set set = side3;
               Stream stream3 = stream2;
               Collector collector = Collectors.toCollection(supplier);
               Collection collection = (Collection)stream3.collect(collector);
               set.addAll(collection);
            }
         } else {
            Stream stream4 = currentSurroundBlock.stream();
            ToIntFunction toIntFunction = new ToIntFunction() {
               @Override
               public int applyAsInt(Object index96) {
                  return ((List)index96).size();
               }
            };
            stream4 = stream4;
            Comparator comparator = Comparator.comparingInt(toIntFunction);
            Optional optional = stream4.min(comparator);
            Consumer consumer = new Consumer() {
               @Override
               public void accept(Object index97) {
                  AutoTrap.createSide4((List)index97);
               }
            };
            optional.ifPresent(consumer);
         }
      }
   }

   public boolean isFlag57() {
      boolean isFlag112;
      if (lastSurroundBlock.isEmpty() && crystal21.isEmpty() && crystal23.isEmpty() && crystal22.isEmpty()) {
         isFlag112 = false;
      } else {
         isFlag112 = true;
      }

      return isFlag112;
   }

   static void createSide4(List list) {
      Set side6 = lastSurroundBlock;
      Stream side7 = list.stream();
      Function function2 = new Function() {
         @Override
         public Object apply(Object function2) {
            return ((PosNeedPlaceSide)function2).getPos();
         }
      };
      Stream stream2 = side7;
      side6 = side6;
      side7 = stream2.map(function2);
      Supplier supplier = HashSet::new;
      stream2 = side7;
      Set set = side6;
      Stream stream3 = stream2;
      Collector collector = Collectors.toCollection(supplier);
      Collection collection = (Collection)stream3.collect(collector);
      set.addAll(collection);
   }

   static double getSetting38(Entity setting311) {
      return client.player.squaredDistanceTo(setting311);
   }

   boolean isSetting46(Entity setting312) {
      boolean isSetting118;
      if (client.player.squaredDistanceTo(setting312) <= ((NumberSetting)this.placeRange).computeConfig9()) {
         isSetting118 = true;
      } else {
         isSetting118 = false;
      }

      return isSetting118;
   }

   static boolean isFriend9(Entity friend22) {
      boolean isCrystal101;
      if (friend22 instanceof PlayerEntity && friend22.isAlive() && client.player != friend22 && !Managers.friendManager.isColor23(friend22.getName())) {
         isCrystal101 = true;
      } else {
         isCrystal101 = false;
      }

      return isCrystal101;
   }

   static boolean isCrystal24(Entity crystal274) {
      return crystal274 instanceof EndCrystalEntity && Vec3dEntityUtils.getConfig6(client.player, crystal274.getPos(), false) < (double)WorldUtils.computeDamage();
   }

   private Boolean isMultiVisible() {
      boolean isCrystal102;
      if ((Integer)this.support.getValue() > 0) {
         isCrystal102 = true;
      } else {
         isCrystal102 = false;
      }

      return isCrystal102;
   }

   private Boolean isCalcDelayVisible() {
      boolean nextIsDelay;
      if ((Integer)this.support.getValue() > 0) {
         nextIsDelay = true;
      } else {
         nextIsDelay = false;
      }

      return nextIsDelay;
   }

   private Boolean isBreakTimeVisible() {
      return (Boolean)this.assumeBreak.getValue();
   }

   private static String createSlot(byte[] index98) {
      int index99 = 0;
      int index100;
      char[] index101 = new char[index100 = index98.length];

      for (int index102 = 0; index102 < index100; index102++) {
         int index103;
         if ((index103 = 255 & index98[index102]) < 192) {
            index101[index99++] = (char)index103;
         } else if (index103 < 224) {
            char index104 = (char)((char)(index103 & 31) << 6);
            byte index105 = index98[++index102];
            index104 = (char)(index104 | (char)(index105 & 63));
            index101[index99++] = index104;
         } else if (index102 < index100 - 2) {
            char lastCharacter = (char)((char)(index103 & 15) << '\f');
            byte currentBlock = index98[++index102];
            lastCharacter = (char)(lastCharacter | (char)(currentBlock & 63) << 6);
            currentBlock = index98[++index102];
            lastCharacter = (char)(lastCharacter | (char)(currentBlock & 63));
            index101[index99++] = lastCharacter;
         }
      }

      return new String(index101, 0, index99);
   }

   private static String createThread2(int thread3, long thread4) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int thread5 = thread3 ^ (int)(thread4 & 32767L) ^ 20219;
      if (setting40[thread5] == null) {
         Object[] thread6;
         try {
            Long longValue = Thread.currentThread().threadId();
            thread6 = (Object[])setting41.get(longValue);
            if (thread6 == null) {
               thread6 = new Object[]{Cipher.getInstance("DES/CBC/PKCS5Padding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               setting41.put(longValue, thread6);
            }
         } catch (Exception exception) {
            throw new RuntimeException("me/g255/arc/client/\u0000dE\u200e", exception);
         }

         byte[] thread7 = new byte[8];
         thread7[0] = (byte)(thread4 >>> 56);

         for (int index106 = 1; index106 < 8; index106++) {
            thread7[index106] = (byte)(thread4 << index106 * 8 >>> 56);
         }

         DESKeySpec desKeySpec = new DESKeySpec(thread7);
         SecretKey secretKey = ((SecretKeyFactory)thread6[1]).generateSecret(desKeySpec);
         ((Cipher)thread6[0]).init(2, secretKey, (IvParameterSpec)thread6[2]);
         byte[] lastBlock = setting39[thread5].getBytes("ISO-8859-1");
         setting40[thread5] = createSlot(((Cipher)thread6[0]).doFinal(lastBlock));
      }

      return setting40[thread5];
   }

   private static Object createTarget4(MutableCallSite mutableCallSite, Object[] target12) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int target13 = (Integer)target12[0];
      long target14 = (Long)target12[1];
      String str = createThread2(target13, target14);
      MethodHandle methodHandle = MethodHandles.constant(String.class, str);
      mutableCallSite.setTarget(MethodHandles.dropArguments(methodHandle, 0, int.class, long.class));
      return str;
   }

   private static CallSite createCrystal3(Lookup lookup, String str, MethodType methodType) {
      MutableCallSite mutableCallSite = new MutableCallSite(methodType);

      try {
         MethodHandle methodHandle = lookup.findStatic(AutoTrap.class, "e", MethodType.methodType(Object.class, MutableCallSite.class, Object[].class));
         methodHandle = methodHandle.asCollector(Object[].class, methodType.parameterCount());
         methodHandle = MethodHandles.insertArguments(methodHandle, 0, mutableCallSite);
         mutableCallSite.setTarget(MethodHandles.explicitCastArguments(methodHandle, methodType));
      } catch (Exception exception) {
         throw new RuntimeException("me/g255/arc/client/\u0000dE\u200e : " + str + " : " + methodType, exception);
      }

      return mutableCallSite;
   }
}
