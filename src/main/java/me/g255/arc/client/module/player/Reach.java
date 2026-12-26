package me.g255.arc.client.module.player;

import me.g255.arc.client.event.combat.UpdateTargetedEntity_2Event;
import me.g255.arc.client.event.world.GetBlockInteractionRangeEvent;
import me.g255.arc.client.event.world.GetEntityInteractionRangeEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Reach extends ClientModule {
   Setting blockReach = this.registerSetting(new NumberSetting("BlockReach", "The extended block reach distance", 4.0F, 4.5F, 6.0F));
   Setting entityReach = this.registerSetting(new NumberSetting("EntityReach", "The extended entity reach distance", 2.5F, 3.0F, 6.0F));
   Setting noHitbox = this.registerSetting(new BooleanSetting("NoHitbox", "Ignores hitboxes allowing player to interact through entities", false));

   public Reach() {
      super("Reach", "Extends player reach", ModuleCategory.PLAYER);
   }

   @Override
   public String getModuleInfo() {
      return Float.toString((Float)this.entityReach.getValue());
   }

   @EventListener
   public void onGetEntityInteractionRange(GetEntityInteractionRangeEvent getEntityInteractionRangeEvent) {
      getEntityInteractionRangeEvent.cancel();
      getEntityInteractionRangeEvent.getEvent21(((Float)this.entityReach.getValue()).floatValue());
   }

   @EventListener
   public void onGetBlockInteractionRange(GetBlockInteractionRangeEvent getBlockInteractionRangeEvent) {
      getBlockInteractionRangeEvent.cancel();
      getBlockInteractionRangeEvent.getEvent21(((Float)this.blockReach.getValue()).floatValue());
   }

   @EventListener
   public void onUpdateTargetedEntity_2(UpdateTargetedEntity_2Event updateTargetedEntity2Event) {
      updateTargetedEntity2Event.setCancelled((Boolean)this.noHitbox.getValue());
   }
}
