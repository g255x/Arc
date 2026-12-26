package me.g255.arc.client.module.render;

import net.minecraft.entity.player.PlayerEntity;
import me.g255.arc.client.event.render.Render_isInvisibleToEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class TrueSight extends ClientModule {
   Setting onlyPlayers = this.registerSetting(new BooleanSetting("OnlyPlayers", "Only reveal invisible players", true));
   public static boolean isModule79;

   public TrueSight() {
      super("TrueSight", "Allows you to see invisible entities", ModuleCategory.RENDER);
   }

   @EventListener
   public void onRender_isInvisibleTo(Render_isInvisibleToEvent renderisInvisibleToEvent) {
      if (renderisInvisibleToEvent.getLiving().isInvisible() && (!(Boolean)this.onlyPlayers.getValue() || renderisInvisibleToEvent.getLiving() instanceof PlayerEntity)) {
         renderisInvisibleToEvent.cancel();
      }
   }
}
