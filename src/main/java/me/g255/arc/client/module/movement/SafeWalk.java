package me.g255.arc.client.module.movement;

import net.minecraft.util.math.Box;
import me.g255.arc.client.event.ClipAtLedgeEvent;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class SafeWalk extends ClientModule {
   Setting legit = this.registerSetting(new BooleanSetting("Legit", "Legit safe walk", false));
   Setting offset = this.registerSetting(new NumberSetting("Offset", "offset for checks", 0.0F, 0.3F, 0.5F));
   Setting phasedOnly = this.registerSetting(new BooleanSetting("PhasedOnly", "Works only when you are phasing", false));
   public static boolean isModule59;

   public SafeWalk() {
      super("SafeWalk", "Prevents you from walking off ledges", ModuleCategory.MOVEMENT);
   }

   @EventListener
   public void onClipAtLedge(ClipAtLedgeEvent clipAtLedgeEvent) {
      if (!client.player.isSneaking() && !(Boolean)this.legit.getValue() && this.isVelocity7()) {
         clipAtLedgeEvent.cancel();
         clipAtLedgeEvent.getEvent66();
      }
   }

   @EventListener(priority = -100)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (client.player.isOnGround() && (Boolean)this.legit.getValue() && this.isVelocity7()) {
         if (this.isVelocity8(((Float)this.offset.getValue()).floatValue(), 0.0)) {
            client.player.input.sneaking = true;
         } else if (this.isVelocity8(0.0, ((Float)this.offset.getValue()).floatValue())) {
            client.player.input.sneaking = true;
         } else if (this.isVelocity8(((Float)this.offset.getValue()).floatValue(), ((Float)this.offset.getValue()).floatValue())) {
            client.player.input.sneaking = true;
         } else if (this.isVelocity8(-(Float)this.offset.getValue(), 0.0)) {
            client.player.input.sneaking = true;
         } else if (this.isVelocity8(0.0, -(Float)this.offset.getValue())) {
            client.player.input.sneaking = true;
         } else if (this.isVelocity8(-(Float)this.offset.getValue(), -(Float)this.offset.getValue())) {
            client.player.input.sneaking = true;
         }
      }
   }

   public boolean isVelocity7() {
      boolean prevIsVelocity;
      if ((Boolean)this.phasedOnly.getValue() && !Velocity.isVelocity2()) {
         prevIsVelocity = false;
      } else {
         prevIsVelocity = true;
      }

      return prevIsVelocity;
   }

   public boolean isVelocity8(double velocity62, double velocity63) {
      Box box = client.player.getBoundingBox();
      Box box33 = new Box(box.minX, box.minY, box.maxZ, box.maxX, box.minY + 0.5, box.maxZ);
      boolean targetIsBox;
      if (!CollisionUtils.isBox4(client.player, box33.offset(velocity62, -1.0, velocity63))) {
         targetIsBox = true;
      } else {
         targetIsBox = false;
      }

      return targetIsBox;
   }
}
