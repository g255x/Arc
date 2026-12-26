package me.g255.arc.client.module.player;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.ScaffoldNormalGreatestMode;
import me.g255.arc.client.model.player.ScaffoldOption;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.ScaffoldHitResultBlockPosHelper;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class Scaffold extends Multitask {
   private final Map map = new HashMap();
   Setting multitask = this.registerSetting(new BooleanSetting("Rotate", "Rotates to block before placing", false));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("RotateHold", "Holds rotations to scaffold blocks", false, this::isBooleanSetting1Visible));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Grim", "Uses grim interactions", false));
   Setting grimV3 = this.registerSetting(new BooleanSetting("GrimV3", "Uses grim new interactions", false));
   Setting selection = this.registerSetting(new EnumSetting("Selection", "The selection of blocks to use for scaffold", ScaffoldOption.tempPLAYER, ScaffoldOption.values()));
   Setting whitelist = this.registerSetting(new BlockListSetting("Whitelist", "Valid block whitelist", Blocks.DIRT, Blocks.OBSIDIAN));
   Setting blacklist = this.registerSetting(new BlockListSetting("Blacklist", "Valid block blacklist", Blocks.SHULKER_BOX));
   Setting keepY = this.registerSetting(new BooleanSetting("KeepY", "Keeps the same y-level", false));
   Setting tower = this.registerSetting(new BooleanSetting("Tower", "Goes up faster when holding down space", true, this::isTowerVisible));
   Setting blockSelection = this.registerSetting(new EnumSetting("BlockSelection", "How to pick a block from the hotbar", ScaffoldNormalGreatestMode.NORMAL, ScaffoldNormalGreatestMode.values()));
   Setting render = this.registerSetting(new BooleanSetting("Render", "Renders where scaffold is placing blocks", false));
   Setting fadeTime = this.registerSetting(new NumberSetting("Fade-Time", "Timer for the fade", 0, 250, 1000));
   private ScaffoldHitResultBlockPosHelper scaffoldHitResultBlockPosHelper;
   private ScaffoldHitResultBlockPosHelper scaffoldHitResultBlockPosHelper2;
   private float[] surroundBlock2;
   private int surroundBlock3;
   public static boolean isSetting84;

   public Scaffold() {
      super("Scaffold", "Places blocks at the players feet", ModuleCategory.PLAYER, 790);
   }

   @Override
   public void enable() {
      if (client.player != null) {
         Managers.inventoryTracker.createPacket17();
      }

      this.surroundBlock3 = -1;
      this.surroundBlock2 = null;
      this.scaffoldHitResultBlockPosHelper = null;
      this.scaffoldHitResultBlockPosHelper2 = null;
      this.map.clear();
   }

   @EventListener
   public void getSetting34(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!(Boolean)this.breakSetting.getValue() && this.isDistance6()) {
         this.scaffoldHitResultBlockPosHelper = null;
         this.scaffoldHitResultBlockPosHelper2 = null;
      } else {
         int setting726 = this.createSlot7();
         if (setting726 == -1) {
            this.scaffoldHitResultBlockPosHelper = null;
            this.scaffoldHitResultBlockPosHelper2 = null;
         } else {
            this.scaffoldHitResultBlockPosHelper2 = this.computeYaw6(false);
            this.scaffoldHitResultBlockPosHelper = this.computeYaw6((Boolean)this.booleanSetting1_1.getValue());
            if (this.scaffoldHitResultBlockPosHelper == null) {
               if ((Boolean)this.grimV3.getValue() && (Boolean)this.multitask.getValue()) {
                  float setting727 = client.player.getYaw();
                  if (client.options.forwardKey.isPressed() && !client.options.backKey.isPressed()) {
                     if (client.options.leftKey.isPressed() && !client.options.rightKey.isPressed()) {
                        setting727 -= 45.0F;
                     } else if (client.options.rightKey.isPressed() && !client.options.leftKey.isPressed()) {
                        setting727 += 45.0F;
                     }
                  } else if (client.options.backKey.isPressed() && !client.options.forwardKey.isPressed()) {
                     setting727 += 180.0F;
                     if (client.options.leftKey.isPressed() && !client.options.rightKey.isPressed()) {
                        setting727 += 45.0F;
                     } else if (client.options.rightKey.isPressed() && !client.options.leftKey.isPressed()) {
                        setting727 -= 45.0F;
                     }
                  } else if (client.options.leftKey.isPressed() && !client.options.rightKey.isPressed()) {
                     setting727 -= 90.0F;
                  } else if (client.options.rightKey.isPressed() && !client.options.leftKey.isPressed()) {
                     setting727 += 90.0F;
                  }

                  this.getMovement2(MathHelper.wrapDegrees(setting727), 90.0F);
               }
            } else {
               this.setYaw3(this.scaffoldHitResultBlockPosHelper);
               if (this.scaffoldHitResultBlockPosHelper.createPosition24() == null) {
                  if (!this.isSetting35() && (Boolean)this.multitask.getValue() && this.surroundBlock2 != null) {
                     this.getMovement2(this.surroundBlock2[0], this.surroundBlock2[1]);
                  }
               } else {
                  ClientWorld slot518 = client.world;
                  BlockPos pos = this.scaffoldHitResultBlockPosHelper.computePosition21();
                  if (slot518.getBlockState(pos).isReplaceable()) {
                     if (CollisionUtils.isBox5(new Box(this.scaffoldHitResultBlockPosHelper.computePosition21()))) {
                        Direction direction = this.scaffoldHitResultBlockPosHelper.getBlockHitResult().getSide().getOpposite();
                        if (direction != null) {
                           int setting728 = Managers.inventoryTracker.getSelectedSlot();
                           if ((Boolean)this.multitask.getValue()) {
                              float[] setting729 = this.scaffoldHitResultBlockPosHelper.createPosition24();
                              if (setting729 == null) {
                                 return;
                              }

                              this.surroundBlock2 = setting729;
                              if ((Boolean)this.booleanSetting2_1.getValue()) {
                                 RotationUtils.getModule9(setting729[0], setting729[1]);
                              } else {
                                 this.getMovement2(setting729[0], setting729[1]);
                              }

                              if (setting728 != setting726) {
                                 Managers.inventoryTracker.createPacket16(setting726);
                                 PlacementUtils.createPacket9(this.scaffoldHitResultBlockPosHelper.computePosition21(), direction, Hand.MAIN_HAND, false, false);
                                 Managers.inventoryTracker.createPacket16(setting728);
                              } else {
                                 PlacementUtils.createPacket9(this.scaffoldHitResultBlockPosHelper.computePosition21(), direction, Hand.MAIN_HAND, false, false);
                              }

                              RotationUtils.getMovement6();
                           } else if (setting728 != setting726) {
                              Managers.inventoryTracker.createPacket16(setting726);
                              PlacementUtils.createPacket9(this.scaffoldHitResultBlockPosHelper.computePosition21(), direction, Hand.MAIN_HAND, false, false);
                              Managers.inventoryTracker.createPacket16(setting728);
                           } else {
                              PlacementUtils.createPacket9(this.scaffoldHitResultBlockPosHelper.computePosition21(), direction, Hand.MAIN_HAND, false, false);
                           }

                           if (!this.isSetting35() && (Boolean)this.tower.getValue() && client.options.jumpKey.isPressed()) {
                              Vec3d vec = client.player.getVelocity();
                              double slot519 = vec.y;
                              if (client.player.isOnGround() || slot519 < 0.1 || slot519 <= 0.16477328182606651) {
                                 double slot520 = vec.z;
                                 double slot521 = vec.x;
                                 client.player.setVelocity(slot521, 0.42F, slot520);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void computeEvent67(Render3DContext render3DContext) {
      if ((Boolean)this.render.getValue()) {
         Iterator event1390 = this.map.entrySet().iterator();

         while (event1390.hasNext()) {
            Entry entry = (Entry)event1390.next();
            ((EasingAnimation)entry.getValue()).setReverse(false);
            int event1391 = (int)(40.0 * ((EasingAnimation)entry.getValue()).getEasedProgress());
            int event1392 = (int)(100.0 * ((EasingAnimation)entry.getValue()).getEasedProgress());
            Color color = ColorHelper3.getInstance().createSetting89(event1391);
            Color color158 = ColorHelper3.getInstance().createSetting89(event1392);
            render3DContext.boxRenderer.computeColor17((BlockPos)entry.getKey(), color, color158, ShapeMode.SIDE);
         }

         if (this.scaffoldHitResultBlockPosHelper2 == null || this.scaffoldHitResultBlockPosHelper2.getBlockHitResult() == null) {
            return;
         }

         if ((Boolean)this.render.getValue()) {
            EasingAnimation unidentifiedHelper7 = createPosition35(((Integer)this.fadeTime.getValue()).intValue());
            Map color159 = this.map;
            BlockPos pos = this.scaffoldHitResultBlockPosHelper2.computePosition21();
            color159.put(pos, unidentifiedHelper7);
         }

         Set set = this.map.entrySet();
         final short position373 = 21118;
         final byte position374 = -74;
         final short position375 = 22714;
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object render3DContext) {
               return Scaffold.isSetting36(position375, position374, position373, (Entry)render3DContext);
            }
         };
         set.removeIf(predicate);
      }
   }

   private void setYaw3(ScaffoldHitResultBlockPosHelper scaffoldHitResultBlockPosHelper3) {
      BlockPos pos = scaffoldHitResultBlockPosHelper3.getBlockHitResult().getBlockPos();
      Direction direction = scaffoldHitResultBlockPosHelper3.getBlockHitResult().getSide();
      Vec3d yaw110 = pos.toCenterPos();
      double yaw111 = direction.getOffsetX() * 0.5F;
      double yaw112 = direction.getOffsetZ() * 0.5F;
      double yaw113 = direction.getOffsetY() * 0.5F;
      double yaw114 = yaw111;
      Vec3d vec = yaw110.add(yaw114, yaw113, yaw112);
      scaffoldHitResultBlockPosHelper3.createPosition25(RotationUtils.createVector24(vec));
      scaffoldHitResultBlockPosHelper3.setBlockHitResult(createSetting95(vec, direction, pos));
   }

   private ScaffoldHitResultBlockPosHelper computeYaw6(boolean lastIsYaw) {
      int yaw115 = (int)Math.round(client.player.getY()) - 1;
      if ((Boolean)this.keepY.getValue() && MovementUtils.isSlot17()) {
         if (client.player.isOnGround() || this.surroundBlock3 == -1) {
            this.surroundBlock3 = (int)Math.floor(client.player.getY()) - 1;
         }

         yaw115 = this.surroundBlock3;
      }

      double movement84 = client.player.getX();
      double movement85 = yaw115;
      double movement86 = client.player.getZ();
      double position376 = movement85;
      double position377 = movement84;
      BlockPos pos = this.createPosition32(position377, position376, movement86);
      if (!lastIsYaw && !client.world.getBlockState(pos).isReplaceable()) {
         return null;
      }

      Direction[] directions = Direction.values();
      int position378 = directions.length;

      for (int index209 = 0; index209 < position378; index209++) {
         Direction direction = directions[index209];
         BlockPos position379 = pos.offset(direction);
         if (!client.world.getBlockState(position379).isReplaceable()) {
            return ScaffoldHitResultBlockPosHelper.createPosition23(position379, direction.getOpposite());
         }
      }

      directions = Direction.values();
      position378 = directions.length;

      for (int index210 = 0; index210 < position378; index210++) {
         Direction position380 = directions[index210];
         BlockPos position381 = pos.offset(position380);
         if (client.world.getBlockState(position381).isReplaceable()) {
            Direction[] directions2 = Direction.values();
            int position382 = directions2.length;

            for (int index211 = 0; index211 < position382; index211++) {
               Direction position383 = directions2[index211];
               BlockPos position384 = position381.offset(position383);
               if (!client.world.getBlockState(position384).isReplaceable()) {
                  return ScaffoldHitResultBlockPosHelper.createPosition23(position384, position383.getOpposite());
               }
            }
         }
      }

      return null;
   }

   public BlockPos createPosition32(double position385, double position386, double position387) {
      int slot522 = MathHelper.floor(position385);
      int slot523 = (int)Math.round(position386);
      int slot524 = MathHelper.floor(position387);
      return new BlockPos(slot522, slot523, slot524);
   }

   private int createSlot7() {
      int slot525;
      ItemStack stack;
      label97: {
         label96: {
            ItemStack slot526 = Managers.inventoryTracker.computeSlot11();
            if (!slot526.isEmpty()) {
               Item slot527 = slot526.getItem();
               if (slot527 instanceof BlockItem) {
                  if (this.isSetting34(((BlockItem)slot527).getBlock())) {
                     return Managers.inventoryTracker.getSelectedSlot();
                  }

                  slot525 = 0;
                  stack = client.player.getInventory().getStack(0);
                  if (!stack.isEmpty()) {
                     Item slot528 = stack.getItem();
                     if (slot528 instanceof BlockItem && this.isSetting34(((BlockItem)slot528).getBlock())) {
                        if (this.blockSelection.getValue() == ScaffoldNormalGreatestMode.NORMAL) {
                           return slot525;
                        }

                        int slot529 = stack.getCount();

                        while (++slot525 < 9) {
                           stack = client.player.getInventory().getStack(slot525);
                           if (!stack.isEmpty()) {
                              slot528 = stack.getItem();
                              if (slot528 instanceof BlockItem && this.isSetting34(((BlockItem)slot528).getBlock())) {
                                 if (this.blockSelection.getValue() == ScaffoldNormalGreatestMode.NORMAL) {
                                    return slot525;
                                 }

                                 if (stack.getCount() > slot529) {
                                    break label97;
                                 }
                              }
                           }
                        }

                        return 0;
                     }
                  }

                  slot525++;
                  break label96;
               }
            }

            slot525 = 0;
         }

         while (true) {
            if (slot525 >= 9) {
               return -1;
            }

            PlayerInventory slot530 = client.player.getInventory();
            int slot531 = slot525;
            stack = slot530.getStack(slot531);
            if (!stack.isEmpty()) {
               Item slot532 = stack.getItem();
               if (slot532 instanceof BlockItem && this.isSetting34(((BlockItem)slot532).getBlock())) {
                  if (this.blockSelection.getValue() == ScaffoldNormalGreatestMode.NORMAL) {
                     return slot525;
                  }
                  break;
               }
            }

            slot525++;
         }
      }

      label62:
      while (true) {
         int slot533 = slot525;
         int slot534 = stack.getCount();

         while (++slot525 < 9) {
            stack = client.player.getInventory().getStack(slot525);
            if (!stack.isEmpty()) {
               Item slot535 = stack.getItem();
               if (slot535 instanceof BlockItem && this.isSetting34(((BlockItem)slot535).getBlock())) {
                  if (this.blockSelection.getValue() == ScaffoldNormalGreatestMode.NORMAL) {
                     return slot525;
                  }

                  if (slot533 == -1 || stack.getCount() > slot534) {
                     continue label62;
                  }
               }
            }
         }

         return slot533;
      }
   }

   private boolean isSetting34(Block block2) {
      return switch ((ScaffoldOption)this.selection.getValue()) {
         case lastPLAYER -> ((BlockListSetting)this.whitelist).isEvent14(block2);
         case firstPLAYER -> {
            if (!((BlockListSetting)this.blacklist).isEvent14(block2)) {
               yield true;
            } else {
               yield false;
            }
         }
         case tempPLAYER -> true;
      };
   }

   public boolean isSetting35() {
      boolean isSetting223;
      if (!(Boolean)this.booleanSetting2_1.getValue() && !(Boolean)this.grimV3.getValue()) {
         isSetting223 = false;
      } else {
         isSetting223 = true;
      }

      return isSetting223;
   }

   static boolean isSetting36(int setting730, short setting731, short setting732, Entry entry) {
      return ((EasingAnimation)entry.getValue()).getEasedProgress() == 0.0;
   }

   private Boolean isTowerVisible() {
      boolean isSetting224;
      if (!this.isSetting35()) {
         isSetting224 = true;
      } else {
         isSetting224 = false;
      }

      return isSetting224;
   }

   private Boolean isBooleanSetting1Visible() {
      return (Boolean)this.multitask.getValue();
   }

   private static MatchException getDecimalFormat() {
      return new MatchException(null, null);
   }

   private static BlockHitResult createSetting95(Vec3d vec, Direction direction, BlockPos pos) {
      return new BlockHitResult(vec, direction, pos, false);
   }

   private static EasingAnimation createPosition35(float position388) {
      return new EasingAnimation(true, position388);
   }
}
