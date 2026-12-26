package me.g255.arc.client.module.player;

import java.awt.Color;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.combat.AttackBlockEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.player.StackEvent;
import me.g255.arc.client.event.render.GetCollisionShapeEvent;
import me.g255.arc.client.event.world.CancelBlockBreakingEvent;
import me.g255.arc.client.event.world.MiningCooldownFixEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.mixin.ClientPlayerInteractionManagerMixin2;
import me.g255.arc.client.model.NoneNormalMode;
import me.g255.arc.client.model.combat.DamagePacketMode;
import me.g255.arc.client.model.network.DisablerNewDisablerMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.model.player.WhitelistBlacklistMode;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.combat.Penetrate;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BlockPosPlayerHelper;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.util.ArrayList;

public class BlockPosBoxMultitask extends Multitask {
   public static StopwatchImpl stopwatchImpl = new StopwatchImpl();
   public static List list = new ArrayList();
   private static BlockPosBoxMultitask INSTANCE;
   public ItemStack stack;
   public boolean targetIsMineTarget = false;
   public boolean prevIsMineTarget = false;
   public Runnable runnable;
   public BlockPosPlayerHelper blockPosPlayerHelper;
   public BlockPosPlayerHelper blockPosPlayerHelper2;
   private long prevMineTarget;
   public long currentMineTarget;
   public boolean currentIsMineTarget;
   Setting damagePacketMode = this.registerSetting(new EnumSetting("Mode", "Mode", DamagePacketMode.Packet, DamagePacketMode.values()));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Speed", "Multiplier for mining progress required", 0.0F, 0.99F, 2.0F));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("NoDelay", "Allow you to mine without delay", false, this::isBooleanSetting1Visible));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("NoReset", "Switch items during mining will not reset the progress", false, this::isBooleanSetting2Visible));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("NoAbort", "Never cancel mining", false, this::isBooleanSetting3Visible));
   public Setting numberSetting2 = this.registerSetting(new NumberSetting("Range", "Interact reach", 0.0, 5.0, 6.0, this::isNumberSetting2Visible));
   public Setting swingMode = this.registerSetting(new EnumSetting("Swing", "Swing side for interact block", SwingMode.Normal, SwingMode.values(), this::isSwingModeVisible));
   Setting numberSetting3 = this.registerSetting(new NumberSetting("Priority", "Priority of your mining", 0, 8, 10, this::isNumberSetting3Visible));
   Setting whitelistBlacklistMode = this.registerSetting(
      new EnumSetting("Selection", "How to use the blocks setting", WhitelistBlacklistMode.PLAYER2, WhitelistBlacklistMode.values(), this::isWhitelistBlacklistModeVisible)
   );
   Setting blockListSetting1 = this.registerSetting(new BlockListSetting("Whitelist", "Valid block whitelist", this::isBlockListSetting1Visible, Blocks.OBSIDIAN, Blocks.ENDER_CHEST));
   Setting blockListSetting2 = this.registerSetting(new BlockListSetting("Blacklist", "Valid block blacklist", this::isBlockListSetting2Visible, Blocks.FIRE));
   public Setting swapMode = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values(), this::isSwapModeVisible));
   public Setting booleanSetting4 = this.registerSetting(new BooleanSetting("Hold", "Applicable to 1.21+ server", false, this::isBooleanSetting4Visible));
   public Setting booleanSetting5 = this.registerSetting(new BooleanSetting("Manual", "Manual switch tool", false, this::isBooleanSetting5Visible));
   public Setting numberSetting4 = this.registerSetting(new NumberSetting("HoldTicks", "The max number of ticks to hold a pickaxe for the packet mine", 0, 2, 60, this::isNumberSetting4Visible));
   public Setting booleanSetting6 = this.registerSetting(new BooleanSetting("InstantMine", "Vanilla exploit allows you to rebreak broken block", false, this::isBooleanSetting6Visible));
   public Setting numberSetting5 = this.registerSetting(new NumberSetting("RetryTicks", "The max number of ticks to hold a pickaxe for the instant mine", 0, 10, 60, this::isNumberSetting5Visible));
   public Setting booleanSetting7 = this.registerSetting(new BooleanSetting("DoubleBreak", "Vanilla exploit allows you to have two mining progressions", true, this::isBooleanSetting7Visible));
   public Setting numberSetting6 = this.registerSetting(new NumberSetting("MiningTicks", "The max number of ticks to hold a pickaxe for the packet mine", 0, 10, 60, this::isNumberSetting6Visible));
   public Setting booleanSetting8 = this.registerSetting(new BooleanSetting("AutoSwitch", "Allow extra mine auto switch", true, this::isBooleanSetting8Visible));
   public Setting booleanSetting9 = this.registerSetting(new BooleanSetting("StartRotate", "Automatically faces towards the block when start mining", true, this::isBooleanSetting9Visible));
   public Setting booleanSetting10 = this.registerSetting(new BooleanSetting("EndRotate", "Automatically faces towards the block when end mining", false, this::isBooleanSetting10Visible));
   public Setting booleanSetting11 = this.registerSetting(new BooleanSetting("MineAir", "Allow mine air", true, this::isBooleanSetting11Visible));
   public Setting booleanSetting12 = this.registerSetting(new BooleanSetting("CheckGround", "Does mining calculation detect on ground", false, this::isBooleanSetting12Visible));
   public Setting booleanSetting13 = this.registerSetting(new BooleanSetting("CheckFly", "Does mining calculation detect flying", true, this::isBooleanSetting13Visible));
   public Setting disablerNewDisablerMode = this.registerSetting(new EnumSetting("Grim", "Bypasses Grim's fastbreak check", DisablerNewDisablerMode.otherDISABLERNEWDISABLERMODE, DisablerNewDisablerMode.values()));
   public Setting noneNormalMode = this.registerSetting(new EnumSetting("Desync", "Break block desync server", NoneNormalMode.NONENORMALMODE, NoneNormalMode.values(), this::isNoneNormalModeVisible));
   Setting booleanSetting14 = this.registerSetting(new BooleanSetting("NoCollision", "Assume block has broken", false, this::isBooleanSetting14Visible));
   Setting booleanSetting15 = this.registerSetting(new BooleanSetting("IgnoreBroken", "When blocks broke will not become crosshairtarget", false, this::isBooleanSetting15Visible));
   public Setting booleanSetting16 = this.registerSetting(new BooleanSetting("StrictCheck", "Prohibit sending packets during the pause period", false, this::isBooleanSetting16Visible));
   public Setting booleanSetting17 = this.registerSetting(new BooleanSetting("OnlyOnGround", "Works only when you are standing on blocks", false, this::isBooleanSetting17Visible));
   public Setting booleanSetting18 = this.registerSetting(new BooleanSetting("PauseOnFlying", "Pauses the current process while you are flying", false, this::isBooleanSetting18Visible));
   public Setting booleanSetting19 = this.registerSetting(new BooleanSetting("PauseInFluid", "Pauses the current process while you are swimming", false, this::isBooleanSetting19Visible));
   public Setting fakeSwitch = this.registerSetting(new BooleanSetting("NoFakeSwitch", "When progress reaches 100% but the block is still not broken, really switch to a pickaxe until it breaks and then switch back", false));
   public Setting penetrateCompat = this.registerSetting(new BooleanSetting("PenetrateCompat", "Do not mine anchors inserted by Penetrate (prevents mis-mining)", true));
   public Setting onlyAntiCrawl = this.registerSetting(new BooleanSetting("OnlyAntiCrawl", "Only apply the NoFakeSwitch fix to AntiCrawl mining", false));
   /** 反趴下（AntiCrawl）请求的挖掘目标；OnlyAntiCrawl 时只对这次目标做防假切 */
   private BlockPos antiCrawlTarget;
   Setting settingSetting1_1;
   Setting settingSetting2_1;
   Setting settingSetting3;
   Setting numberSetting7;
   Setting booleanSetting20;
   Setting swapMode2;
   Setting booleanSetting21;
   Setting shapeMode;
   Setting colorSetting1;
   Setting colorSetting2;
   Setting colorSetting3;
   Setting colorSetting4;
   Setting easingMode;
   Setting booleanSetting22;
   Setting booleanSetting23;

   public BlockPosBoxMultitask() {
      super("SpeedMine", "Allows you to quickly mine blocks", ModuleCategory.PLAYER, 9999);
      KeybindSetting keybindSetting = new KeybindSetting("Pause", "Pause the mining", createSetting107(this.getConfigKey() + "-pause", this::getSetting32), this::isSettingSetting1Visible);
      this.settingSetting1_1 = this.registerSetting(keybindSetting);
      keybindSetting = new KeybindSetting("Cancel", "Cancel mine", createSetting107(this.getConfigKey() + "-cancel", this::setTarget4), this::isSettingSetting2Visible);
      this.settingSetting2_1 = this.registerSetting(keybindSetting);
      keybindSetting = new KeybindSetting("EnderChest", "Place ender chest on mine", createSetting107(this.getConfigKey() + "-enderchest", BlockPosBoxMultitask::getSetting31), this::isSettingSetting3Visible);
      this.settingSetting3 = this.registerSetting(keybindSetting);
      this.numberSetting7 = this.registerSetting(new NumberSetting("PlaceRange", "Interact block reach", 0.0, 4.5, 8.0, this::isNumberSetting7Visible));
      this.booleanSetting20 = this.registerSetting(new BooleanSetting("PlaceRotate", "Look at placement", true, this::isBooleanSetting20Visible));
      this.swapMode2 = this.registerSetting(new EnumSetting("PlaceSwap", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values(), this::isSwapMode2Visible));
      this.booleanSetting21 = this.registerSetting(new BooleanSetting("Render", "Renders a block overlay where the block will be breaked", true, this::isBooleanSetting21Visible));
      this.shapeMode = this.registerSetting(new EnumSetting("BoxMode", "Box rendering mode", ShapeMode.SIDE, ShapeMode.values(), this::isShapeModeVisible));
      this.colorSetting1 = this.registerSetting(createColorSetting("StartSide", "The side color", createSetting115(255, 0), this::isColorSetting1Visible));
      this.colorSetting2 = this.registerSetting(createColorSetting("EndSide", "The side color", createSetting115(0, 255), this::isColorSetting2Visible));
      this.colorSetting3 = this.registerSetting(createColorSetting("StartLine", "The line color", createSetting115(255, 0), this::isColorSetting3Visible));
      this.colorSetting4 = this.registerSetting(createColorSetting("EndLine", "The line color", createSetting115(0, 255), this::isColorSetting4Visible));
      this.easingMode = this.registerSetting(new EnumSetting("Easing", "Which type of curve animation to implement", Easing.CIRC_OUT, Easing.values(), this::isEasingModeVisible));
      this.booleanSetting22 = this.registerSetting(new BooleanSetting("BlockOutline", "Draw the outline of the block", true, this::isBooleanSetting22Visible));
      this.booleanSetting23 = this.registerSetting(new BooleanSetting("BoxAnimation", "Renders a block overlay with animation", true, this::isBooleanSetting23Visible));
      INSTANCE = this;
      Managers.playerScreenManager
         .setWidget4(
            (KeybindAction)this.settingSetting1_1.getValue(),
            (KeybindAction)this.settingSetting2_1.getValue(),
            (KeybindAction)this.settingSetting3.getValue()
         );
   }

   public static BlockPosBoxMultitask createSetting74() {
      return INSTANCE;
   }

   public void setAntiCrawlTarget(BlockPos pos) {
      this.antiCrawlTarget = pos;
   }

   public boolean isAntiCrawlTarget(BlockPos pos) {
      return pos != null && pos.equals(this.antiCrawlTarget)
         && this.blockPosPlayerHelper2 != null && pos.equals(this.blockPosPlayerHelper2.pos);
   }

   public void setTarget4() {
      if (this.isEnabled()) {
         if (this.runnable != null && !this.prevIsMineTarget) {
            this.targetIsMineTarget = true;
            this.runnable.run();
            this.targetIsMineTarget = false;
         }

         if (this.blockPosPlayerHelper2 != null) {
            this.blockPosPlayerHelper2.restoreFakeSwitch();
         }
         this.blockPosPlayerHelper2 = null;
      }
   }

   @Override
   public void enable() {
      list.clear();
      if (client.player != null && this.runnable != null) {
         this.targetIsMineTarget = true;
         this.runnable.run();
      }

      if (this.blockPosPlayerHelper2 != null) {
         this.blockPosPlayerHelper2.restoreFakeSwitch();
      }
      this.blockPosPlayerHelper2 = null;
      this.runnable = null;
      this.blockPosPlayerHelper = null;
      this.targetIsMineTarget = false;
      this.prevIsMineTarget = false;
   }

   @Override
   public String getModuleInfo() {
      return this.blockPosPlayerHelper2 != null ? (int)(this.blockPosPlayerHelper2.module177 * 100.0F) + "%" : super.getModuleInfo();
   }

   public boolean isEvent19() {
      boolean isEvent232;
      if (this.runnable != null) {
         isEvent232 = true;
      } else {
         isEvent232 = false;
      }

      return isEvent232;
   }

   @EventListener
   public void getSetting30(Render3DContext render3DContext) {
      if ((Boolean)this.booleanSetting21.getValue()) {
         Easing easing = (Easing)this.easingMode.getValue();
         if (this.blockPosPlayerHelper2 != null) {
            this.createSetting75(render3DContext, easing, this.blockPosPlayerHelper2);
         }

         if (this.blockPosPlayerHelper != null && !this.blockPosPlayerHelper.isModule101) {
            if (this.blockPosPlayerHelper2 != null) {
               BlockPos setting621 = this.blockPosPlayerHelper.pos;
               if (this.blockPosPlayerHelper2.pos.equals(setting621)) {
                  return;
               }
            }

            this.createSetting75(render3DContext, easing, this.blockPosPlayerHelper);
         }
      }
   }

   private void createSetting75(Render3DContext render3DContext, Easing easing, BlockPosPlayerHelper blockPosPlayerHelper3) {
      double setting622 = easing.ease(MathHelper.clamp(blockPosPlayerHelper3.module176 + (blockPosPlayerHelper3.module177 - blockPosPlayerHelper3.module176) * render3DContext.newMatrix, 0.0F, 1.0F));
      Box box;
      if ((Boolean)this.booleanSetting23.getValue()) {
         BlockPos setting623 = blockPosPlayerHelper3.pos;
         BlockState setting624 = client.world.getBlockState(setting623);
         BlockPos setting625 = blockPosPlayerHelper3.pos;
         ClientWorld world2 = client.world;
         VoxelShape voxelShape = setting624.getOutlineShape((BlockView)world2, setting625);
         if (voxelShape.isEmpty()) {
            box = new Box(blockPosPlayerHelper3.pos);
         } else {
            Box setting626;
            if ((Boolean)this.booleanSetting22.getValue()) {
               Box setting627 = voxelShape.getBoundingBox();
               BlockPos setting628 = blockPosPlayerHelper3.pos;
               setting626 = setting627.offset(setting628);
            } else {
               setting626 = new Box(blockPosPlayerHelper3.pos);
            }

            Vec3d vec = setting626.getCenter();
            double setting629 = setting626.getLengthX() / 2.0 * setting622;
            double setting630 = setting626.getLengthY() / 2.0 * setting622;
            double setting631 = setting626.getLengthZ() / 2.0 * setting622;
            box = new Box(vec.subtract(setting629, setting630, setting631), vec.add(setting629, setting630, setting631));
         }
      } else {
         box = new Box(blockPosPlayerHelper3.pos);
      }

      Color color = ColorUtils.withAlpha((Color)this.colorSetting1.getValue(), ((Color)this.colorSetting1.getValue()).getAlpha());
      Color setting632 = ColorUtils.withAlpha((Color)this.colorSetting2.getValue(), ((Color)this.colorSetting2.getValue()).getAlpha());
      Color setting633 = ColorUtils.createColor41(color, setting632, setting622);
      Color setting634 = ColorUtils.withAlpha((Color)this.colorSetting3.getValue(), ((Color)this.colorSetting3.getValue()).getAlpha());
      Color setting635 = ColorUtils.withAlpha((Color)this.colorSetting4.getValue(), ((Color)this.colorSetting4.getValue()).getAlpha());
      Color setting636 = ColorUtils.createColor41(setting634, setting635, setting622);
      render3DContext.boxRenderer.computeColor18(box, setting633, setting636, (ShapeMode)this.shapeMode.getValue());
   }

   @EventListener
   public void onAttackBlock(AttackBlockEvent attackBlockEvent) {
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         this.isSetting26(attackBlockEvent.getPos(), (Integer)this.numberSetting3.getValue());
         attackBlockEvent.cancel();
      }
   }

   @EventListener
   public void onCancelBlockBreaking(CancelBlockBreakingEvent cancelBlockBreakingEvent) {
      if ((Boolean)this.booleanSetting3.getValue() && !client.options.useKey.isPressed() && this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
         cancelBlockBreakingEvent.cancel();
      }
   }

   @EventListener
   public void getMineTarget2(StackEvent stackEvent) {
      if ((Boolean)this.booleanSetting2_1.getValue() && this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
         stackEvent.cancel();
      }
   }

   @EventListener
   public void onMiningCooldownFix(MiningCooldownFixEvent miningCooldownFixEvent) {
      if ((Boolean)this.booleanSetting1_1.getValue() && this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
         miningCooldownFixEvent.cancel();
      }
   }

   @EventListener
   public void onGetCollisionShape(GetCollisionShapeEvent getCollisionShapeEvent) {
      BlockPos mineTarget58 = getCollisionShapeEvent.getPos();
      if (this.isEnabled() && this.isSetting28() && this.blockPosPlayerHelper2 != null) {
         BlockPos mineTarget59 = this.blockPosPlayerHelper2.pos;
         if (mineTarget58.equals(mineTarget59) && this.blockPosPlayerHelper2.setting109 > 0) {
            getCollisionShapeEvent.cancel();
            getCollisionShapeEvent.setVoxelShape(VoxelShapes.empty());
         }
      }
   }

   public float computeSetting24() {
      return this.blockPosPlayerHelper2 != null ? this.blockPosPlayerHelper2.module177 : 0.0F;
   }

   public BlockPos computeSetting25() {
      return this.blockPosPlayerHelper2 != null ? this.blockPosPlayerHelper2.pos : null;
   }

   public boolean isSetting25(BlockPos setting637, int setting638) {
      return this.blockPosPlayerHelper != null && (Boolean)this.booleanSetting7.getValue() && this.blockPosPlayerHelper.pos.equals(setting637) ? false : this.isSetting26(setting637, setting638);
   }

   public boolean isSetting26(BlockPos setting639, int setting640) {
      // 塞锚标签格：包挖不挖（连炸中的补锚格也不能被抢挖）
      if ((Boolean)this.penetrateCompat.getValue() && Penetrate.isProtectedAnchor(setting639)
         && client.world.getBlockState(setting639).getBlock() instanceof RespawnAnchorBlock) {
         return false;
      }

      if (!BlockUtils.isPosition24(setting639)) {
         if (!this.isSetting27(client.world.getBlockState(setting639).getBlock())) {
            return false;
         }

         if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && this.isEnabled()) {
            if (this.blockPosPlayerHelper2 != null && this.blockPosPlayerHelper2.pos.equals(setting639)) {
               return true;
            }

            if (this.blockPosPlayerHelper2 != null
               && (this.blockPosPlayerHelper2.pos.equals(setting639) || !this.blockPosPlayerHelper2.isModule101 && this.blockPosPlayerHelper2.event134 > setting640)) {
               Vec3d setting641 = client.player.getEyePos();
               Vec3d vec = PlacementUtils.computePosition4(this.blockPosPlayerHelper2.pos, PlacementUtils.computeYaw2(this.blockPosPlayerHelper2.pos));
               if (!(setting641.distanceTo(vec) > (Double)this.numberSetting2.getValue())) {
                  return false;
               }
            }

            if (this.runnable != null && !this.prevIsMineTarget) {
               this.targetIsMineTarget = true;
               this.runnable.run();
               this.targetIsMineTarget = false;
            }

            if (this.blockPosPlayerHelper2 != null) {
               this.blockPosPlayerHelper2.restoreFakeSwitch();
            }
            this.blockPosPlayerHelper2 = new BlockPosPlayerHelper(this, setting639, setting640, (Float)this.numberSetting1.getValue());
            if (this.blockPosPlayerHelper != null) {
               this.blockPosPlayerHelper2.createSetting133();
            } else {
               this.blockPosPlayerHelper2.createSetting133();
               if (this.blockPosPlayerHelper != null) {
                  this.blockPosPlayerHelper.computeSetting37();
                  if (this.blockPosPlayerHelper.isSetting50()) {
                     this.blockPosPlayerHelper = null;
                     if (this.prevIsMineTarget && this.runnable != null) {
                        this.targetIsMineTarget = true;
                        this.runnable.run();
                        this.targetIsMineTarget = false;
                     }
                  }
               }
            }

            return true;
         } else {
            Direction direction = PlacementUtils.computeYaw2(setting639);
            Direction packet311 = direction != null ? direction : Direction.UP;
            client.interactionManager.attackBlock(setting639, packet311);
            if (this.disablerNewDisablerMode.getValue() == DisablerNewDisablerMode.Disabler) {
               final Direction packet312 = direction;
               final BlockPos packet313 = setting639;
               Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                  public Packet predict(int packet314) {
                     return BlockPosBoxMultitask.createSetting73(packet313, packet312, packet314);
                  }
               });
            }

            final Direction packet315 = direction;
            final BlockPos packet316 = setting639;
            Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
               public Packet predict(int event1349) {
                  return BlockPosBoxMultitask.createSetting72(packet316, packet315, event1349);
               }
            });
            return true;
         }
      } else {
         return false;
      }
   }

   @EventListener(priority = 100)
   private void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() != EventPhase.otherEVENT) {
         if (client.player != null && client.world != null) {
            if (((KeybindAction)this.settingSetting3.getValue()).currentIsConfig && this.blockPosPlayerHelper2 != null) {
               BlockPos setting642 = this.blockPosPlayerHelper2.pos;
               new BlockPosBlockItemHelper(setting642, Items.ENDER_CHEST, false, (SwapMode)this.swapMode2.getValue())
                  .isSlot15((Double)this.numberSetting7.getValue(), (Boolean)this.booleanSetting20.getValue(), false, 0.0);
            }

            int setting643;
            if ((setting643 = ((DamagePacketMode)this.damagePacketMode.getValue()).ordinal()) != 0) {
               if (setting643 == 1) {
                  if (this.runnable != null) {
                     this.runnable.run();
                  }

                  if (this.blockPosPlayerHelper2 != null) {
                     this.blockPosPlayerHelper2.createSetting133();
                  }

                  if (this.blockPosPlayerHelper != null) {
                     this.blockPosPlayerHelper.computeSetting37();
                     if (this.blockPosPlayerHelper.isSetting50()) {
                        this.blockPosPlayerHelper = null;
                        if (this.prevIsMineTarget && this.runnable != null) {
                           this.targetIsMineTarget = true;
                           this.runnable.run();
                           this.targetIsMineTarget = false;
                        }
                     }
                  }
               }
            } else {
               ClientPlayerInteractionManager interaction = client.interactionManager;
               if (((ClientPlayerInteractionManagerMixin2)interaction).hookGetCurrentBreakingProgress() >= (Float)this.numberSetting1.getValue()) {
                  float setting644 = 1.0F;
                  ((ClientPlayerInteractionManagerMixin2)interaction).hookSetCurrentBreakingProgress(setting644);
               }
            }

            this.stack = Managers.inventoryTracker.computeSlot12();
         } else {
            this.runnable = null;
            this.blockPosPlayerHelper = null;
            this.blockPosPlayerHelper2 = null;
         }
      }
   }

   @EventListener
   private void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      Packet event1350 = sendImmediatelyEvent.getPacket();
      if (event1350 instanceof PlayerActionC2SPacket) {
         if (((PlayerActionC2SPacket)event1350).getAction() != Action.START_DESTROY_BLOCK) {
            if (((PlayerActionC2SPacket)event1350).getAction() == Action.STOP_DESTROY_BLOCK) {
               this.prevMineTarget = System.currentTimeMillis();
               if (this.disablerNewDisablerMode.getValue() != DisablerNewDisablerMode.DISABLERNEWDISABLERMODE) {
                  this.currentMineTarget = this.prevMineTarget;
               }
            }
         } else {
            this.currentMineTarget = System.currentTimeMillis();
            if (((PlayerActionC2SPacket)event1350).getPos().getY() != -999) {
               if (this.disablerNewDisablerMode.getValue() == DisablerNewDisablerMode.Disabler && this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
                  final PlayerActionC2SPacket playerActionC2SPacket = (PlayerActionC2SPacket)event1350;
                  Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                     public Packet predict(int sendImmediatelyEvent) {
                        return BlockPosBoxMultitask.createPacket39(playerActionC2SPacket, sendImmediatelyEvent);
                     }
                  });
               }

               if (this.disablerNewDisablerMode.getValue() == DisablerNewDisablerMode.NewDisabler && this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
                  Managers.serverManager.sendSequencedPacket(BlockPosBoxMultitask::createSetting71);
               }
            }
         }
      }
   }

   public ItemStack getSetting29() {
      return Managers.inventoryTracker.computeSlot12();
   }

   public boolean isSetting27(Block block2) {
      if (this.whitelistBlacklistMode.getValue() == WhitelistBlacklistMode.Blacklist) {
         boolean isSetting169;
         if (!((List)this.blockListSetting2.getValue()).contains(block2)) {
            isSetting169 = true;
         } else {
            isSetting169 = false;
         }

         return isSetting169;
      } else {
         return this.whitelistBlacklistMode.getValue() == WhitelistBlacklistMode.Whitelist ? ((List)this.blockListSetting1.getValue()).contains(block2) : true;
      }
   }

   public boolean isSetting28() {
      return (Boolean)this.booleanSetting14.getValue();
   }

   @EventListener
   public void onTickPre2(TickPreEvent tickPreEvent) {
      if (!list.isEmpty()) {
         if (stopwatchImpl.hasElapsed(125)) {
            list.clear();
         } else {
            List setting645 = list;
            Predicate predicate = new Predicate() {
               @Override
               public boolean test(Object tickPreEvent) {
                  return BlockPosBoxMultitask.isSetting30((BlockPos)tickPreEvent);
               }
            };
            setting645.removeIf(predicate);
         }
      }
   }

   public boolean isEvent18() {
      boolean isEvent233;
      if (System.currentTimeMillis() - this.prevMineTarget <= 280L && ((DisablerNewDisablerMode)this.disablerNewDisablerMode.getValue()).isFlag17()) {
         isEvent233 = true;
      } else {
         isEvent233 = false;
      }

      return isEvent233;
   }

   public boolean isSetting29() {
      boolean isSetting170;
      if (this.isEnabled() && (Boolean)this.booleanSetting15.getValue()) {
         isSetting170 = true;
      } else {
         isSetting170 = false;
      }

      return isSetting170;
   }

   public static Setting createSetting70(BlockPosBoxMultitask blockPosBoxMultitask) {
      return blockPosBoxMultitask.breakSetting;
   }

   static boolean isSetting30(BlockPos setting646) {
      return client.world.isAir(setting646);
   }

   private static Packet createSetting71(int setting647) {
      return new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, createSetting3(), Direction.UP, setting647);
   }

   static Packet createPacket39(PlayerActionC2SPacket playerActionC2SPacket, int packet317) {
      return new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, playerActionC2SPacket.getPos(), playerActionC2SPacket.getDirection(), packet317);
   }

   static Packet createSetting72(BlockPos setting648, Direction direction, int setting649) {
      return new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, setting648, direction, setting649);
   }

   static Packet createSetting73(BlockPos setting650, Direction direction, int setting651) {
      return new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, setting650, direction, setting651);
   }

   private Boolean isBooleanSetting23Visible() {
      boolean isSetting171;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting171 = true;
      } else {
         isSetting171 = false;
      }

      return isSetting171;
   }

   private Boolean isBooleanSetting22Visible() {
      boolean isSetting172;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting172 = true;
      } else {
         isSetting172 = false;
      }

      return isSetting172;
   }

   private Boolean isEasingModeVisible() {
      boolean isSetting173;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting173 = true;
      } else {
         isSetting173 = false;
      }

      return isSetting173;
   }

   private Boolean isColorSetting4Visible() {
      boolean isSetting174;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting174 = true;
      } else {
         isSetting174 = false;
      }

      return isSetting174;
   }

   private Boolean isColorSetting3Visible() {
      boolean isSetting175;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting175 = true;
      } else {
         isSetting175 = false;
      }

      return isSetting175;
   }

   private Boolean isColorSetting2Visible() {
      boolean isSetting176;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting176 = true;
      } else {
         isSetting176 = false;
      }

      return isSetting176;
   }

   private Boolean isColorSetting1Visible() {
      boolean isSetting177;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting177 = true;
      } else {
         isSetting177 = false;
      }

      return isSetting177;
   }

   private Boolean isShapeModeVisible() {
      boolean isSetting178;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting21.getValue()) {
         isSetting178 = true;
      } else {
         isSetting178 = false;
      }

      return isSetting178;
   }

   private Boolean isBooleanSetting21Visible() {
      boolean isSetting179;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting179 = true;
      } else {
         isSetting179 = false;
      }

      return isSetting179;
   }

   private Boolean isSwapMode2Visible() {
      boolean isSetting180;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting180 = true;
      } else {
         isSetting180 = false;
      }

      return isSetting180;
   }

   private Boolean isBooleanSetting20Visible() {
      boolean isSetting181;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting181 = true;
      } else {
         isSetting181 = false;
      }

      return isSetting181;
   }

   private Boolean isNumberSetting7Visible() {
      boolean isSetting182;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting182 = true;
      } else {
         isSetting182 = false;
      }

      return isSetting182;
   }

   private Boolean isSettingSetting3Visible() {
      boolean isSetting183;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting183 = true;
      } else {
         isSetting183 = false;
      }

      return isSetting183;
   }

   private static void getSetting31() {
   }

   private Boolean isSettingSetting2Visible() {
      boolean isSetting184;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting184 = true;
      } else {
         isSetting184 = false;
      }

      return isSetting184;
   }

   private Boolean isSettingSetting1Visible() {
      boolean isSetting185;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting185 = true;
      } else {
         isSetting185 = false;
      }

      return isSetting185;
   }

   private void getSetting32() {
      boolean isSetting186;
      if (!this.currentIsMineTarget) {
         isSetting186 = true;
      } else {
         isSetting186 = false;
      }

      this.currentIsMineTarget = isSetting186;
   }

   private Boolean isBooleanSetting19Visible() {
      boolean isSetting187;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting187 = true;
      } else {
         isSetting187 = false;
      }

      return isSetting187;
   }

   private Boolean isBooleanSetting18Visible() {
      boolean isSetting188;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting188 = true;
      } else {
         isSetting188 = false;
      }

      return isSetting188;
   }

   private Boolean isBooleanSetting17Visible() {
      boolean isSetting189;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting189 = true;
      } else {
         isSetting189 = false;
      }

      return isSetting189;
   }

   private Boolean isBooleanSetting16Visible() {
      boolean isSetting190;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting190 = true;
      } else {
         isSetting190 = false;
      }

      return isSetting190;
   }

   private Boolean isBooleanSetting15Visible() {
      boolean isSetting191;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting191 = true;
      } else {
         isSetting191 = false;
      }

      return isSetting191;
   }

   private Boolean isBooleanSetting14Visible() {
      boolean isSetting192;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting192 = true;
      } else {
         isSetting192 = false;
      }

      return isSetting192;
   }

   private Boolean isNoneNormalModeVisible() {
      boolean isSetting193;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting193 = true;
      } else {
         isSetting193 = false;
      }

      return isSetting193;
   }

   private Boolean isBooleanSetting13Visible() {
      boolean isSetting194;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting194 = true;
      } else {
         isSetting194 = false;
      }

      return isSetting194;
   }

   private Boolean isBooleanSetting12Visible() {
      boolean isSetting195;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting195 = true;
      } else {
         isSetting195 = false;
      }

      return isSetting195;
   }

   private Boolean isBooleanSetting11Visible() {
      boolean isSetting196;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting196 = true;
      } else {
         isSetting196 = false;
      }

      return isSetting196;
   }

   private Boolean isBooleanSetting10Visible() {
      boolean isSetting197;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting197 = true;
      } else {
         isSetting197 = false;
      }

      return isSetting197;
   }

   private Boolean isBooleanSetting9Visible() {
      boolean isSetting198;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting198 = true;
      } else {
         isSetting198 = false;
      }

      return isSetting198;
   }

   private Boolean isBooleanSetting8Visible() {
      boolean isSetting199;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting199 = true;
      } else {
         isSetting199 = false;
      }

      return isSetting199;
   }

   private Boolean isNumberSetting6Visible() {
      boolean isSetting200;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting200 = true;
      } else {
         isSetting200 = false;
      }

      return isSetting200;
   }

   private Boolean isBooleanSetting7Visible() {
      boolean isSetting201;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting201 = true;
      } else {
         isSetting201 = false;
      }

      return isSetting201;
   }

   private Boolean isNumberSetting5Visible() {
      boolean isSetting202;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting202 = true;
      } else {
         isSetting202 = false;
      }

      return isSetting202;
   }

   private Boolean isBooleanSetting6Visible() {
      boolean isSetting203;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting203 = true;
      } else {
         isSetting203 = false;
      }

      return isSetting203;
   }

   private Boolean isNumberSetting4Visible() {
      boolean isSetting204;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && !(Boolean)this.booleanSetting5.getValue() && (Boolean)this.booleanSetting4.getValue()) {
         isSetting204 = true;
      } else {
         isSetting204 = false;
      }

      return isSetting204;
   }

   private Boolean isBooleanSetting5Visible() {
      boolean isSetting205;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet && (Boolean)this.booleanSetting4.getValue()) {
         isSetting205 = true;
      } else {
         isSetting205 = false;
      }

      return isSetting205;
   }

   private Boolean isBooleanSetting4Visible() {
      boolean isSetting206;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting206 = true;
      } else {
         isSetting206 = false;
      }

      return isSetting206;
   }

   private Boolean isSwapModeVisible() {
      boolean isSetting207;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting207 = true;
      } else {
         isSetting207 = false;
      }

      return isSetting207;
   }

   private Boolean isBlockListSetting2Visible() {
      boolean isSetting208;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting208 = true;
      } else {
         isSetting208 = false;
      }

      return isSetting208;
   }

   private Boolean isBlockListSetting1Visible() {
      boolean isSetting209;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting209 = true;
      } else {
         isSetting209 = false;
      }

      return isSetting209;
   }

   private Boolean isWhitelistBlacklistModeVisible() {
      boolean isSetting210;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting210 = true;
      } else {
         isSetting210 = false;
      }

      return isSetting210;
   }

   private Boolean isNumberSetting3Visible() {
      boolean isSetting211;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting211 = true;
      } else {
         isSetting211 = false;
      }

      return isSetting211;
   }

   private Boolean isSwingModeVisible() {
      boolean isSetting212;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting212 = true;
      } else {
         isSetting212 = false;
      }

      return isSetting212;
   }

   private Boolean isNumberSetting2Visible() {
      boolean isSetting213;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Packet) {
         isSetting213 = true;
      } else {
         isSetting213 = false;
      }

      return isSetting213;
   }

   private Boolean isBooleanSetting3Visible() {
      boolean isSetting214;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
         isSetting214 = true;
      } else {
         isSetting214 = false;
      }

      return isSetting214;
   }

   private Boolean isBooleanSetting2Visible() {
      boolean isSetting215;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
         isSetting215 = true;
      } else {
         isSetting215 = false;
      }

      return isSetting215;
   }

   private Boolean isBooleanSetting1Visible() {
      boolean isSetting216;
      if (this.damagePacketMode.getValue() == DamagePacketMode.Damage) {
         isSetting216 = true;
      } else {
         isSetting216 = false;
      }

      return isSetting216;
   }

   private static Color createSetting115(int setting652, int setting653) {
      return new Color(setting652, setting653, 0, 80);
   }

   private static KeybindAction createSetting107(String str, Runnable runnable2) {
      return new KeybindAction(str, -1, runnable2);
   }

   private static ColorSetting createColorSetting(String str, String setting654, Color color, Supplier supplier) {
      return new ColorSetting(str, setting654, color, true, false, supplier);
   }

   private static BlockPos createSetting3() {
      return new BlockPos(0, -999, 0);
   }
}
