package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.AddEmitterEvent;
import me.g255.arc.client.event.InitEvent2;
import me.g255.arc.client.event.TickEvent22;
import me.g255.arc.client.event.render.AddExplosionParticleEvent;
import me.g255.arc.client.event.render.AddParticleEvent;
import me.g255.arc.client.event.world.AddBlockBreakParticlesEvent;
import me.g255.arc.client.model.render.ParticlesOffRemoveMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Particles extends ClientModule {
   Setting totem = this.registerSetting(new EnumSetting("Totem", "Modify totem particle rendering", ParticlesOffRemoveMode.prevCOLOR, ParticlesOffRemoveMode.values()));
   Setting totemColor = this.registerSetting(createColorSetting("TotemColor", "Color of the totem particles", getDecimalFormat(), this::isTotemColorVisible));
   Setting totemParticles = this.registerSetting(new NumberSetting("TotemParticles", "Max totem particles", 3, 16, 16, this::isTotemParticlesVisible));
   Setting totemParticleTicks = this.registerSetting(new NumberSetting("TotemParticleTicks", "Max totem particle ticks", 5, 30, 30, this::isTotemParticleTicksVisible));
   Setting explosions = this.registerSetting(new BooleanSetting("Explosions", "Prevents explosion particles from rendering", true));
   Setting firework = this.registerSetting(new BooleanSetting("Firework", "Prevents rendering of firework particles", false));
   Setting effects = this.registerSetting(new BooleanSetting("Effects", "Prevents rendering of potion effect particles", true));
   Setting items = this.registerSetting(new BooleanSetting("Items", "Prevents rendering of eating particles", false));
   Setting bottleSplash = this.registerSetting(new BooleanSetting("BottleSplash", "Prevents rendering of bottle splash particles", true));
   Setting portal = this.registerSetting(new BooleanSetting("Portal", "Prevents rendering of portal particles", true));
   Setting block = this.registerSetting(new BooleanSetting("Block", "Prevents block particles from rendering", false));
   Setting blockBreak = this.registerSetting(new BooleanSetting("BlockBreak", "Prevents block break particles from rendering", false));
   Setting campfires = this.registerSetting(new BooleanSetting("Campfires", "Prevents campfire particles from rendering", false));
   Setting cryingObsidian = this.registerSetting(new BooleanSetting("CryingObsidian", "Prevents obsidian tear particles from rendering", false));

   public Particles() {
      super("Particles", "Change the rendering of particles", ModuleCategory.RENDER);
   }

   @EventListener
   public void createSurroundBlock2(AddExplosionParticleEvent addExplosionParticleEvent) {
      if ((Boolean)this.firework.getValue()) {
         addExplosionParticleEvent.cancel();
      }
   }

   @EventListener
   public void onAddParticle(AddParticleEvent addParticleEvent) {
      if ((Boolean)this.effects.getValue() && addParticleEvent.computeEvent24() == ParticleTypes.ENTITY_EFFECT
         || (Boolean)this.explosions.getValue() && (addParticleEvent.computeEvent24() == ParticleTypes.EXPLOSION || addParticleEvent.computeEvent24() == ParticleTypes.EXPLOSION_EMITTER)
         || (Boolean)this.items.getValue() && addParticleEvent.computeEvent24() == ParticleTypes.ITEM
         || (Boolean)this.bottleSplash.getValue() && (addParticleEvent.computeEvent24() == ParticleTypes.EFFECT || addParticleEvent.computeEvent24() == ParticleTypes.INSTANT_EFFECT)
         || (Boolean)this.portal.getValue() && addParticleEvent.computeEvent24() == ParticleTypes.PORTAL
         || (Boolean)this.block.getValue() && addParticleEvent.computeEvent24() == ParticleTypes.BLOCK
         || (Boolean)this.campfires.getValue() && addParticleEvent.computeEvent24() == ParticleTypes.CAMPFIRE_COSY_SMOKE
         || (Boolean)this.cryingObsidian.getValue()
            && (
               addParticleEvent.computeEvent24() == ParticleTypes.FALLING_OBSIDIAN_TEAR
                  || addParticleEvent.computeEvent24() == ParticleTypes.DRIPPING_OBSIDIAN_TEAR
                  || addParticleEvent.computeEvent24() == ParticleTypes.LANDING_OBSIDIAN_TEAR
            )) {
         addParticleEvent.cancel();
      }
   }

   @EventListener
   public void onAddEmitter(AddEmitterEvent addEmitterEvent) {
      if (this.totem.getValue() == ParticlesOffRemoveMode.REMOVE && addEmitterEvent.computeEvent24() == ParticleTypes.TOTEM_OF_UNDYING) {
         addEmitterEvent.cancel();
      }
   }

   @EventListener
   public void onTickEvent2(TickEvent22 tickEvent22) {
      if (this.totem.getValue() != ParticlesOffRemoveMode.REMOVE && tickEvent22.getParticleEffect() == ParticleTypes.TOTEM_OF_UNDYING) {
         tickEvent22.cancel();
         tickEvent22.computeValue9((Integer)this.totemParticles.getValue());
         tickEvent22.getValue75((Integer)this.totemParticleTicks.getValue());
      }
   }

   @EventListener
   public void onInitEvent2(InitEvent2 initEvent2) {
      if (this.totem.getValue() == ParticlesOffRemoveMode.COLOR) {
         initEvent2.cancel();
         Color color = (Color)this.totemColor.getValue();
         float totem71 = color.getRed() / 255.0F;
         float totem72 = color.getGreen() / 255.0F;
         float totem73 = color.getBlue() / 255.0F;
         if (random2.nextInt(4) == 0) {
            float totem74 = color.getRed() * 0.7F / 255.0F;
            float totem75 = color.getGreen() * 0.7F / 255.0F;
            float totem76 = color.getBlue() * 0.7F / 255.0F;
            float totem77 = MathHelper.clamp(totem74, 0.0F, 1.0F);
            float totem78 = MathHelper.clamp(totem75, 0.0F, 1.0F);
            float totem79 = totem77;
            Color event1470 = new Color(totem79, totem78, MathHelper.clamp(totem76, 0.0F, 1.0F));
            initEvent2.setColor(event1470);
         } else {
            float event1471 = MathHelper.clamp(totem71 + random2.nextFloat() * 0.1F, 0.0F, 1.0F);
            Random random = random2;
            float event1472 = MathHelper.clamp(totem72 + random.nextFloat() * 0.1F, 0.0F, 1.0F);
            random = random2;
            float event1473 = event1472;
            float event1474 = event1471;
            Color event1475 = new Color(event1474, event1473, MathHelper.clamp(totem73 + random.nextFloat() * 0.1F, 0.0F, 1.0F));
            initEvent2.setColor(event1475);
         }
      }
   }

   @EventListener
   public void onAddBlockBreakParticles(AddBlockBreakParticlesEvent addBlockBreakParticlesEvent) {
      if ((Boolean)this.blockBreak.getValue()) {
         addBlockBreakParticlesEvent.cancel();
      }
   }

   private Boolean isTotemParticleTicksVisible() {
      boolean isTotem9;
      if (this.totem.getValue() != ParticlesOffRemoveMode.REMOVE) {
         isTotem9 = true;
      } else {
         isTotem9 = false;
      }

      return isTotem9;
   }

   private Boolean isTotemParticlesVisible() {
      boolean isTotem10;
      if (this.totem.getValue() != ParticlesOffRemoveMode.REMOVE) {
         isTotem10 = true;
      } else {
         isTotem10 = false;
      }

      return isTotem10;
   }

   private Boolean isTotemColorVisible() {
      boolean isTotem11;
      if (this.totem.getValue() == ParticlesOffRemoveMode.COLOR) {
         isTotem11 = true;
      } else {
         isTotem11 = false;
      }

      return isTotem11;
   }

   private static ColorSetting createColorSetting(String str, String totem80, Color color, Supplier supplier) {
      return new ColorSetting(str, totem80, color, false, false, supplier);
   }

   private static Color getDecimalFormat() {
      return new Color(25, 120, 0);
   }
}
