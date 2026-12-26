package me.g255.arc.client.module.combat;

import com.google.common.collect.Lists;
import java.util.Iterator;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.player.StackPlayerUtils2;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockStateUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class MainHand extends ClientModule {
   private static MainHand INSTANCE;
   public final Setting totem = this.registerSetting(new BooleanSetting("Totem", "Swaps to a totem in your mainhand", false));
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting health = this.registerSetting(new NumberSetting("Health", "The health required to fall below before swapping to a totem", 0.0F, 14.0F, 36.0F));
   Setting crapple = this.registerSetting(new BooleanSetting("Crapple", "Uses a normal golden apple if Absorption is present", true));
   Setting swordGap = this.registerSetting(new BooleanSetting("SwordGap", "Equips a golden apple if holding down the item use button", false));
   Setting pickaxeGap = this.registerSetting(new BooleanSetting("PickaxeGap", "Equips a golden apple if holding down the item use button", false));
   Setting switchBack = this.registerSetting(new BooleanSetting("SwitchBack", "Switch to old slot", true));
   Setting lethal = this.registerSetting(new BooleanSetting("Lethal", "Calculates lethal damage sources", false));
   Setting prevTotem = this.registerSetting(new BooleanSetting("Fall", "Calculates fall damage sources", false));
   Setting totemSlot = this.registerSetting(new NumberSetting("TotemSlot", "Slot to use for mainhand totem", 1, 1, 9, this::isTotemSlotVisible));
   Setting totemGap = this.registerSetting(new BooleanSetting("TotemGap", "Equips a golden apple if holding down the item use button", true, this::isTotemGapVisible));
   Setting always = this.registerSetting(new BooleanSetting("Always", "Always equips a golden apple if holding down the item use button", true, this::isAlwaysVisible));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "The item steal delay", 0.0F, 0.15F, 2.0F));
   boolean nextIsTotem;
   int currentTotem;
   private boolean targetIsTotem;
   Setting chorus;
   private Item item;
   public static boolean otherIsTotem;

   public MainHand() {
      super("MainHand", "Automatically replenishes the item in your main hand", ModuleCategory.COMBAT);
      KeybindSetting keybindSetting = new KeybindSetting("Chorus", "Swaps chorus item when click", createTotem2(this.getConfigKey() + "-chorusswap", this::isChorusVisible));
      this.chorus = this.registerSetting(keybindSetting);
      INSTANCE = this;
      Managers.playerScreenManager.setMovement((KeybindAction)this.chorus.getValue());
   }

   public static MainHand createSetting112() {
      return INSTANCE;
   }

   private void isChorusVisible() {
      if (this.isEnabled()) {
         boolean firstIsWidget;
         if (!this.targetIsTotem) {
            firstIsWidget = true;
         } else {
            firstIsWidget = false;
         }

         this.targetIsTotem = firstIsWidget;
      }
   }

   @Override
   public void enable() {
      this.item = null;
   }

   public boolean isTotem2() {
      boolean newIsTotem;
      if (this.isEnabled() && this.isSlot18() && (Boolean)this.totem.getValue()) {
         newIsTotem = true;
      } else {
         newIsTotem = false;
      }

      return newIsTotem;
   }

   @EventListener(priority = 2147483646)
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (client.player != null && tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         int totem25 = (Integer)this.totemSlot.getValue() - 1;
         boolean oldIsTotem = this.isSlot18();
         if (oldIsTotem && (Boolean)this.totem.getValue() && !this.targetIsTotem) {
            this.item = Items.TOTEM_OF_UNDYING;
            if (Managers.inventoryTracker.computeSlot12().getItem() != Items.TOTEM_OF_UNDYING
               && Managers.inventoryTracker.getSelectedSlot() != totem25
               && client.player.getInventory().getStack(totem25).getItem() == Items.TOTEM_OF_UNDYING) {
               if ((Boolean)this.switchBack.getValue()) {
                  this.currentTotem = client.player.getInventory().selectedSlot;
               }

               client.player.getInventory().selectedSlot = totem25;
               Managers.inventoryTracker.createEvent22(totem25);
            }

            Managers.inventoryTracker.createPacket17();
         }

         if (this.targetIsTotem) {
            ItemCooldownManager event790 = client.player.getItemCooldownManager();
            Item event791 = Items.CHORUS_FRUIT;
            if (event790.isCoolingDown(event791)) {
               this.targetIsTotem = false;
               this.onTickPre(tickPreEvent);
               return;
            }

            this.item = Items.CHORUS_FRUIT;
            if (client.player.getMainHandStack().getItem() != Items.CHORUS_FRUIT
               && client.player.getInventory().selectedSlot != totem25
               && client.player.getInventory().getStack(totem25).getItem() == Items.CHORUS_FRUIT) {
               Managers.inventoryTracker.computeSlot10(totem25);
            }
         } else if (!client.options.useKey.isPressed()
            || !(Boolean)this.totemGap.getValue()
            || !(Boolean)this.totem.getValue()
            || client.player.getInventory().selectedSlot != totem25
            || oldIsTotem && !(Boolean)this.always.getValue()) {
            if (!oldIsTotem) {
               if (this.nextIsTotem) {
                  this.nextIsTotem = false;
                  this.item = Items.TOTEM_OF_UNDYING;
               }

               Item totem26 = client.player.getMainHandStack().getItem();
               if (!client.options.useKey.isPressed()
                  || (!(totem26 instanceof PickaxeItem) || !(Boolean)this.pickaxeGap.getValue()) && (!(totem26 instanceof SwordItem) || !(Boolean)this.swordGap.getValue())) {
                  if (!client.options.useKey.isPressed() || (Boolean)this.totem.getValue() && client.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
                     this.item = Items.TOTEM_OF_UNDYING;
                     if (this.currentTotem != -1) {
                        Managers.inventoryTracker.computeSlot10(this.currentTotem);
                        this.currentTotem = -1;
                     }
                  }
               } else {
                  int totem27 = -1;

                  for (int index112 = 0; index112 < 9; index112++) {
                     PlayerInventory playerInventory = client.player.getInventory();
                     int slot296 = index112;
                     if (playerInventory.getStack(slot296).getItem() == this.computeCrystal5()) {
                        totem27 = index112;
                        break;
                     }
                  }

                  if (totem27 != -1) {
                     this.currentTotem = client.player.getInventory().selectedSlot;
                     Managers.inventoryTracker.computeSlot10(totem27);
                  }
               }
            }
         } else {
            HitResult hitResult = client.crosshairTarget;
            if (hitResult instanceof BlockHitResult) {
               ClientWorld world2 = client.world;
               BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
               if (!BlockStateUtils.isPosition32(world2.getBlockState(pos))) {
                  this.item = this.computeCrystal5();
                  this.nextIsTotem = true;
               }
            } else {
               this.item = this.computeCrystal5();
               this.nextIsTotem = true;
            }
         }

         if ((Boolean)this.totem.getValue()
            && this.stopwatch.hasElapsed((Float)this.delay.getValue() * 1000.0F)
            && this.item != null
            && client.player.getInventory().getStack(totem25).getItem() != this.item) {
            for (int totem28 = 35; totem28 >= 0; totem28--) {
               PlayerInventory playerInventory2 = client.player.getInventory();
               int totem29 = totem28;
               if (playerInventory2.getStack(totem29).getItem() == this.item) {
                  int totem30;
                  if (totem28 < 9) {
                     totem30 = totem28 + 36;
                  } else {
                     totem30 = totem28;
                  }

                  ClientPlayerEntity slot297 = client.player;
                  SlotActionType slotActionType = SlotActionType.SWAP;
                  client.interactionManager.clickSlot(0, totem30, totem25, slotActionType, (PlayerEntity)slot297);
                  this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                  this.item = null;
                  return;
               }
            }
         }
      }
   }

   public boolean isSlot18() {
      float distance89 = WorldUtils.createDamage();
      boolean oldIsDistance;
      if (!(distance89 <= (Float)this.health.getValue())
         && (!(Boolean)this.lethal.getValue() || !this.isCrystal22(distance89))
         && (!(WorldUtils.computeDamage2(client.player.fallDistance, 1.0F) + 0.5F > client.player.getHealth()) || !(Boolean)this.prevTotem.getValue())) {
         oldIsDistance = false;
      } else {
         oldIsDistance = true;
      }

      return oldIsDistance;
   }

   private boolean isCrystal22(float crystal284) {
      Iterator crystal285 = Lists.newArrayList(client.world.getEntities()).iterator();

      while (crystal285.hasNext()) {
         Entity crystal286 = (Entity)crystal285.next();
         if (crystal286 != null && crystal286.isAlive() && crystal286 instanceof EndCrystalEntity && !(client.player.squaredDistanceTo(crystal286) > 144.0)) {
            double crystal287 = Vec3dEntityUtils.getConfig6(client.player, ((EndCrystalEntity)crystal286).getPos(), false);
            if (!(crystal284 - crystal287 > ((Float)this.health.getValue()).floatValue())) {
               return true;
            }
         }
      }

      return false;
   }

   private Item computeCrystal5() {
      if ((Boolean)this.crapple.getValue() && StackPlayerUtils2.isSlot8(Items.GOLDEN_APPLE)) {
         RegistryEntry registryEntry = StatusEffects.ABSORPTION;
         if (client.player.hasStatusEffect(registryEntry) || !StackPlayerUtils2.isSlot8(Items.ENCHANTED_GOLDEN_APPLE)) {
            return Items.GOLDEN_APPLE;
         }
      }

      return Items.ENCHANTED_GOLDEN_APPLE;
   }

   private Boolean isAlwaysVisible() {
      boolean isTotem5;
      if ((Boolean)this.totem.getValue() && (Boolean)this.totemGap.getValue()) {
         isTotem5 = true;
      } else {
         isTotem5 = false;
      }

      return isTotem5;
   }

   private Boolean isTotemGapVisible() {
      return (Boolean)this.totem.getValue();
   }

   private Boolean isTotemSlotVisible() {
      return (Boolean)this.totem.getValue();
   }

   private static KeybindAction createTotem2(String str, Runnable runnable) {
      return new KeybindAction(str, -1, runnable);
   }
}
