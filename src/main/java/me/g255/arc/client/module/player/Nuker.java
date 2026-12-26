package me.g255.arc.client.module.player;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.combat.AttackBlockEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.model.player.NukerNormalSilentMode;
import me.g255.arc.client.model.player.NukerSphereSelectMode;
import me.g255.arc.client.model.player.NukerWhitelistBlacklistMode;
import me.g255.arc.client.model.render.DataAnimation;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.player.EnchantmentUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.BlockPosDirectionHelper;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Nuker extends Multitask {
   private final Queue queue = new LinkedList();
   private final Queue queue2 = new ArrayDeque();
   Setting whitelistBlacklistMode = this.registerSetting(new EnumSetting("Selection", "The selection of blocks to use for scaffold", NukerWhitelistBlacklistMode.currentPLAYER, NukerWhitelistBlacklistMode.values()));
   Setting blockListSetting1 = this.registerSetting(new BlockListSetting("Whitelist", "Valid block whitelist", Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN));
   Setting blockListSetting2 = this.registerSetting(new BlockListSetting("Blacklist", "Valid block blacklist"));
   Setting sphereSelectMode = this.registerSetting(new EnumSetting("Mode", "The nuker selection mode", NukerSphereSelectMode.SPHERE, NukerSphereSelectMode.values()));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Flatten", "Only clears above the player y-level", false, this::isBooleanSetting1Visible));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("StrictDirection", "Only mines on visible faces", false));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Range", "The range to mine blocks", 0.0F, 4.0F, 6.0F));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("DoubleBreak", "Allows you to mine two blocks at once", false));
   Setting numberSetting2 = this.registerSetting(new NumberSetting("MiningTicks", "The max number of ticks to hold a pickaxe for the packet mine", 5, 20, 60, this::isNumberSetting2Visible));
   Setting numberSetting3 = this.registerSetting(new NumberSetting("Speed", "The speed to mine blocks", 0.1F, 1.0F, 1.0F));
   Setting normalSilentMode = this.registerSetting(new EnumSetting("AutoSwap", "Swaps to the best tool once the mining is complete", NukerNormalSilentMode.SILENT, NukerNormalSilentMode.values()));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("SwapBefore", "Swaps before mining", false, this::isBooleanSetting4Visible));
   Setting booleanSetting5 = this.registerSetting(new BooleanSetting("Rotate", "Rotates when mining the block", true));
   Setting booleanSetting6 = this.registerSetting(new BooleanSetting("SwitchReset", "Resets mining after switching items", false));
   Setting booleanSetting7 = this.registerSetting(new BooleanSetting("Grim", "Uses grim block breaking speeds", false));
   Setting booleanSetting8 = this.registerSetting(new BooleanSetting("GrimV3", "Allows mining on new grim servers", false, this::isBooleanSetting8Visible));
   Setting colorSetting1 = this.registerSetting(createColorSetting("MineColor", "The mine render color", Color.RED));
   Setting colorSetting2 = this.registerSetting(createColorSetting("DoneColor", "The done render color", Color.GREEN));
   Setting booleanSetting9 = this.registerSetting(new BooleanSetting("Debug-Ticks", "Shows the mining ticks", false));
   Setting numberSetting4 = this.registerSetting(new NumberSetting("Fade-Time", "Time to fade", 0, 250, 1000));
   Setting booleanSetting10 = this.registerSetting(new BooleanSetting("SmoothColor", "Interpolates from start to done color", false));
   private BlockPosDirectionHelper blockPosDirectionHelper;
   private BlockPosDirectionHelper blockPosDirectionHelper2;
   private boolean z;
   private boolean lastIsMineTarget;
   private boolean firstIsMineTarget;
   private int lastMineTarget;
   private DataAnimation dataAnimation = new DataAnimation(BlockPosDirectionHelper.createPosition39(), createSetting102(200.0F));
   private DataAnimation dataAnimation2 = new DataAnimation(BlockPosDirectionHelper.createPosition39(), createSetting102(200.0F));
   public static boolean isSetting83;

   public Nuker() {
      super("Nuker", "Clears nearby blocks", ModuleCategory.PLAYER);
   }

   @Override
   public void enable() {
      this.queue2.clear();
      this.blockPosDirectionHelper = null;
      if (this.blockPosDirectionHelper2 != null) {
         this.createSetting15(this.blockPosDirectionHelper2);
         this.blockPosDirectionHelper2 = null;
      }

      this.dataAnimation = new DataAnimation(BlockPosDirectionHelper.createPosition39(), createSetting102(200.0F));
      this.dataAnimation2 = new DataAnimation(BlockPosDirectionHelper.createPosition39(), createSetting102(200.0F));
      this.lastMineTarget = 0;
      this.firstIsMineTarget = false;
      if (this.z) {
         Managers.inventoryTracker.createPacket17();
         this.z = false;
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (!client.player.isCreative() && !client.player.isSpectator() && tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (this.isSetting2()) {
            if (this.lastIsMineTarget) {
               this.lastIsMineTarget = false;
            }

            if (this.firstIsMineTarget) {
               this.firstIsMineTarget = false;
            }
         }

         this.lastMineTarget--;
         if (this.blockPosDirectionHelper != null && this.blockPosDirectionHelper.computePosition24() > (Integer)this.numberSetting2.getValue()) {
            this.dataAnimation.animation().setReverse(false);
            if (this.z) {
               Managers.inventoryTracker.createPacket17();
               this.z = false;
            }

            Queue setting659 = this.queue;
            BlockPos pos = this.blockPosDirectionHelper.getPos();
            setting659.remove(pos);
            this.blockPosDirectionHelper = null;
            if (!this.isSetting2()) {
               this.firstIsMineTarget = true;
            }
         }

         if (this.blockPosDirectionHelper != null) {
            BlockState state = this.blockPosDirectionHelper.computeConfig17();
            ClientWorld setting660 = client.world;
            BlockPos setting661 = this.blockPosDirectionHelper.getPos();
            ClientWorld world2 = setting660;
            BlockState state2 = state;
            float setting662 = this.computeSetting4(state2, world2, setting661);
            this.blockPosDirectionHelper.createPosition36(setting662);
            int setting663 = this.blockPosDirectionHelper.computeConfig18();
            float setting664 = this.blockPosDirectionHelper.computeConfig15();
            boolean isSetting217 = (Boolean)this.booleanSetting4.getValue();
            float setting665 = setting664;
            float setting666;
            if (isSetting217) {
               setting665 = setting662;
               setting666 = setting665;
            } else {
               setting665 = 0.0F;
               setting666 = setting665;
            }

            if (setting666 + setting665 >= 1.0F && this.isSetting4(this.blockPosDirectionHelper.computeConfig17()) && setting663 != -1 && !this.isDistance6()) {
               this.blockPosDirectionHelper.getValue72();
               Managers.inventoryTracker.createEvent22(setting663);
               this.z = true;
            }
         }

         if (this.z && (this.blockPosDirectionHelper == null || !this.isSetting4(this.blockPosDirectionHelper.computeConfig17()))) {
            Managers.inventoryTracker.createPacket17();
            this.z = false;
            this.dataAnimation.animation().setReverse(false);
            if (this.blockPosDirectionHelper != null) {
               Queue queue3 = this.queue;
               BlockPos slot513 = this.blockPosDirectionHelper.getPos();
               queue3.remove(slot513);
            }

            this.blockPosDirectionHelper = null;
            if (!this.isSetting2()) {
               this.firstIsMineTarget = true;
            }
         }

         if (this.blockPosDirectionHelper2 != null) {
            Vec3d vec = client.player.getEyePos();
            Vec3d setting667 = this.blockPosDirectionHelper2.getPos().toCenterPos();
            if (vec.squaredDistanceTo(setting667) > ((NumberSetting)this.numberSetting1).computeConfig9()
               || this.blockPosDirectionHelper2.computePosition24() > (Integer)this.numberSetting2.getValue()) {
               this.createSetting15(this.blockPosDirectionHelper2);
               this.dataAnimation2.animation().setReverse(false);
               Queue queue4 = this.queue;
               BlockPos setting668 = this.blockPosDirectionHelper2.getPos();
               queue4.remove(setting668);
               this.blockPosDirectionHelper2 = null;
            }
         }

         if (this.blockPosDirectionHelper2 != null) {
            BlockState state3 = this.blockPosDirectionHelper2.computeConfig17();
            ClientWorld world3 = client.world;
            BlockPos setting669 = this.blockPosDirectionHelper2.getPos();
            ClientWorld world4 = world3;
            BlockState state4 = state3;
            float setting670 = this.computeSetting4(state4, world4, setting669);
            this.blockPosDirectionHelper2.createPosition36(setting670);
            if (this.blockPosDirectionHelper2.computeConfig15() >= (Float)this.numberSetting3.getValue()) {
               if (this.isSetting4(this.blockPosDirectionHelper2.computeConfig17())) {
                  if (!this.isDistance6() || (Boolean)this.breakSetting.getValue() || this.normalSilentMode.getValue() == NukerNormalSilentMode.prevPLAYER) {
                     this.createSetting16(this.blockPosDirectionHelper2);
                     this.blockPosDirectionHelper2.getValue72();
                  }
               } else {
                  this.createSetting15(this.blockPosDirectionHelper2);
                  this.dataAnimation2.animation().setReverse(false);
                  Queue queue5 = this.queue;
                  BlockPos setting671 = this.blockPosDirectionHelper2.getPos();
                  queue5.remove(setting671);
                  this.blockPosDirectionHelper2 = null;
               }
            }
         }

         if (!this.queue2.isEmpty() && this.lastMineTarget <= 0) {
            BlockPosDirectionHelper blockPosDirectionHelper3 = (BlockPosDirectionHelper)this.queue2.poll();
            if (blockPosDirectionHelper3 != null) {
               this.createSetting14(blockPosDirectionHelper3);
               this.lastMineTarget = 5;
            }
         }

         if (this.queue2.isEmpty()) {
            BlockPosDirectionHelper blockPosDirectionHelper4 = this.computeSetting6();
            if (blockPosDirectionHelper4 != null && (this.blockPosDirectionHelper == null && (Boolean)this.booleanSetting3.getValue() || this.isSetting2())) {
               this.createSetting12(blockPosDirectionHelper4);
            }
         }
      }
   }

   public float computeSetting4(BlockState state, BlockView blockView, BlockPos pos) {
      if (this.normalSilentMode.getValue() == NukerNormalSilentMode.prevPLAYER) {
         ClientWorld world2 = client.world;
         ClientPlayerEntity setting672 = client.player;
         return state.calcBlockBreakingDelta((PlayerEntity)setting672, (BlockView)world2, pos);
      }

      float position371 = state.getHardness(blockView, pos);
      if (position371 == -1.0F) {
         return 0.0F;
      }

      byte position372;
      if (this.isEvent2(state)) {
         position372 = 30;
      } else {
         position372 = 100;
      }

      byte mineTarget60 = position372;
      return this.computeMineTarget(state) / position371 / mineTarget60;
   }

   private float computeMineTarget(BlockState state) {
      int mineTarget61 = AutoTool.computeMineTarget3(state);
      float mineTarget62 = client.player.getInventory().getStack(mineTarget61).getMiningSpeedMultiplier(state);
      if (mineTarget62 > 1.0F) {
         ItemStack stack = client.player.getInventory().getStack(mineTarget61);
         int mineTarget63 = EnchantmentUtils.computeItemStack4(stack, Enchantments.EFFICIENCY);
         if (mineTarget63 > 0 && !stack.isEmpty()) {
            mineTarget62 += mineTarget63 * mineTarget63 + 1;
         }
      }

      if (StatusEffectUtil.hasHaste((LivingEntity)client.player)) {
         mineTarget62 *= 1.0F + (StatusEffectUtil.getHasteAmplifier((LivingEntity)client.player) + 1) * 0.2F;
      }

      RegistryEntry registryEntry = StatusEffects.MINING_FATIGUE;
      if (client.player.hasStatusEffect(registryEntry)) {
         RegistryEntry registryEntry2 = StatusEffects.MINING_FATIGUE;

         mineTarget62 *= switch (client.player.getStatusEffect(registryEntry2).getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
      }

      if (!client.player.isOnGround()) {
         mineTarget62 /= 5.0F;
      }

      return mineTarget62;
   }

   private boolean isEvent2(BlockState state) {
      if (state.isToolRequired()) {
         int event1383 = AutoTool.computeMineTarget3(state);
         return client.player.getInventory().getStack(event1383).isSuitableFor(state);
      } else {
         return true;
      }
   }

   @EventListener
   public void onAttackBlock(AttackBlockEvent attackBlockEvent) {
      if (!client.player.isCreative() && !client.player.isSpectator()) {
         attackBlockEvent.cancel();
         if (attackBlockEvent.getState().getBlock().getHardness() != -1.0F && this.isSetting4(attackBlockEvent.getState())) {
            Queue setting673 = this.queue;
            BlockPos pos = attackBlockEvent.getPos();
            if (!setting673.contains(pos)) {
               Vec3d vec = client.player.getEyePos();
               Vec3d setting674 = attackBlockEvent.getPos().toCenterPos();
               if (vec.squaredDistanceTo(setting674) > ((NumberSetting)this.numberSetting1).computeConfig9()) {
                  return;
               }

               setting673 = this.queue;
               BlockPos setting675 = attackBlockEvent.getPos();
               setting673.add(setting675);
               return;
            }
         }
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (sendImmediatelyEvent.getPacket() instanceof UpdateSelectedSlotC2SPacket && (Boolean)this.booleanSetting6.getValue()) {
         this.blockPosDirectionHelper2.createPosition37(0.0F, 0.0F);
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet setting676 = channelRead0Event.getPacket();
      if (setting676 instanceof BlockUpdateS2CPacket && !this.isSetting4(((BlockUpdateS2CPacket)setting676).getState()) && this.blockPosDirectionHelper != null) {
         BlockPos setting677 = this.blockPosDirectionHelper.getPos();
         BlockPos pos = ((BlockUpdateS2CPacket)setting676).getPos();
         if (setting677.equals(pos)) {
            this.dataAnimation.animation().setReverse(false);
            if (this.z) {
               Managers.inventoryTracker.createPacket17();
               this.z = false;
            }

            this.blockPosDirectionHelper = null;
            boolean isPacket62;
            if (!this.isSetting2()) {
               isPacket62 = true;
            } else {
               isPacket62 = false;
            }

            this.firstIsMineTarget = isPacket62;
         }
      }
   }

   private List createSetting11(Vec3d vec) {
      ArrayList arrayList = new ArrayList();
      double setting678 = Math.ceil(((Float)this.numberSetting1.getValue()).floatValue());

      for (double setting679 = -setting678; setting679 <= setting678; setting679++) {
         double setting680;
         if ((Boolean)this.booleanSetting1_1.getValue()) {
            setting680 = 0.0;
         } else {
            setting680 = -setting678;
         }

         for (double setting681 = setting680; setting681 <= setting678; setting681++) {
            for (double setting682 = -setting678; setting682 <= setting678; setting682++) {
               BlockPos pos = new BlockPos(new Vec3i((int)(vec.getX() + setting679), (int)(vec.getY() + setting681), (int)(vec.getZ() + setting682)));
               arrayList.add(pos);
            }
         }
      }

      return arrayList;
   }

   public void createSetting12(BlockPosDirectionHelper blockPosDirectionHelper3) {
      if (this.isSetting4(blockPosDirectionHelper3.computeConfig17()) && !this.isSlot(blockPosDirectionHelper3.getPos())) {
         if (!(Boolean)this.booleanSetting3.getValue()) {
            this.blockPosDirectionHelper2 = blockPosDirectionHelper3;
            this.queue2.offer(blockPosDirectionHelper3);
         } else if ((!this.lastIsMineTarget || this.isSetting2()) && !this.firstIsMineTarget) {
            if (!this.isSetting2() && !this.lastIsMineTarget) {
               if (this.blockPosDirectionHelper != null) {
                  this.blockPosDirectionHelper2 = blockPosDirectionHelper3;
                  this.queue2.offer(blockPosDirectionHelper3);
                  this.lastIsMineTarget = true;
                  return;
               }

               this.blockPosDirectionHelper = this.blockPosDirectionHelper2.createPosition38();
               Setting setting683 = this.numberSetting4;
               BlockPosDirectionHelper blockPosDirectionHelper4 = this.blockPosDirectionHelper;
               this.dataAnimation = new DataAnimation(blockPosDirectionHelper4, createSetting102(((Integer)setting683.getValue()).intValue()));
            }

            this.blockPosDirectionHelper2 = blockPosDirectionHelper3;
            this.queue2.offer(blockPosDirectionHelper3);
         }
      }
   }

   @EventListener
   public void createSetting13(Render3DContext render3DContext) {
      if (!client.player.isCreative() && !client.player.isSpectator()) {
         Iterator event1384 = this.queue.iterator();

         while (event1384.hasNext()) {
            BlockPos pos = (BlockPos)event1384.next();
            render3DContext.boxRenderer.computeColor17(pos, Color.white, ColorHelper3.getInstance().createSetting89(160), ShapeMode.Lines);
         }

         if (this.dataAnimation2 != null && this.dataAnimation2.animation().getEasedProgress() > 0.01F) {
            this.computeSetting5(render3DContext, this.dataAnimation2, true);
         }

         if (this.dataAnimation != null && this.dataAnimation.animation().getEasedProgress() > 0.01F) {
            this.computeSetting5(render3DContext, this.dataAnimation, false);
         }
      }
   }

   public void computeSetting5(Render3DContext render3DContext, DataAnimation dataAnimation3, boolean isSetting218) {
      BlockPosDirectionHelper blockPosDirectionHelper3 = dataAnimation3.getData();
      EasingAnimation unidentifiedHelper7 = dataAnimation3.animation();
      int setting684 = (int)(40.0 * unidentifiedHelper7.getEasedProgress());
      int setting685 = (int)(100.0 * unidentifiedHelper7.getEasedProgress());
      Color color;
      Color setting686;
      if ((Boolean)this.booleanSetting10.getValue()) {
         Color setting687;
         if (!this.isSetting4(blockPosDirectionHelper3.computeConfig17())) {
            setting687 = ((ColorSetting)this.colorSetting2).createColor18(setting684);
         } else {
            setting687 = ColorUtils.createColor38(Math.min(blockPosDirectionHelper3.computeConfig15(), 1.0F), ((ColorSetting)this.colorSetting2).createColor18(setting684), ((ColorSetting)this.colorSetting1).createColor18(setting684));
         }

         color = setting687;
         if (!this.isSetting4(blockPosDirectionHelper3.computeConfig17())) {
            setting687 = ((ColorSetting)this.colorSetting2).createColor18(setting685);
         } else {
            setting687 = ColorUtils.createColor38(Math.min(blockPosDirectionHelper3.computeConfig15(), 1.0F), ((ColorSetting)this.colorSetting2).createColor18(setting685), ((ColorSetting)this.colorSetting1).createColor18(setting685));
         }

         setting686 = setting687;
      } else {
         Color setting688;
         if (!(blockPosDirectionHelper3.computeConfig15() >= 0.95F) && this.isSetting4(blockPosDirectionHelper3.computeConfig17())) {
            setting688 = ((ColorSetting)this.colorSetting1).createColor18(setting684);
         } else {
            setting688 = ((ColorSetting)this.colorSetting2).createColor18(setting684);
         }

         color = setting688;
         if (!(blockPosDirectionHelper3.computeConfig15() >= 0.95F) && this.isSetting4(blockPosDirectionHelper3.computeConfig17())) {
            setting688 = ((ColorSetting)this.colorSetting1).createColor18(setting685);
         } else {
            setting688 = ((ColorSetting)this.colorSetting2).createColor18(setting685);
         }

         setting686 = setting688;
      }

      BlockPos pos = blockPosDirectionHelper3.getPos();
      VoxelShape voxelShape = VoxelShapes.fullCube();
      if (!isSetting218 || blockPosDirectionHelper3.computeConfig15() < (Float)this.numberSetting3.getValue()) {
         BlockState setting689 = blockPosDirectionHelper3.computeConfig17();
         ClientWorld world2 = client.world;
         voxelShape = setting689.getOutlineShape((BlockView)world2, pos);
         VoxelShape voxelShape2;
         if (voxelShape.isEmpty()) {
            voxelShape2 = VoxelShapes.fullCube();
         } else {
            voxelShape2 = voxelShape;
         }

         voxelShape = voxelShape2;
      }

      Box box = voxelShape.getBoundingBox();
      Vec3d vec = box.offset(pos).getCenter();
      float setting690;
      if (isSetting218) {
         setting690 = (Float)this.numberSetting3.getValue();
      } else {
         setting690 = 1.0F;
      }

      float setting691 = setting690;
      if ((!isSetting218 || !(blockPosDirectionHelper3.computeConfig15() >= (Float)this.numberSetting3.getValue())) && this.isSetting4(blockPosDirectionHelper3.computeConfig17())) {
         setting690 = MathHelper.clamp((blockPosDirectionHelper3.computeConfig15() + (blockPosDirectionHelper3.computeConfig15() - blockPosDirectionHelper3.computeConfig16()) * render3DContext.newMatrix) / setting691, 0.0F, 1.0F);
      } else {
         setting690 = 1.0F;
      }

      float setting692 = setting690;
      double setting693 = (box.maxX - box.minX) / 2.0;
      double setting694 = (box.maxY - box.minY) / 2.0;
      double setting695 = (box.maxZ - box.minZ) / 2.0;
      Box setting696 = new Box(vec, vec);
      double setting697 = setting693 * setting692;
      double setting698 = setting694 * setting692;
      double setting699 = setting695 * setting692;
      double setting700 = setting698;
      double setting701 = setting697;
      Box setting702 = setting696.expand(setting701, setting700, setting699);
      render3DContext.boxRenderer.computeColor18(setting702, color, setting686, ShapeMode.SIDE);
      if ((Boolean)this.booleanSetting9.getValue()) {
         RenderUtils.renderMatrix26(render3DContext.matrices, String.valueOf(blockPosDirectionHelper3.computePosition24()), vec, -1);
      }
   }

   public BlockPosDirectionHelper computeSetting6() {
      if (this.sphereSelectMode.getValue() == NukerSphereSelectMode.SPHERE) {
         Iterator setting703 = this.createSetting11(client.player.getPos()).iterator();

         while (setting703.hasNext()) {
            BlockPos pos = (BlockPos)setting703.next();
            BlockState state = client.world.getBlockState(pos);
            if (this.isSetting4(state) && !this.isSlot(pos)) {
               Vec3d setting704 = client.player.getEyePos();
               Vec3d vec = pos.toCenterPos();
               if (!(setting704.squaredDistanceTo(vec) > ((NumberSetting)this.numberSetting1).computeConfig9())) {
                  int setting705 = pos.getY();
                  setting704 = client.player.getEyePos();
                  Vec3d setting706 = pos.toCenterPos();
                  double setting707 = setting704.squaredDistanceTo(setting706);
                  if (setting705 > -128 || setting705 == -128 && setting707 < Double.MAX_VALUE) {
                     label74:
                     while (true) {
                        BlockPos setting708 = pos;
                        int setting709 = setting705;
                        double setting710 = setting707;

                        while (setting703.hasNext()) {
                           pos = (BlockPos)setting703.next();
                           state = client.world.getBlockState(pos);
                           if (this.isSetting4(state) && !this.isSlot(pos)) {
                              setting704 = client.player.getEyePos();
                              Vec3d setting711 = pos.toCenterPos();
                              if (!(setting704.squaredDistanceTo(setting711) > ((NumberSetting)this.numberSetting1).computeConfig9())) {
                                 setting705 = pos.getY();
                                 setting704 = client.player.getEyePos();
                                 Vec3d setting712 = pos.toCenterPos();
                                 setting707 = setting704.squaredDistanceTo(setting712);
                                 if (setting705 > setting709 || setting705 == setting709 && setting707 < setting710) {
                                    continue label74;
                                 }
                              }
                           }
                        }

                        if (setting708 != null) {
                           BlockPos setting713 = setting708;
                           boolean isSetting219 = (Boolean)this.booleanSetting2_1.getValue();
                           BlockPos setting714 = setting713;
                           BlockPos setting715;
                           Direction direction;
                           if (isSetting219) {
                              BlockPos setting716 = setting714;
                              direction = PlacementUtils.computeYaw2(setting708);
                              setting715 = setting716;
                           } else {
                              BlockPos setting717 = setting714;
                              direction = Direction.UP;
                              setting715 = setting717;
                           }

                           return new BlockPosDirectionHelper(setting715, direction);
                        }

                        return null;
                     }
                  }
               }
            }
         }
      } else {
         if (this.queue.isEmpty()) {
            return null;
         }

         if (this.blockPosDirectionHelper != null && this.blockPosDirectionHelper2 != null) {
            return null;
         }

         BlockPos setting718 = (BlockPos)(new LinkedList<>(this.queue)).poll();
         if (this.blockPosDirectionHelper2 != null && this.blockPosDirectionHelper2.getPos().equals(setting718)) {
            setting718 = (BlockPos)this.queue.poll();
         }

         if (setting718 != null) {
            Direction setting719;
            if ((Boolean)this.booleanSetting2_1.getValue()) {
               setting719 = PlacementUtils.computeYaw2(setting718);
            } else {
               setting719 = Direction.UP;
            }

            return new BlockPosDirectionHelper(setting718, setting719);
         }
      }

      return null;
   }

   public void createSetting14(BlockPosDirectionHelper blockPosDirectionHelper3) {
      if ((Boolean)this.booleanSetting3.getValue()) {
         if ((Boolean)this.booleanSetting8.getValue()) {
            Action action = Action.STOP_DESTROY_BLOCK;
            ServerManager serverManager2 = Managers.serverManager;
            PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(action, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager2.sendPacket('\uf560', playerActionC2SPacket);
            action = Action.START_DESTROY_BLOCK;
            serverManager2 = Managers.serverManager;
            playerActionC2SPacket = new PlayerActionC2SPacket(action, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager2.sendPacket('\uf560', playerActionC2SPacket);
            action = Action.ABORT_DESTROY_BLOCK;
            serverManager2 = Managers.serverManager;
            playerActionC2SPacket = new PlayerActionC2SPacket(action, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager2.sendPacket('\uf560', playerActionC2SPacket);
            action = Action.STOP_DESTROY_BLOCK;
            serverManager2 = Managers.serverManager;
            playerActionC2SPacket = new PlayerActionC2SPacket(action, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager2.sendPacket('\uf560', playerActionC2SPacket);
            Managers.serverManager.sendPacket('\uf560', new HandSwingC2SPacket(Hand.MAIN_HAND));
            Managers.serverManager.sendPacket('\uf560', new HandSwingC2SPacket(Hand.MAIN_HAND));
            Managers.serverManager.sendPacket('\uf560', new HandSwingC2SPacket(Hand.MAIN_HAND));
         } else {
            Action action2 = Action.STOP_DESTROY_BLOCK;
            ServerManager serverManager3 = Managers.serverManager;
            PlayerActionC2SPacket playerActionC2SPacket2 = new PlayerActionC2SPacket(action2, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager3.sendPacket('\uf560', playerActionC2SPacket2);
            action2 = Action.START_DESTROY_BLOCK;
            serverManager3 = Managers.serverManager;
            playerActionC2SPacket2 = new PlayerActionC2SPacket(action2, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager3.sendPacket('\uf560', playerActionC2SPacket2);
            action2 = Action.STOP_DESTROY_BLOCK;
            serverManager3 = Managers.serverManager;
            playerActionC2SPacket2 = new PlayerActionC2SPacket(action2, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager3.sendPacket('\uf560', playerActionC2SPacket2);
            action2 = Action.STOP_DESTROY_BLOCK;
            serverManager3 = Managers.serverManager;
            playerActionC2SPacket2 = new PlayerActionC2SPacket(action2, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager3.sendPacket('\uf560', playerActionC2SPacket2);
            action2 = Action.START_DESTROY_BLOCK;
            serverManager3 = Managers.serverManager;
            playerActionC2SPacket2 = new PlayerActionC2SPacket(action2, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager3.sendPacket('\uf560', playerActionC2SPacket2);
            action2 = Action.STOP_DESTROY_BLOCK;
            serverManager3 = Managers.serverManager;
            playerActionC2SPacket2 = new PlayerActionC2SPacket(action2, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager3.sendPacket('\uf560', playerActionC2SPacket2);
            Managers.serverManager.sendPacket('\uf560', new HandSwingC2SPacket(Hand.MAIN_HAND));
         }
      } else {
         Action action3 = Action.START_DESTROY_BLOCK;
         ServerManager serverManager4 = Managers.serverManager;
         PlayerActionC2SPacket playerActionC2SPacket3 = new PlayerActionC2SPacket(action3, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
         serverManager4.sendPacket('\uf560', playerActionC2SPacket3);
         if (!(Boolean)this.booleanSetting7.getValue()) {
            final BlockPosDirectionHelper blockPosDirectionHelper4 = blockPosDirectionHelper3;
            Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
               public Packet predict(int blockPosDirectionHelper3) {
                  return Nuker.createSetting18(blockPosDirectionHelper4, blockPosDirectionHelper3);
               }
            });
            action3 = Action.STOP_DESTROY_BLOCK;
            serverManager4 = Managers.serverManager;
            playerActionC2SPacket3 = new PlayerActionC2SPacket(action3, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
            serverManager4.sendPacket('\uf560', playerActionC2SPacket3);
         }
      }

      this.dataAnimation2 = new DataAnimation(blockPosDirectionHelper3, createSetting102(((Integer)this.numberSetting4.getValue()).intValue()));
   }

   public void createSetting15(BlockPosDirectionHelper blockPosDirectionHelper3) {
      Action action = Action.ABORT_DESTROY_BLOCK;
      ServerManager serverManager2 = Managers.serverManager;
      PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(action, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
      serverManager2.sendPacket('\uf560', playerActionC2SPacket);
   }

   public void createSetting16(BlockPosDirectionHelper blockPosDirectionHelper3) {
      if ((Boolean)this.booleanSetting5.getValue()) {
         float[] setting720 = RotationUtils.createVector24(blockPosDirectionHelper3.getPos().toCenterPos());
         if ((Boolean)this.booleanSetting7.getValue()) {
            RotationUtils.getModule9(setting720[0], setting720[1]);
         } else {
            this.getMovement2(setting720[0], setting720[1]);
         }
      }

      int setting721 = blockPosDirectionHelper3.computeConfig18();
      if (setting721 != -1 && setting721 != Managers.inventoryTracker.getSelectedSlot()) {
         this.getSetting3(setting721);
         this.createSetting17(blockPosDirectionHelper3);
         this.getSlot2(setting721);
      } else {
         this.createSetting17(blockPosDirectionHelper3);
      }

      if ((Boolean)this.booleanSetting5.getValue()) {
         RotationUtils.getMovement6();
      }
   }

   private void createSetting17(BlockPosDirectionHelper blockPosDirectionHelper3) {
      Action action = Action.STOP_DESTROY_BLOCK;
      ServerManager serverManager2 = Managers.serverManager;
      PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(action, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
      serverManager2.sendPacket('\uf560', playerActionC2SPacket);
      action = Action.ABORT_DESTROY_BLOCK;
      serverManager2 = Managers.serverManager;
      playerActionC2SPacket = new PlayerActionC2SPacket(action, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection());
      serverManager2.sendPacket('\uf560', playerActionC2SPacket);
   }

   public boolean isSetting2() {
      boolean isSetting220;
      if (this.blockPosDirectionHelper2 != null
         && (!(this.blockPosDirectionHelper2.computeConfig15() >= (Float)this.numberSetting3.getValue()) || this.isSetting4(this.blockPosDirectionHelper2.computeConfig17()))) {
         isSetting220 = false;
      } else {
         isSetting220 = true;
      }

      return isSetting220;
   }

   private void getSetting3(int setting722) {
      switch ((NukerNormalSilentMode)this.normalSilentMode.getValue()) {
         case NORMAL:
            Managers.inventoryTracker.computeSlot10(setting722);
            break;
         case SILENT:
            Managers.inventoryTracker.createEvent22(setting722);
            break;
         case SILENT_ALT:
            Managers.inventoryTracker.createWidget4(setting722);
      }
   }

   private void getSlot2(int slot514) {
      switch ((NukerNormalSilentMode)this.normalSilentMode.getValue()) {
         case SILENT:
            Managers.inventoryTracker.createPacket17();
            break;
         case SILENT_ALT:
            Managers.inventoryTracker.createWidget4(slot514);
      }
   }

   private boolean isSlot(BlockPos pos) {
      boolean isSlot39;
      if ((this.blockPosDirectionHelper2 == null || !this.blockPosDirectionHelper2.getPos().equals(pos))
         && (this.blockPosDirectionHelper == null || !this.blockPosDirectionHelper.getPos().equals(pos))) {
         isSlot39 = false;
      } else {
         isSlot39 = true;
      }

      return isSlot39;
   }

   private boolean isSetting3(Block block2) {
      if (BlockUtils.isPosition23(block2)) {
         return false;
      }

      return switch ((NukerWhitelistBlacklistMode)this.whitelistBlacklistMode.getValue()) {
         case WHITELIST -> ((BlockListSetting)this.blockListSetting1).isEvent14(block2);
         case BLACKLIST -> {
            if (!((BlockListSetting)this.blockListSetting2).isEvent14(block2)) {
               yield true;
            } else {
               yield false;
            }
         }
         case currentPLAYER -> true;
      };
   }

   public boolean isSetting4(BlockState state) {
      boolean isPacket63;
      if (!state.isAir() && state.getFluidState().isEmpty()) {
         isPacket63 = true;
      } else {
         isPacket63 = false;
      }

      return isPacket63;
   }

   static Packet createSetting18(BlockPosDirectionHelper blockPosDirectionHelper3, int setting723) {
      return new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, blockPosDirectionHelper3.getPos(), blockPosDirectionHelper3.getDirection(), setting723);
   }

   private Boolean isBooleanSetting8Visible() {
      return (Boolean)this.booleanSetting7.getValue();
   }

   private Boolean isBooleanSetting4Visible() {
      boolean isSetting221;
      if (this.normalSilentMode.getValue() != NukerNormalSilentMode.prevPLAYER) {
         isSetting221 = true;
      } else {
         isSetting221 = false;
      }

      return isSetting221;
   }

   private Boolean isNumberSetting2Visible() {
      return (Boolean)this.booleanSetting3.getValue();
   }

   private Boolean isBooleanSetting1Visible() {
      boolean isSetting222;
      if (this.sphereSelectMode.getValue() == NukerSphereSelectMode.SPHERE) {
         isSetting222 = true;
      } else {
         isSetting222 = false;
      }

      return isSetting222;
   }

   private static MatchException createSetting120() {
      return new MatchException(null, null);
   }

   private static EasingAnimation createSetting102(float setting724) {
      return new EasingAnimation(true, setting724);
   }

   private static ColorSetting createColorSetting(String str, String setting725, Color color) {
      return new ColorSetting(str, setting725, color, false, false);
   }
}
