package me.g255.arc.client.module.combat;

import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.Axis;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PistonKick extends Multitask {
   private final Vec3d[] crystal40 = new Vec3d[]{createVector32(0.3, 0.3), createVector32(0.3, -0.3), createVector32(-0.3, 0.3), createVector32(-0.3, -0.3)};
   Setting multitask = this.registerSetting(new NumberSetting("Delay", "Delay between place", 0, 2, 20));
   Setting delay = this.registerSetting(new BooleanSetting("1.12", "Use 1.12 placement", false));
   Setting targetRange = this.registerSetting(new NumberSetting("TargetRange", "Range of target", 0.0F, 6.0F, 12.0F));
   Setting inAirTarget = this.registerSetting(new BooleanSetting("InAirTarget", "Regard people in the air as targets", true));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotate before placing and breaking", true));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystal before place", false));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "Interact block reach", 0.0, 4.5, 8.0));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "Break crystal reach", 0.0, 3.0, 8.0));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting outOfBlock = this.registerSetting(new BooleanSetting("OutOfBlock", "Push the enemy out of the burrow", true));
   Setting consecutive = this.registerSetting(new BooleanSetting("Consecutive", "Allow multiple pushes", true, this.outOfBlock::getValue));
   Setting merge = this.registerSetting(new BooleanSetting("Merge", "Push enemies from multiple squares into one square", false));
   Setting ignoreNakeds = this.registerSetting(new BooleanSetting("IgnoreNakeds", "Ignore players with no items", false));
   TickStopwatch unidentifiedHelper22 = new TickStopwatch();
   public static boolean newIsCrystal;

   public PistonKick() {
      super("PistonKick", "Use pistons to push enemies out of their comfort zone", ModuleCategory.COMBAT);
   }

   @EventListener
   public void createFriend(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (this.unidentifiedHelper22.hasElapsed((Number)this.multitask.getValue()) && !Blink.isSetting41() && ((Boolean)this.breakSetting.getValue() || !this.isDistance6())) {
         Iterator friend29 = client.world.getPlayers().iterator();

         label270:
         while (friend29.hasNext()) {
            Object friend30 = friend29.next();
            if (!((AbstractClientPlayerEntity)friend30).getAbilities().creativeMode
               && friend30 != client.player
               && (!(Boolean)this.ignoreNakeds.getValue() || !WorldUtils.isEntity2((LivingEntity)friend30))
               && ((AbstractClientPlayerEntity)friend30).isAlive()
               && !Managers.friendManager.isColor23(((AbstractClientPlayerEntity)friend30).getName())) {
               ClientPlayerEntity friend31 = client.player;
               if (!(((AbstractClientPlayerEntity)friend30).squaredDistanceTo((Entity)friend31) > (Float)this.targetRange.getValue() * (Float)this.targetRange.getValue())
                  && ((Boolean)this.inAirTarget.getValue() || ((AbstractClientPlayerEntity)friend30).isOnGround())) {
                  Box box = ((AbstractClientPlayerEntity)friend30).getBoundingBox().contract(0.07);
                  boolean newIsFriend = CollisionUtils.isBox4((Entity)friend30, box);
                  if (newIsFriend && (Boolean)this.outOfBlock.getValue()) {
                     Vec3d[] friend32 = this.crystal40;
                     int friend33 = friend32.length;
                     int friend34 = 0;
                     if (0 < friend33) {
                        Vec3d vec = friend32[0];
                        Vec3d distance97 = ((AbstractClientPlayerEntity)friend30).getPos().add(vec);
                        Mutable mutable = new Mutable(distance97.x, distance97.y, distance97.z);
                        Direction[] directions = BoxUtils.position9;
                        int position189 = directions.length;
                        int position190 = 0;

                        label209:
                        while (true) {
                           Direction crystal366 = directions[position190];
                           double position191 = crystal366.getAxis() != Axis.X
                              ? ((AbstractClientPlayerEntity)friend30).getX()
                              : ((BlockPos)mutable).getX() + 0.5 + crystal366.getOffsetX() * 0.8;
                           double position192 = crystal366.getAxis() != Axis.Z
                              ? ((AbstractClientPlayerEntity)friend30).getZ()
                              : ((BlockPos)mutable).getZ() + 0.5 + crystal366.getOffsetZ() * 0.8;
                           if (!CollisionUtils.isBox4(
                              client.player,
                              new Box(
                                 position191 - 0.3,
                                 ((AbstractClientPlayerEntity)friend30).getY(),
                                 position192 - 0.3,
                                 position191 + 0.3,
                                 ((AbstractClientPlayerEntity)friend30).getY() + (!((AbstractClientPlayerEntity)friend30).isCrawling() ? 1.8 : 0.6),
                                 position192 + 0.3
                              )
                           )) {
                              Direction crystal367 = crystal366.getOpposite();
                              if (this.isPosition4(((BlockPos)mutable).offset(crystal367), crystal366, (Boolean)this.breakCrystal.getValue())) {
                                 this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                                 return;
                              }

                              if (!((AbstractClientPlayerEntity)friend30).isCrawling()) {
                                 Direction crystal368 = crystal366.getOpposite();
                                 if (this.isPosition4(((BlockPos)mutable).offset(crystal368).up(), crystal366, (Boolean)this.breakCrystal.getValue())) {
                                    this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                                    return;
                                 }
                              }
                           }

                           position190++;

                           while (position190 >= 4) {
                              if (++friend34 >= friend33) {
                                 break label209;
                              }

                              vec = friend32[friend34];
                              distance97 = ((AbstractClientPlayerEntity)friend30).getPos().add(vec);
                              mutable = new Mutable(distance97.x, distance97.y, distance97.z);
                              directions = BoxUtils.position9;
                              position189 = directions.length;
                              position190 = 0;
                           }
                        }
                     }
                  }

                  if (newIsFriend && (Boolean)this.outOfBlock.getValue() && (Boolean)this.consecutive.getValue()) {
                     Vec3d[] vector65 = this.crystal40;
                     int vector66 = vector65.length;
                     int vector67 = 0;
                     if (0 < vector66) {
                        Vec3d vector68 = vector65[0];
                        Vec3d position193 = ((AbstractClientPlayerEntity)friend30).getPos().add(vector68);
                        Mutable mutable2 = new Mutable(position193.x, position193.y, position193.z);
                        Direction[] directions2 = BoxUtils.position9;
                        int position194 = directions2.length;
                        int position195 = 0;

                        label245:
                        while (true) {
                           Direction crystal369 = directions2[position195];
                           double position196 = crystal369.getAxis() != Axis.X
                              ? ((AbstractClientPlayerEntity)friend30).getX()
                              : ((BlockPos)mutable2).getX() + 0.5 + crystal369.getOffsetX() * 0.8;
                           double position197 = crystal369.getAxis() != Axis.Z
                              ? ((AbstractClientPlayerEntity)friend30).getZ()
                              : ((BlockPos)mutable2).getZ() + 0.5 + crystal369.getOffsetZ() * 0.8;
                           Mutable mutable3 = new Mutable(position196, ((BlockPos)mutable2).getY(), position197);
                           Box position198 = new Box(mutable3);
                           Box position199 = ((AbstractClientPlayerEntity)friend30).getBoundingBox().contract(0.07);
                           label236:
                           if (position198.intersects(position199)) {
                              if (client.world.getBlockState((BlockPos)mutable3).getPistonBehavior() != PistonBehavior.DESTROY
                                 && !client.world.isAir((BlockPos)mutable3)) {
                                 ClientWorld world2 = client.world;
                                 BlockPos position200 = ((BlockPos)mutable3).up();
                                 if (world2.getBlockState(position200).getPistonBehavior() != PistonBehavior.DESTROY) {
                                    ClientWorld world3 = client.world;
                                    BlockPos position201 = ((BlockPos)mutable3).up();
                                    if (!world3.isAir(position201)) {
                                       break label236;
                                    }
                                 }
                              }

                              Direction[] directions3 = BoxUtils.position9;
                              position194 = directions3.length;
                              int position202 = 0;

                              do {
                                 Direction position203 = directions3[position202];
                                 if (position203 != crystal369.getOpposite()) {
                                    double position204 = position203.getAxis() != Axis.X ? position196 : ((BlockPos)mutable3).getX() + 0.5 + position203.getOffsetX() * 0.8;
                                    double position205 = position203.getAxis() != Axis.Z ? position197 : ((BlockPos)mutable3).getZ() + 0.5 + position203.getOffsetZ() * 0.8;
                                    if (!CollisionUtils.isBox4(
                                       client.player,
                                       new Box(
                                          position204 - 0.3,
                                          ((AbstractClientPlayerEntity)friend30).getY(),
                                          position205 - 0.3,
                                          position204 + 0.3,
                                          ((AbstractClientPlayerEntity)friend30).getY() + (!((AbstractClientPlayerEntity)friend30).isCrawling() ? 1.8 : 0.6),
                                          position205 + 0.3
                                       )
                                    )) {
                                       Direction crystal370 = crystal369.getOpposite();
                                       if (this.isPosition4(((BlockPos)mutable2).offset(crystal370), crystal369, (Boolean)this.breakCrystal.getValue())) {
                                          this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                                          return;
                                       }

                                       if (!((AbstractClientPlayerEntity)friend30).isCrawling()) {
                                          Direction crystal371 = crystal369.getOpposite();
                                          if (this.isPosition4(((BlockPos)mutable2).offset(crystal371).up(), crystal369, (Boolean)this.breakCrystal.getValue())) {
                                             this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                                             return;
                                          }
                                       }
                                       break;
                                    }
                                 }
                              } while (++position202 < 4);
                           }

                           position195++;

                           while (position195 >= 4) {
                              if (++vector67 >= vector66) {
                                 break label245;
                              }

                              vector68 = vector65[vector67];
                              position193 = ((AbstractClientPlayerEntity)friend30).getPos().add(vector68);
                              mutable2 = new Mutable(position193.x, position193.y, position193.z);
                              directions2 = BoxUtils.position9;
                              position194 = directions2.length;
                              position195 = 0;
                           }
                        }
                     }
                  }

                  if (newIsFriend && (Boolean)this.merge.getValue()) {
                     Vec3d[] vector69 = this.crystal40;
                     int vector70 = vector69.length;
                     int vector71 = 0;
                     if (0 < vector70) {
                        Vec3d position206 = vector69[0];
                        Vec3d position207 = ((AbstractClientPlayerEntity)friend30).getPos().add(position206);
                        Mutable mutable4 = new Mutable(position207.x, position207.y, position207.z);
                        Direction[] directions4 = BoxUtils.position9;
                        int position208 = directions4.length;
                        int position209 = 0;

                        while (true) {
                           Direction crystal372 = directions4[position209];
                           double crystal373 = crystal372.getAxis() != Axis.X
                              ? ((AbstractClientPlayerEntity)friend30).getX()
                              : ((BlockPos)mutable4).getX() + 0.5 + crystal372.getOffsetX() * 0.8;
                           double crystal374 = crystal372.getAxis() != Axis.Z
                              ? ((AbstractClientPlayerEntity)friend30).getZ()
                              : ((BlockPos)mutable4).getZ() + 0.5 + crystal372.getOffsetZ() * 0.8;
                           Box crystal375 = new Box(new Mutable(crystal373, ((AbstractClientPlayerEntity)friend30).getY(), crystal374));
                           Box crystal376 = ((AbstractClientPlayerEntity)friend30).getBoundingBox().contract(0.07);
                           if (crystal375.intersects(crystal376)) {
                              Direction crystal377 = crystal372.getOpposite();
                              if (this.isPosition4(((BlockPos)mutable4).offset(crystal377), crystal372, (Boolean)this.breakCrystal.getValue())) {
                                 this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                                 return;
                              }

                              if (!((AbstractClientPlayerEntity)friend30).isCrawling()) {
                                 Direction crystal378 = crystal372.getOpposite();
                                 if (this.isPosition4(((BlockPos)mutable4).offset(crystal378).up(), crystal372, (Boolean)this.breakCrystal.getValue())) {
                                    this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
                                    return;
                                 }
                              }
                           }

                           position209++;

                           while (position209 >= 4) {
                              if (++vector71 >= vector70) {
                                 continue label270;
                              }

                              position206 = vector69[vector71];
                              position207 = ((AbstractClientPlayerEntity)friend30).getPos().add(position206);
                              mutable4 = new Mutable(position207.x, position207.y, position207.z);
                              directions4 = BoxUtils.position9;
                              position208 = directions4.length;
                              position209 = 0;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isPosition4(BlockPos setting349, Direction position210, boolean isSlot24) {
      ClientWorld position211 = client.world;
      BlockPos position212 = setting349.offset(position210);
      if (position211.getBlockState(position212).getPistonBehavior() != PistonBehavior.DESTROY) {
         position211 = client.world;
         BlockPos position213 = setting349.offset(position210);
         if (!position211.isAir(position213)) {
            return false;
         }
      }

      Direction[] directions = BoxUtils.position8;
      int position214 = directions.length;
      int position215 = 0;

      while (true) {
         label243: {
            boolean isSlot25;
            BlockPosBlockItemHelper blockPosBlockItemHelper;
            if (position215 < position214) {
               Direction position216 = directions[position215];
               if (position216 == position210) {
                  break label243;
               }

               position211 = client.world;
               BlockPos position217 = setting349.offset(position216);
               Block block2 = position211.getBlockState(position217).getBlock();
               if (block2 != Blocks.REDSTONE_BLOCK && block2 != Blocks.REDSTONE_TORCH) {
                  break label243;
               }

               if (client.world.getBlockState(setting349).getBlock() instanceof PistonBlock) {
                  return false;
               }

               if ((Boolean)this.delay.getValue()) {
                  Direction targetDelay = BoxUtils.createPosition43(setting349, client.player);
                  if (targetDelay == Direction.UP || targetDelay == Direction.DOWN) {
                     return false;
                  }
               }

               Predicate predicate = new Predicate() {
                  @Override
                  public boolean test(Object setting350) {
                     return PistonKick.isYaw((ItemStack)setting350);
                  }
               };
               Setting setting351 = this.airPlace;
               Predicate predicate2 = predicate;
               boolean isSetting137 = (Boolean)setting351.getValue();
               setting351 = this.swapAction;
               boolean isSetting138 = isSetting137;
               Predicate predicate3 = predicate2;
               blockPosBlockItemHelper = new BlockPosBlockItemHelper(setting349, predicate3, isSetting138, (SwapMode)setting351.getValue());
               blockPosBlockItemHelper.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot24);
               if (blockPosBlockItemHelper.lastIsSlot && blockPosBlockItemHelper.currentIsSurroundBlock && (isSlot24 || blockPosBlockItemHelper.lastIsSurroundBlock) && blockPosBlockItemHelper.stackSlotHelper.isSlotValid()) {
                  isSetting138 = true;
               } else {
                  isSetting138 = false;
               }

               if (!isSetting138) {
                  return false;
               }

               if (blockPosBlockItemHelper.direction == null && blockPosBlockItemHelper.firstSlot == null) {
                  isSetting138 = false;
               } else {
                  isSetting138 = true;
               }

               isSlot25 = isSetting138;
               if (isSlot25) {
                  if ((Boolean)this.rotate.getValue()) {
                     if (blockPosBlockItemHelper.firstSlot != null) {
                        Direction yaw50 = blockPosBlockItemHelper.firstSlot;
                        RotationUtils.getYaw2(setting349.offset(yaw50), blockPosBlockItemHelper.firstSlot.getOpposite());
                     } else {
                        RotationUtils.getYaw2(setting349, blockPosBlockItemHelper.direction);
                     }
                  }

                  this.computeYaw(position210);
                  blockPosBlockItemHelper.isSlot15((Double)this.placeRange.getValue(), false, isSlot24, (Double)this.breakRange.getValue());
                  if ((Boolean)this.rotate.getValue()) {
                     if (blockPosBlockItemHelper.firstSlot != null) {
                        Direction yaw51 = blockPosBlockItemHelper.firstSlot;
                        RotationUtils.getYaw2(setting349.offset(yaw51), blockPosBlockItemHelper.firstSlot.getOpposite());
                     } else if (blockPosBlockItemHelper.direction != null) {
                        RotationUtils.getYaw2(setting349, blockPosBlockItemHelper.direction);
                     }
                  }

                  return true;
               }
            } else {
               BlockState state2 = client.world.getBlockState(setting349);
               if (state2.getBlock() instanceof PistonBlock) {
                  BlockState state3 = state2;
                  DirectionProperty directionProperty = FacingBlock.FACING;
                  if (state3.get((Property)directionProperty) == position210) {
                     Direction[] directions2 = BoxUtils.position8;
                     position215 = directions2.length;

                     for (int index125 = 0; index125 < position215; index125++) {
                        Direction slot315 = directions2[index125];
                        if (slot315 != position210
                           && (new BlockPosBlockItemHelper(
                                 setting349.offset(slot315), Items.REDSTONE_BLOCK, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                              ))
                              .isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), isSlot24, (Double)this.breakRange.getValue())) {
                           return true;
                        }
                     }

                     return false;
                  }

                  return false;
               }

               if ((Boolean)this.delay.getValue()) {
                  Direction prevDelay = BoxUtils.createPosition43(setting349, client.player);
                  if (prevDelay == Direction.UP || prevDelay == Direction.DOWN) {
                     return false;
                  }
               }

               Predicate predicate4 = new Predicate() {
                  @Override
                  public boolean test(Object setting352) {
                     return PistonKick.isYaw((ItemStack)setting352);
                  }
               };
               Setting setting353 = this.airPlace;
               Predicate predicate5 = predicate4;
               boolean isSetting139 = (Boolean)setting353.getValue();
               setting353 = this.swapAction;
               boolean isSetting140 = isSetting139;
               Predicate predicate6 = predicate5;
               blockPosBlockItemHelper = new BlockPosBlockItemHelper(setting349, predicate6, isSetting140, (SwapMode)setting353.getValue());
               blockPosBlockItemHelper.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot24);
               if (blockPosBlockItemHelper.lastIsSlot && blockPosBlockItemHelper.currentIsSurroundBlock && (isSlot24 || blockPosBlockItemHelper.lastIsSurroundBlock) && blockPosBlockItemHelper.stackSlotHelper.isSlotValid()) {
                  isSetting140 = true;
               } else {
                  isSetting140 = false;
               }

               if (!isSetting140) {
                  return false;
               }

               if (blockPosBlockItemHelper.direction == null && blockPosBlockItemHelper.firstSlot == null) {
                  isSetting140 = false;
               } else {
                  isSetting140 = true;
               }

               isSlot25 = isSetting140;
            }

            Direction[] directions3 = BoxUtils.position8;
            int setting354 = directions3.length;

            for (int index126 = 0; index126 < setting354; index126++) {
               Direction setting355 = directions3[index126];
               if (setting355 != position210) {
                  BlockPos setting356 = setting349.offset(setting355);
                  Setting setting357 = this.airPlace;
                  Item setting358 = Items.REDSTONE_BLOCK;
                  setting356 = setting356;
                  Item setting359 = setting358;
                  boolean isSetting141 = (Boolean)setting357.getValue();
                  setting357 = this.swapAction;
                  boolean isSetting142 = isSetting141;
                  setting358 = setting359;
                  BlockPosBlockItemHelper blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(setting356, setting358, isSetting142, (SwapMode)setting357.getValue());
                  if (blockPosBlockItemHelper2.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot24)
                     ? isSlot25 || PlacementUtils.isCrystal4(setting349, setting355)
                     : blockPosBlockItemHelper2.lastIsSlot && blockPosBlockItemHelper2.currentIsSurroundBlock && (isSlot24 || blockPosBlockItemHelper2.lastIsSurroundBlock) && blockPosBlockItemHelper2.stackSlotHelper.isSlotValid() && PlacementUtils.isCrystal4(blockPosBlockItemHelper2.pos, setting355.getOpposite()) && isSlot25) {
                     if (blockPosBlockItemHelper2 != null) {
                        if (!isSlot25) {
                           blockPosBlockItemHelper2.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), isSlot24, (Double)this.breakRange.getValue());
                           if (!blockPosBlockItemHelper.isSurroundBlock8((Double)this.placeRange.getValue(), isSlot24)) {
                              return true;
                           }

                           if ((Boolean)this.rotate.getValue()) {
                              if (blockPosBlockItemHelper.firstSlot != null) {
                                 Direction slot316 = blockPosBlockItemHelper.firstSlot;
                                 RotationUtils.getYaw2(setting349.offset(slot316), blockPosBlockItemHelper.firstSlot.getOpposite());
                              } else if (blockPosBlockItemHelper.direction != null) {
                                 RotationUtils.getYaw2(setting349, blockPosBlockItemHelper.direction);
                              }
                           }

                           this.computeYaw(position210);
                           blockPosBlockItemHelper.computeSlot22(false, isSlot24, (Double)this.breakRange.getValue());
                           if ((Boolean)this.rotate.getValue()) {
                              if (blockPosBlockItemHelper.firstSlot != null) {
                                 Direction yaw52 = blockPosBlockItemHelper.firstSlot;
                                 RotationUtils.getYaw2(setting349.offset(yaw52), blockPosBlockItemHelper.firstSlot.getOpposite());
                              } else if (blockPosBlockItemHelper.direction != null) {
                                 RotationUtils.getYaw2(setting349, blockPosBlockItemHelper.direction);
                              }
                           }
                        } else {
                           if ((Boolean)this.rotate.getValue()) {
                              if (blockPosBlockItemHelper.firstSlot != null) {
                                 Direction yaw53 = blockPosBlockItemHelper.firstSlot;
                                 RotationUtils.getYaw2(setting349.offset(yaw53), blockPosBlockItemHelper.firstSlot.getOpposite());
                              } else {
                                 RotationUtils.getYaw2(setting349, blockPosBlockItemHelper.direction);
                              }
                           }

                           this.computeYaw(position210);
                           blockPosBlockItemHelper.computeSlot22(false, isSlot24, (Double)this.breakRange.getValue());
                           if ((Boolean)this.rotate.getValue()) {
                              if (blockPosBlockItemHelper.firstSlot != null) {
                                 Direction yaw54 = blockPosBlockItemHelper.firstSlot;
                                 RotationUtils.getYaw2(setting349.offset(yaw54), blockPosBlockItemHelper.firstSlot.getOpposite());
                              } else {
                                 RotationUtils.getYaw2(setting349, blockPosBlockItemHelper.direction);
                              }
                           }

                           blockPosBlockItemHelper2.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), isSlot24, (Double)this.breakRange.getValue());
                        }

                        return true;
                     }
                     break;
                  }
               }
            }

            return false;
         }

         position215++;
      }
   }

   private void computeYaw(Direction yaw55) {
      Direction yaw56 = yaw55.getOpposite();
      if (yaw56 == Direction.EAST) {
         RotationUtils.getModule9(-90.0F, 5.0F);
      } else if (yaw56 == Direction.WEST) {
         RotationUtils.getModule9(90.0F, 5.0F);
      } else if (yaw56 == Direction.NORTH) {
         RotationUtils.getModule9(180.0F, 5.0F);
      } else if (yaw56 == Direction.SOUTH) {
         RotationUtils.getModule9(0.0F, 5.0F);
      }
   }

   static boolean isYaw(ItemStack stack) {
      Item yaw57 = stack.getItem();
      boolean prevIsYaw;
      if (yaw57 instanceof BlockItem && ((BlockItem)yaw57).getBlock() instanceof PistonBlock) {
         prevIsYaw = true;
      } else {
         prevIsYaw = false;
      }

      return prevIsYaw;
   }

   private static Vec3d createVector32(double vector72, double vector73) {
      return new Vec3d(vector72, 0.0, vector73);
   }
}
