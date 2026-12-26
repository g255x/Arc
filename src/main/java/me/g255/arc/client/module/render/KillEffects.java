package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.particle.FireworksSparkParticle.Explosion;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.KillEffectsVec3dBoxHelper;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class KillEffects extends ClientModule {
   private final Map map = new HashMap();
   Setting ignoreSelf = this.registerSetting(new BooleanSetting("IgnoreSelf", "Dont adds effects when you die", true));
   Setting onlyAttacked = this.registerSetting(new BooleanSetting("OnlyAttacked", "Only adds effects to attacked player's death", true));
   Setting firework = this.registerSetting(new BooleanSetting("Firework", "Explodes a firework at the player's death", true));
   Setting lightning = this.registerSetting(new BooleanSetting("Lightning", "Summon lightning at the player's death", true));
   Setting strikes = this.registerSetting(new NumberSetting("Strikes", "The number of lightning strikes", 1, 1, 5, this::isStrikesVisible));
   Setting module115 = this.registerSetting(new BooleanSetting("Hive", "", true));
   Setting hiveColor = this.registerSetting(createColorSetting("HiveColor", "", Color.WHITE, this::isHiveColorVisible));
   Setting hiveDuration = this.registerSetting(new NumberSetting("HiveDuration", "The duration of the hive", 0.1F, 0.7F, 1.0F, this::isHiveDurationVisible));
   ConcurrentLinkedQueue concurrentLinkedQueue = new ConcurrentLinkedQueue();

   public KillEffects() {
      super("KillEffects", "Adds effects to player deaths", ModuleCategory.RENDER);
   }

   @EventListener
   public void createSetting85(Render3DContext render3DContext) {
      if ((Boolean)this.module115.getValue()) {
         Iterator setting741 = this.concurrentLinkedQueue.iterator();
         if (setting741.hasNext()) {
            while (setting741.hasNext()) {
               KillEffectsVec3dBoxHelper killEffectsVec3dBoxHelper = (KillEffectsVec3dBoxHelper)setting741.next();
               killEffectsVec3dBoxHelper.createColor51(render3DContext);
               if (killEffectsVec3dBoxHelper.isColor25()) {
                  setting741.remove();
               }
            }
         }
      }
   }

   @EventListener
   public void createEvent52(UpdateDeathEvent updateDeathEvent) {
      if (!(Boolean)this.ignoreSelf.getValue() || updateDeathEvent.getLiving() != client.player) {
         LivingEntity living = updateDeathEvent.getLiving();
         if (living instanceof PlayerEntity && (!(Boolean)this.onlyAttacked.getValue() || this.isColor18((PlayerEntity)living))) {
            if ((Boolean)this.lightning.getValue()) {
               for (int index214 = 0; index214 < (Integer)this.strikes.getValue(); index214++) {
                  LightningEntity lightningEntity = new LightningEntity(EntityType.LIGHTNING_BOLT, client.world);
                  LightningEntity event1440 = lightningEntity;
                  double event1441 = ((PlayerEntity)living).getX();
                  double event1442 = ((PlayerEntity)living).getZ();
                  double event1443 = ((PlayerEntity)living).getY();
                  double event1444 = event1441;
                  event1440.setPos(event1444, event1443, event1442);
                  client.world.addEntity((Entity)lightningEntity);
               }
            }

            if ((Boolean)this.firework.getValue()) {
               this.getTimestamp10(((PlayerEntity)living).getX(), ((PlayerEntity)living).getY(), ((PlayerEntity)living).getZ());
            }

            if ((Boolean)this.module115.getValue()) {
               double setting742 = ((PlayerEntity)living).getX();
               double setting743 = ((PlayerEntity)living).getY();
               double setting744 = ((PlayerEntity)living).getZ();
               ConcurrentLinkedQueue concurrentLinkedQueue2 = this.concurrentLinkedQueue;
               Vec3d vec = new Vec3d(setting742, setting743, setting744);
               Setting setting745 = this.hiveColor;
               Vec3d setting746 = vec;
               concurrentLinkedQueue2 = concurrentLinkedQueue2;
               vec = setting746;
               Color setting747 = (Color)setting745.getValue();
               setting745 = this.hiveDuration;
               Color color = setting747;
               Vec3d setting748 = vec;
               ConcurrentLinkedQueue concurrentLinkedQueue3 = concurrentLinkedQueue2;
               KillEffectsVec3dBoxHelper killEffectsVec3dBoxHelper = (new KillEffectsVec3dBoxHelper(setting748, color, (long)(1000.0F * (Float)setting745.getValue()))).createColor52();
               concurrentLinkedQueue3.add(killEffectsVec3dBoxHelper);
            }

            return;
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.world != null && client.player != null) {
         Packet event1445 = channelRead0Event.getPacket();
         if (event1445 instanceof EntityDamageS2CPacket && ((EntityDamageS2CPacket)event1445).sourceCauseId() == client.player.getId()) {
            Set event1446 = this.map.entrySet();
            Predicate predicate = new Predicate() {
               @Override
               public boolean test(Object channelRead0Event) {
                  return KillEffects.isTimestamp6((Entry)channelRead0Event);
               }
            };
            event1446.removeIf(predicate);
            ClientWorld world2 = client.world;
            int event1447 = ((EntityDamageS2CPacket)event1445).entityId();
            Entity event1448 = world2.getEntityById(event1447);
            if (event1448 == null) {
               return;
            }

            Map packet370 = this.map;
            Long longValue = System.currentTimeMillis();
            packet370.put(event1448, longValue);
         }
      }
   }

   private void getTimestamp10(double timestamp30, double timestamp31, double timestamp32) {
      for (int timestamp33 = -4; timestamp33 <= 4; timestamp33++) {
         for (int timestamp34 = -4; timestamp34 <= 4; timestamp34++) {
            for (int timestamp35 = -4; timestamp35 <= 4; timestamp35++) {
               double timestamp36 = timestamp34 + (random2.nextDouble() - random2.nextDouble()) * 0.5;
               double entity91 = timestamp33 + (random2.nextDouble() - random2.nextDouble()) * 0.5;
               double distance140 = timestamp35 + (random2.nextDouble() - random2.nextDouble()) * 0.5;
               double world25 = Math.sqrt(timestamp36 * timestamp36 + entity91 * entity91 + distance140 * distance140) / 0.5 + random2.nextGaussian() * 0.05;
               this.setColor3(timestamp30, timestamp31, timestamp32, timestamp36 / world25, entity91 / world25, distance140 / world25);
               if (timestamp33 != -4 && timestamp33 != 4 && timestamp34 != -4 && timestamp34 != 4) {
                  timestamp35 += 7;
               }
            }
         }
      }
   }

   private void setColor3(double color176, double color177, double color178, double color179, double color180, double color181) {
      if (client.particleManager != null && client.world != null) {
         SimpleParticleType simpleParticleType = ParticleTypes.FIREWORK;
         Explosion explosion = (Explosion)client.particleManager.addParticle((ParticleEffect)simpleParticleType, color176, color177, color178, color179, color180, color181);
         if (explosion != null) {
            explosion.setTrail(false);
            explosion.setFlicker(false);
            Explosion color182 = explosion;
            int color183 = ColorHelper3.getInstance().createSetting90();
            color182.setColor(color183);
         }
      }
   }

   private boolean isColor18(Entity color184) {
      Long longValue = (Long)this.map.get(color184);
      boolean isColor29;
      if (longValue != null && System.currentTimeMillis() - longValue < 5000L) {
         isColor29 = true;
      } else {
         isColor29 = false;
      }

      return isColor29;
   }

   static boolean isTimestamp6(Entry entry) {
      boolean lastIsTimestamp;
      if (System.currentTimeMillis() - (Long)entry.getValue() > 5000L) {
         lastIsTimestamp = true;
      } else {
         lastIsTimestamp = false;
      }

      return lastIsTimestamp;
   }

   private Boolean isHiveDurationVisible() {
      return (Boolean)this.module115.getValue();
   }

   private Boolean isHiveColorVisible() {
      return (Boolean)this.module115.getValue();
   }

   private Boolean isStrikesVisible() {
      return (Boolean)this.lightning.getValue();
   }

   private static ColorSetting createColorSetting(String str, String setting749, Color color, Supplier supplier) {
      return new ColorSetting(str, setting749, color, true, false, supplier);
   }
}
