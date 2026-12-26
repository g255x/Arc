package me.g255.arc.client.module.player;

import java.util.Iterator;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.SkeletonHorseEntity;
import net.minecraft.entity.passive.DonkeyEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.passive.MuleEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.handler.EntityHandler;
import me.g255.arc.client.model.world.EntityInteractType;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoMount extends ClientModule {
   Setting range = this.registerSetting(new NumberSetting("Range", "The range to mount entities", 0.1F, 4.0F, 6.0F));
   Setting forceMount = this.registerSetting(new BooleanSetting("ForceMount", "Forces the mounting without packets", false));
   Setting horse = this.registerSetting(new BooleanSetting("Horse", "Mounts horses", true));
   Setting donkey = this.registerSetting(new BooleanSetting("Donkey", "Mounts donkeys", true));
   Setting module98 = this.registerSetting(new BooleanSetting("Mule", "Mounts mules", true));
   Setting llama = this.registerSetting(new BooleanSetting("Llama", "Mounts llamas", false));
   public static boolean isModule66;

   public AutoMount() {
      super("AutoMount", "Mounts nearby entities", ModuleCategory.PLAYER);
   }

   @EventListener
   public void createSetting20(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!client.player.isRiding()) {
         Iterator setting620 = client.world.getEntities().iterator();

         while (setting620.hasNext()) {
            Entity event1342 = (Entity)setting620.next();
            Vec3d event1343 = client.player.getEyePos();
            Vec3d vec = event1342.getPos();
            if (!(event1343.distanceTo(vec) > ((Float)this.range.getValue()).floatValue()) && this.isEvent5(event1342)) {
               Hand hand = Hand.MAIN_HAND;
               ClientPlayerEntity event1344 = client.player;
               client.interactionManager.interactEntity((PlayerEntity)event1344, event1342, hand);
               return;
            }
         }
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      Packet event1345 = sendImmediatelyEvent.getPacket();
      if (event1345 instanceof EntityHandler
         && (Boolean)this.forceMount.getValue()
         && ((EntityHandler)event1345).createPacket() == EntityInteractType.INTERACT_AT
         && this.isEvent5(((EntityHandler)event1345).computePacket())) {
         sendImmediatelyEvent.cancel();
      }
   }

   private boolean isEvent5(Entity event1346) {
      boolean isEvent231;
      if ((!(Boolean)this.horse.getValue() || (!(event1346 instanceof HorseEntity) || ((HorseEntity)event1346).isBaby()) && !(event1346 instanceof SkeletonHorseEntity))
         && (!(Boolean)this.donkey.getValue() || !(event1346 instanceof DonkeyEntity))
         && (!(Boolean)this.module98.getValue() || !(event1346 instanceof MuleEntity))
         && (!(Boolean)this.llama.getValue() || !(event1346 instanceof LlamaEntity) || ((LlamaEntity)event1346).isBaby())) {
         isEvent231 = false;
      } else {
         isEvent231 = true;
      }

      return isEvent231;
   }
}
