package me.g255.arc.client.utils.world;

import java.util.Iterator;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import me.g255.arc.client.api.SlotSwapStrategy;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.world.BlockPosEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.NoneNormalMode;
import me.g255.arc.client.model.network.DisablerNewDisablerMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.module.combat.MainHand;
import me.g255.arc.client.module.combat.Penetrate;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackPlayerUtils;
import me.g255.arc.client.eventbus.EventBusImpl;

public class BlockPosPlayerHelper {
   public BlockPos pos;
   public float module175;
   public float module176;
   public float module177;
   public boolean isModule101;
   public boolean isSetting104;
   public ItemStack stack;
   public int event134;
   public int tempSlot;
   public int config6;
   public BlockState state;
   public int config7;
   public int setting109;
   public int setting110;
   public boolean newIsSlot;
   public double newSlot;
   final BlockPosBoxMultitask blockPosBoxMultitask;
   public static boolean tempIsSlot;
   /** 防假切：切镐子前玩家原来的快捷栏槽位 */
   private int fakeOriginalSlot = -1;
   /** 防假切：当前切过去的镐子槽位 */
   private int fakePickSlot = -1;

   public BlockPosPlayerHelper(BlockPosBoxMultitask blockPosBoxMultitask2, BlockPos slot655, int slot656, float slot657) {
      this.blockPosBoxMultitask = blockPosBoxMultitask2;
      this.pos = slot655;
      this.event134 = slot656;
      this.module175 = slot657;
   }

   public void createSetting133() {
      // 塞锚标签格：包挖停手并中止服务端挖掘进度，别把刚塞的锚误挖掉
      if ((Boolean)this.blockPosBoxMultitask.penetrateCompat.getValue() && Penetrate.isProtectedAnchor(this.pos)
         && ConfigContainer.client.world.getBlockState(this.pos).getBlock() instanceof RespawnAnchorBlock) {
         this.restoreFakeSwitch();
         if (this.isSetting104) {
            Direction direction = PlacementUtils.computeDistance(this.pos, (Double)this.blockPosBoxMultitask.numberSetting2.getValue());
            final Direction abortDirection = direction == null ? Direction.UP : direction;
            final BlockPos abortPos = this.pos;
            Managers.serverManager.sendSequencedPacket(sequence -> new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, abortPos, abortDirection, sequence));
            this.isSetting104 = false;
         }
         this.module177 = 0.0F;
         this.module176 = 0.0F;
         this.isModule101 = true;
         this.config7 = 0;
         this.setting109 = 0;
         return;
      }

      // 方块已经没了（被挖掉 / 被替换）：防假切必须恢复，避免镐子留在手上
      if (ConfigContainer.client.world.getBlockState(this.pos).isAir()) {
         this.restoreFakeSwitch();
      }

      if (!Blink.isSetting41()) {
         label99: {
            if ((Boolean)this.blockPosBoxMultitask.booleanSetting17.getValue() && !ConfigContainer.client.player.isOnGround()) {
               ClientWorld setting1081 = ConfigContainer.client.world;
               BlockPos setting1082 = ConfigContainer.client.player.getBlockPos();
               if (!(setting1081.getBlockState(setting1082).getBlock() instanceof LadderBlock)) {
                  break label99;
               }
            }

            if ((!(Boolean)this.blockPosBoxMultitask.booleanSetting18.getValue() || !ConfigContainer.client.player.isFallFlying())
               && (!(Boolean)this.blockPosBoxMultitask.booleanSetting19.getValue() || !ConfigContainer.client.player.isInFluid())
               && ((Boolean)BlockPosBoxMultitask.createSetting70(this.blockPosBoxMultitask).getValue() || !this.blockPosBoxMultitask.isDistance6())
               && !this.blockPosBoxMultitask.currentIsMineTarget) {
               if (!this.isSetting104 && !this.blockPosBoxMultitask.isEvent18()) {
                  this.computeSetting36();
               }

               if (this.isSetting104) {
                  this.computeSetting37();
               }

                // 塞锚标签格不发 STOP（保护塞入的锚）；其他格子正常处理
                if (this.module177 >= 1.0F && !BlockUtils.isPosition24(this.pos)) {
                   if (!ConfigContainer.client.world.isAir(this.pos)
                      && !((Boolean)this.blockPosBoxMultitask.penetrateCompat.getValue()
                         && Penetrate.isProtectedAnchor(this.pos)
                         && ConfigContainer.client.world.getBlockState(this.pos).getBlock() instanceof RespawnAnchorBlock)) {
                      // 本来该挖掉了（进度 100%）但方块还在：真实切一下镐子，破块后再切回原槽位
                      this.maybeFakeSwitch();
                      this.computeSetting38();
                   }
                }

               this.setting110++;
               return;
            }
         }

         if (!this.isSetting104 && !this.blockPosBoxMultitask.isEvent18() && !(Boolean)this.blockPosBoxMultitask.booleanSetting16.getValue()) {
            this.computeSetting36();
         }

         if (this.isSetting104) {
            this.computeSetting37();
         }
      } else if (this.isSetting104) {
         this.computeSetting37();
      }
   }

   public void computeSetting36() {
      BlockPos setting1083 = this.pos;
      this.state = ConfigContainer.client.world.getBlockState(setting1083);
      Direction direction = PlacementUtils.computeDistance(this.pos, (Double)this.blockPosBoxMultitask.numberSetting2.getValue());
      if (direction != null) {
         if (this.state.isAir()) {
            this.restoreFakeSwitch();
            if (!(Boolean)this.blockPosBoxMultitask.booleanSetting11.getValue()) {
               return;
            }

            this.newIsSlot = true;
         }

         if (!BlockUtils.isPosition25(this.state)) {
            if ((Boolean)this.blockPosBoxMultitask.booleanSetting9.getValue()) {
               RotationUtils.getYaw2(this.pos, direction);
            }

            if (this.blockPosBoxMultitask.disablerNewDisablerMode.getValue() == DisablerNewDisablerMode.Disabler) {
               final Direction setting1084 = direction;
               final BlockPosPlayerHelper blockPosPlayerHelper3 = this;
               Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                  public Packet predict(int setting1085) {
                     return blockPosPlayerHelper3.createPacket71(setting1084, setting1085);
                  }
               });
            }

            SlotSwapStrategy unidentifiedInterface = ((SwapMode)this.blockPosBoxMultitask.swapMode.getValue()).createWidget12();
            int packet398 = Managers.inventoryTracker.getSelectedSlot();
            final Direction setting1086 = direction;
            final BlockPosPlayerHelper blockPosPlayerHelper4 = this;
            Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
               public Packet predict(int setting1087) {
                  return blockPosPlayerHelper4.createPacket70(setting1086, setting1087);
               }
            });
            if (this.blockPosBoxMultitask.disablerNewDisablerMode.getValue() == DisablerNewDisablerMode.NewDisabler) {
               Managers.serverManager.sendSequencedPacket(BlockPosPlayerHelper::createConfig25);
            }

            if ((Boolean)this.blockPosBoxMultitask.booleanSetting7.getValue()) {
               final Direction setting1088 = direction;
               final BlockPosPlayerHelper blockPosPlayerHelper5 = this;
               Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                  public Packet predict(int setting1089) {
                     return blockPosPlayerHelper5.createConfig24(setting1088, setting1089);
                  }
               });
               if (this.blockPosBoxMultitask.blockPosPlayerHelper == null || this.blockPosBoxMultitask.blockPosPlayerHelper.isModule101) {
                  this.blockPosBoxMultitask.blockPosPlayerHelper = new BlockPosPlayerHelper(this.blockPosBoxMultitask, this.pos, this.event134, 1.0F);
                  this.blockPosBoxMultitask.blockPosPlayerHelper.isSetting104 = true;
               }
            }

            if (((DisablerNewDisablerMode)this.blockPosBoxMultitask.disablerNewDisablerMode.getValue()).isFlag18() && this.tempSlot != -1) {
               unidentifiedInterface.canSwapSlots(this.tempSlot, packet398);
               ((SwingMode)this.blockPosBoxMultitask.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
               unidentifiedInterface.swapSlots(this.tempSlot, packet398);
            } else {
               ((SwingMode)this.blockPosBoxMultitask.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
            }

            this.isSetting104 = true;
         }
      }
   }

   public void computeSetting37() {
      this.config7++;
      this.module176 = this.module177;
      this.stack = null;
      BlockPos setting1090 = this.pos;
      this.state = ConfigContainer.client.world.getBlockState(setting1090);
      if (this.state.isAir()) {
         this.restoreFakeSwitch();
         this.setting109 = 0;
         if (!this.newIsSlot) {
            if (!(Boolean)this.blockPosBoxMultitask.booleanSetting6.getValue()) {
               this.isSetting104 = false;
               this.module177 = 0.0F;
               this.module176 = 0.0F;
               this.config7 = 0;
            }

            this.isModule101 = true;
         }
      }

      int slot658;
      if ((slot658 = SwapModeSwitchMap.widget14[((SwapMode)this.blockPosBoxMultitask.swapMode.getValue()).ordinal()]) != 1) {
         if (slot658 != 2) {
            if (slot658 == 3) {
               this.tempSlot = this.computeConfig24(this.state);
            }
         } else {
            this.tempSlot = this.computeConfig23(this.state);
         }
      } else {
         this.tempSlot = this.computeConfig25(this.state);
      }

      this.config6 = ConfigContainer.client.player.currentScreenHandler.syncId;
      if (this.stack == null) {
         this.stack = this.blockPosBoxMultitask.getSetting29();
      }

      if (this.isSetting104 && !this.state.isAir() && !BlockUtils.isPosition25(this.state)) {
         float setting1091 = StackPlayerUtils.computeModule10(
               ConfigContainer.client.player,
               this.stack,
               this.state,
               ConfigContainer.client.player.isOnGround() || !(Boolean)this.blockPosBoxMultitask.booleanSetting12.getValue(),
               ConfigContainer.client.player.isFallFlying() && (Boolean)this.blockPosBoxMultitask.booleanSetting13.getValue(),
               ConfigContainer.client.player.isSubmergedInWater()
            )
            / this.module175;
         this.module177 += setting1091;
         this.module177 = Math.min(1.0F, this.module177);
         double setting1092 = Math.max(
            this.newSlot,
            StackPlayerUtils.computeModule10(
               ConfigContainer.client.player,
               this.stack,
               this.state,
               ConfigContainer.client.player.isOnGround(),
               ConfigContainer.client.player.isFallFlying(),
               ConfigContainer.client.player.isSubmergedInWater()
            )
         );
         if (setting1092 > this.newSlot) {
            this.newSlot = setting1092;
            if (((DisablerNewDisablerMode)this.blockPosBoxMultitask.disablerNewDisablerMode.getValue()).isFlag18()) {
               ((SwingMode)this.blockPosBoxMultitask.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
            }
         }

         float config152 = StackPlayerUtils.computeModule10(ConfigContainer.client.player, this.stack, this.state, true, false, false) / this.module175 * this.config7;
         if (config152 < this.module177 || this.newIsSlot) {
            this.module177 = config152;
            this.newIsSlot = false;
         }
      }
   }

   /**
    * 防假切：只在“进度已经 100%、但方块还没掉”时调用。
    * 用真实切槽（JU：改客户端 selectedSlot 并发 UpdateSelectedSlot 包）切到热栏镐子，
    * 让服务端按镐子继续累计挖掘进度；方块破掉后 restoreFakeSwitch() 切回原槽位。
    */
   private void maybeFakeSwitch() {
      BlockPosBoxMultitask speedMine = this.blockPosBoxMultitask;
      if (speedMine == null || !(Boolean)speedMine.fakeSwitch.getValue()) {
         return;
      }
      if ((Boolean)speedMine.onlyAntiCrawl.getValue() && !speedMine.isAntiCrawlTarget(this.pos)) {
         return;
      }
      if (this.fakeOriginalSlot != -1) {
         return;
      }
      if (ConfigContainer.client.player == null || ConfigContainer.client.world.isAir(this.pos)) {
         return;
      }

      int pickSlot = this.findPickaxeSlot();
      if (pickSlot == -1) {
         return;
      }

      int current = ConfigContainer.client.player.getInventory().selectedSlot;
      if (current == pickSlot) {
         return;
      }

      this.fakeOriginalSlot = current;
      this.fakePickSlot = pickSlot;
      Managers.inventoryTracker.computeSlot10(pickSlot);
   }

   private int findPickaxeSlot() {
      BlockState state = ConfigContainer.client.world.getBlockState(this.pos);
      int config153 = -1;
      float bestSpeed = 1.0F;

      for (int index296 = 0; index296 < 9; index296++) {
         ItemStack stack = ConfigContainer.client.player.getInventory().getStack(index296);
         if (!(stack.getItem() instanceof PickaxeItem)) {
            continue;
         }

         float speed = StackPlayerUtils.computeMineTarget7(state, stack);
         if (speed > bestSpeed) {
            bestSpeed = speed;
            config153 = index296;
         }
      }

      if (config153 == -1) {
         for (int index297 = 0; index297 < 9; index297++) {
            if (ConfigContainer.client.player.getInventory().getStack(index297).getItem() instanceof PickaxeItem) {
               return index297;
            }
         }
      }

      return config153;
   }

   public void restoreFakeSwitch() {
      if (this.fakeOriginalSlot != -1) {
         if (ConfigContainer.client.player != null
            && (this.fakePickSlot == -1
               || ConfigContainer.client.player.getInventory().selectedSlot == this.fakePickSlot)) {
            Managers.inventoryTracker.computeSlot10(this.fakeOriginalSlot);
         }
         this.fakeOriginalSlot = -1;
         this.fakePickSlot = -1;
      }
   }

   /** 防假切当前保存的真正原槽位；没在防假切时返回 -1。 */
   public int getFakeOriginalSlot() {
      return this.fakeOriginalSlot;
   }

   public void computeSetting38() {
      BlockPos setting1093 = this.pos;
      if (this.blockPosBoxMultitask.isSetting27(ConfigContainer.client.world.getBlockState(setting1093).getBlock())) {
         if (((DisablerNewDisablerMode)this.blockPosBoxMultitask.disablerNewDisablerMode.getValue()).isFlag18()) {
            double setting1094 = Math.ceil(1.0 / this.newSlot) * 50.0;
            double setting1095 = System.currentTimeMillis() - this.blockPosBoxMultitask.currentMineTarget;
            if (setting1094 - setting1095 >= 25.0) {
               return;
            }
         }

         Direction direction = PlacementUtils.computeDistance(this.pos, (Double)this.blockPosBoxMultitask.numberSetting2.getValue());
         if (direction != null) {
            BlockPosEvent blockPosEvent = (BlockPosEvent)new BlockPosEvent(this.pos, direction).computeEvent63(EventPhase.EVENT);
            EventBusImpl.INSTANCE.computeEvent2(blockPosEvent);
            if (!blockPosEvent.isCancelled()) {
               int setting1096 = this.tempSlot;
               if (setting1096 == -1) {
                  if ((Boolean)this.blockPosBoxMultitask.booleanSetting10.getValue()) {
                     RotationUtils.getYaw2(this.pos, direction);
                  }

                  this.setting109++;
                  final Direction setting1097 = direction;
                  final BlockPosPlayerHelper blockPosPlayerHelper3 = this;
                  Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                     public Packet predict(int setting1098) {
                        return blockPosPlayerHelper3.createMineTarget9(setting1097, setting1098);
                     }
                  });
                  ((SwingMode)this.blockPosBoxMultitask.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
                  EventBusImpl.INSTANCE.computeEvent2(new BlockPosEvent(this.pos, direction).computeEvent63(EventPhase.otherEVENT));
               } else if (!this.blockPosBoxMultitask.getSetting29().equals(this.stack)) {
                  if (this.blockPosBoxMultitask.runnable != null) {
                     this.blockPosBoxMultitask.targetIsMineTarget = true;
                     this.blockPosBoxMultitask.runnable.run();
                     this.blockPosBoxMultitask.targetIsMineTarget = false;
                  }

                  SlotSwapStrategy unidentifiedInterface = ((SwapMode)this.blockPosBoxMultitask.swapMode.getValue()).createWidget12();
                  int setting1099 = Managers.inventoryTracker.getSelectedSlot();
                  if (!(Boolean)this.blockPosBoxMultitask.booleanSetting4.getValue()) {
                     this.setting110 = 0;
                     unidentifiedInterface.canSwapSlots(setting1096, setting1099);
                     if ((Boolean)this.blockPosBoxMultitask.booleanSetting10.getValue()) {
                        RotationUtils.getYaw2(this.pos, direction);
                     }

                     this.setting109++;
                     final Direction setting1100 = direction;
                     final BlockPosPlayerHelper blockPosPlayerHelper4 = this;
                     Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                        public Packet predict(int setting1101) {
                           return blockPosPlayerHelper4.createMineTarget7(setting1100, setting1101);
                        }
                     });
                     unidentifiedInterface.swapSlots(setting1096, setting1099);
                     ((SwingMode)this.blockPosBoxMultitask.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
                     BlockPosBoxMultitask.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                     BlockPos setting1102 = this.pos;
                     BlockPosBoxMultitask.list.add(setting1102);
                     EventBusImpl.INSTANCE.computeEvent2(new BlockPosEvent(this.pos, direction).computeEvent63(EventPhase.otherEVENT));
                  } else if (!(Boolean)this.blockPosBoxMultitask.booleanSetting5.getValue() && !MainHand.createSetting112().isTotem2()) {
                     unidentifiedInterface.canSwapSlots(setting1096, setting1099);
                     int setting1103 = this.config6;
                     this.setting110 = 0;
                     final int setting1104 = setting1099;
                     final int setting1105 = setting1096;
                     final SlotSwapStrategy unidentifiedInterface2 = unidentifiedInterface;
                     final int setting1106 = setting1103;
                     final BlockPosPlayerHelper blockPosPlayerHelper5 = this;
                     this.blockPosBoxMultitask.runnable = new Runnable() {
                        @Override
                        public void run() {
                           blockPosPlayerHelper5.createSetting132(setting1106, unidentifiedInterface2, setting1105, setting1104);
                        }
                     };
                     this.blockPosBoxMultitask.prevIsMineTarget = false;
                  }
               } else {
                  this.setting110 = 0;
                  if ((Boolean)this.blockPosBoxMultitask.booleanSetting10.getValue()) {
                     RotationUtils.getYaw2(this.pos, direction);
                  }

                  this.setting109++;
                  if (((DisablerNewDisablerMode)this.blockPosBoxMultitask.disablerNewDisablerMode.getValue()).isFlag18()) {
                     ((SwingMode)this.blockPosBoxMultitask.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
                  }

                  final Direction setting1107 = direction;
                  final BlockPosPlayerHelper blockPosPlayerHelper6 = this;
                  Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                     public Packet predict(int packet399) {
                        return blockPosPlayerHelper6.createMineTarget8(setting1107, packet399);
                     }
                  });
                  ((SwingMode)this.blockPosBoxMultitask.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
                  BlockPosBoxMultitask.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                  BlockPos setting1108 = this.pos;
                  BlockPosBoxMultitask.list.add(setting1108);
                  if (!this.blockPosBoxMultitask.prevIsMineTarget && this.blockPosBoxMultitask.runnable != null) {
                     this.blockPosBoxMultitask.runnable.run();
                  }

                  EventBusImpl.INSTANCE.computeEvent2(new BlockPosEvent(this.pos, direction).computeEvent63(EventPhase.otherEVENT));
               }

               if (this.setting109 > (Integer)this.blockPosBoxMultitask.numberSetting5.getValue() && (!(Boolean)this.blockPosBoxMultitask.booleanSetting6.getValue() || !this.isModule101)) {
                  this.isSetting104 = false;
                  this.config7 = 0;
                  this.setting109 = 0;
                  this.module177 = 0.0F;
                  this.module176 = 0.0F;
               }
            } else if (!this.blockPosBoxMultitask.prevIsMineTarget && this.blockPosBoxMultitask.runnable != null) {
               this.blockPosBoxMultitask.targetIsMineTarget = true;
               this.blockPosBoxMultitask.runnable.run();
               this.blockPosBoxMultitask.targetIsMineTarget = false;
            }
         }
      }
   }

   public boolean isSetting50() {
      if (this.isModule101) {
         return true;
      }

      if (this.module177 >= 1.0F) {
         if (this.tempSlot == -1 || this.blockPosBoxMultitask.getSetting29().equals(this.stack)) {
            this.setting109++;
            return this.setting109 > (Integer)this.blockPosBoxMultitask.numberSetting6.getValue();
         }

         if ((Boolean)this.blockPosBoxMultitask.booleanSetting8.getValue() && this.blockPosBoxMultitask.runnable == null) {
            if ((Boolean)this.blockPosBoxMultitask.booleanSetting17.getValue() && !ConfigContainer.client.player.isOnGround()) {
               ClientWorld setting1109 = ConfigContainer.client.world;
               BlockPos setting1110 = ConfigContainer.client.player.getBlockPos();
               if (!(setting1109.getBlockState(setting1110).getBlock() instanceof LadderBlock)) {
                  return false;
               }
            }

            if ((!(Boolean)this.blockPosBoxMultitask.booleanSetting18.getValue() || !ConfigContainer.client.player.isFallFlying())
               && (!(Boolean)this.blockPosBoxMultitask.booleanSetting19.getValue() || !ConfigContainer.client.player.isInFluid())
               && !ConfigContainer.client.player.isUsingItem()
               && !Blink.isSetting41()
               && !this.blockPosBoxMultitask.currentIsMineTarget
               && !MainHand.createSetting112().isTotem2()) {
               SlotSwapStrategy unidentifiedInterface = ((SwapMode)this.blockPosBoxMultitask.swapMode.getValue()).createWidget12();
               int setting1111 = Managers.inventoryTracker.getSelectedSlot();
               int setting1112 = this.tempSlot;
               unidentifiedInterface.canSwapSlots(setting1112, setting1111);
               int setting1113 = this.config6;
               final int setting1114 = setting1111;
               final int config154 = setting1112;
               final SlotSwapStrategy unidentifiedInterface2 = unidentifiedInterface;
               final int setting1115 = setting1113;
               final BlockPosPlayerHelper blockPosPlayerHelper3 = this;
               this.blockPosBoxMultitask.runnable = new Runnable() {
                  @Override
                  public void run() {
                     blockPosPlayerHelper3.getMineTarget3(setting1115, unidentifiedInterface2, config154, setting1114);
                  }
               };
               this.blockPosBoxMultitask.prevIsMineTarget = true;
               this.setting109++;
               return this.setting109 > (Integer)this.blockPosBoxMultitask.numberSetting6.getValue();
            }

            return false;
         }
      }

      this.setting109 = 0;
      return false;
   }

   public int computeConfig23(BlockState state2) {
      int config155 = -1;
      float config156 = 1.0F;
      int config157 = 0;

      do {
         PlayerInventory config158 = ConfigContainer.client.player.getInventory();
         int config159 = config157;
         ItemStack config160 = config158.getStack(config159);
         float config161 = StackPlayerUtils.computeMineTarget7(state2, config160);
         if (config161 > config156) {
            this.stack = config160;
            config156 = config161;
            config155 = config157;
         }
      } while (++config157 < 9);

      return config155;
   }

   public int computeConfig24(BlockState state2) {
      int config162 = -1;
      float config163 = 1.0F;
      Iterator config164 = ConfigContainer.client.player.currentScreenHandler.slots.iterator();

      while (config164.hasNext()) {
         Slot config165 = (Slot)config164.next();
         ItemStack config166 = config165.getStack();
         float config167 = StackPlayerUtils.computeMineTarget7(state2, config166);
         if (config167 > config163) {
            this.stack = config166;
            config163 = config167;
            config162 = config165.id;
         }
      }

      return config162;
   }

   public int computeConfig25(BlockState state2) {
      int config168 = -1;
      float config169 = 1.0F;
      int config170 = 0;

      do {
         PlayerInventory config171 = ConfigContainer.client.player.getInventory();
         int config172 = config170;
         ItemStack config173 = config171.getStack(config172);
         float config174 = StackPlayerUtils.computeMineTarget7(state2, config173);
         if (config174 > config169) {
            this.stack = config173;
            config169 = config174;
            config168 = config170;
         }
      } while (++config170 < 36);

      return config168;
   }

   void getMineTarget3(int mineTarget81, SlotSwapStrategy unidentifiedInterface, int mineTarget82, int mineTarget83) {
      if ((Blink.isSetting41() || this.blockPosBoxMultitask.targetIsMineTarget || this.isModule101 || MainHand.createSetting112().isTotem2())
         && (this.blockPosBoxMultitask.swapMode.getValue() != SwapMode.Screen || mineTarget81 == ConfigContainer.client.player.currentScreenHandler.syncId)) {
         unidentifiedInterface.swapSlots(mineTarget82, mineTarget83);
         this.blockPosBoxMultitask.runnable = null;
      }
   }

   Packet createMineTarget9(Direction direction, int mineTarget84) {
      if (((NoneNormalMode)this.blockPosBoxMultitask.noneNormalMode.getValue()).isFlag47()) {
         BlockPos mineTarget85 = this.pos;
         ConfigContainer.client.interactionManager.breakBlock(mineTarget85);
      }

      if (((NoneNormalMode)this.blockPosBoxMultitask.noneNormalMode.getValue()).isFlag48()) {
         BlockPos mineTarget86 = this.pos;
         ConfigContainer.client.world.removeBlock(mineTarget86, false);
      }

      return new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction, mineTarget84);
   }

   Packet createMineTarget7(Direction direction, int mineTarget87) {
      if (((NoneNormalMode)this.blockPosBoxMultitask.noneNormalMode.getValue()).isFlag47()) {
         BlockPos mineTarget88 = this.pos;
         ConfigContainer.client.interactionManager.breakBlock(mineTarget88);
      }

      if (((NoneNormalMode)this.blockPosBoxMultitask.noneNormalMode.getValue()).isFlag48()) {
         BlockPos mineTarget89 = this.pos;
         ConfigContainer.client.world.removeBlock(mineTarget89, false);
      }

      return new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction, mineTarget87);
   }

   void createSetting132(int setting1116, SlotSwapStrategy unidentifiedInterface, int setting1117, int setting1118) {
      if (this.blockPosBoxMultitask.blockPosPlayerHelper2 != null && !Blink.isSetting41() && !MainHand.createSetting112().isTotem2() && !this.blockPosBoxMultitask.currentIsMineTarget) {
         BlockPos setting1119 = this.pos;
         if ((!ConfigContainer.client.world.isAir(setting1119) || this.setting110 < (Integer)this.blockPosBoxMultitask.numberSetting4.getValue())
            && !BlockUtils.isPosition24(this.pos)
            && !this.blockPosBoxMultitask.targetIsMineTarget
            && PlacementUtils.computeDistance(this.pos, (Double)this.blockPosBoxMultitask.numberSetting2.getValue()) != null) {
            return;
         }
      }

      if (this.blockPosBoxMultitask.swapMode.getValue() != SwapMode.Screen || setting1116 == ConfigContainer.client.player.currentScreenHandler.syncId) {
         unidentifiedInterface.swapSlots(setting1117, setting1118);
         this.blockPosBoxMultitask.runnable = null;
      }
   }

   Packet createMineTarget8(Direction direction, int mineTarget90) {
      if (((NoneNormalMode)this.blockPosBoxMultitask.noneNormalMode.getValue()).isFlag47()) {
         BlockPos mineTarget91 = this.pos;
         ConfigContainer.client.interactionManager.breakBlock(mineTarget91);
      }

      if (((NoneNormalMode)this.blockPosBoxMultitask.noneNormalMode.getValue()).isFlag48()) {
         BlockPos mineTarget92 = this.pos;
         ConfigContainer.client.world.removeBlock(mineTarget92, false);
      }

      return new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction, mineTarget90);
   }

   Packet createConfig24(Direction direction, int config175) {
      return new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction, config175);
   }

   private static Packet createConfig25(int config176) {
      return new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, createChat(), Direction.UP, config176);
   }

   Packet createPacket70(Direction direction, int packet400) {
      return new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.pos, direction, packet400);
   }

   Packet createPacket71(Direction direction, int packet401) {
      return new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction, packet401);
   }

   private static BlockPos createChat() {
      return new BlockPos(0, -999, 0);
   }
}
