package me.g255.arc.client.module.combat;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.world.PosNeedPlaceSide;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.world.ProjectileEntityVec3dProjectileEntity;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PearlBlocker extends Multitask {
   Setting numberSetting1 = this.registerSetting(new NumberSetting("ExtrapolationTicks", "Accounts for motion when calculating ender pearl positions", 0, 20, 500));
   Setting numberSetting2 = this.registerSetting(new NumberSetting("MinExtrapolationTicks", "Min motion predict ticks", 0, 4, 20));
   Setting numberSetting3 = this.registerSetting(new NumberSetting("Delay", "Delay between placements (ms)", 0, 60, 1000));
   Setting crystal31 = this.registerSetting(new NumberSetting("BPT", "in places, number of blocks", 1, 1, 8));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotates to block before placing", false));
   Setting pearlRange = this.registerSetting(new NumberSetting("PearlRange", "Valid ender pearl distance", 0.0, 4.5, 6.0));
   Setting ignoreRange = this.registerSetting(new NumberSetting("IgnoreRange", "Ignore ender pearl distance", 0.0, 0.0, 6.0));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystals when placing blocks", true));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "The distance of your entity reach", 0.0, 3.0, 6.0));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting support = this.registerSetting(new NumberSetting("Support", "The maximum number of blocks for helper can place", 0, 2, 8));
   Setting multi = this.registerSetting(new BooleanSetting("Multi", "Allow multiple assignblocks", true, this::isMultiVisible));
   Setting ignoreFriends = this.registerSetting(new BooleanSetting("IgnoreFriends", "Ignore friend's ender pearl", true));
   private final Map map = new HashMap();
   private final Stopwatch stopwatch = new StopwatchImpl();
   public static boolean tempIsCrystal;

   public PearlBlocker() {
      super("PearlBlocker", "Block enemy's ender pearl", ModuleCategory.COMBAT);
   }

   @Override
   public void enable() {
      this.map.clear();
   }

   @EventListener
   public void createSetting94(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (((Boolean)this.breakSetting.getValue() || !this.isDistance6()) && this.stopwatch.hasElapsed((Number)this.numberSetting3.getValue())) {
         Set setting335 = this.map.entrySet();
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return PearlBlocker.isEntity11((Entry)tickEntitiesPreEvent);
            }
         };
         setting335.removeIf(predicate);
         int setting336 = 0;
         Vec3d vec = client.player.getEyePos();
         Iterator event794 = client.world.getEntities().iterator();

         label796:
         while (event794.hasNext()) {
            Object friend25 = event794.next();
            if (setting336 <= (Integer)this.crystal31.getValue()) {
               if (!(friend25 instanceof EnderPearlEntity)) {
                  continue;
               }

               Entity friend26 = ((EnderPearlEntity)friend25).getOwner();
               if (!(friend26 instanceof PlayerEntity)
                  || friend26 == client.player
                  || (Boolean)this.ignoreFriends.getValue() && Managers.friendManager.isColor21((PlayerEntity)friend26)) {
                  continue;
               }

               BlockPos pos;
               BlockPosBlockItemHelper blockPosBlockItemHelper;
               label790: {
                  label789: {
                     label851: {
                        List list;
                        ProjectileEntityVec3dProjectileEntity projectileEntityVec3dProjectileEntity;
                        int setting337;
                        label787: {
                           Mutable mutable;
                           BlockPosBlockItemHelper blockPosBlockItemHelper2;
                           List setting338;
                           label805: {
                              label806: {
                                 projectileEntityVec3dProjectileEntity = new ProjectileEntityVec3dProjectileEntity((ProjectileEntity)friend25);
                                 if (this.map.containsKey(friend25)) {
                                    for (setting337 = (Integer)this.numberSetting2.getValue(); setting337 < (Integer)this.numberSetting1.getValue(); setting337++) {
                                       HitResult hitResult = projectileEntityVec3dProjectileEntity.createSpeed3();
                                       if (hitResult != null) {
                                          Vec3d setting339 = ((BlockPos)this.map.get(friend25)).toCenterPos();
                                          Vec3d setting340 = hitResult.getPos();
                                          if (setting339.distanceTo(setting340) < 1.0) {
                                             pos = BlockPos.ORIGIN;
                                             if (pos != null) {
                                                break label789;
                                             }

                                             setting337 = (Integer)this.numberSetting2.getValue();

                                             while (true) {
                                                if (setting337 >= (Integer)this.numberSetting1.getValue()) {
                                                   break label789;
                                                }

                                                hitResult = projectileEntityVec3dProjectileEntity.createSpeed3();
                                                if (hitResult != null) {
                                                   if (hitResult.getPos().distanceTo(vec) <= (Double)this.ignoreRange.getValue()) {
                                                      continue label796;
                                                   }
                                                   break label789;
                                                }

                                                Vec3d distance91 = new Vec3d(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                                label771:
                                                if (!(distance91.distanceTo(vec) > (Double)this.pearlRange.getValue())) {
                                                   mutable = new Mutable(distance91.x, distance91.y, distance91.z);
                                                   if (pos != null) {
                                                      Vec3d crystal292 = ((BlockPos)mutable).toCenterPos();
                                                      double crystal293 = vec.distanceTo(crystal292);
                                                      Vec3d crystal294 = pos.toCenterPos();
                                                      if (!(crystal293 < vec.distanceTo(crystal294))) {
                                                         break label771;
                                                      }
                                                   }

                                                   blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(
                                                      mutable, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                                   );
                                                   if (blockPosBlockItemHelper2.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                                      break label806;
                                                   }

                                                   if (pos == null && blockPosBlockItemHelper2.lastIsSlot && blockPosBlockItemHelper2.currentIsSurroundBlock && (blockPosBlockItemHelper2.currentIsSlot || blockPosBlockItemHelper2.lastIsSurroundBlock) && blockPosBlockItemHelper2.stackSlotHelper.isSlotValid()) {
                                                      setting338 = PlacementUtils.createPosition4(mutable, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                                      if (!setting338.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)setting338.getLast()).getPos())) {
                                                         break label805;
                                                      }
                                                   }
                                                }

                                                setting337++;
                                             }
                                          }
                                          break;
                                       }

                                       Mutable mutable2 = new Mutable(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                       if (((BlockPos)this.map.get(friend25)).equals(mutable2)) {
                                          label837: {
                                             BlockPosBlockItemHelper blockPosBlockItemHelper3 = new BlockPosBlockItemHelper(
                                                mutable2, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                             );
                                             if (!blockPosBlockItemHelper3.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                                if (!blockPosBlockItemHelper3.lastIsSlot || !blockPosBlockItemHelper3.currentIsSurroundBlock || !blockPosBlockItemHelper3.currentIsSlot && !blockPosBlockItemHelper3.lastIsSurroundBlock || !blockPosBlockItemHelper3.stackSlotHelper.isSlotValid()) {
                                                   continue;
                                                }

                                                List crystal295 = PlacementUtils.createPosition4(mutable2, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                                if (crystal295.isEmpty() || !CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)crystal295.getLast()).getPos())) {
                                                   continue;
                                                }

                                                label729:
                                                while (true) {
                                                   pos = mutable2;
                                                   blockPosBlockItemHelper = blockPosBlockItemHelper3;
                                                   list = crystal295;

                                                   while (true) {
                                                      if (++setting337 >= (Integer)this.numberSetting1.getValue()) {
                                                         break label837;
                                                      }

                                                      hitResult = projectileEntityVec3dProjectileEntity.createSpeed3();
                                                      if (hitResult != null) {
                                                         Vec3d surroundBlock52 = ((BlockPos)this.map.get(friend25)).toCenterPos();
                                                         Vec3d surroundBlock53 = hitResult.getPos();
                                                         if (surroundBlock52.distanceTo(surroundBlock53) < 1.0) {
                                                            pos = BlockPos.ORIGIN;
                                                         }
                                                         break label837;
                                                      }

                                                      mutable2 = new Mutable(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                                      if (((BlockPos)this.map.get(friend25)).equals(mutable2)) {
                                                         blockPosBlockItemHelper3 = new BlockPosBlockItemHelper(
                                                            mutable2, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                                         );
                                                         if (blockPosBlockItemHelper3.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                                            break label729;
                                                         }

                                                         if ((pos == null || list != null)
                                                            && blockPosBlockItemHelper3.lastIsSlot
                                                            && blockPosBlockItemHelper3.currentIsSurroundBlock
                                                            && (blockPosBlockItemHelper3.currentIsSlot || blockPosBlockItemHelper3.lastIsSurroundBlock)
                                                            && blockPosBlockItemHelper3.stackSlotHelper.isSlotValid()) {
                                                            crystal295 = PlacementUtils.createPosition4(mutable2, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                                            if (!crystal295.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)crystal295.getLast()).getPos())) {
                                                               break;
                                                            }
                                                         }
                                                      }
                                                   }
                                                }
                                             }

                                             label667:
                                             while (true) {
                                                pos = mutable2;
                                                blockPosBlockItemHelper = blockPosBlockItemHelper3;

                                                while (++setting337 < (Integer)this.numberSetting1.getValue()) {
                                                   hitResult = projectileEntityVec3dProjectileEntity.createSpeed3();
                                                   if (hitResult != null) {
                                                      Vec3d surroundBlock54 = ((BlockPos)this.map.get(friend25)).toCenterPos();
                                                      Vec3d surroundBlock55 = hitResult.getPos();
                                                      if (surroundBlock54.distanceTo(surroundBlock55) < 1.0) {
                                                         pos = BlockPos.ORIGIN;
                                                      }
                                                      break;
                                                   }

                                                   mutable2 = new Mutable(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                                   if (((BlockPos)this.map.get(friend25)).equals(mutable2)) {
                                                      blockPosBlockItemHelper3 = new BlockPosBlockItemHelper(
                                                         mutable2, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                                      );
                                                      if (blockPosBlockItemHelper3.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                                         continue label667;
                                                      }

                                                      if (pos == null && blockPosBlockItemHelper3.lastIsSlot && blockPosBlockItemHelper3.currentIsSurroundBlock && (blockPosBlockItemHelper3.currentIsSlot || blockPosBlockItemHelper3.lastIsSurroundBlock) && blockPosBlockItemHelper3.stackSlotHelper.isSlotValid()) {
                                                         List crystal296 = PlacementUtils.createPosition4(mutable2, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                                         if (!crystal296.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)crystal296.getLast()).getPos())) {
                                                            label642:
                                                            while (true) {
                                                               pos = mutable2;
                                                               blockPosBlockItemHelper = blockPosBlockItemHelper3;
                                                               list = crystal296;

                                                               while (true) {
                                                                  if (++setting337 >= (Integer)this.numberSetting1.getValue()) {
                                                                     break label642;
                                                                  }

                                                                  hitResult = projectileEntityVec3dProjectileEntity.createSpeed3();
                                                                  if (hitResult != null) {
                                                                     Vec3d surroundBlock56 = ((BlockPos)this.map.get(friend25)).toCenterPos();
                                                                     Vec3d surroundBlock57 = hitResult.getPos();
                                                                     if (surroundBlock56.distanceTo(surroundBlock57) < 1.0) {
                                                                        pos = BlockPos.ORIGIN;
                                                                     }
                                                                     break label642;
                                                                  }

                                                                  mutable2 = new Mutable(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                                                  if (((BlockPos)this.map.get(friend25)).equals(mutable2)) {
                                                                     blockPosBlockItemHelper3 = new BlockPosBlockItemHelper(
                                                                        mutable2, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                                                     );
                                                                     if (blockPosBlockItemHelper3.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                                                        continue label667;
                                                                     }

                                                                     if ((pos == null || list != null)
                                                                        && blockPosBlockItemHelper3.lastIsSlot
                                                                        && blockPosBlockItemHelper3.currentIsSurroundBlock
                                                                        && (blockPosBlockItemHelper3.currentIsSlot || blockPosBlockItemHelper3.lastIsSurroundBlock)
                                                                        && blockPosBlockItemHelper3.stackSlotHelper.isSlotValid()) {
                                                                        crystal296 = PlacementUtils.createPosition4(
                                                                           mutable2, (Double)this.placeRange.getValue(), (Integer)this.support.getValue()
                                                                        );
                                                                        if (!crystal296.isEmpty()
                                                                           && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)crystal296.getLast()).getPos())) {
                                                                           break;
                                                                        }
                                                                     }
                                                                  }
                                                               }
                                                            }

                                                            if (pos != null) {
                                                               if (pos == null || blockPosBlockItemHelper == null) {
                                                                  continue label796;
                                                               }

                                                               Object crystal297 = pos;
                                                               this.map.put(friend25, crystal297);
                                                               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                                                               if (list == null) {
                                                                  blockPosBlockItemHelper.computeSlot22(
                                                                     (Boolean)this.rotate.getValue(),
                                                                     (Boolean)this.breakCrystal.getValue(),
                                                                     (Double)this.breakRange.getValue()
                                                                  );
                                                                  setting336++;
                                                                  continue label796;
                                                               }

                                                               if (!(Boolean)this.multi.getValue()) {
                                                                  new BlockPosBlockItemHelper(
                                                                        ((PosNeedPlaceSide)list.getFirst()).getPos(),
                                                                        Items.OBSIDIAN,
                                                                        (Boolean)this.airPlace.getValue(),
                                                                        (SwapMode)this.swapAction.getValue()
                                                                     )
                                                                     .isSlot15(
                                                                        (Double)this.placeRange.getValue(),
                                                                        (Boolean)this.rotate.getValue(),
                                                                        (Boolean)this.breakCrystal.getValue(),
                                                                        (Double)this.breakRange.getValue()
                                                                     );
                                                                  if (++setting336 > (Integer)this.crystal31.getValue()) {
                                                                     return;
                                                                  }
                                                               } else {
                                                                  Iterator crystal298 = list.iterator();

                                                                  while (crystal298.hasNext()) {
                                                                     Object crystal299 = crystal298.next();
                                                                     new BlockPosBlockItemHelper(
                                                                           ((PosNeedPlaceSide)crystal299).getPos(),
                                                                           Items.OBSIDIAN,
                                                                           (Boolean)this.airPlace.getValue(),
                                                                           (SwapMode)this.swapAction.getValue()
                                                                        )
                                                                        .isSlot15(
                                                                           (Double)this.placeRange.getValue(),
                                                                           (Boolean)this.rotate.getValue(),
                                                                           (Boolean)this.breakCrystal.getValue(),
                                                                           (Double)this.breakRange.getValue()
                                                                        );
                                                                     if (++setting336 > (Integer)this.crystal31.getValue()) {
                                                                        return;
                                                                     }
                                                                  }
                                                               }

                                                               blockPosBlockItemHelper.isSlot15(
                                                                  (Double)this.placeRange.getValue(),
                                                                  (Boolean)this.rotate.getValue(),
                                                                  (Boolean)this.breakCrystal.getValue(),
                                                                  (Double)this.breakRange.getValue()
                                                               );
                                                               if (++setting336 <= (Integer)this.crystal31.getValue()) {
                                                                  continue label796;
                                                               }

                                                               return;
                                                            }

                                                            setting337 = (Integer)this.numberSetting2.getValue();
                                                            break label787;
                                                         }
                                                      }
                                                   }
                                                }

                                                if (pos != null) {
                                                   if (pos != null && blockPosBlockItemHelper != null) {
                                                      Object crystal300 = pos;
                                                      this.map.put(friend25, crystal300);
                                                      this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                                                      blockPosBlockItemHelper.computeSlot22((Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                                                      setting336++;
                                                   }
                                                   continue label796;
                                                }

                                                setting337 = (Integer)this.numberSetting2.getValue();

                                                while (true) {
                                                   if (setting337 >= (Integer)this.numberSetting1.getValue()) {
                                                      break label790;
                                                   }

                                                   hitResult = projectileEntityVec3dProjectileEntity.createSpeed3();
                                                   if (hitResult != null) {
                                                      if (hitResult.getPos().distanceTo(vec) <= (Double)this.ignoreRange.getValue()) {
                                                         continue label796;
                                                      }
                                                      break label790;
                                                   }

                                                   Vec3d distance92 = new Vec3d(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                                   label612:
                                                   if (!(distance92.distanceTo(vec) > (Double)this.pearlRange.getValue())) {
                                                      mutable = new Mutable(distance92.x, distance92.y, distance92.z);
                                                      if (pos != null) {
                                                         Vec3d crystal301 = ((BlockPos)mutable).toCenterPos();
                                                         double crystal302 = vec.distanceTo(crystal301);
                                                         Vec3d crystal303 = pos.toCenterPos();
                                                         if (!(crystal302 < vec.distanceTo(crystal303))) {
                                                            break label612;
                                                         }
                                                      }

                                                      blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(
                                                         mutable, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                                      );
                                                      if (!blockPosBlockItemHelper2.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                                         if (pos == null && blockPosBlockItemHelper2.lastIsSlot && blockPosBlockItemHelper2.currentIsSurroundBlock && (blockPosBlockItemHelper2.currentIsSlot || blockPosBlockItemHelper2.lastIsSurroundBlock) && blockPosBlockItemHelper2.stackSlotHelper.isSlotValid()) {
                                                            setting338 = PlacementUtils.createPosition4(mutable, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                                            if (!setting338.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)setting338.getLast()).getPos())) {
                                                               pos = mutable;
                                                               blockPosBlockItemHelper = blockPosBlockItemHelper2;
                                                               list = setting338;
                                                               setting337++;
                                                               break label787;
                                                            }
                                                         }
                                                      } else {
                                                         pos = mutable;
                                                         blockPosBlockItemHelper = blockPosBlockItemHelper2;
                                                      }
                                                   }

                                                   setting337++;
                                                }
                                             }
                                          }

                                          if (pos != null) {
                                             if (pos == null || blockPosBlockItemHelper == null) {
                                                break;
                                             }

                                             Object crystal304 = pos;
                                             this.map.put(friend25, crystal304);
                                             this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                                             if (list == null) {
                                                blockPosBlockItemHelper.computeSlot22((Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                                                setting336++;
                                                break;
                                             }

                                             if (!(Boolean)this.multi.getValue()) {
                                                new BlockPosBlockItemHelper(
                                                      ((PosNeedPlaceSide)list.getFirst()).getPos(),
                                                      Items.OBSIDIAN,
                                                      (Boolean)this.airPlace.getValue(),
                                                      (SwapMode)this.swapAction.getValue()
                                                   )
                                                   .isSlot15(
                                                      (Double)this.placeRange.getValue(),
                                                      (Boolean)this.rotate.getValue(),
                                                      (Boolean)this.breakCrystal.getValue(),
                                                      (Double)this.breakRange.getValue()
                                                   );
                                                if (++setting336 > (Integer)this.crystal31.getValue()) {
                                                   return;
                                                }
                                             } else {
                                                Iterator crystal305 = list.iterator();

                                                while (crystal305.hasNext()) {
                                                   Object crystal306 = crystal305.next();
                                                   new BlockPosBlockItemHelper(
                                                         ((PosNeedPlaceSide)crystal306).getPos(),
                                                         Items.OBSIDIAN,
                                                         (Boolean)this.airPlace.getValue(),
                                                         (SwapMode)this.swapAction.getValue()
                                                      )
                                                      .isSlot15(
                                                         (Double)this.placeRange.getValue(),
                                                         (Boolean)this.rotate.getValue(),
                                                         (Boolean)this.breakCrystal.getValue(),
                                                         (Double)this.breakRange.getValue()
                                                      );
                                                   if (++setting336 > (Integer)this.crystal31.getValue()) {
                                                      return;
                                                   }
                                                }
                                             }

                                             blockPosBlockItemHelper.isSlot15(
                                                (Double)this.placeRange.getValue(),
                                                (Boolean)this.rotate.getValue(),
                                                (Boolean)this.breakCrystal.getValue(),
                                                (Double)this.breakRange.getValue()
                                             );
                                             if (++setting336 <= (Integer)this.crystal31.getValue()) {
                                                break;
                                             }

                                             return;
                                          }

                                          setting337 = (Integer)this.numberSetting2.getValue();
                                          break label787;
                                       }
                                    }
                                 }

                                 for (setting337 = (Integer)this.numberSetting2.getValue(); setting337 < (Integer)this.numberSetting1.getValue(); setting337++) {
                                    HitResult hitResult2 = projectileEntityVec3dProjectileEntity.createSpeed3();
                                    if (hitResult2 != null) {
                                       if (!(hitResult2.getPos().distanceTo(vec) <= (Double)this.ignoreRange.getValue())) {
                                       }
                                       continue label796;
                                    }

                                    Vec3d crystal307 = new Vec3d(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                    if (!(crystal307.distanceTo(vec) > (Double)this.pearlRange.getValue())) {
                                       mutable = new Mutable(crystal307.x, crystal307.y, crystal307.z);
                                       blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(
                                          mutable, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                       );
                                       if (blockPosBlockItemHelper2.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                          break label806;
                                       }

                                       if (blockPosBlockItemHelper2.lastIsSlot && blockPosBlockItemHelper2.currentIsSurroundBlock && (blockPosBlockItemHelper2.currentIsSlot || blockPosBlockItemHelper2.lastIsSurroundBlock) && blockPosBlockItemHelper2.stackSlotHelper.isSlotValid()) {
                                          setting338 = PlacementUtils.createPosition4(mutable, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                          if (!setting338.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)setting338.getLast()).getPos())) {
                                             break label805;
                                          }
                                       }
                                    }
                                 }
                                 continue;
                              }

                              pos = mutable;
                              blockPosBlockItemHelper = blockPosBlockItemHelper2;
                              setting337++;

                              while (true) {
                                 if (setting337 >= (Integer)this.numberSetting1.getValue()) {
                                    break label851;
                                 }

                                 HitResult hitResult3 = projectileEntityVec3dProjectileEntity.createSpeed3();
                                 if (hitResult3 != null) {
                                    if (hitResult3.getPos().distanceTo(vec) <= (Double)this.ignoreRange.getValue()) {
                                       continue label796;
                                    }
                                    break label851;
                                 }

                                 Vec3d distance93 = new Vec3d(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                 label681:
                                 if (!(distance93.distanceTo(vec) > (Double)this.pearlRange.getValue())) {
                                    mutable = new Mutable(distance93.x, distance93.y, distance93.z);
                                    if (pos != null) {
                                       Vec3d crystal308 = ((BlockPos)mutable).toCenterPos();
                                       double crystal309 = vec.distanceTo(crystal308);
                                       Vec3d crystal310 = pos.toCenterPos();
                                       if (!(crystal309 < vec.distanceTo(crystal310))) {
                                          break label681;
                                       }
                                    }

                                    blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(mutable, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
                                    if (!blockPosBlockItemHelper2.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                       if (pos == null && blockPosBlockItemHelper2.lastIsSlot && blockPosBlockItemHelper2.currentIsSurroundBlock && (blockPosBlockItemHelper2.currentIsSlot || blockPosBlockItemHelper2.lastIsSurroundBlock) && blockPosBlockItemHelper2.stackSlotHelper.isSlotValid()) {
                                          setting338 = PlacementUtils.createPosition4(mutable, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                          if (!setting338.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)setting338.getLast()).getPos())) {
                                             pos = mutable;
                                             blockPosBlockItemHelper = blockPosBlockItemHelper2;
                                             list = setting338;
                                             setting337++;
                                             break label787;
                                          }
                                       }
                                    } else {
                                       pos = mutable;
                                       blockPosBlockItemHelper = blockPosBlockItemHelper2;
                                    }
                                 }

                                 setting337++;
                              }
                           }

                           pos = mutable;
                           blockPosBlockItemHelper = blockPosBlockItemHelper2;
                           list = setting338;
                           setting337++;
                        }

                        label576:
                        while (setting337 < (Integer)this.numberSetting1.getValue()) {
                           HitResult hitResult4 = projectileEntityVec3dProjectileEntity.createSpeed3();
                           if (hitResult4 != null) {
                              if (hitResult4.getPos().distanceTo(vec) <= (Double)this.ignoreRange.getValue()) {
                                 continue label796;
                              }
                              break;
                           }

                           Vec3d setting341 = new Vec3d(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                           label570:
                           if (!(setting341.distanceTo(vec) > (Double)this.pearlRange.getValue())) {
                              Mutable mutable3 = new Mutable(setting341.x, setting341.y, setting341.z);
                              if (pos != null) {
                                 Vec3d crystal311 = ((BlockPos)mutable3).toCenterPos();
                                 double crystal312 = vec.distanceTo(crystal311);
                                 Vec3d crystal313 = pos.toCenterPos();
                                 if (!(crystal312 < vec.distanceTo(crystal313))) {
                                    break label570;
                                 }
                              }

                              BlockPosBlockItemHelper blockPosBlockItemHelper4 = new BlockPosBlockItemHelper(
                                 mutable3, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                              );
                              if (blockPosBlockItemHelper4.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                 Mutable mutable4 = mutable3;
                                 blockPosBlockItemHelper = blockPosBlockItemHelper4;
                                 setting337++;

                                 for (; setting337 < (Integer)this.numberSetting1.getValue(); setting337++) {
                                    hitResult4 = projectileEntityVec3dProjectileEntity.createSpeed3();
                                    if (hitResult4 != null) {
                                       if (hitResult4.getPos().distanceTo(vec) <= (Double)this.ignoreRange.getValue()) {
                                          continue label796;
                                       }
                                       break;
                                    }

                                    setting341 = new Vec3d(projectileEntityVec3dProjectileEntity.prevX, projectileEntityVec3dProjectileEntity.prevY, projectileEntityVec3dProjectileEntity.prevZ);
                                    if (!(setting341.distanceTo(vec) > (Double)this.pearlRange.getValue())) {
                                       mutable3 = new Mutable(setting341.x, setting341.y, setting341.z);
                                       if (mutable4 != null) {
                                          Vec3d crystal314 = ((BlockPos)mutable3).toCenterPos();
                                          double crystal315 = vec.distanceTo(crystal314);
                                          Vec3d crystal316 = ((BlockPos)mutable4).toCenterPos();
                                          if (!(crystal315 < vec.distanceTo(crystal316))) {
                                             continue;
                                          }
                                       }

                                       blockPosBlockItemHelper4 = new BlockPosBlockItemHelper(
                                          mutable3, Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                       );
                                       if (!blockPosBlockItemHelper4.isSurroundBlock8((Double)this.placeRange.getValue(), (Boolean)this.breakCrystal.getValue())) {
                                          if (mutable4 == null && blockPosBlockItemHelper4.lastIsSlot && blockPosBlockItemHelper4.currentIsSurroundBlock && (blockPosBlockItemHelper4.currentIsSlot || blockPosBlockItemHelper4.lastIsSurroundBlock) && blockPosBlockItemHelper4.stackSlotHelper.isSlotValid()) {
                                             List crystal317 = PlacementUtils.createPosition4(mutable3, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                             if (!crystal317.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)crystal317.getLast()).getPos())) {
                                                pos = mutable3;
                                                blockPosBlockItemHelper = blockPosBlockItemHelper4;
                                                list = crystal317;
                                                setting337++;
                                                continue label576;
                                             }
                                          }
                                       } else {
                                          mutable4 = mutable3;
                                          blockPosBlockItemHelper = blockPosBlockItemHelper4;
                                       }
                                    }
                                 }

                                 if (mutable4 != null && blockPosBlockItemHelper != null) {
                                    Mutable mutable5 = mutable4;
                                    this.map.put(friend25, mutable5);
                                    this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                                    blockPosBlockItemHelper.computeSlot22((Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                                    setting336++;
                                 }
                                 continue label796;
                              }

                              if ((pos == null || list != null) && blockPosBlockItemHelper4.lastIsSlot && blockPosBlockItemHelper4.currentIsSurroundBlock && (blockPosBlockItemHelper4.currentIsSlot || blockPosBlockItemHelper4.lastIsSurroundBlock) && blockPosBlockItemHelper4.stackSlotHelper.isSlotValid()) {
                                 List crystal318 = PlacementUtils.createPosition4(mutable3, (Double)this.placeRange.getValue(), (Integer)this.support.getValue());
                                 if (!crystal318.isEmpty() && CollisionUtils.isSurroundBlock5(((PosNeedPlaceSide)crystal318.getLast()).getPos())) {
                                    pos = mutable3;
                                    blockPosBlockItemHelper = blockPosBlockItemHelper4;
                                    list = crystal318;
                                 }
                              }
                           }

                           setting337++;
                        }

                        if (pos == null || blockPosBlockItemHelper == null) {
                           continue;
                        }

                        Object crystal319 = pos;
                        this.map.put(friend25, crystal319);
                        this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                        if (list == null) {
                           blockPosBlockItemHelper.computeSlot22((Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                           setting336++;
                           continue;
                        }

                        if (!(Boolean)this.multi.getValue()) {
                           new BlockPosBlockItemHelper(
                                 ((PosNeedPlaceSide)list.getFirst()).getPos(), Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                              )
                              .isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                           if (++setting336 > (Integer)this.crystal31.getValue()) {
                              return;
                           }
                        } else {
                           Iterator crystal320 = list.iterator();

                           while (crystal320.hasNext()) {
                              Object crystal321 = crystal320.next();
                              new BlockPosBlockItemHelper(
                                    ((PosNeedPlaceSide)crystal321).getPos(), Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                 )
                                 .isSlot15(
                                    (Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue()
                                 );
                              if (++setting336 > (Integer)this.crystal31.getValue()) {
                                 return;
                              }
                           }
                        }

                        blockPosBlockItemHelper.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                        if (++setting336 <= (Integer)this.crystal31.getValue()) {
                           continue;
                        }

                        return;
                     }

                     if (pos != null && blockPosBlockItemHelper != null) {
                        Mutable mutable6 = (Mutable)pos;
                        this.map.put(friend25, mutable6);
                        this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                        blockPosBlockItemHelper.computeSlot22((Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                        setting336++;
                     }
                     continue;
                  }

                  if (pos == null) {
                  }
                  continue;
               }

               if (pos != null && blockPosBlockItemHelper != null) {
                  Object crystal322 = pos;
                  this.map.put(friend25, crystal322);
                  this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                  blockPosBlockItemHelper.computeSlot22((Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
                  setting336++;
               }
               continue;
            }
            break;
         }

         return;
      }
   }

   static boolean isEntity11(Entry entry) {
      boolean currentIsEntity;
      if (!((EnderPearlEntity)entry.getKey()).isAlive()) {
         currentIsEntity = true;
      } else {
         currentIsEntity = false;
      }

      return currentIsEntity;
   }

   private Boolean isMultiVisible() {
      boolean lastIsEntity;
      if ((Integer)this.support.getValue() > 0) {
         lastIsEntity = true;
      } else {
         lastIsEntity = false;
      }

      return lastIsEntity;
   }
}
