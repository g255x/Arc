package me.g255.arc.client.module.movement;

import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.GetSlipperinessEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.movement.GetVelocityMultiplierEvent;
import me.g255.arc.client.event.movement.OnSteppedOnEvent;
import me.g255.arc.client.event.movement.SlowMovementEvent;
import me.g255.arc.client.event.movement.TickMovementPostEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.network.SendMovementPacketsTailEvent;
import me.g255.arc.client.event.player.SetCurrentHandEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.mixin.KeyBindingMixin2;
import me.g255.arc.client.model.movement.NoSlowDisabledVanillaMode;
import me.g255.arc.client.model.movement.NoSlowDisabledVanillaMode2;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoSlow extends ClientModule {
   public static NoSlow INSTANCE;
   Setting airStrict = this.registerSetting(new BooleanSetting("AirStrict", "Strict NCP bypass for air slowdowns", false));
   Setting inventoryMove = this.registerSetting(new BooleanSetting("InventoryMove", "Allows the player to move while in inventories or screens", true));
   Setting arrowMove = this.registerSetting(new BooleanSetting("ArrowMove", "Allows the player to look while in inventories or screens by using the arrow keys", false));
   Setting items = this.registerSetting(new EnumSetting("Items", "Removes the slowdown effect caused by using items", NoSlowDisabledVanillaMode2.Vanilla, NoSlowDisabledVanillaMode2.values()));
   Setting shields = this.registerSetting(new BooleanSetting("Shields", "Removes the slowdown effect caused by shields", true, this::isShieldsVisible));
   Setting sneak = this.registerSetting(new BooleanSetting("Sneak", "Removes sneak slowdown", false));
   Setting crawl = this.registerSetting(new BooleanSetting("Crawl", "Removes crawl slowdown", false));
   Setting module86 = this.registerSetting(new EnumSetting("Webs", "Removes the slowdown caused when moving through webs", NoSlowDisabledVanillaMode.Disabled, NoSlowDisabledVanillaMode.values()));
   Setting berryBush = this.registerSetting(new BooleanSetting("BerryBush", "Removes the slowdown caused when moving through webs", false));
   Setting webMultiplier = this.registerSetting(new NumberSetting("WebMultiplier", "Speed to fall through webs", 0.0F, 1.0F, 1.0F, this::isWebMultiplierVisible));
   Setting soulSand = this.registerSetting(new BooleanSetting("SoulSand", "Removes the slowdown effect caused by walking over SoulSand blocks", false));
   Setting honeyBlock = this.registerSetting(new BooleanSetting("HoneyBlock", "Removes the slowdown effect caused by walking over Honey blocks", false));
   Setting slimeBlock = this.registerSetting(new BooleanSetting("SlimeBlock", "Removes the slowdown effect caused by walking over Slime blocks", false));
   private boolean isSetting71;
   private int setting79;
   public static boolean isSetting70;

   public NoSlow() {
      super("NoSlow", "Prevents items from slowing down player", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static NoSlow createSetting48() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      if ((Boolean)this.airStrict.getValue() && this.isSetting71) {
         Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.RELEASE_SHIFT_KEY));
      }

      this.isSetting71 = false;
      Managers.entityManager.computeEvent95(1.0F);
   }

   @EventListener
   public void onSetCurrentHand(SetCurrentHandEvent setCurrentHandEvent) {
      if ((Boolean)this.airStrict.getValue() && !this.isSetting71 && this.isPlayer2()) {
         this.isSetting71 = true;
         Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.PRESS_SHIFT_KEY));
      }
   }

   @EventListener
   public void onSendMovementPacketsTail(SendMovementPacketsTailEvent sendMovementPacketsTailEvent) {
      if (sendMovementPacketsTailEvent.getEventPhase() == EventPhase.EVENT && this.items.getValue() == NoSlowDisabledVanillaMode2.GrimLegacy && client.player.isUsingItem()) {
         if (client.player.getActiveHand() == Hand.OFF_HAND && this.isEvent11(Managers.inventoryTracker.computeSlot12())) {
            Managers.serverManager.sendSequencedPacket(NoSlow::createPacket28);
         } else if (this.isEvent11(client.player.getOffHandStack())) {
            Managers.serverManager.sendSequencedPacket(NoSlow::createPacket27);
         }
      }
   }

   private boolean isEvent11(ItemStack stack) {
      ComponentMap event1173 = stack.getComponents();
      ComponentType componentType = DataComponentTypes.FOOD;
      boolean isEvent223;
      if (!event1173.contains(componentType) && stack.getItem() != Items.BOW && stack.getItem() != Items.CROSSBOW && stack.getItem() != Items.SHIELD) {
         isEvent223 = true;
      } else {
         isEvent223 = false;
      }

      return isEvent223;
   }

   @EventListener
   private void computeEvent45(Render3DContext render3DContext) {
      if ((Boolean)this.arrowMove.getValue() && this.isChat()) {
         long event1174 = client.getWindow().getHandle();
         float event1175 = client.player.getYaw();
         float event1176 = client.player.getPitch();
         float event1177 = (float)render3DContext.tempMatrix / 10.0F;
         if (InputUtil.isKeyPressed(event1174, 265)) {
            event1176 -= event1177;
         }

         if (InputUtil.isKeyPressed(event1174, 264)) {
            event1176 += event1177;
         }

         if (InputUtil.isKeyPressed(event1174, 263)) {
            event1175 -= event1177;
         }

         if (InputUtil.isKeyPressed(event1174, 262)) {
            event1175 += event1177;
         }

         client.player.setYaw(event1175);
         ClientPlayerEntity event1178 = client.player;
         float event1179 = MathHelper.clamp(event1176, -90.0F, 90.0F);
         event1178.setPitch(event1179);
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if ((Boolean)this.airStrict.getValue() && !client.player.isUsingItem()) {
            this.isSetting71 = false;
            Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.RELEASE_SHIFT_KEY));
         }

         if ((Boolean)this.inventoryMove.getValue() && this.isChat()) {
            long event1180 = client.getWindow().getHandle();
            KeyBinding[] keyBindings = new KeyBinding[]{
               client.options.jumpKey, client.options.forwardKey, client.options.backKey, client.options.rightKey, client.options.leftKey
            };
            int event1181 = keyBindings.length;

            for (int index178 = 0; index178 < event1181; index178++) {
               KeyBinding keyBinding = keyBindings[index178];
               boolean isEvent224 = InputUtil.isKeyPressed(event1180, ((KeyBindingMixin2)keyBinding).getBoundKey().getCode());
               keyBinding.setPressed(isEvent224);
            }
         }
      }
   }

   @EventListener(priority = 100)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (client.player != null && (Boolean)this.inventoryMove.getValue() && this.isChat() && tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         long event1182 = client.getWindow().getHandle();
         KeyBinding[] keyBindings = new KeyBinding[]{
            client.options.jumpKey, client.options.forwardKey, client.options.backKey, client.options.rightKey, client.options.leftKey
         };
         int event1183 = keyBindings.length;

         for (int index179 = 0; index179 < event1183; index179++) {
            KeyBinding keyBinding = keyBindings[index179];
            boolean isEvent225 = InputUtil.isKeyPressed(event1182, ((KeyBindingMixin2)keyBinding).getBoundKey().getCode());
            keyBinding.setPressed(isEvent225);
         }
      }
   }

   @EventListener
   public void onSendMovementPacketsTail2(SendMovementPacketsTailEvent sendMovementPacketsTailEvent) {
      if (sendMovementPacketsTailEvent.getEventPhase() == EventPhase.EVENT && this.module86.getValue() != NoSlowDisabledVanillaMode.Vanilla && this.isPosition31()) {
         Iterator event1184 = WorldUtils.createPosition11(client.player.getBoundingBox()).iterator();

         while (event1184.hasNext()) {
            BlockPos pos = (BlockPos)event1184.next();
            Managers.serverManager.sendPacket('\uf560', new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.DOWN));
         }
      }
   }

   @EventListener
   public void onSlowMovement(SlowMovementEvent slowMovementEvent) {
      Block block2 = slowMovementEvent.getState().getBlock();
      if (block2 instanceof CobwebBlock && this.isPosition31() || block2 instanceof SweetBerryBushBlock && (Boolean)this.berryBush.getValue()) {
         float event1185 = (Float)this.webMultiplier.getValue();
         if ((Float)this.webMultiplier.getValue() == 1.0F) {
            event1185 = 0.0F;
         }

         slowMovementEvent.cancel();
         slowMovementEvent.computeBlock(event1185);
      }
   }

   @EventListener
   public void onTickMovementPost(TickMovementPostEvent tickMovementPostEvent) {
      if ((Boolean)this.sneak.getValue() && client.player.isSneaking() || (Boolean)this.crawl.getValue() && client.player.isCrawling()) {
         RegistryEntry registryEntry = EntityAttributes.PLAYER_SNEAKING_SPEED;
         float event1186 = 1.0F / (float)client.player.getAttributeValue(registryEntry);
         float event1187 = tickMovementPostEvent.input.movementForward * event1186;
         tickMovementPostEvent.input.movementForward = event1187;
         float event1188 = tickMovementPostEvent.input.movementSideways * event1186;
         tickMovementPostEvent.input.movementSideways = event1188;
      }

      if (this.isPlayer2()) {
         float event1189 = tickMovementPostEvent.input.movementForward * 5.0F;
         tickMovementPostEvent.input.movementForward = event1189;
         float event1190 = tickMovementPostEvent.input.movementSideways * 5.0F;
         tickMovementPostEvent.input.movementSideways = event1190;
      }
   }

   @EventListener
   public void onGetVelocityMultiplier(GetVelocityMultiplierEvent getVelocityMultiplierEvent) {
      if (getVelocityMultiplierEvent.computeEvent62() == Blocks.SOUL_SAND && (Boolean)this.soulSand.getValue() || getVelocityMultiplierEvent.computeEvent62() == Blocks.HONEY_BLOCK && (Boolean)this.honeyBlock.getValue()) {
         getVelocityMultiplierEvent.cancel();
      }
   }

   @EventListener
   public void onOnSteppedOn(OnSteppedOnEvent onSteppedOnEvent) {
      if ((Boolean)this.slimeBlock.getValue()) {
         onSteppedOnEvent.cancel();
      }
   }

   @EventListener
   public void onGetSlipperiness(GetSlipperinessEvent getSlipperinessEvent) {
      if (getSlipperinessEvent.getBlock() == Blocks.SLIME_BLOCK && (Boolean)this.slimeBlock.getValue()) {
         getSlipperinessEvent.cancel();
         getSlipperinessEvent.computeBlock2();
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null && client.world != null && !client.isInSingleplayer()) {
         Packet event1191 = sendImmediatelyEvent.getPacket();
         if (event1191 instanceof PlayerMoveC2SPacket
            && ((PlayerMoveC2SPacket)event1191).changesPosition()
            && this.items.getValue() == NoSlowDisabledVanillaMode2.MOVEMENT3
            && this.isPlayer2()) {
            Managers.inventoryTracker.createPacket16(client.player.getInventory().selectedSlot);
         } else if (sendImmediatelyEvent.getPacket() instanceof ClickSlotC2SPacket && this.items.getValue() == NoSlowDisabledVanillaMode2.MOVEMENT3) {
            if (client.player.isUsingItem()) {
               client.player.stopUsingItem();
            }

            if (this.isSetting71 || Managers.vec3dPlayerHelper.isPosition5()) {
               Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.RELEASE_SHIFT_KEY));
            }

            if (Managers.vec3dPlayerHelper.isPosition6()) {
               Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.STOP_SPRINTING));
            }
         }
      }
   }

   @Override
   public String getModuleInfo() {
      return this.items.getValue() != NoSlowDisabledVanillaMode2.Disabled ? ((NoSlowDisabledVanillaMode2)this.items.getValue()).name() : super.getModuleInfo();
   }

   public boolean isPosition31() {
      if (this.module86.getValue() != NoSlowDisabledVanillaMode.Disabled) {
         if (this.module86.getValue() != NoSlowDisabledVanillaMode.GrimMineable) {
            return true;
         }

         if (BlockPosBoxMultitask.createSetting74().computeSetting25() != null) {
            ClientWorld position284 = client.world;
            BlockPos pos = BlockPosBoxMultitask.createSetting74().computeSetting25();
            if (!position284.isAir(pos)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isPlayer2() {
      if (this.items.getValue() == NoSlowDisabledVanillaMode2.Disabled) {
         return false;
      }

      if (this.items.getValue() != NoSlowDisabledVanillaMode2.MOVEMENT4 || client.player.getItemUseTime() > 1 && client.player.getItemUseTime() % 2 != 0) {
         if (this.items.getValue() == NoSlowDisabledVanillaMode2.MOVEMENT5) {
            if (client.player.isFallFlying()) {
               return false;
            }

            if (client.player.getItemUseTime() < 2) {
               return false;
            }

            if (client.player.playerScreenHandler.syncId != client.player.currentScreenHandler.syncId) {
               return false;
            }

            if (this.computeWidget7() == -1) {
               return false;
            }

            if (client.player.getActiveHand() == Hand.OFF_HAND && (client.player.getItemUseTime() <= 1 || client.player.getItemUseTime() % 2 == 0)) {
               return false;
            }
         }

         return !client.player.isRiding() && (client.player.isUsingItem() || client.player.isBlocking() && (Boolean)this.shields.getValue());
      } else {
         return false;
      }
   }

   @EventListener
   public void onSendMovementPacketsTail3(SendMovementPacketsTailEvent sendMovementPacketsTailEvent) {
      if (this.items.getValue() == NoSlowDisabledVanillaMode2.MOVEMENT5
         && this.isPlayer2()
         && client.player.getActiveHand() != Hand.OFF_HAND
         && (client.player.getItemUseTime() <= 1 || client.player.getItemUseTime() % 2 == 0)
         && client.player.getItemUseTime() >= 2) {
         if (sendMovementPacketsTailEvent.getEventPhase() != EventPhase.EVENT) {
            if (sendMovementPacketsTailEvent.getEventPhase() == EventPhase.otherEVENT && this.setting79 != -1) {
               ClientPlayerInteractionManager event1192 = client.interactionManager;
               int event1193 = client.player.playerScreenHandler.syncId;
               int event1194 = this.setting79;
               int event1195 = Managers.inventoryTracker.getSelectedSlot();
               ClientPlayerEntity event1196 = client.player;
               SlotActionType slotActionType = SlotActionType.SWAP;
               int event1197 = event1195;
               int event1198 = event1194;
               int event1199 = event1193;
               event1192.clickSlot(event1199, event1198, event1197, slotActionType, (PlayerEntity)event1196);
            }
         } else {
            this.setting79 = this.computeWidget7();
            if (this.setting79 != -1) {
               ClientPlayerInteractionManager interaction = client.interactionManager;
               int widget297 = client.player.playerScreenHandler.syncId;
               int widget298 = this.setting79;
               int widget299 = Managers.inventoryTracker.getSelectedSlot();
               ClientPlayerEntity widget300 = client.player;
               SlotActionType slotActionType2 = SlotActionType.SWAP;
               int widget301 = widget299;
               int widget302 = widget298;
               int widget303 = widget297;
               interaction.clickSlot(widget303, widget302, widget301, slotActionType2, (PlayerEntity)widget300);
            }
         }
      }
   }

   private int computeWidget7() {
      Iterator widget304 = client.player.playerScreenHandler.slots.iterator();

      while (widget304.hasNext()) {
         Slot widget305 = (Slot)widget304.next();
         if ((widget305.id > 0 && widget305.id < 5 || widget305.id > 8) && widget305.getStack().isEmpty()) {
            return widget305.id;
         }
      }

      return -1;
   }

   public boolean isChat() {
      boolean lastIsChat;
      if (client.currentScreen != null
         && !(client.currentScreen instanceof ChatScreen)
         && !(client.currentScreen instanceof SignEditScreen)
         && !(client.currentScreen instanceof DeathScreen)) {
         lastIsChat = true;
      } else {
         lastIsChat = false;
      }

      return lastIsChat;
   }

   private static Packet createPacket27(int packet273) {
      return new PlayerInteractItemC2SPacket(Hand.OFF_HAND, packet273, client.player.getYaw(), client.player.getPitch());
   }

   private static Packet createPacket28(int packet274) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet274, client.player.getYaw(), client.player.getPitch());
   }

   private Boolean isWebMultiplierVisible() {
      boolean isPacket58;
      if (this.module86.getValue() == NoSlowDisabledVanillaMode.Disabled && !(Boolean)this.berryBush.getValue()) {
         isPacket58 = false;
      } else {
         isPacket58 = true;
      }

      return isPacket58;
   }

   private Boolean isShieldsVisible() {
      boolean newIsItemStack;
      if (this.items.getValue() != NoSlowDisabledVanillaMode2.Disabled) {
         newIsItemStack = true;
      } else {
         newIsItemStack = false;
      }

      return newIsItemStack;
   }
}
