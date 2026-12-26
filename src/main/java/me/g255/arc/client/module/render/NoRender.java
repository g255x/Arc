package me.g255.arc.client.module.render;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.IsEmptyEvent;
import me.g255.arc.client.event.LerpNauseaEvent;
import me.g255.arc.client.event.RecalculateLevelEvent;
import me.g255.arc.client.event.TickEvent3;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.player.ShowFloatingItemEvent;
import me.g255.arc.client.event.render.ApplyFogEvent;
import me.g255.arc.client.event.render.DoesRenderOnFireEvent;
import me.g255.arc.client.event.render.DrawEvent;
import me.g255.arc.client.event.render.GetFogModifierEvent;
import me.g255.arc.client.event.render.RenderArmorGlintEvent;
import me.g255.arc.client.event.render.RenderArmorPartsEvent;
import me.g255.arc.client.event.render.RenderArmorTrimEvent;
import me.g255.arc.client.event.render.RenderEntityEvent;
import me.g255.arc.client.event.render.RenderEvent10;
import me.g255.arc.client.event.render.RenderEvent12;
import me.g255.arc.client.event.render.RenderEvent15;
import me.g255.arc.client.event.render.RenderEvent4;
import me.g255.arc.client.event.render.RenderEvent6;
import me.g255.arc.client.event.render.RenderEvent7;
import me.g255.arc.client.event.render.RenderFireOverlayEvent;
import me.g255.arc.client.event.render.RenderFireOverlayEvent2;
import me.g255.arc.client.event.render.RenderOverlayEvent;
import me.g255.arc.client.event.render.RenderOverlayEvent2;
import me.g255.arc.client.event.render.RenderPortalOverlayEvent;
import me.g255.arc.client.event.render.RenderScoreboardSidebarEvent;
import me.g255.arc.client.event.render.RenderSpyglassOverlayEvent;
import me.g255.arc.client.event.render.RenderTextEvent;
import me.g255.arc.client.event.render.RenderUnderwaterOverlayEvent;
import me.g255.arc.client.event.render.RenderWorldBorderEvent;
import me.g255.arc.client.event.render.TiltViewWhenHurtEvent;
import me.g255.arc.client.event.world.TickEntityEvent;
import me.g255.arc.client.mixin.FireworkRocketEntityMixin;
import me.g255.arc.client.model.render.FastHideMode;
import me.g255.arc.client.model.render.NoRenderClearLiquidVisionMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.GodMode;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EntityTypeSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoRender extends ClientModule {
   private static NoRender INSTANCE;
   public Setting items = this.registerSetting(new EnumSetting("Items", "Prevents dropped items from rendering", FastHideMode.MOVEMENT18, FastHideMode.values()));
   public Setting castShadow = this.registerSetting(new BooleanSetting("CastShadow", "Make a layer of shadow under the texture", false, this::isCastShadowVisible));
   public Setting sidesOfItems = this.registerSetting(new BooleanSetting("SidesOfItems", "Make the texture 3D", false, this::isSidesOfItemsVisible));
   Setting ticks = this.registerSetting(new BooleanSetting("Ticks", "Entity ticks", false, this::isTicksVisible));
   Setting module116 = this.registerSetting(new BooleanSetting("Age", "Increase age", false, this::isAgeVisible));
   Setting noHurtCam = this.registerSetting(new BooleanSetting("NoHurtCam", "Prevents the hurt camera shake effect from rendering", true));
   Setting armor = this.registerSetting(new BooleanSetting("Armor", "Prevents armor pieces from rendering", false));
   Setting armorTrim = this.registerSetting(new BooleanSetting("ArmorTrim", "Prevents armor pieces from rendering", false));
   Setting armorGlint = this.registerSetting(new BooleanSetting("ArmorGlint", "Prevents armor pieces from rendering", false));
   Setting overlayFire = this.registerSetting(new BooleanSetting("Overlay-Fire", "Prevents the fire Hud overlay from rendering", true));
   Setting overlayPortal = this.registerSetting(new BooleanSetting("Overlay-Portal", "Prevents the portal Hud overlay from rendering", true));
   Setting overlayWater = this.registerSetting(new BooleanSetting("Overlay-Water", "Prevents the water Hud overlay from rendering", true));
   Setting overlayBlock = this.registerSetting(new BooleanSetting("Overlay-Block", "Prevents the block Hud overlay from rendering", true));
   Setting overlaySpyglass = this.registerSetting(new BooleanSetting("Overlay-Spyglass", "Prevents the spyglass Hud overlay from rendering", false));
   Setting overlayPumpkin = this.registerSetting(new BooleanSetting("Overlay-Pumpkin", "Prevents the pumpkin Hud overlay from rendering", true));
   Setting overlayBossBar = this.registerSetting(new BooleanSetting("Overlay-BossBar", "Prevents the boss bar Hud overlay from rendering", true));
   Setting nausea = this.registerSetting(new BooleanSetting("Nausea", "Prevents nausea effect from rendering (includes portal effect)", false));
   Setting blindness = this.registerSetting(new BooleanSetting("Blindness", "Prevents blindness effect from rendering", false));
   Setting frostbite = this.registerSetting(new BooleanSetting("Frostbite", "Prevents frostbite effect from rendering", false));
   Setting skylight = this.registerSetting(new BooleanSetting("Skylight", "Prevents skylight from rendering", true));
   Setting witherSkulls = this.registerSetting(new BooleanSetting("WitherSkulls", "Prevents flying wither skulls from rendering", false));
   Setting itemFrames = this.registerSetting(new BooleanSetting("ItemFrames", "Prevents items on item frames from rendering", false));
   Setting tridents = this.registerSetting(new BooleanSetting("Tridents", "Prevents tridents from rendering", false));
   Setting entities = this.registerSetting(new BooleanSetting("Entities", "Prevents entities from rendering", false));
   Setting entityList = this.registerSetting(new EntityTypeSetting("EntityList", "The render entity list"));
   Setting tileEntities = this.registerSetting(new BooleanSetting("TileEntities", "Prevents special tile entity properties from rendering (i.e. enchantment table books or cutting table saws)", false));
   Setting signText = this.registerSetting(new BooleanSetting("SignText", "Prevents the text on signs from rendering", false));
   Setting fireEntities = this.registerSetting(new BooleanSetting("FireEntities", "Prevents fire from rendering on entities", false));
   Setting fireworks = this.registerSetting(new BooleanSetting("Fireworks", "Prevents firework entities from rendering", true));
   Setting totems = this.registerSetting(new BooleanSetting("Totems", "Prevents totem pop overlay from rendering", false));
   Setting totem5 = this.registerSetting(new BooleanSetting("Bob", "Prevents items from bobbing when walking", false));
   Setting worldBorder = this.registerSetting(new BooleanSetting("WorldBorder", "Prevents world border from rendering", false));
   Setting totem6 = this.registerSetting(new EnumSetting("Fog", "Prevents fog from rendering in the world", NoRenderClearLiquidVisionMode.NORENDERCLEARLIQUIDVISIONMODE, NoRenderClearLiquidVisionMode.values()));
   Setting guiToast = this.registerSetting(new BooleanSetting("GuiToast", "Prevents advancements from rendering", true));
   Setting scoreboard = this.registerSetting(new BooleanSetting("Scoreboard", "Disable rendering of the scoreboard", false));
   Setting terrainScreen = this.registerSetting(new BooleanSetting("TerrainScreen", "Prevents downloading terrain screen from rendering", false));
   public static boolean firstIsTotem;

   public NoRender() {
      super("NoRender", "Prevents certain game elements from rendering", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static NoRender createSetting109() {
      return INSTANCE;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (this.items.getValue() == FastHideMode.REMOVE) {
            Iterator event1462 = Lists.newArrayList(client.world.getEntities()).iterator();

            while (event1462.hasNext()) {
               Entity event1463 = (Entity)event1462.next();
               if (event1463 instanceof ItemEntity) {
                  ClientWorld event1464 = client.world;
                  int event1465 = event1463.getId();
                  RemovalReason removalReason = RemovalReason.DISCARDED;
                  int event1466 = event1465;
                  event1464.removeEntity(event1466, removalReason);
               }
            }
         }

         if ((Boolean)this.terrainScreen.getValue() && client.currentScreen instanceof DownloadingTerrainScreen && !GodMode.getPlayer3().isPacket14()) {
            client.currentScreen = null;
         }
      }
   }

   @EventListener
   public void onTiltViewWhenHurt(TiltViewWhenHurtEvent tiltViewWhenHurtEvent) {
      if ((Boolean)this.noHurtCam.getValue()) {
         tiltViewWhenHurtEvent.cancel();
      }
   }

   @EventListener
   public void onRenderArmorParts(RenderArmorPartsEvent renderArmorPartsEvent) {
      if ((Boolean)this.armor.getValue()) {
         renderArmorPartsEvent.cancel();
      }
   }

   @EventListener
   public void onRenderArmorGlint(RenderArmorGlintEvent renderArmorGlintEvent) {
      if ((Boolean)this.armorGlint.getValue()) {
         renderArmorGlintEvent.cancel();
      }
   }

   @EventListener
   public void onRenderArmorTrim(RenderArmorTrimEvent renderArmorTrimEvent) {
      if ((Boolean)this.armorTrim.getValue()) {
         renderArmorTrimEvent.cancel();
      }
   }

   @EventListener
   public void onRenderFireOverlayEvent2(RenderFireOverlayEvent2 renderFireOverlayEvent2) {
      if ((Boolean)this.overlayFire.getValue()) {
         renderFireOverlayEvent2.cancel();
      }
   }

   @EventListener
   public void onRenderPortalOverlay(RenderPortalOverlayEvent renderPortalOverlayEvent) {
      if ((Boolean)this.overlayPortal.getValue()) {
         renderPortalOverlayEvent.cancel();
      }
   }

   @EventListener
   public void onRenderUnderwaterOverlay(RenderUnderwaterOverlayEvent renderUnderwaterOverlayEvent) {
      if ((Boolean)this.overlayWater.getValue()) {
         renderUnderwaterOverlayEvent.cancel();
      }
   }

   @EventListener
   public void onRenderFireOverlay(RenderFireOverlayEvent renderFireOverlayEvent) {
      if ((Boolean)this.overlayBlock.getValue()) {
         renderFireOverlayEvent.cancel();
      }
   }

   @EventListener
   public void onRenderSpyglassOverlay(RenderSpyglassOverlayEvent renderSpyglassOverlayEvent) {
      if ((Boolean)this.overlaySpyglass.getValue()) {
         renderSpyglassOverlayEvent.cancel();
      }
   }

   @EventListener
   public void onRenderOverlayEvent2(RenderOverlayEvent2 renderOverlayEvent2) {
      if ((Boolean)this.overlayPumpkin.getValue()) {
         renderOverlayEvent2.cancel();
      }
   }

   @EventListener
   public void onRenderEvent4(RenderEvent4 renderEvent4) {
      if ((Boolean)this.overlayBossBar.getValue()) {
         renderEvent4.cancel();
      }
   }

   @EventListener
   public void onRenderOverlay(RenderOverlayEvent renderOverlayEvent) {
      if ((Boolean)this.frostbite.getValue()) {
         renderOverlayEvent.cancel();
      }
   }

   @EventListener
   public void onLerpNausea(LerpNauseaEvent lerpNauseaEvent) {
      if ((Boolean)this.nausea.getValue()) {
         lerpNauseaEvent.cancel();
      }
   }

   @EventListener
   public void onGetFogModifier(GetFogModifierEvent getFogModifierEvent) {
      if ((Boolean)this.blindness.getValue()) {
         getFogModifierEvent.cancel();
      }
   }

   @EventListener
   public void onRecalculateLevel(RecalculateLevelEvent recalculateLevelEvent) {
      if ((Boolean)this.skylight.getValue()) {
         recalculateLevelEvent.cancel();
      }
   }

   @EventListener
   public void onRenderEvent6(RenderEvent6 renderEvent6) {
      if ((Boolean)this.witherSkulls.getValue()) {
         renderEvent6.cancel();
      }
   }

   @EventListener
   public void onIsEmpty(IsEmptyEvent isEmptyEvent) {
      if ((Boolean)this.itemFrames.getValue()) {
         isEmptyEvent.cancel();
      }
   }

   @EventListener
   public void onRenderEvent10(RenderEvent10 renderEvent10) {
      if ((Boolean)this.tileEntities.getValue()) {
         renderEvent10.cancel();
      }
   }

   @EventListener
   public void onRenderEntity(RenderEntityEvent renderEntityEvent) {
      if (this.isEvent24(renderEntityEvent.getEntity())) {
         renderEntityEvent.cancel();
      }
   }

   @EventListener
   public void onRenderText(RenderTextEvent renderTextEvent) {
      if ((Boolean)this.signText.getValue()) {
         renderTextEvent.cancel();
      }
   }

   @EventListener
   public void onTickEntity(TickEntityEvent tickEntityEvent) {
      if (tickEntityEvent.getEntity() instanceof TridentEntity && (Boolean)this.tridents.getValue()) {
         tickEntityEvent.cancel();
      } else if (!(tickEntityEvent.getEntity() instanceof ItemEntity)
         || this.items.getValue() != FastHideMode.MOVEMENT17
            && this.items.getValue() != FastHideMode.REMOVE
            && (!(Boolean)this.ticks.getValue() || this.items.getValue() != FastHideMode.nextMOVEMENT)) {
         if (tickEntityEvent.getEntity() instanceof WitherSkullEntity && (Boolean)this.witherSkulls.getValue()) {
            tickEntityEvent.cancel();
         } else if (this.isEvent24(tickEntityEvent.getEntity())) {
            tickEntityEvent.cancel();
         }
      } else {
         tickEntityEvent.cancel();
      }

      if (tickEntityEvent.isCancelled() && (Boolean)this.module116.getValue()) {
         int event1467 = tickEntityEvent.getEntity().age + 1;
         tickEntityEvent.getEntity().age = event1467;
      }
   }

   @EventListener
   public void onRenderEvent12(RenderEvent12 renderEvent12) {
      if ((Boolean)this.tridents.getValue()) {
         renderEvent12.cancel();
      }
   }

   @EventListener
   public void onRenderEvent15(RenderEvent15 renderEvent15) {
      if ((Boolean)this.fireworks.getValue()) {
         renderEvent15.cancel();
      }
   }

   @EventListener
   public void onTickEvent3(TickEvent3 tickEvent3) {
      if ((Boolean)this.fireworks.getValue() && !((FireworkRocketEntityMixin)tickEvent3.getFireworkRocketEntity()).hookWasShotByEntity()) {
         tickEvent3.cancel();
      }
   }

   @EventListener
   public void onShowFloatingItem(ShowFloatingItemEvent showFloatingItemEvent) {
      if ((Boolean)this.totems.getValue() && showFloatingItemEvent.computeEvent56() == Items.TOTEM_OF_UNDYING) {
         showFloatingItemEvent.cancel();
      }
   }

   @EventListener
   public void onRenderWorldBorder(RenderWorldBorderEvent renderWorldBorderEvent) {
      if ((Boolean)this.worldBorder.getValue()) {
         renderWorldBorderEvent.cancel();
      }
   }

   @EventListener(priority = Integer.MIN_VALUE)
   public void onApplyFog(ApplyFogEvent applyFogEvent) {
      if (this.totem6.getValue() == NoRenderClearLiquidVisionMode.LIQUID_VISION && client.player != null) {
         TagKey tagKey = FluidTags.LAVA;
         if (client.player.isSubmergedIn(tagKey)) {
            applyFogEvent.cancel();
            applyFogEvent.getValue42(applyFogEvent.getEvent27() * 4.0F);
            applyFogEvent.getValue43(applyFogEvent.getEvent27() * 4.25F);
            return;
         }
      }

      if (this.totem6.getValue() == NoRenderClearLiquidVisionMode.CLEAR) {
         applyFogEvent.cancel();
         applyFogEvent.getValue42(applyFogEvent.getEvent27() * 4.0F);
         applyFogEvent.getValue43(applyFogEvent.getEvent27() * 4.25F);
      }
   }

   @EventListener
   public void onRenderEvent7(RenderEvent7 renderEvent7) {
      if (this.items.getValue() == FastHideMode.MOVEMENT17) {
         renderEvent7.cancel();
      }
   }

   @EventListener
   public void onDraw(DrawEvent drawEvent) {
      if ((Boolean)this.guiToast.getValue()) {
         drawEvent.cancel();
      }
   }

   @EventListener
   public void onRenderScoreboardSidebar(RenderScoreboardSidebarEvent renderScoreboardSidebarEvent) {
      if ((Boolean)this.scoreboard.getValue()) {
         renderScoreboardSidebarEvent.cancel();
      }
   }

   @EventListener
   public void onDoesRenderOnFire(DoesRenderOnFireEvent doesRenderOnFireEvent) {
      if ((Boolean)this.fireEntities.getValue()) {
         doesRenderOnFireEvent.cancel();
      }
   }

   public boolean isEvent24(Entity event1468) {
      if ((Boolean)this.entities.getValue() && event1468 != null) {
         List event1469 = (List)this.entityList.getValue();
         EntityType entityType = event1468.getType();
         if (event1469.contains(entityType)) {
            return true;
         }
      }

      return false;
   }

   private Boolean isAgeVisible() {
      boolean otherIsTick;
      if (this.items.getValue() == FastHideMode.nextMOVEMENT) {
         otherIsTick = true;
      } else {
         otherIsTick = false;
      }

      return otherIsTick;
   }

   private Boolean isTicksVisible() {
      boolean nextIsTick;
      if (this.items.getValue() == FastHideMode.nextMOVEMENT) {
         nextIsTick = true;
      } else {
         nextIsTick = false;
      }

      return nextIsTick;
   }

   private Boolean isSidesOfItemsVisible() {
      boolean isItemStack15;
      if (this.items.getValue() == FastHideMode.nextMOVEMENT) {
         isItemStack15 = true;
      } else {
         isItemStack15 = false;
      }

      return isItemStack15;
   }

   private Boolean isCastShadowVisible() {
      boolean isItemStack16;
      if (this.items.getValue() == FastHideMode.nextMOVEMENT) {
         isItemStack16 = true;
      } else {
         isItemStack16 = false;
      }

      return isItemStack16;
   }
}
