package me.g255.arc.client.module.movement;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.world.ChangeLookDirectionEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Yaw extends ClientModule {
   Setting module94 = this.registerSetting(new BooleanSetting("Lock", "Locks the yaw in cardinal direction", false));
   public static boolean isModule62;

   public Yaw() {
      super("Yaw", "Locks player yaw to a cardinal axis", ModuleCategory.MOVEMENT);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         float setting598 = Math.round(client.player.getYaw() / 45.0F) * 45.0F;
         Entity event1323 = client.player.getVehicle();
         if (event1323 != null) {
            event1323.setYaw(setting598);
            if (event1323 instanceof LlamaEntity) {
               ((LlamaEntity)event1323).setHeadYaw(setting598);
            }

            return;
         }

         client.player.setYaw(setting598);
         client.player.setHeadYaw(setting598);
      }
   }

   @EventListener
   public void onChangeLookDirection(ChangeLookDirectionEvent changeLookDirectionEvent) {
      if ((Boolean)this.module94.getValue()) {
         changeLookDirectionEvent.cancel();
         float event1324 = (float)changeLookDirectionEvent.computeEntity7() * 0.15F;
         ClientPlayerEntity event1325 = client.player;
         float event1326 = MathHelper.clamp(client.player.getPitch() + event1324, -90.0F, 90.0F);
         event1325.setPitch(event1326);
      }
   }
}
