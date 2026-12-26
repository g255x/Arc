package me.g255.arc.client.module.render;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import me.g255.arc.client.event.movement.GetSpeedEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.player.ApplyEatOrDrinkTransformationEvent;
import me.g255.arc.client.event.player.EquipProgressMainhandEvent;
import me.g255.arc.client.event.player.GetHandSwingDurationEvent;
import me.g255.arc.client.event.player.UpdateHeldItemsEvent;
import me.g255.arc.client.event.world.UpdateTrackedPositionAndAnglesEvent;
import me.g255.arc.client.mixin.BundlePacketMixin;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class Animations extends ClientModule {
   Setting noSwitchAnimation = this.registerSetting(new BooleanSetting("NoSwitchAnimation", "Removes the animation when switching items", false));
   Setting oldSwingAnimation = this.registerSetting(new BooleanSetting("OldSwingAnimation", "Reverts to the 1.8 swinging animations", false));
   Setting swingSpeed = this.registerSetting(new BooleanSetting("SwingSpeed", "Allows you to modify your swing speed.", false));
   Setting swingFactor = this.registerSetting(new NumberSetting("SwingFactor", "The speed of your swing.", 1, 6, 20, this::isSwingFactorVisible));
   Setting selfOnly = this.registerSetting(new BooleanSetting("SelfOnly", "Make the module only affect yourself", true));
   Setting eatTransform = this.registerSetting(new BooleanSetting("EatTransform", "Transforms the first person eating animation", false));
   Setting eatTransformFactor = this.registerSetting(new NumberSetting("EatTransform-Factor", "Factor for the first person eating animation", 0.0F, 0.99F, 4.0F, this::isEatTransformFactorVisible));
   Setting noLimbSwing = this.registerSetting(new BooleanSetting("NoLimbSwing", "Allows you to cancel limb swing animations", false));
   Setting noInterpolation = this.registerSetting(new BooleanSetting("NoInterpolation", "Entities will be rendered at their server positions", false, this::isNoInterpolationVisible));

   public Animations() {
      super("Animations", "Allows you to modify vanilla animations", ModuleCategory.RENDER);
   }

   @EventListener
   public void onUpdateHeldItems(UpdateHeldItemsEvent updateHeldItemsEvent) {
      if ((Boolean)this.noSwitchAnimation.getValue()) {
         updateHeldItemsEvent.cancel();
      }
   }

   @EventListener
   public void onGetHandSwingDuration(GetHandSwingDurationEvent getHandSwingDurationEvent) {
      if ((Boolean)this.swingSpeed.getValue()) {
         getHandSwingDurationEvent.cancel();
         getHandSwingDurationEvent.getEvent23((Integer)this.swingFactor.getValue());
         getHandSwingDurationEvent.getValue27((Boolean)this.selfOnly.getValue());
      }
   }

   @EventListener
   public void onApplyEatOrDrinkTransformation(ApplyEatOrDrinkTransformationEvent applyEatOrDrinkTransformationEvent) {
      if ((Boolean)this.eatTransform.getValue()) {
         applyEatOrDrinkTransformationEvent.cancel();
         applyEatOrDrinkTransformationEvent.getEvent13((Float)this.eatTransformFactor.getValue());
      }
   }

   @EventListener
   public void onGetSpeed(GetSpeedEvent getSpeedEvent) {
      if ((Boolean)this.noLimbSwing.getValue()) {
         getSpeedEvent.cancel();
         getSpeedEvent.as();
      }
   }

   @EventListener
   public void onUpdateTrackedPositionAndAngles(UpdateTrackedPositionAndAnglesEvent updateTrackedPositionAndAnglesEvent) {
      if ((Boolean)this.noLimbSwing.getValue() && (Boolean)this.noInterpolation.getValue()) {
         LivingEntity event1394 = updateTrackedPositionAndAnglesEvent.getLiving();
         double event1395 = updateTrackedPositionAndAnglesEvent.computeEntity4();
         double event1396 = updateTrackedPositionAndAnglesEvent.getAmount19();
         double event1397 = updateTrackedPositionAndAnglesEvent.computeEntity5();
         double event1398 = event1395;
         event1394.setPos(event1398, event1397, event1396);
         float event1399 = updateTrackedPositionAndAnglesEvent.getAmount20();
         updateTrackedPositionAndAnglesEvent.getLiving().setYaw(event1399);
         float event1400 = updateTrackedPositionAndAnglesEvent.getAmount21();
         updateTrackedPositionAndAnglesEvent.getLiving().setPitch(event1400);
      }
   }

   @EventListener
   public void onEquipProgressMainhand(EquipProgressMainhandEvent equipProgressMainhandEvent) {
      if ((Boolean)this.oldSwingAnimation.getValue()) {
         equipProgressMainhandEvent.cancel();
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null) {
         Packet event1401 = channelRead0Event.getPacket();
         if (event1401 instanceof BundleS2CPacket) {
            BundleS2CPacket bundleS2CPacket = (BundleS2CPacket)event1401;
            ArrayList arrayList = new ArrayList();
            Iterator event1402 = bundleS2CPacket.getPackets().iterator();

            while (event1402.hasNext()) {
               Packet event1403 = (Packet)event1402.next();
               if (!(event1403 instanceof EntityAnimationS2CPacket)
                  || !(Boolean)this.oldSwingAnimation.getValue()
                  || ((EntityAnimationS2CPacket)event1403).getEntityId() != client.player.getId()
                  || ((EntityAnimationS2CPacket)event1403).getAnimationId() != 0 && ((EntityAnimationS2CPacket)event1403).getAnimationId() != 3) {
                  arrayList.add(event1403);
               }
            }

            ((BundlePacketMixin)bundleS2CPacket).setIterable(arrayList);
         } else {
            event1401 = channelRead0Event.getPacket();
            if (event1401 instanceof EntityAnimationS2CPacket
               && (Boolean)this.oldSwingAnimation.getValue()
               && ((EntityAnimationS2CPacket)event1401).getEntityId() == client.player.getId()
               && (((EntityAnimationS2CPacket)event1401).getAnimationId() == 0 || ((EntityAnimationS2CPacket)event1401).getAnimationId() == 3)) {
               channelRead0Event.cancel();
            }
         }
      }
   }

   private Boolean isNoInterpolationVisible() {
      return (Boolean)this.noLimbSwing.getValue();
   }

   private Boolean isEatTransformFactorVisible() {
      return (Boolean)this.eatTransform.getValue();
   }

   private Boolean isSwingFactorVisible() {
      return (Boolean)this.swingSpeed.getValue();
   }
}
