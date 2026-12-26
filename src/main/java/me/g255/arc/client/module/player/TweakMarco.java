package me.g255.arc.client.module.player;

import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import me.g255.arc.client.manager.InventoryTracker;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.model.player.TweakMarcoOption;
import me.g255.arc.client.model.world.PosState;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.combat.AntiRegear;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils2;
import me.g255.arc.client.module.player.Freecam;

public class TweakMarco extends Module5 {
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting swing = this.registerSetting(new EnumSetting("Swing", "Swing side for interact block", SwingMode.Normal, SwingMode.values()));
   Setting friend;
   Setting firework;
   Setting chestSwap;
   Setting priority;
   Setting withFirework;
   Setting pearl;
   Setting regear;
   Setting enderChest;
   Setting throughWall;
   Setting airPlace;
   Setting autoOpen;
   Setting rotate;

   public TweakMarco() {
      super("TweakMarco", "Adds an additional bind on the button", ModuleCategory.PLAYER);
      KeybindSetting keybindSetting = new KeybindSetting("Friend", "Friends players when click", createItemStack4(this.getConfigKey() + "-friend", this::isFriendVisible));
      this.friend = this.registerSetting(keybindSetting);
      keybindSetting = new KeybindSetting("Firework", "Uses firework to boost elytra when click", createItemStack4(this.getConfigKey() + "-firework", this::isFireworkVisible));
      this.firework = this.registerSetting(keybindSetting);
      keybindSetting = new KeybindSetting("ChestSwap", "Swaps chestplate when click", createItemStack4(this.getConfigKey() + "-chestswap", this::isChestSwapVisible));
      this.chestSwap = this.registerSetting(keybindSetting);
      this.priority = this.registerSetting(new EnumSetting("Priority", "The chestplate material to prioritize", TweakMarcoOption.newPLAYER, TweakMarcoOption.values()));
      this.withFirework = this.registerSetting(new BooleanSetting("WithFirework", "Automatically fireworks when swapping to an elytra", false));
      keybindSetting = new KeybindSetting("Pearl", "Throws a pearl when click", createItemStack4(this.getConfigKey() + "-pearl", this::isPearlVisible));
      this.pearl = this.registerSetting(keybindSetting);
      keybindSetting = new KeybindSetting("Regear", "Regear when click", createItemStack4(this.getConfigKey() + "-shulkerbox", this::isRegearVisible));
      this.regear = this.registerSetting(keybindSetting);
      keybindSetting = new KeybindSetting("EnderChest", "Regear when click", createItemStack4(this.getConfigKey() + "-enderchest", this::isEnderChestVisible));
      this.enderChest = this.registerSetting(keybindSetting);
      this.throughWall = this.registerSetting(new BooleanSetting("ThroughWall", "Place the shulkerbox through the wall", false));
      this.airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
      this.autoOpen = this.registerSetting(new BooleanSetting("AutoOpen", "Open shulkerbox after place", true));
      this.rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the block being placed", true));
      Managers.playerScreenManager
         .setWidget4(
            (KeybindAction)this.pearl.getValue(),
            (KeybindAction)this.firework.getValue(),
            (KeybindAction)this.friend.getValue(),
            (KeybindAction)this.chestSwap.getValue(),
            (KeybindAction)this.regear.getValue(),
            (KeybindAction)this.enderChest.getValue()
         );
   }

   public void isEnderChestVisible() {
      if (this.isEnabled()) {
         HitResult hitResult = client.crosshairTarget;
         if (hitResult instanceof BlockHitResult) {
            ClientWorld slot536 = client.world;
            BlockPos target32 = ((BlockHitResult)hitResult).getBlockPos();
            if (slot536.getBlockState(target32).getBlock() instanceof EnderChestBlock) {
               PlacementUtils.isPacket5(((BlockHitResult)hitResult).getBlockPos(), (Boolean)this.rotate.getValue());
               return;
            }
         }

         BlockPos slot537 = this.createYaw();
         if (slot537 != null) {
            Direction slot538 = computeDistance3(slot537);
            if (slot538 != null) {
               BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(slot537, new Predicate() {
                  @Override
                  public boolean test(Object slot539) {
                     return TweakMarco.isItemStack((ItemStack)slot539);
                  }
               }, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
               blockPosBlockItemHelper.isSurroundBlock8(4.5, false);
               if (blockPosBlockItemHelper.isSlot13()) {
                  int slot540 = this.computeSlot2();
                  int slot541 = Managers.inventoryTracker.getSelectedSlot();
                  if (!(Boolean)this.autoOpen.getValue() || this.swapAction.getValue() == SwapMode.Hotbar || slot540 == -1) {
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlot(slot541);
                     if (blockPosBlockItemHelper.firstSlot == null) {
                        if (blockPosBlockItemHelper.direction != null) {
                           PlacementUtils.createPacket8(blockPosBlockItemHelper.pos, slot538, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                        }
                     } else {
                        PlacementUtils.createPacket9(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.firstSlot, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                     }

                     blockPosBlockItemHelper.computeSlot23();
                     if ((Boolean)this.autoOpen.getValue()) {
                        PlacementUtils.placeBlock(slot537, slot538, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                     }

                     blockPosBlockItemHelper.stackSlotHelper.swapToSlotWithMode(slot541);
                  } else if (slot540 != -2) {
                     Managers.inventoryTracker.createEvent22(slot540);
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlot(slot540);
                     if (blockPosBlockItemHelper.firstSlot == null) {
                        if (blockPosBlockItemHelper.direction != null) {
                           PlacementUtils.createPacket8(blockPosBlockItemHelper.pos, slot538, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                        }
                     } else {
                        PlacementUtils.createPacket9(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.firstSlot, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                     }

                     blockPosBlockItemHelper.computeSlot23();
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlotWithMode(slot540);
                     PlacementUtils.placeBlock(slot537, slot538, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                     Managers.inventoryTracker.createEvent22(slot541);
                  } else {
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlot(slot541);
                     if (blockPosBlockItemHelper.firstSlot == null) {
                        if (blockPosBlockItemHelper.direction != null) {
                           PlacementUtils.createPacket8(blockPosBlockItemHelper.pos, slot538, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                        }
                     } else {
                        PlacementUtils.createPacket9(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.firstSlot, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                     }

                     blockPosBlockItemHelper.computeSlot23();
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlotWithMode(slot541);
                     PlacementUtils.placeBlock(slot537, slot538, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                  }
               }
            }
         }
      }
   }

   public void isRegearVisible() {
      if (this.isEnabled()) {
         HitResult hitResult = client.crosshairTarget;
         if (hitResult instanceof BlockHitResult) {
            ClientWorld target33 = client.world;
            BlockPos target34 = ((BlockHitResult)hitResult).getBlockPos();
            if (target33.getBlockState(target34).getBlock() instanceof ShulkerBoxBlock) {
               PlacementUtils.isPacket5(((BlockHitResult)hitResult).getBlockPos(), (Boolean)this.rotate.getValue());
               return;
            }
         }

         BlockPos slot542 = this.createYaw2();
         if (slot542 != null) {
            Direction slot543 = computeDistance3(slot542);
            if (slot543 != null) {
               BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(slot542, new Predicate() {
                  @Override
                  public boolean test(Object slot544) {
                     return TweakMarco.isPacket6((ItemStack)slot544);
                  }
               }, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
               blockPosBlockItemHelper.isSurroundBlock8(4.5, false);
               blockPosBlockItemHelper.firstSlot = createPosition5(slot542);
               if (blockPosBlockItemHelper.isSlot13()) {
                  int slot545 = this.computeSlot2();
                  int slot546 = Managers.inventoryTracker.getSelectedSlot();
                  if (!(Boolean)this.autoOpen.getValue() || this.swapAction.getValue() == SwapMode.Hotbar || slot545 == -1) {
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlot(slot546);
                     if (blockPosBlockItemHelper.firstSlot == null) {
                        if (blockPosBlockItemHelper.direction != null) {
                           PlacementUtils.createPacket8(blockPosBlockItemHelper.pos, slot543, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                        }
                     } else {
                        PlacementUtils.createPacket9(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.firstSlot, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                     }

                     AntiRegear.createSetting136().createCrystal36(slot542);
                     blockPosBlockItemHelper.computeSlot23();
                     if ((Boolean)this.autoOpen.getValue()) {
                        PlacementUtils.placeBlock(slot542, slot543, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                     }

                     blockPosBlockItemHelper.stackSlotHelper.swapToSlotWithMode(slot546);
                  } else if (slot545 != -2) {
                     Managers.inventoryTracker.createEvent22(slot545);
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlot(slot545);
                     if (blockPosBlockItemHelper.firstSlot == null) {
                        if (blockPosBlockItemHelper.direction != null) {
                           PlacementUtils.createPacket8(blockPosBlockItemHelper.pos, slot543, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                        }
                     } else {
                        PlacementUtils.createPacket9(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.firstSlot, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                     }

                     AntiRegear.createSetting136().createCrystal36(slot542);
                     blockPosBlockItemHelper.computeSlot23();
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlotWithMode(slot545);
                     PlacementUtils.placeBlock(slot542, slot543, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                     Managers.inventoryTracker.createEvent22(slot546);
                  } else {
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlot(slot546);
                     if (blockPosBlockItemHelper.firstSlot == null) {
                        if (blockPosBlockItemHelper.direction != null) {
                           PlacementUtils.createPacket8(blockPosBlockItemHelper.pos, slot543, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                        }
                     } else {
                        PlacementUtils.createPacket9(blockPosBlockItemHelper.pos, blockPosBlockItemHelper.firstSlot, Hand.MAIN_HAND, blockPosBlockItemHelper.isModule99, (Boolean)this.rotate.getValue());
                     }

                     AntiRegear.createSetting136().createCrystal36(slot542);
                     blockPosBlockItemHelper.computeSlot23();
                     blockPosBlockItemHelper.stackSlotHelper.swapToSlotWithMode(slot546);
                     PlacementUtils.placeBlock(slot542, slot543, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                  }
               }
            }
         }
      }
   }

   private int computeSlot2() {
      ItemStack stack = Managers.inventoryTracker.computeSlot11();
      int slot547;
      if (!stack.isEmpty()) {
         if (stack.getItem() instanceof BlockItem) {
            return -2;
         }

         slot547 = 0;
      } else {
         slot547 = 0;
         if (0 >= 9) {
            return -1;
         }
      }

      do {
         PlayerInventory slot548 = client.player.getInventory();
         int slot549 = slot547;
         ItemStack slot550 = slot548.getStack(slot549);
         if (!slot550.isEmpty() && slot550.getItem() instanceof BlockItem) {
            return slot547;
         }
      } while (++slot547 < 9);

      return -1;
   }

   public static Direction computeDistance3(BlockPos distance121) {
      Direction distance122 = null;
      double distance123 = Double.MAX_VALUE;
      Direction[] directions = Direction.values();
      int distance124 = directions.length;

      for (int index212 = 0; index212 < distance124; index212++) {
         Direction distance125 = directions[index212];
         Vec3d distance126 = client.player.getEyePos();
         Vec3d vec = distance121.toCenterPos().offset(distance125, 0.5);
         double distance127 = distance126.distanceTo(vec);
         if (distance127 < distance123
            && PlacementUtils.blockPosDirectionBase.isPosition2(distance121, distance125, client.world, client.player, new PosState(distance121, Blocks.SHULKER_BOX.getDefaultState()))) {
            distance123 = distance127;
            distance122 = distance125;
         }
      }

      return distance122;
   }

   public static Direction createPosition5(BlockPos position389) {
      if (position389.getY() >= client.world.getBottomY() && position389.getY() < client.world.getTopY()) {
         Direction[] directions = Direction.values();
         int position390 = directions.length;

         for (int index213 = 0; index213 < position390; index213++) {
            Direction position391 = directions[index213];
            BlockPos position392 = position389.offset(position391);
            BlockState state = client.world.getBlockState(position392);
            ClientWorld position393 = client.world;
            Direction position394 = position391.getOpposite();
            BlockPos position395 = position389.offset(position394);
            if (!position393.isAir(position395)) {
               position393 = client.world;
               Direction position396 = position391.getOpposite();
               BlockPos position397 = position389.offset(position396);
               if (position393.getBlockState(position397).getFluidState().isEmpty()) {
                  continue;
               }
            }

            if (!PlacementUtils.isPosition7(state, position392)
               && !state.isReplaceable()
               && state.getFluidState().isEmpty()
               && PlacementUtils.blockPosDirectionBase.isPosition(position392, position391.getOpposite(), client.world, client.player)) {
               return position391;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void isFriendVisible() {
      if (this.isEnabled()) {
         double friend79 = client.player.getEntityInteractionRange();
         HitResult hitResult;
         if (Freecam.createSetting110().isEnabled()) {
            float[] friend80 = Freecam.createSetting110().createVector20();
            Vec3d vec = Freecam.createSetting110().getVec();
            hitResult = Vec3dEntityUtils2.createYaw5(friend79, vec, friend80);
         } else {
            hitResult = Vec3dEntityUtils2.computeYaw3(friend79);
         }

         if (hitResult != null && hitResult.getType() == Type.ENTITY) {
            Entity friend81 = ((EntityHitResult)hitResult).getEntity();
            if (friend81 instanceof PlayerEntity) {
               if (Managers.friendManager.isColor23(((PlayerEntity)friend81).getName())) {
                  Managers.friendManager.createMovement16(((PlayerEntity)friend81).getName());
               } else {
                  Managers.friendManager.computeFriend8(((PlayerEntity)friend81).getName());
               }

               return;
            }
         }

         ((KeybindAction)this.friend.getValue()).createConfig9();
      }
   }

   public void isFireworkVisible() {
      if (this.isEnabled()) {
         if (((KeybindAction)this.friend.getValue()).currentIsConfig
            && ((KeybindAction)this.firework.getValue()).createValue35() == ((KeybindAction)this.friend.getValue()).createValue35()) {
            return;
         }

         StackSlotHelper stackSlotHelper2 = new StackSlotHelper(Items.FIREWORK_ROCKET, (SwapMode)this.swapAction.getValue()).findTargetSlot();
         if (!client.player.isFallFlying() || !stackSlotHelper2.isSlotValid()) {
            ((KeybindAction)this.firework.getValue()).createConfig9();
            return;
         }

         int friend82 = Managers.inventoryTracker.getSelectedSlot();
         stackSlotHelper2.swapToSlot(friend82);
         Managers.serverManager.sendSequencedPacket(TweakMarco::createPacket14);
         ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
         stackSlotHelper2.swapToSlotWithMode(friend82);
      }
   }

   public void isPearlVisible() {
      if (this.isEnabled()) {
         ItemCooldownManager friend83 = client.player.getItemCooldownManager();
         Item friend84 = Items.ENDER_PEARL;
         if (friend83.isCoolingDown(friend84)) {
            return;
         }

         if (((KeybindAction)this.friend.getValue()).currentIsConfig && ((KeybindAction)this.pearl.getValue()).createValue35() == ((KeybindAction)this.friend.getValue()).createValue35()) {
            return;
         }

         if (((KeybindAction)this.firework.getValue()).currentIsConfig
            && ((KeybindAction)this.pearl.getValue()).createValue35() == ((KeybindAction)this.firework.getValue()).createValue35()) {
            return;
         }

         if (((KeybindAction)this.pearl.getValue()).createValue35() == ((KeybindAction)this.firework.getValue()).createValue35()
            && client.player.isFallFlying()
            && new StackSlotHelper(Items.FIREWORK_ROCKET, (SwapMode)this.swapAction.getValue()).findTargetSlot().isSlotValid()) {
            return;
         }

         StackSlotHelper stackSlotHelper2 = new StackSlotHelper(Items.ENDER_PEARL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
         if (!stackSlotHelper2.isSlotValid()) {
            return;
         }

         float packet355 = client.player.getYaw();
         float packet356 = client.player.getPitch();
         int packet357 = Managers.inventoryTracker.getSelectedSlot();
         RotationUtils.getModule9(packet355, packet356);
         stackSlotHelper2.swapToSlot(packet357);
         final float packet358 = packet356;
         final float packet359 = packet355;
         Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
            public Packet predict(int packet360) {
               return TweakMarco.createPacket13(packet359, packet358, packet360);
            }
         });
         ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
         stackSlotHelper2.swapToSlotWithMode(packet357);
         RotationUtils.getMovement6();
      }
   }

   public void isChestSwapVisible() {
      if (this.isEnabled()) {
         Item slot551 = client.player.getInventory().getArmorStack(2).getItem();
         if (slot551 instanceof ArmorItem && ((ArmorItem)slot551).getSlotType() == EquipmentSlot.CHEST) {
            int slot552 = this.computeSlot4();
            if (slot552 != -1) {
               InventoryTracker inventoryTracker2 = Managers.inventoryTracker;
               int slot553;
               if (slot552 < 9) {
                  InventoryTracker inventoryTracker3 = inventoryTracker2;
                  slot553 = slot552 + 36;
                  inventoryTracker2 = inventoryTracker3;
               } else {
                  InventoryTracker inventoryTracker4 = inventoryTracker2;
                  slot553 = slot552;
                  inventoryTracker2 = inventoryTracker4;
               }

               inventoryTracker2.createPacket19(slot553);
               Managers.inventoryTracker.createPacket19(6);
               inventoryTracker2 = Managers.inventoryTracker;
               if (slot552 < 9) {
                  InventoryTracker inventoryTracker5 = inventoryTracker2;
                  slot553 = slot552 + 36;
                  inventoryTracker2 = inventoryTracker5;
               } else {
                  InventoryTracker inventoryTracker6 = inventoryTracker2;
                  slot553 = slot552;
                  inventoryTracker2 = inventoryTracker6;
               }

               inventoryTracker2.createPacket19(slot553);
               if ((Boolean)this.withFirework.getValue() && !client.player.isOnGround()) {
                  Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING));
                  client.player.startFallFlying();
                  int packet361 = 0;
                  int packet362;
                  if (client.player.getInventory().getStack(0).getItem() == Items.FIREWORK_ROCKET) {
                     packet362 = 0;
                  } else {
                     label77: {
                        while (++packet361 < 45) {
                           if (client.player.getInventory().getStack(packet361).getItem() == Items.FIREWORK_ROCKET) {
                              packet362 = packet361;
                              if (packet361 != -1) {
                                 if (packet361 >= 9) {
                                    Managers.inventoryTracker.computeSlot6(packet361, Managers.inventoryTracker.getSelectedSlot());
                                    Managers.serverManager.sendSequencedPacket(TweakMarco::createPacket11);
                                    Managers.inventoryTracker.computeSlot6(packet361, Managers.inventoryTracker.getSelectedSlot());
                                    return;
                                 }
                                 break label77;
                              }
                              break;
                           }
                        }

                        return;
                     }
                  }

                  packet361 = Managers.inventoryTracker.getSelectedSlot();
                  Managers.inventoryTracker.createEvent22(packet362);
                  Managers.serverManager.sendSequencedPacket(TweakMarco::createPacket12);
                  Managers.inventoryTracker.createEvent22(packet361);
               }
            }
         } else {
            int slot554 = this.computeSlot3();
            if (slot554 != -1) {
               InventoryTracker inventoryTracker7 = Managers.inventoryTracker;
               int slot555;
               if (slot554 < 9) {
                  InventoryTracker slot556 = inventoryTracker7;
                  slot555 = slot554 + 36;
                  inventoryTracker7 = slot556;
               } else {
                  InventoryTracker inventoryTracker8 = inventoryTracker7;
                  slot555 = slot554;
                  inventoryTracker7 = inventoryTracker8;
               }

               inventoryTracker7.createPacket19(slot555);
               Managers.inventoryTracker.createPacket19(6);
               inventoryTracker7 = Managers.inventoryTracker;
               if (slot554 < 9) {
                  InventoryTracker inventoryTracker9 = inventoryTracker7;
                  slot555 = slot554 + 36;
                  inventoryTracker7 = inventoryTracker9;
               } else {
                  InventoryTracker inventoryTracker10 = inventoryTracker7;
                  slot555 = slot554;
                  inventoryTracker7 = inventoryTracker10;
               }

               inventoryTracker7.createPacket19(slot555);
            }
         }
      }
   }

   private int computeSlot3() {
      int slot557 = -1;
      int slot558 = 0;

      do {
         PlayerInventory slot559 = client.player.getInventory();
         int slot560 = slot558;
         Item slot561 = slot559.getStack(slot560).getItem();
         if (slot561 instanceof ArmorItem && ((ArmorItem)slot561).getSlotType() == EquipmentSlot.CHEST) {
            if (((ArmorItem)slot561).getMaterial() == ArmorMaterials.NETHERITE && this.priority.getValue() == TweakMarcoOption.newPLAYER) {
               slot557 = slot558;
               break;
            }

            if (((ArmorItem)slot561).getMaterial() == ArmorMaterials.DIAMOND && this.priority.getValue() == TweakMarcoOption.oldPLAYER) {
               slot557 = slot558;
               break;
            }

            slot557 = slot558;
         }
      } while (++slot558 < 36);

      return slot557;
   }

   private int computeSlot4() {
      int slot562 = -1;
      int slot563 = 0;

      do {
         PlayerInventory slot564 = client.player.getInventory();
         int slot565 = slot563;
         if (slot564.getStack(slot565).getItem() instanceof ElytraItem) {
            slot562 = slot563;
            break;
         }
      } while (++slot563 < 36);

      return slot562;
   }

   private BlockPos createYaw() {
      Vec3d vec = client.player.getEyePos();
      Vec3d yaw116 = client.player.getRotationVec(1.0F);
      Vec3d yaw117 = vec;
      Vec3d yaw118 = yaw116.multiply(4.5);
      Vec3d yaw119 = yaw117.add(yaw118);
      double yaw120 = 4.5;
      ClientWorld world2 = client.world;
      RaycastContext raycastContext2 = new RaycastContext(vec, yaw119, ShapeType.OUTLINE, FluidHandling.NONE, client.player);
      BlockHitResult blockHitResult2 = world2.raycast(raycastContext2);
      if (blockHitResult2.getType() == Type.BLOCK) {
         yaw117 = vec;
         Vec3d yaw121 = blockHitResult2.getPos();
         yaw120 = yaw117.distanceTo(yaw121);
      }

      BlockPos distance128 = null;
      double distance129 = 0.0;

      while (true) {
         label96: {
            if (distance129 <= yaw120) {
               yaw117 = vec;
               Vec3d distance130 = yaw116;
               double movement87 = distance129;
               Vec3d movement88 = distance130.multiply(movement87);
               Vec3d movement89 = yaw117.add(movement88);
               BlockPos movement90 = new BlockPos((int)Math.floor(movement89.x), (int)Math.floor(movement89.y), (int)Math.floor(movement89.z));
               if (movement90.equals(null)) {
                  break label96;
               }

               ClientWorld world3 = client.world;
               BlockPos movement91 = movement90.up();
               if (world3.getBlockState(movement91).blocksMovement()
                  || !CollisionUtils.isSurroundBlock6(movement90, true, Blocks.ENDER_CHEST)
                  || !(Boolean)this.airPlace.getValue() && PlacementUtils.computePosition3(movement90, 4.5) == null) {
                  break label96;
               }

               label76:
               while (true) {
                  distance128 = movement90;

                  while (true) {
                     distance129 += 0.2;
                     if (!(distance129 <= yaw120)) {
                        if (distance128 != null) {
                           return distance128;
                        }
                        break label76;
                     }

                     yaw117 = vec;
                     Vec3d movement92 = yaw116.multiply(distance129);
                     movement89 = yaw117.add(movement92);
                     movement90 = new BlockPos((int)Math.floor(movement89.x), (int)Math.floor(movement89.y), (int)Math.floor(movement89.z));
                     if (!movement90.equals(distance128)) {
                        ClientWorld world4 = client.world;
                        BlockPos movement93 = movement90.up();
                        if (!world4.getBlockState(movement93).blocksMovement()
                           && CollisionUtils.isSurroundBlock6(movement90, true, Blocks.ENDER_CHEST)
                           && ((Boolean)this.airPlace.getValue() || PlacementUtils.computePosition3(movement90, 4.5) != null)) {
                           break;
                        }
                     }
                  }
               }
            }

            if ((Boolean)this.throughWall.getValue()) {
               for (double movement94 = 0.0; movement94 <= 4.5; movement94 += 0.2) {
                  yaw117 = vec;
                  Vec3d movement95 = yaw116;
                  double movement96 = movement94;
                  Vec3d movement97 = movement95.multiply(movement96);
                  Vec3d movement98 = yaw117.add(movement97);
                  BlockPos movement99 = new BlockPos((int)Math.floor(movement98.x), (int)Math.floor(movement98.y), (int)Math.floor(movement98.z));
                  ClientWorld world5 = client.world;
                  BlockPos movement100 = movement99.up();
                  if (!world5.getBlockState(movement100).blocksMovement()
                     && CollisionUtils.isSurroundBlock6(movement99, true, Blocks.SHULKER_BOX)
                     && ((Boolean)this.airPlace.getValue() || PlacementUtils.computePosition3(movement99, 4.5) != null)) {
                     return movement99;
                  }
               }
            }

            return distance128;
         }

         distance129 += 0.2;
      }
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   private BlockPos createYaw2() {
       BlockPos blockPos;
       block7: {
           BlockPos blockPos2;
           Vec3d vec3d;
           double yaw122;
           Vec3d vec3d2 = TweakMarco.client.player.getEyePos();
           Vec3d vec3d3 = TweakMarco.client.player.getRotationVec(1.0f);
           Vec3d vec3d4 = vec3d3.multiply(4.5);
           Vec3d vec3d5 = vec3d2.add(vec3d4);
           double yaw123 = 4.5;
           RaycastContext raycastContext = new RaycastContext(vec3d2, vec3d5, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, (Entity)TweakMarco.client.player);
           BlockHitResult blockHitResult = TweakMarco.client.world.raycast(raycastContext);
           if (blockHitResult.getType() == HitResult.Type.BLOCK) {
               Vec3d vec3d6 = blockHitResult.getPos();
               yaw123 = vec3d2.distanceTo(vec3d6);
           }
           blockPos = null;
           for (yaw122 = 0.0; yaw122 <= yaw123; yaw122 += 0.2) {
               double distance131 = yaw122;
               Vec3d vec3d7 = vec3d3.multiply(distance131);
               vec3d = vec3d2.add(vec3d7);
               blockPos2 = new BlockPos((int)Math.floor(vec3d.x), (int)Math.floor(vec3d.y), (int)Math.floor(vec3d.z));
               if (blockPos2.equals(null) || !CollisionUtils.isSurroundBlock6(blockPos2, true, Blocks.SHULKER_BOX) || !((Boolean)this.airPlace.getValue()).booleanValue() && TweakMarco.createPosition5(blockPos2) == null) {
                   continue;
               }
               block1: while (true) {
                   blockPos = blockPos2;
                   while ((yaw122 += 0.2) <= yaw123) {
                       Vec3d vec3d8 = vec3d3.multiply(yaw122);
                       vec3d = vec3d2.add(vec3d8);
                       blockPos2 = new BlockPos((int)Math.floor(vec3d.x), (int)Math.floor(vec3d.y), (int)Math.floor(vec3d.z));
                       if (blockPos2.equals((Object)blockPos) || !CollisionUtils.isSurroundBlock6(blockPos2, true, Blocks.SHULKER_BOX) || !((Boolean)this.airPlace.getValue()).booleanValue() && TweakMarco.createPosition5(blockPos2) == null) continue;
                       continue block1;
                   }
                   break;
               }
               if (blockPos != null) break block7;
           }
           if (((Boolean)this.throughWall.getValue()).booleanValue()) {
               for (yaw122 = 0.0; yaw122 <= 4.5; yaw122 += 0.2) {
                   double position398 = yaw122;
                   Vec3d vec3d9 = vec3d3.multiply(position398);
                   vec3d = vec3d2.add(vec3d9);
                   blockPos2 = new BlockPos((int)Math.floor(vec3d.x), (int)Math.floor(vec3d.y), (int)Math.floor(vec3d.z));
                   if (!CollisionUtils.isSurroundBlock6(blockPos2, true, Blocks.SHULKER_BOX) || !((Boolean)this.airPlace.getValue()).booleanValue() && TweakMarco.createPosition5(blockPos2) == null) continue;
                   return blockPos2;
               }
           }
       }
       return blockPos;
   }

   private static Packet createPacket11(int packet363) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet363, client.player.getYaw(), client.player.getPitch());
   }

   private static Packet createPacket12(int packet364) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet364, client.player.getYaw(), client.player.getPitch());
   }

   static Packet createPacket13(float packet365, float packet366, int packet367) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet367, packet365, packet366);
   }

   private static Packet createPacket14(int packet368) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet368, client.player.getYaw(), client.player.getPitch());
   }

   static boolean isPacket6(ItemStack stack) {
      Item packet369 = stack.getItem();
      boolean isPacket64;
      if (packet369 instanceof BlockItem && ((BlockItem)packet369).getBlock() instanceof ShulkerBoxBlock) {
         isPacket64 = true;
      } else {
         isPacket64 = false;
      }

      return isPacket64;
   }

   static boolean isItemStack(ItemStack stack) {
      Item itemStack63 = stack.getItem();
      boolean oldIsItemStack;
      if (itemStack63 instanceof BlockItem && ((BlockItem)itemStack63).getBlock() instanceof EnderChestBlock) {
         oldIsItemStack = true;
      } else {
         oldIsItemStack = false;
      }

      return oldIsItemStack;
   }

   private static KeybindAction createItemStack4(String str, Runnable runnable) {
      return new KeybindAction(str, -1, runnable);
   }
}
