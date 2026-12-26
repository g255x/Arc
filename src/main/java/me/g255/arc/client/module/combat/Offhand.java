package me.g255.arc.client.module.combat;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.movement.MoveToWorldEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.OffhandDisableAlwaysMode;
import me.g255.arc.client.model.combat.OffhandItemOption;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.SpearFix;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.player.StackPlayerUtils2;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockStateUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class Offhand extends ClientModule {
   private static Offhand INSTANCE;
   Setting item = this.registerSetting(new EnumSetting("Item", "The item to wield in your offhand", OffhandItemOption.TOTEM, OffhandItemOption.values()));
   Setting health = this.registerSetting(new NumberSetting("Health", "The health required to fall below before swapping to a totem", 0.0F, 14.0F, 36.0F));
   Setting swordGap = this.registerSetting(new BooleanSetting("SwordGap", "Equips a golden apple if holding down the item use button", true));
   Setting pickaxeGap = this.registerSetting(new BooleanSetting("PickaxeGap", "Equips a golden apple if holding down the item use button", false));
   Setting totemGap = this.registerSetting(new BooleanSetting("TotemGap", "Equips a golden apple if holding down the item use button", false));
   Setting rightclickGap = this.registerSetting(new BooleanSetting("RightclickGap", "Equips a golden apple if holding down the item use button", false));
   Setting crapple = this.registerSetting(new BooleanSetting("Crapple", "Uses a normal golden apple if Absorption is present", true));
   Setting lethal = this.registerSetting(new BooleanSetting("Lethal", "Calculates lethal damage sources", false));
   Setting lastTotem = this.registerSetting(new BooleanSetting("Fall", "Calculates fall damage sources", false));
   Setting alternative = this.registerSetting(new BooleanSetting("Alternative", "Replaces totem using the swap packet", false));
   Setting screen = this.registerSetting(new BooleanSetting("Screen", "Replace the totem in a non-inventory screen.", true));
   Setting antiMiss = this.registerSetting(new EnumSetting("AntiMiss", "Force replace totem to prevents fail", OffhandDisableAlwaysMode.Disable, OffhandDisableAlwaysMode.values()));
   Setting debug = this.registerSetting(new BooleanSetting("Debug", "Debug on death", false));
   private boolean prevIsTotem;
   Setting chorus;
   private boolean currentIsTotem;
   Setting shield;
   private int newTotem;
   private int oldTotem;
   private Item firstTotem;
   private Item tempTotem;
   private boolean lastIsTotem;
   private long setting47;
   private boolean x;
   private int y;

   public Offhand() {
      super("Offhand", "Automatically replenishes the item in your offhand", ModuleCategory.COMBAT);
      KeybindSetting keybindSetting = new KeybindSetting("Chorus", "Swaps chorus item when click", createPlayer11(this.getConfigKey() + "-chorusswap", this::isChorusVisible));
      this.chorus = this.registerSetting(keybindSetting);
      keybindSetting = new KeybindSetting("Shield", "Swaps shield item when click", createPlayer11(this.getConfigKey() + "-shieldswap", this::isShieldVisible));
      this.shield = this.registerSetting(keybindSetting);
      this.y = -1;
      INSTANCE = this;
      Managers.playerScreenManager.setWidget4((KeybindAction)this.chorus.getValue(), (KeybindAction)this.shield.getValue());
   }

   public static Offhand createSetting60() {
      return INSTANCE;
   }

   private void isChorusVisible() {
      if (this.isEnabled()) {
         boolean tempIsWidget;
         if (!this.prevIsTotem) {
            tempIsWidget = true;
         } else {
            tempIsWidget = false;
         }

         this.prevIsTotem = tempIsWidget;
      }
   }

   private void isShieldVisible() {
      if (this.isEnabled()) {
         boolean isFlag114;
         if (!this.currentIsTotem) {
            isFlag114 = true;
         } else {
            isFlag114 = false;
         }

         this.currentIsTotem = isFlag114;
      }
   }

   @Override
   public String getModuleInfo() {
      if (this.currentIsTotem) {
         return "Shield," + StackPlayerUtils2.computeSlot20(Items.TOTEM_OF_UNDYING);
      } else {
         return this.prevIsTotem ? "Chorus, " + StackPlayerUtils2.computeSlot20(Items.TOTEM_OF_UNDYING) : String.valueOf(StackPlayerUtils2.computeSlot20(Items.TOTEM_OF_UNDYING));
      }
   }

   @Override
   public void enable() {
      super.enable();
      this.newTotem = -1;
      this.firstTotem = null;
      this.tempTotem = null;
   }

   @EventListener
   public void onMoveToWorld(MoveToWorldEvent moveToWorldEvent) {
      this.oldTotem = StackPlayerUtils2.computeSlot20(Items.TOTEM_OF_UNDYING);
   }

   @EventListener(priority = 2147483646)
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (client.player != null && tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         this.tempTotem = ((OffhandItemOption)this.item.getValue()).createCrystal11();
         if (!this.prevIsTotem) {
            if (!this.currentIsTotem) {
               if (!this.isTotem()) {
                  Item totem31 = client.player.getMainHandStack().getItem();
                  if (client.options.useKey.isPressed()
                     && (
                        (Boolean)this.swordGap.getValue()
                              && (totem31 instanceof SwordItem || totem31 instanceof TridentItem || totem31 instanceof MaceItem || totem31 instanceof AxeItem)
                              && !SpearFix.isEvent32(client.player.getMainHandStack())
                           || (Boolean)this.pickaxeGap.getValue() && totem31 instanceof PickaxeItem
                           || (Boolean)this.totemGap.getValue() && totem31 == Items.TOTEM_OF_UNDYING
                           || (Boolean)this.rightclickGap.getValue()
                     )
                     && WorldUtils.createDamage() >= (Float)this.health.getValue()) {
                     HitResult hitResult = client.crosshairTarget;
                     if (!(hitResult instanceof BlockHitResult)) {
                        this.tempTotem = this.computeCrystal4();
                     } else {
                        ClientWorld totem32 = client.world;
                        BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
                        if (!BlockStateUtils.isPosition32(totem32.getBlockState(pos))) {
                           this.tempTotem = this.computeCrystal4();
                        }
                     }
                  }
               } else {
                  this.tempTotem = Items.TOTEM_OF_UNDYING;
               }
            } else {
               this.tempTotem = Items.SHIELD;
            }
         } else {
            ItemCooldownManager itemCooldownManager = client.player.getItemCooldownManager();
            Item totem33 = Items.CHORUS_FRUIT;
            if (itemCooldownManager.isCoolingDown(totem33)) {
               this.prevIsTotem = false;
               this.onTickPre(tickPreEvent);
               return;
            }

            this.tempTotem = Items.CHORUS_FRUIT;
         }

         if (this.antiMiss.getValue() != OffhandDisableAlwaysMode.Disable && this.tempTotem == Items.TOTEM_OF_UNDYING) {
            if (this.x || this.antiMiss.getValue() == OffhandDisableAlwaysMode.Always) {
               for (int index113 = 0; index113 < client.player.currentScreenHandler.slots.size(); index113++) {
                  this.y++;
                  if (this.y == 45 && client.player.currentScreenHandler.syncId == client.player.playerScreenHandler.syncId) {
                     this.y++;
                  }

                  if (this.y >= client.player.currentScreenHandler.slots.size()) {
                     this.y = 0;
                  }

                  int totem34 = this.y;
                  if (((Slot)client.player.currentScreenHandler.slots.get(totem34)).getStack().getItem() == Items.TOTEM_OF_UNDYING) {
                     ClientPlayerEntity totem35 = client.player;
                     SlotActionType slotActionType = SlotActionType.SWAP;
                     int totem36 = this.y;
                     client.interactionManager.clickSlot(0, totem36, 40, slotActionType, (PlayerEntity)totem35);
                     break;
                  }
               }
            }

            this.x = !this.x;
         }

         if (client.player.getOffHandStack().getItem() != this.tempTotem) {
            if (client.player.currentScreenHandler.syncId == 0) {
               int widget186 = 35;
               if (this.newTotem != -1) {
                  if (this.firstTotem != null) {
                     PlayerInventory playerInventory = client.player.getInventory();
                     int widget187 = this.newTotem;
                     if (playerInventory.getStack(widget187).getItem().equals(this.tempTotem) && this.firstTotem.equals(client.player.getOffHandStack().getItem())) {
                        int widget188 = this.newTotem;
                        this.newTotem = -1;
                        this.firstTotem = null;
                        widget186 = widget188;
                     }
                  }

                  if (widget186 < 0) {
                     return;
                  }
               }

               while (true) {
                  PlayerInventory playerInventory2 = client.player.getInventory();
                  int slot298 = widget186;
                  if (playerInventory2.getStack(slot298).getItem() == this.tempTotem) {
                     if (widget186 < 9) {
                        this.firstTotem = this.tempTotem;
                        this.newTotem = widget186;
                     }

                     int widget189 = widget186 >= 9 ? widget186 : widget186 + 36;
                     this.lastIsTotem = true;
                     if ((Boolean)this.alternative.getValue()) {
                        ClientPlayerEntity widget190 = client.player;
                        SlotActionType slotActionType2 = SlotActionType.SWAP;
                        int widget191 = widget189;
                        client.interactionManager.clickSlot(0, widget191, 40, slotActionType2, (PlayerEntity)widget190);
                        this.lastIsTotem = false;
                        break;
                     }

                     if (client.player.currentScreenHandler.getCursorStack().getItem() != this.tempTotem) {
                        ClientPlayerEntity totem37 = client.player;
                        SlotActionType slotActionType3 = SlotActionType.PICKUP;
                        int totem38 = widget189;
                        client.interactionManager.clickSlot(0, totem38, 0, slotActionType3, (PlayerEntity)totem37);
                     }

                     if (client.player.currentScreenHandler.getCursorStack().getItem() == this.tempTotem) {
                        ClientPlayerEntity totem39 = client.player;
                        SlotActionType slotActionType4 = SlotActionType.PICKUP;
                        client.interactionManager.clickSlot(0, 45, 0, slotActionType4, (PlayerEntity)totem39);
                        this.oldTotem = StackPlayerUtils2.computeSlot20(Items.TOTEM_OF_UNDYING) + 1;
                     }

                     this.lastIsTotem = false;
                     if (!client.player.currentScreenHandler.getCursorStack().isEmpty() && client.player.getOffHandStack().getItem() == this.tempTotem) {
                        ClientPlayerEntity totem40 = client.player;
                        SlotActionType slotActionType5 = SlotActionType.PICKUP;
                        int totem41 = widget189;
                        client.interactionManager.clickSlot(0, totem41, 0, slotActionType5, (PlayerEntity)totem40);
                        break;
                     }
                  }

                  if (--widget186 < 0) {
                     return;
                  }
               }

               return;
            }

            if ((Boolean)this.screen.getValue()) {
               Iterator widget192 = client.player.currentScreenHandler.slots.iterator();

               while (widget192.hasNext()) {
                  Object widget193 = widget192.next();
                  if (((Slot)widget193).getStack().getItem() == this.tempTotem) {
                     ClientPlayerEntity widget194 = client.player;
                     SlotActionType slotActionType6 = SlotActionType.SWAP;
                     int event792 = ((Slot)widget193).id;
                     int event793 = client.player.currentScreenHandler.syncId;
                     client.interactionManager.clickSlot(event793, event792, 40, slotActionType6, (PlayerEntity)widget194);
                     break;
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet totem42 = channelRead0Event.getPacket();
         if (totem42 instanceof HealthUpdateS2CPacket && ((HealthUpdateS2CPacket)totem42).getHealth() <= 0.0F && (Boolean)this.debug.getValue()) {
            if (this.oldTotem <= 0) {
               return;
            }

            Set set = this.createTotem();
            if (set.isEmpty()) {
               long totem43 = System.currentTimeMillis() - this.setting47;
               this.computeChat4("Failed to replace totem in %sms!", totem43);
            } else {
               this.computeChat4("Failed to replace totem! Possible reasons: %s", String.join(", ", set));
            }
         }

         totem42 = channelRead0Event.getPacket();
         if (totem42 instanceof ScreenHandlerSlotUpdateS2CPacket
            && ((ScreenHandlerSlotUpdateS2CPacket)totem42).getSlot() == 45
            && this.tempTotem == Items.TOTEM_OF_UNDYING) {
            if (client.player.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING || !((ScreenHandlerSlotUpdateS2CPacket)totem42).getStack().isEmpty()) {
               return;
            }

            this.setting47 = System.currentTimeMillis();
         }
      }
   }

   private Set createTotem() {
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      if (client.player.currentScreenHandler.syncId != 0) {
         linkedHashSet.add("Current screen handler is not the player inventory");
      }

      if (!client.player.currentScreenHandler.getCursorStack().isEmpty()) {
         linkedHashSet.add("Totem was not placed in offhand on time");
      }

      return linkedHashSet;
   }

   private boolean isTotem() {
      float totem44 = WorldUtils.createDamage();
      boolean isTotem6;
      if (!(totem44 <= (Float)this.health.getValue())
         && (!(Boolean)this.lethal.getValue() || !this.isCrystal14(totem44))
         && (!(WorldUtils.computeDamage2(client.player.fallDistance, 1.0F) + 0.5F > client.player.getHealth()) || !(Boolean)this.lastTotem.getValue())) {
         isTotem6 = false;
      } else {
         isTotem6 = true;
      }

      return isTotem6;
   }

   private boolean isDistance12() {
      Iterator distance90 = client.world.getPlayers().iterator();

      while (distance90.hasNext()) {
         PlayerEntity entity37 = (PlayerEntity)distance90.next();
         double entity38 = entity37.getX() - client.player.getX();
         double entity39 = entity37.getZ() - client.player.getZ();
         if (entity38 * entity38 + entity39 * entity39 <= 100.0 && entity37.getY() > client.player.getY() && !entity37.isOnGround()) {
            return true;
         }
      }

      return false;
   }

   private boolean isCrystal14(float crystal288) {
      Iterator crystal289 = Lists.newArrayList(client.world.getEntities()).iterator();

      while (crystal289.hasNext()) {
         Entity crystal290 = (Entity)crystal289.next();
         if (crystal290 != null && crystal290.isAlive() && crystal290 instanceof EndCrystalEntity && !(client.player.squaredDistanceTo(crystal290) > 144.0)) {
            double crystal291 = Vec3dEntityUtils.getConfig6(client.player, ((EndCrystalEntity)crystal290).getPos(), false);
            if (!(crystal288 - crystal291 > ((Float)this.health.getValue()).floatValue())) {
               return true;
            }
         }
      }

      return false;
   }

   private Item computeCrystal4() {
      if ((Boolean)this.crapple.getValue() && StackPlayerUtils2.isSlot8(Items.GOLDEN_APPLE)) {
         RegistryEntry registryEntry = StatusEffects.ABSORPTION;
         if (client.player.hasStatusEffect(registryEntry) || !StackPlayerUtils2.isSlot8(Items.ENCHANTED_GOLDEN_APPLE)) {
            return Items.GOLDEN_APPLE;
         }
      }

      return Items.ENCHANTED_GOLDEN_APPLE;
   }

   private static KeybindAction createPlayer11(String str, Runnable runnable) {
      return new KeybindAction(str, -1, runnable);
   }
}
