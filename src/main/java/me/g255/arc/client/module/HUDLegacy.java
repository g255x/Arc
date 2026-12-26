package me.g255.arc.client.module;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import me.g255.arc.client.event.AddStatusEffectEvent;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.FillEvent;
import me.g255.arc.client.event.RemoveStatusEffectEvent;
import me.g255.arc.client.event.SetScreenEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.event.render.RenderEvent;
import me.g255.arc.client.event.render.RenderHeldItemTooltipEvent;
import me.g255.arc.client.event.render.RenderStatusEffectOverlayEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.TextManager;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.GifHudMode;
import me.g255.arc.client.model.render.HUDLegacyKMHBPSMode;
import me.g255.arc.client.model.render.HUDLegacyMoveHideMode;
import me.g255.arc.client.model.render.HUDLegacyNormalOldMode;
import me.g255.arc.client.model.render.HUDLegacyOption;
import me.g255.arc.client.model.render.HUDLegacyOption2;
import me.g255.arc.client.module.exploit.FastLatency;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.module.misc.Timer;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.combat.AttackWindowCounter;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.player.StackPlayerUtils2;
import me.g255.arc.client.utils.render.HUDLegacyRegistryEntryPlayerHelper;
import me.g255.arc.client.utils.render.GifHudRenderer;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class HUDLegacy extends RenderModule {
   private static final Identifier setting8 = Identifier.of("arc", "textures/logo.png");
   private static HUDLegacy INSTANCE;
   private final DecimalFormat decimalFormat = new DecimalFormat("0.0#");
   private final EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', Easing.CUBIC_OUT);
   private final AttackWindowCounter unidentifiedHelper11 = new AttackWindowCounter();
   private final Map map = new ConcurrentSkipListMap();
   private final Stopwatch stopwatch = new StopwatchImpl();
   private final EasingAnimation unidentifiedHelper72 = new EasingAnimation(false, '\u0000', 300.0F, 496665058, '楚', Easing.LINEAR);
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Watermark", "Displays client name and version watermark", true));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Logo", "Replace watermark with logo", true, this.booleanSetting1_1::getValue));
   Setting numberSetting1_1 = this.registerSetting(new NumberSetting("Scale", "", 0.1F, 1.0F, 3.0F, this::isNumberSetting1Visible));
   Setting serverStatus = this.registerSetting(new BooleanSetting("ServerStatus", "Displays warning for server connection status", true));
   Setting direction = this.registerSetting(new BooleanSetting("Direction", "Displays facing direction", true));
   Setting rotation = this.registerSetting(new BooleanSetting("Rotation", "Displays player yaw and pitch", false, this::isRotationVisible));
   Setting armor = this.registerSetting(new BooleanSetting("Armor", "Displays player equipped armor and durability", true));
   Setting armorDurability = this.registerSetting(new BooleanSetting("ArmorDurability", "Displays player equipped armor durability", false, this::isArmorDurabilityVisible));
   Setting totems = this.registerSetting(new BooleanSetting("Totems", "Displays player totems", false));
   Setting potionHud = this.registerSetting(new EnumSetting("PotionHud", "Renders the Minecraft potion Hud", HUDLegacyMoveHideMode.MOVEMENT20, HUDLegacyMoveHideMode.values()));
   Setting itemName = this.registerSetting(new EnumSetting("ItemName", "Renders the Minecraft item name display", HUDLegacyMoveHideMode.MOVEMENT20, HUDLegacyMoveHideMode.values()));
   Setting dynamicY = this.registerSetting(new BooleanSetting("DynamicY", "", false, this::isDynamicYVisible));
   Setting yOffset = this.registerSetting(new NumberSetting("YOffset", "", -200, 0, 200, this::isYOffsetVisible));
   Setting xOffset = this.registerSetting(new NumberSetting("XOffset", "", -200, 0, 200, this::isXOffsetVisible));
   Setting potionEffects = this.registerSetting(new BooleanSetting("PotionEffects", "Displays active potion effects", true));
   Setting potionColors = this.registerSetting(new EnumSetting("PotionColors", "Displays active potion colors", HUDLegacyNormalOldMode.NORMAL, HUDLegacyNormalOldMode.values(), this::isPotionColorsVisible));
   Setting durability = this.registerSetting(new BooleanSetting("Durability", "Displays the current held items durability", false));
   Setting coords = this.registerSetting(new BooleanSetting("Coords", "Displays world coordinates", true));
   Setting netherCoords = this.registerSetting(new BooleanSetting("NetherCoords", "Displays nether coordinates", true, this::isNetherCoordsVisible));
   Setting serverBrand = this.registerSetting(new BooleanSetting("ServerBrand", "Displays the current server brand", false));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("Chests", "Displays the amount of chests in your render distance", false));
   Setting kMHBPSMode = this.registerSetting(new EnumSetting("Speed", "Displays the current movement speed of the player", HUDLegacyKMHBPSMode.K_M_H, HUDLegacyKMHBPSMode.values()));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("Ping", "Display server response time in ms", true));
   Setting booleanSetting5 = this.registerSetting(new BooleanSetting("TPS", "Displays server ticks per second", true));
   Setting booleanSetting6 = this.registerSetting(new BooleanSetting("Packets", "Displays outbound packets per second", false));
   Setting booleanSetting7 = this.registerSetting(new BooleanSetting("FPS", "Displays game FPS", true));
   Setting optionMode = this.registerSetting(new EnumSetting("Rendering", "The rendering mode of the HUD", HUDLegacyOption.HUDLEGACYOPTION, HUDLegacyOption.values()));
   Setting rainbow = this.registerSetting(new EnumSetting("Rainbow", "The rendering mode for rainbow", HUDLegacyOption2.HUDLEGACYOPTION2, HUDLegacyOption2.values()));
   Setting gradientColor = this.registerSetting(new ColorSetting("GradientColor", "The color of the rainbow gradient", Color.WHITE, false, false, this::isGradientColorVisible));
   Setting rainbowSpeed = this.registerSetting(new NumberSetting("Rainbow-Speed", "The speed for the rainbow color cycling", 0.1F, 50.0F, 100.0F, this::isRainbowSpeedVisible));
   Setting rainbowSaturation = this.registerSetting(new NumberSetting("Rainbow-Saturation", "The saturation of rainbow colors", 0, 35, 100, this::isRainbowSaturationVisible));
   Setting rainbowBrightness = this.registerSetting(new NumberSetting("Rainbow-Brightness", "The brightness of rainbow colors", 0, 100, 100, this::isRainbowBrightnessVisible));
   Setting rainbowDifference = this.registerSetting(new NumberSetting("Rainbow-Difference", "The difference offset for rainbow colors", 0.1F, 40.0F, 100.0F, this::isRainbowDifferenceVisible));
   private long oldSetting;
   private float setting4;
   private float setting5;
   private float setting6;
   private float setting7;
   private boolean nextIsSetting;

   public HUDLegacy() {
      super("HUDLegacy", "Displays the HUD (heads up display) screen.");
      INSTANCE = this;
   }

   public static HUDLegacy computeEvent74() {
      return INSTANCE;
   }

   @EventListener
   public void computeEvent75(UpdateDeathEvent updateDeathEvent) {
      if (updateDeathEvent.getLiving() == client.player) {
         this.map.clear();
      }
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.map.clear();
   }

   @EventListener
   public void onFill(FillEvent fillEvent) {
      fillEvent.cancel();
      fillEvent.y((float)this.unidentifiedHelper7.getEasedProgress());
   }

   @EventListener
   public void onRender(RenderEvent renderEvent) {
      this.unidentifiedHelper11.createTimestamp();
      if (client.player == null || client.world == null) {
         return;
      }

      Iterator event947 = this.map.entrySet().iterator();
      while (event947.hasNext()) {
         Map.Entry entry = (Map.Entry)event947.next();
         HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper = (HUDLegacyRegistryEntryPlayerHelper)entry.getKey();
         EasingAnimation unidentifiedHelper73 = (EasingAnimation)entry.getValue();
         hudLegacyRegistryEntryPlayerHelper.computeConfig19();
         RegistryEntry registryEntry = hudLegacyRegistryEntryPlayerHelper.getRegistryEntry();
         if (client.player.getStatusEffect(registryEntry) != null) {
            continue;
         }

         if (unidentifiedHelper73.getEasedProgress() >= 0.01F) {
            continue;
         }

         this.map.remove(hudLegacyRegistryEntryPlayerHelper);
      }

      if (client.options.hudHidden) {
         return;
      }

      DrawContext context = renderEvent.getContext();
      Window window = client.getWindow();
      if ((Boolean)this.serverStatus.getValue()) {
         this.unidentifiedHelper72.setReverse(this.stopwatch.hasElapsed(1000));
         Object[] event948 = new Object[]{module12.format((double)this.stopwatch.getElapsedTime() / 1000.0)};
         String str = String.format(TextManager.computeConfig11("arc-hud-server-notresponding"), event948);
         int event949 = RenderUtils.getTextWidth(str);
         float event950 = MathHelper.clamp(((float)this.stopwatch.getElapsedTime() - 1000.0F) / 5000.0F, 0.0F, 1.0F);
         Color color = ColorUtils.createColor38(event950, Color.RED, Color.GREEN);
         int event951 = (int)(255.0 * this.unidentifiedHelper72.getEasedProgress());
         this.getColor16(context, str, (float)window.getScaledWidth() / 2.0F - (float)event949 / 2.0F, 4.0F, ColorUtils.getValue79(color.getRGB(), (float)event951));
      }

      this.oldSetting = 0L;
      this.setting4 = 2.0F;
      this.setting5 = this.setting4;
      this.setting6 = (float)(window.getScaledHeight() - RenderUtils.getTextHeight());
      this.setting7 = this.setting6;
      this.nextIsSetting = this.optionMode.getValue() == HUDLegacyOption.HUDLEGACYOPTION;
      this.setting6 = this.setting6 - (float)(14.0 * this.unidentifiedHelper7.getEasedProgress());
      this.setting7 = this.setting7 - (float)(14.0 * this.unidentifiedHelper7.getEasedProgress());
      if (this.potionHud.getValue() == HUDLegacyMoveHideMode.MOVEMENT19 && !client.player.getStatusEffects().isEmpty()) {
         this.setting5 += 27.0F;
      }

      long module297 = ((List)Managers.moduleManager.createModule11()).stream().filter(ClientModule.class::isInstance).map(ClientModule.class::cast).filter(module298 -> isModule10((ClientModule)module298)).count();
      if ((Boolean)this.booleanSetting1_1.getValue()) {
         if ((Boolean)this.booleanSetting2_1.getValue()) {
            int module299 = this.computeEvent76(module297 - this.oldSetting);
            RenderSystem.setShaderColor((float)(module299 >> 16 & 0xFF) / 255.0F, (float)(module299 >> 8 & 0xFF) / 255.0F, (float)(module299 & 0xFF) / 255.0F, 1.0F);
            RenderSystem.enableBlend();
            float module300 = (Float)this.numberSetting1_1.getValue();
            context.drawTexture(setting8, 2, (int)this.setting4, 0.0F, 0.0F, (int)(75.0F * module300), (int)(27.0F * module300), (int)(75.0F * module300), (int)(27.0F * module300));
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         } else {
            Object[] setting414 = new Object[]{"Arc", "1.1.1"};
            this.getColor16(context, String.format("%s §f%s", setting414), 2.0F, this.setting4, this.computeEvent76(module297 - this.oldSetting));
         }

         this.setting4 = this.setting4 + (float)RenderUtils.getTextHeight();
      }

      if ((Boolean)this.coords.getValue()) {
         double shader46 = client.player.getX();
         double player12 = client.player.getY();
         double player13 = client.player.getZ();
         String player14 = "XYZ §f%s, %s, %s " + ((Boolean)this.netherCoords.getValue() ? "§7[§f%s, %s§7]" : "");
         Object[] player15 = new Object[5];
         player15[0] = module12.format(shader46);
         player15[1] = module12.format(player12);
         player15[2] = module12.format(player13);
         if (client.world.getRegistryKey() == World.NETHER) {
            player15[3] = module12.format(shader46 * 8.0);
            player15[4] = module12.format(player13 * 8.0);
         } else {
            player15[3] = module12.format(shader46 / 8.0);
            player15[4] = module12.format(player13 / 8.0);
         }

         this.getColor16(context, String.format(player14, player15), 2.0F, this.setting6, this.computeEvent76(this.oldSetting));
         this.setting6 = this.setting6 - (float)RenderUtils.getTextHeight();
      }

      if ((Boolean)this.direction.getValue()) {
         net.minecraft.util.math.Direction direction = client.player.getHorizontalFacing();
         String yaw58 = TextManager.computeConfig11("arc-hud-dir-" + direction.getName());
         String yaw59 = DirectionUtils.createIndex12(direction.getAxis());
         Object[] yaw60 = new Object[]{Integer.valueOf((int)MathHelper.wrapDegrees(Managers.movementTracker.getAmount9()))};
         String yaw61 = String.format(", %s", yaw60);
         Object[] yaw62 = new Object[]{yaw58, yaw59, direction.getDirection() == net.minecraft.util.math.Direction.AxisDirection.POSITIVE ? "+" : "-", (Boolean)this.rotation.getValue() ? yaw61 : ""};
         this.getColor16(context, String.format("%s §7[§f%s%s%s§7]", yaw62), 2.0F, this.setting6, this.computeEvent76(this.oldSetting));
      }

      if ((Boolean)this.potionEffects.getValue()) {
         Iterator yaw63 = this.map.entrySet().iterator();
         while (yaw63.hasNext()) {
            Map.Entry entry2 = (Map.Entry)yaw63.next();
            HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper2 = (HUDLegacyRegistryEntryPlayerHelper)entry2.getKey();
            EasingAnimation unidentifiedHelper74 = (EasingAnimation)entry2.getValue();
            StatusEffect statusEffect = (StatusEffect)hudLegacyRegistryEntryPlayerHelper2.getRegistryEntry().value();
            if (statusEffect == StatusEffects.NIGHT_VISION.value()) {
               continue;
            }

            String prevTick;
            String currentTick;
            if (hudLegacyRegistryEntryPlayerHelper2.computePlayer8() == -1) {
               prevTick = "Inf";
               currentTick = "";
            } else {
               int color113 = MathHelper.floor((float)hudLegacyRegistryEntryPlayerHelper2.computePlayer8());
               prevTick = StringHelper.formatTicks(color113, client.world.getTickManager().getTickRate());
               currentTick = hudLegacyRegistryEntryPlayerHelper2.computePlayer7() + 1 > 1 ? hudLegacyRegistryEntryPlayerHelper2.computePlayer7() + 1 + " " : "";
            }

            Object[] color114 = new Object[]{statusEffect.getName().getString(), currentTick, prevTick};
            String color115 = String.format("%s %s§f%s", color114);
            int color116 = RenderUtils.getTextWidth(color115);
            float color117 = ((float)color116 + 1.0F) * (float)unidentifiedHelper74.getEasedProgress();
            int color118;
            switch (((HUDLegacyNormalOldMode)this.potionColors.getValue()).ordinal()) {
               case 0:
                  color118 = ColorUtils.createColor43(statusEffect.getColor(), (int)(255.0 * unidentifiedHelper74.getEasedProgress()));
                  break;
               case 1:
                  color118 = ColorUtils.createColor43(this.computeModule9(hudLegacyRegistryEntryPlayerHelper2.getRegistryEntry().getIdAsString(), statusEffect), (int)(255.0 * unidentifiedHelper74.getEasedProgress()));
                  break;
               case 2:
                  color118 = ColorUtils.createColor43(this.computeEvent76(this.oldSetting), (int)(255.0 * unidentifiedHelper74.getEasedProgress()));
                  break;
               default:
                  throw new MatchException(null, null);
            }

            this.getColor16(context, color115, (float)window.getScaledWidth() - color117, this.nextIsSetting ? this.setting7 : this.setting5, ColorUtils.getValue79(color118, (float)unidentifiedHelper74.getEasedProgress()));
            if (this.nextIsSetting) {
               this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
            } else {
               this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
            }

            this.oldSetting++;
         }
      }

      if ((Boolean)this.serverBrand.getValue()) {
         String tempScale = client.player.networkHandler.getBrand();
         int newScale = RenderUtils.getTextWidth(tempScale);
         this.getColor16(context, tempScale, (float)(window.getScaledWidth() - newScale) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         if (this.nextIsSetting) {
            this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
         } else {
            this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
         }

         this.oldSetting++;
      }

      if (this.kMHBPSMode.getValue() != HUDLegacyKMHBPSMode.HUDLEGACYKMHBPSMODE) {
         double player16 = client.player.getX() - client.player.prevX;
         double player17 = client.player.getZ() - client.player.prevZ;
         float player18 = Timer.createSetting108().isEnabled() ? Timer.createSetting108().getEvent53() : 1.0F;
         double player19;
         if (this.kMHBPSMode.getValue() == HUDLegacyKMHBPSMode.K_M_H) {
            double currentSpeed = Math.sqrt(player16 * player16 + player17 * player17) / 1000.0;
            player19 = currentSpeed / 1.388888888888889E-5 * (double)player18;
         } else {
            player16 *= 20.0;
            player17 *= 20.0;
            double lastSpeed = Math.sqrt(player16 * player16 + player17 * player17);
            player19 = Math.abs(lastSpeed) * (double)player18;
         }

         Object[] firstSpeed = new Object[]{this.decimalFormat.format(player19), this.kMHBPSMode.getValue() == HUDLegacyKMHBPSMode.K_M_H ? "km/h" : "b/s"};
         String tempSpeed = String.format("Speed §f%s%s", firstSpeed);
         int newSpeed = RenderUtils.getTextWidth(tempSpeed);
         this.getColor16(context, tempSpeed, (float)(window.getScaledWidth() - newSpeed) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         if (this.nextIsSetting) {
            this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
         } else {
            this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
         }

         this.oldSetting++;
      }

      if ((Boolean)this.durability.getValue() && client.player.getMainHandStack().isDamageable()) {
         int color119 = client.player.getMainHandStack().getMaxDamage();
         int color120 = client.player.getMainHandStack().getDamage();
         String color121 = String.valueOf(color119 - color120);
         int color122 = RenderUtils.getTextWidth("Durability ");
         int color123 = RenderUtils.getTextWidth(color121);
         Color color124 = ColorUtils.createColor46((float)(color119 - color120) / (float)color119 * 120.0F, 100.0F, 50.0F, 1.0F);
         this.getColor16(context, "Durability ", (float)(window.getScaledWidth() - color122 - color123) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         this.getColor16(context, color121, (float)(window.getScaledWidth() - color123) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, color124.getRGB());
         if (this.nextIsSetting) {
            this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
         } else {
            this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
         }

         this.oldSetting++;
      }

      if ((Boolean)this.booleanSetting4.getValue()) {
         int setting415 = FastLatency.createEvent26().isEnabled() ? (int)FastLatency.createEvent26().createEvent27() : Managers.serverManager.computeFile();
         Object[] setting416 = new Object[]{Integer.valueOf(setting415)};
         String setting417 = String.format("Ping §f%dms", setting416);
         int setting418 = RenderUtils.getTextWidth(setting417);
         this.getColor16(context, setting417, (float)(window.getScaledWidth() - setting418) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         if (this.nextIsSetting) {
            this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
         } else {
            this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
         }

         this.oldSetting++;
      }

      if ((Boolean)this.booleanSetting6.getValue()) {
         Object[] setting419 = new Object[]{Integer.valueOf(Managers.serverManager.getPlayer5()), Integer.valueOf(Managers.serverManager.getPacket10())};
         String setting420 = String.format("Packets §f%s->%s", setting419);
         int setting421 = RenderUtils.getTextWidth(setting420);
         this.getColor16(context, setting420, (float)(window.getScaledWidth() - setting421) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         if (this.nextIsSetting) {
            this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
         } else {
            this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
         }

         this.oldSetting++;
      }

      if ((Boolean)this.booleanSetting5.getValue()) {
         float setting422 = Managers.entityManager.computeIndex10();
         float setting423 = Managers.entityManager.computeEvent96();
         Object[] setting424 = new Object[]{this.decimalFormat.format((double)setting422) + (Managers.entityManager.isIndex3() ? "" : "*"), this.decimalFormat.format((double)setting423)};
         String setting425 = String.format("TPS §f%s §7[§f%s§7]", setting424);
         int setting426 = RenderUtils.getTextWidth(setting425);
         this.getColor16(context, setting425, (float)(window.getScaledWidth() - setting426) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         if (this.nextIsSetting) {
            this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
         } else {
            this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
         }

         this.oldSetting++;
      }

      if ((Boolean)this.booleanSetting3.getValue()) {
         int setting427 = 0;
         int setting428 = 0;
         Iterator setting429 = CollisionUtils.getPosition9().iterator();
         while (setting429.hasNext()) {
            BlockEntity blockEntity = (BlockEntity)setting429.next();
            if (!(blockEntity instanceof ChestBlockEntity)) {
               continue;
            }

            BlockState blockState = blockEntity.getCachedState();
            if (!blockState.contains(ChestBlock.CHEST_TYPE)) {
               continue;
            }

            ChestType chestType = (ChestType)blockState.get(ChestBlock.CHEST_TYPE);
            if (chestType == ChestType.SINGLE) {
               setting427++;
            } else {
               setting428++;
            }
         }

         Object[] oldScale = new Object[]{Integer.valueOf(setting427 + setting428 / 2)};
         String scale2 = String.format("Chests §f%d", oldScale);
         int setting430 = RenderUtils.getTextWidth(scale2);
         this.getColor16(context, scale2, (float)(window.getScaledWidth() - setting430) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         if (this.nextIsSetting) {
            this.setting7 = this.setting7 - (float)RenderUtils.getTextHeight();
         } else {
            this.setting5 = this.setting5 + (float)RenderUtils.getTextHeight();
         }

         this.oldSetting++;
      }

      if ((Boolean)this.booleanSetting7.getValue()) {
         Object[] setting431 = new Object[]{Integer.valueOf(this.unidentifiedHelper11.createMovement2())};
         String setting432 = String.format("FPS §f%d", setting431);
         int setting433 = RenderUtils.getTextWidth(setting432);
         this.getColor16(context, setting432, (float)(window.getScaledWidth() - setting433) - 1.0F, this.nextIsSetting ? this.setting7 : this.setting5, this.computeEvent76(this.oldSetting));
         this.oldSetting++;
      }

      if ((Boolean)this.armor.getValue()) {
         Entity setting434 = client.player.getVehicle();
         int setting435 = window.getScaledWidth() / 2 + 11;
         int color125 = window.getScaledHeight();
         int damage27 = client.player.getMaxAir();
         int damage28 = Math.min(client.player.getAir(), damage27);
         if (!client.player.isSubmergedIn(FluidTags.WATER) && damage28 >= damage27) {
            if (setting434 instanceof LivingEntity) {
               color125 -= 45 + (int)Math.ceil((((LivingEntity)setting434).getMaxHealth() - 1.0F) / 20.0F) * 10;
            } else if (client.player.isCreative()) {
               color125 += -45;
            } else {
               color125 += -55;
            }
         } else {
            color125 += -65;
         }

         for (int color126 = 3; color126 >= 0; color126--) {
            ItemStack stack = (ItemStack)client.player.getInventory().armor.get(color126);
            int color127 = stack.getMaxDamage();
            int color128 = stack.getDamage();
            context.drawItem(stack, setting435, color125);
            context.drawItemInSlot(client.textRenderer, stack, setting435, color125);
            if ((Boolean)this.armorDurability.getValue() && !stack.isEmpty() && stack.isDamageable()) {
               String totem51 = String.valueOf((int)Math.floor((double)((float)(color127 - color128) / (float)color127 * 100.0F)));
               this.getColor16(context, totem51, (float)setting435 + 8.0F - (float)RenderUtils.getTextWidth(totem51) / 2.0F, (float)color125 - 8.0F, ColorUtils.createColor46((float)(color127 - color128) / (float)color127 * 120.0F, 100.0F, 50.0F, 1.0F).getRGB());
            }

            setting435 += 20;
         }
      }

      if ((Boolean)this.totems.getValue() && !client.player.isCreative() && !client.player.isSpectator()) {
         int totem52 = window.getScaledWidth() / 2 - 8;
         int totem53 = window.getScaledHeight() - 55;
         context.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), totem52, totem53 - 1);
         String totem54 = String.valueOf(StackPlayerUtils2.computeSlot20(Items.TOTEM_OF_UNDYING));
         context.getMatrices().translate(0.0F, 0.0F, 200.0F);
         this.getColor16(context, totem54, (float)(totem52 + 17 - RenderUtils.getTextWidth(totem54)), (float)(totem53 + 9), -1);
      }
   }

   @EventListener
   public void onAddStatusEffect(AddStatusEffectEvent addStatusEffectEvent) {
      StatusEffectInstance statusEffectInstance = addStatusEffectEvent.getStatusEffectInstance();
      HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper = new HUDLegacyRegistryEntryPlayerHelper(statusEffectInstance.getEffectType(), statusEffectInstance.getAmplifier(), statusEffectInstance.getDuration());
      Set totem55 = this.map.keySet();
      final HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper2 = hudLegacyRegistryEntryPlayerHelper;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object addStatusEffectEvent) {
            return HUDLegacy.isModule9(hudLegacyRegistryEntryPlayerHelper2, (HUDLegacyRegistryEntryPlayerHelper)addStatusEffectEvent);
         }
      };
      if (totem55.removeIf(predicate)) {
         Map event952 = this.map;
         EasingAnimation unidentifiedHelper73 = new EasingAnimation(true, '\u0000', 250.0F, 496665058, '楚', Easing.SINE_IN_OUT);
         event952.put(hudLegacyRegistryEntryPlayerHelper, unidentifiedHelper73);
      } else {
         EasingAnimation unidentifiedHelper74 = new EasingAnimation(false, '\u0000', 250.0F, 496665058, '楚', Easing.SINE_IN_OUT);
         unidentifiedHelper74.setReverse(true);
         this.map.put(hudLegacyRegistryEntryPlayerHelper, unidentifiedHelper74);
      }
   }

   @EventListener
   public void onRemoveStatusEffect(RemoveStatusEffectEvent removeStatusEffectEvent) {
      Iterator event953 = this.map.keySet().iterator();

      while (event953.hasNext()) {
         HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper = (HUDLegacyRegistryEntryPlayerHelper)event953.next();
         if (hudLegacyRegistryEntryPlayerHelper.getRegistryEntry() == removeStatusEffectEvent.getRegistryEntry()) {
            ((EasingAnimation)this.map.get(hudLegacyRegistryEntryPlayerHelper)).setReverse(false);
            break;
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (client.world == null || client.isPaused()) {
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
      }
   }

   @EventListener
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (setScreenEvent.getScreen() == null && this.unidentifiedHelper7.isTimestamp10()) {
         this.unidentifiedHelper7.setReverse(false);
      } else if (setScreenEvent.getScreen() instanceof ChatScreen) {
         this.unidentifiedHelper7.setReverse(true);
      }
   }

   @EventListener
   public void onRenderStatusEffectOverlay(RenderStatusEffectOverlayEvent renderStatusEffectOverlayEvent) {
      if (this.potionHud.getValue() == HUDLegacyMoveHideMode.MOVEMENT20) {
         renderStatusEffectOverlayEvent.cancel();
      }
   }

   @EventListener
   public void onRenderHeldItemTooltip(RenderHeldItemTooltipEvent renderHeldItemTooltipEvent) {
      if (this.itemName.getValue() != HUDLegacyMoveHideMode.MOVEMENT21) {
         renderHeldItemTooltipEvent.cancel();
      }

      if (this.itemName.getValue() == HUDLegacyMoveHideMode.MOVEMENT19) {
         Window window = client.getWindow();
         int event954 = window.getScaledWidth() / 2;
         TextRenderer event955 = client.textRenderer;
         String str = renderHeldItemTooltipEvent.getText().getString();
         int event956 = event954 - event955.getWidth(str) / 2 + (Integer)this.xOffset.getValue();
         int event957 = window.getScaledHeight() - 9 - 59 - (Integer)this.yOffset.getValue();
         if ((Boolean)this.dynamicY.getValue()) {
            if (!client.player.getInventory().armor.isEmpty()) {
               if (client.player.getAbsorptionAmount() > 0.0F) {
                  event957 -= 9;
               }

               event957 -= 9;
            } else if (client.player.getAbsorptionAmount() > 0.0F) {
               event957 -= 9;
            }
         }

         renderHeldItemTooltipEvent.getValue77(event956);
         renderHeldItemTooltipEvent.setValue5(event957);
      }
   }

   public int computeEvent76(long event958) {
      return switch ((HUDLegacyOption2)this.rainbow.getValue()) {
         case HUDLEGACYOPTION2 -> ColorHelper3.getInstance().createSetting90();
         case otherHUDLEGACYOPTION2 -> {
            float event959 = Math.max(100.0F - (Float)this.rainbowSpeed.getValue(), 0.1F);
            float event960 = Math.max(100.0F - (Float)this.rainbowDifference.getValue(), 0.1F);
            yield ColorUtils.createColor38(
                  (float)MathHelper.clamp(Math.abs(Math.sin(Math.toRadians((float)event958 * event960 + (double)System.currentTimeMillis() / event959))), 0.0, 1.0),
                  ColorHelper3.getInstance().createSetting87(),
                  (Color)this.gradientColor.getValue()
               )
               .getRGB();
         }
         case nextHUDLEGACYOPTION2 -> this.computeColor33(event958);
         case targetHUDLEGACYOPTION2 -> this.computeColor33(1L);
      };
   }

   private String computeModule8(ModuleBase moduleBase) {
      return moduleBase.getLocalizedModuleName() + this.getModule8(TextManager.computeText2(moduleBase.getModuleInfo()));
   }

   private String getModule8(String str) {
      return !str.isEmpty() ? " §7[§f" + str + "§7]" : "";
   }

   public int computeModule9(String str, StatusEffect statusEffect) {
      String module301 = str.replace("minecraft:", "");
      switch (module301.hashCode()) {
         case -1781004809:
            if (module301.equals("invisibility")) {
               return 8356754;
            }

            return statusEffect.getColor();
         case -1259714865:
            if (module301.equals("absorption")) {
               return 2445989;
            }

            return statusEffect.getColor();
         case -1248513139:
            if (module301.equals("instant_damage")) {
               return 4393481;
            }

            return statusEffect.getColor();
         case -1206104397:
            if (module301.equals("hunger")) {
               return 5797459;
            }

            return statusEffect.getColor();
         case -1130648966:
            if (!module301.equals("instant_health")) {
               return statusEffect.getColor();
            }
            break;
         case -1083012136:
            if (module301.equals("slowness")) {
               return 5926017;
            }

            return statusEffect.getColor();
         case -1052579859:
            if (module301.equals("nausea")) {
               return 5578058;
            }

            return statusEffect.getColor();
         case -982749432:
            if (module301.equals("poison")) {
               return 5149489;
            }

            return statusEffect.getColor();
         case -840436278:
            if (module301.equals("unluck")) {
               return 12624973;
            }

            return statusEffect.getColor();
         case -787569677:
            if (module301.equals("wither")) {
               return 3484199;
            }

            return statusEffect.getColor();
         case -736186929:
            if (module301.equals("weakness")) {
               return 4738376;
            }

            return statusEffect.getColor();
         case -306977811:
            if (module301.equals("levitation")) {
               return 13565951;
            }

            return statusEffect.getColor();
         case -251715502:
            if (module301.equals("jump_boost")) {
               return 2293580;
            }

            return statusEffect.getColor();
         case -230491182:
            if (!module301.equals("saturation")) {
               return statusEffect.getColor();
            }
            break;
         case -84082086:
            if (module301.equals("water_breathing")) {
               return 3035801;
            }

            return statusEffect.getColor();
         case 3333041:
            if (module301.equals("luck")) {
               return 3381504;
            }

            return statusEffect.getColor();
         case 99050123:
            if (module301.equals("haste")) {
               return 14270531;
            }

            return statusEffect.getColor();
         case 109641799:
            if (module301.equals("speed")) {
               return 8171462;
            }

            return statusEffect.getColor();
         case 121707317:
            if (module301.equals("glowing")) {
               return 9740385;
            }

            return statusEffect.getColor();
         case 151619372:
            if (module301.equals("blindness")) {
               return 2039587;
            }

            return statusEffect.getColor();
         case 845042688:
            if (module301.equals("health_boost")) {
               return 16284963;
            }

            return statusEffect.getColor();
         case 1032770443:
            if (module301.equals("regeneration")) {
               return 13458603;
            }

            return statusEffect.getColor();
         case 1254846936:
            if (module301.equals("mining_fatigue")) {
               return 4866583;
            }

            return statusEffect.getColor();
         case 1623775714:
            if (module301.equals("fire_resistance")) {
               return 14981690;
            }

            return statusEffect.getColor();
         case 1749920239:
            if (module301.equals("night_vision")) {
               return 2039713;
            }

            return statusEffect.getColor();
         case 1791316033:
            if (module301.equals("strength")) {
               return 9643043;
            }

            return statusEffect.getColor();
         case 1863800889:
            if (module301.equals("resistance")) {
               return 10044730;
            }

            return statusEffect.getColor();
         default:
            return statusEffect.getColor();
      }

      return 16262179;
   }

   private int computeColor33(long color129) {
      return Color.HSBtoRGB(
         (float)(
            ((double)System.currentTimeMillis() * ((Float)this.rainbowSpeed.getValue() / 10.0F) + color129 * 500L)
               % (30000.0F / ((Float)this.rainbowDifference.getValue() / 100.0F))
               / (30000.0F / ((Float)this.rainbowDifference.getValue() / 20.0F))
         ),
         ((Integer)this.rainbowSaturation.getValue()).intValue() / 100.0F,
         ((Integer)this.rainbowBrightness.getValue()).intValue() / 100.0F
      );
   }

   public int createColor48(long color130) {
      float[] color131 = new float[3];
      Color color = ColorHelper3.getInstance().createSetting87();
      Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), color131);
      float color132 = (float)(
         ((double)System.currentTimeMillis() * ((Float)this.rainbowSpeed.getValue() / 10.0F) + color130 * 500L)
            % (30000.0F / ((Float)this.rainbowDifference.getValue() / 100.0F))
            / (30000.0F / ((Float)this.rainbowDifference.getValue() / 20.0F))
      );
      float color133 = color131[2] * Math.abs(color132 % 1.0F - 0.55F) + 0.4F;
      return Color.HSBtoRGB(color131[0], color131[1], color133);
   }

   @Override
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
   }

   @Override
   public float getCornerOffsetX() {
      return 0.0F;
   }

   @Override
   public float getCornerOffsetY() {
      return 0.0F;
   }

   static boolean isModule9(HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper, HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper2) {
      return hudLegacyRegistryEntryPlayerHelper.getRegistryEntry() == hudLegacyRegistryEntryPlayerHelper2.getRegistryEntry();
   }

   static boolean isModule10(ClientModule clientModule) {
      return !clientModule.isHidden();
   }

   private Boolean isRainbowDifferenceVisible() {
      return this.rainbow.getValue() != HUDLegacyOption2.HUDLEGACYOPTION2;
   }

   private Boolean isRainbowBrightnessVisible() {
      return this.rainbow.getValue() != HUDLegacyOption2.HUDLEGACYOPTION2 && this.rainbow.getValue() != HUDLegacyOption2.otherHUDLEGACYOPTION2;
   }

   private Boolean isRainbowSaturationVisible() {
      return this.rainbow.getValue() != HUDLegacyOption2.HUDLEGACYOPTION2 && this.rainbow.getValue() != HUDLegacyOption2.otherHUDLEGACYOPTION2;
   }

   private Boolean isRainbowSpeedVisible() {
      return this.rainbow.getValue() != HUDLegacyOption2.HUDLEGACYOPTION2;
   }

   private Boolean isGradientColorVisible() {
      return this.rainbow.getValue() == HUDLegacyOption2.otherHUDLEGACYOPTION2;
   }

   private Boolean isNetherCoordsVisible() {
      return (Boolean)this.coords.getValue();
   }

   private Boolean isPotionColorsVisible() {
      return (Boolean)this.potionEffects.getValue();
   }

   private Boolean isXOffsetVisible() {
      return this.itemName.getValue() == HUDLegacyMoveHideMode.MOVEMENT19;
   }

   private Boolean isYOffsetVisible() {
      return this.itemName.getValue() == HUDLegacyMoveHideMode.MOVEMENT19;
   }

   private Boolean isDynamicYVisible() {
      return this.itemName.getValue() == HUDLegacyMoveHideMode.MOVEMENT19;
   }

   private Boolean isArmorDurabilityVisible() {
      return (Boolean)this.armor.getValue();
   }

   private Boolean isRotationVisible() {
      return (Boolean)this.direction.getValue();
   }

   private Boolean isNumberSetting1Visible() {
      return (Boolean)this.booleanSetting1_1.getValue() && (Boolean)this.booleanSetting2_1.getValue();
   }
}
