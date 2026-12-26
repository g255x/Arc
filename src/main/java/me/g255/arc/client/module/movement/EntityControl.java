package me.g255.arc.client.module.movement;

import java.util.List;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.LlamaEntity;
import me.g255.arc.client.event.IsAiDisabledEvent;
import me.g255.arc.client.event.IsSaddledEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.movement.GetMountJumpStrengthEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class EntityControl extends ClientModule {
   Setting jumpStrength = this.registerSetting(new NumberSetting("JumpStrength", "The fixed jump strength of the mounted entity", 0.1F, 0.7F, 2.0F));
   Setting noPigAI = this.registerSetting(new BooleanSetting("NoPigAI", "Prevents the pig movement when controlling pigs", false));

   public EntityControl() {
      super("EntityControl", "Allows you to steer entities without a saddle", ModuleCategory.MOVEMENT);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      Entity module333 = client.player.getVehicle();
      if (module333 != null) {
         Entity setting551 = module333;
         float event1119 = client.player.getYaw();
         setting551.setYaw(event1119);
         if (module333 instanceof LlamaEntity) {
            LlamaEntity llamaEntity = (LlamaEntity)module333;
            float event1120 = client.player.getYaw();
            llamaEntity.headYaw = event1120;
         }
      }
   }

   @EventListener
   public void onIsSaddled(IsSaddledEvent isSaddledEvent) {
      isSaddledEvent.cancel();
   }

   @EventListener
   public void onGetMountJumpStrength(GetMountJumpStrengthEvent getMountJumpStrengthEvent) {
      getMountJumpStrengthEvent.cancel();
      getMountJumpStrengthEvent.getEvent7((Float)this.jumpStrength.getValue());
   }

   @EventListener
   public void onIsAiDisabled(IsAiDisabledEvent isAiDisabledEvent) {
      if (client.player != null) {
         if ((Boolean)this.noPigAI.getValue()) {
            List event1121 = isAiDisabledEvent.getPigEntity().getPassengerList();
            ClientPlayerEntity event1122 = client.player;
            if (event1121.contains(event1122)) {
               isAiDisabledEvent.cancel();
            }
         }
      }
   }
}
