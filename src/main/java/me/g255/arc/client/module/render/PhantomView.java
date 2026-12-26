package me.g255.arc.client.module.render;

import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.ClipToSpaceEvent;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.world.UpdatePositionEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.world.EntityBoxUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PhantomView extends ClientModule {
   private static PhantomView INSTANCE;
   Setting distance = this.registerSetting(new NumberSetting("Distance", "The third-person camera clip distance", 1.0F, 3.5F, 20.0F));
   Setting dynamic = this.registerSetting(new BooleanSetting("Dynamic", "Make your camera move smoothly", false));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "Motion speed", 0.0F, 0.81F, 1.0F));
   Setting thirdSpeed = this.registerSetting(new NumberSetting("ThirdSpeed", "Motion speed for third-person", 0.0F, 0.41F, 1.0F));
   double module117;
   double module118;
   double module119;
   double module120;
   double module121;
   double setting92;
   public static boolean isSetting87;

   public PhantomView() {
      super("PhantomView", "Clips your third-person camera through blocks", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static PhantomView getBlock2() {
      return INSTANCE;
   }

   public static double getBlock3(double block7, double block8, double block9) {
      if (block9 >= 1.0) {
         return block8;
      }

      if (block9 == 0.0) {
         return block7;
      }

      double amount102;
      if (block8 > block7) {
         amount102 = (Math.max(block8, block7) - Math.min(block8, block7)) * block9;
      } else {
         amount102 = -((Math.max(block8, block7) - Math.min(block8, block7)) * block9);
      }

      return block7 + amount102;
   }

   @Override
   public void onDisable() {
      if (client.player != null) {
         this.module117 = client.player.getX();
         this.module118 = client.player.getEyeY();
         this.module119 = client.player.getZ();
         this.module120 = this.module117;
         this.module121 = this.module118;
         this.setting92 = this.module119;
      }
   }

   @EventListener
   public void computeEvent9(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if ((Boolean)this.dynamic.getValue()) {
         this.module120 = this.module117;
         this.module121 = this.module118;
         this.setting92 = this.module119;
         Float floatValue2;
         if (client.options.getPerspective().isFirstPerson()) {
            floatValue2 = (Float)this.speed.getValue();
         } else {
            floatValue2 = (Float)this.thirdSpeed.getValue();
         }

         double event1476 = floatValue2.floatValue();
         this.module117 = getBlock3(this.module117, client.player.getX(), event1476);
         this.module118 = getBlock3(this.module118, client.player.getEyeY(), event1476);
         this.module119 = getBlock3(this.module119, client.player.getZ(), event1476);
      }
   }

   @EventListener
   public void onUpdatePosition(UpdatePositionEvent updatePositionEvent) {
      if ((Boolean)this.dynamic.getValue()) {
         Float floatValue2;
         if (client.options.getPerspective().isFirstPerson()) {
            floatValue2 = (Float)this.speed.getValue();
         } else {
            floatValue2 = (Float)this.thirdSpeed.getValue();
         }

         if (floatValue2.floatValue() != 1.0) {
            updatePositionEvent.createVector13(new Vec3d(this.computeEvent10(), this.computeEvent11(), this.computeTick()));
         }
      }
   }

   @EventListener
   public void onClipToSpace(ClipToSpaceEvent clipToSpaceEvent) {
      clipToSpaceEvent.cancel();
      clipToSpaceEvent.getEvent25((Float)this.distance.getValue());
   }

   public double computeEvent10() {
      return EntityBoxUtils.createVector3(this.module120, this.module117, client.getRenderTickCounter().getTickDelta(true));
   }

   public double computeEvent11() {
      return EntityBoxUtils.createVector3(this.module121, this.module118, client.getRenderTickCounter().getTickDelta(true));
   }

   public double computeTick() {
      return EntityBoxUtils.createVector3(this.setting92, this.module119, client.getRenderTickCounter().getTickDelta(true));
   }
}
