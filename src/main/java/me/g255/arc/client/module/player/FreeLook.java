package me.g255.arc.client.module.player;

import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.UpdateEvent;
import me.g255.arc.client.event.player.UpdateRotationEvent;
import me.g255.arc.client.event.render.SetPerspectiveEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class FreeLook extends ClientModule {
   private float module101;
   private float module102;
   private Perspective perspective;
   public static boolean isModule71;

   public FreeLook() {
      super("FreeLook", "Allows you to freely move the camera in third person", ModuleCategory.PLAYER);
   }

   @Override
   public void onDisable() {
      if (client.options != null) {
         this.perspective = client.options.getPerspective();
      }
   }

   @Override
   public void enable() {
      if (this.perspective != null) {
         Perspective perspective2 = this.perspective;
         client.options.setPerspective(perspective2);
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (this.perspective != null && this.perspective != Perspective.THIRD_PERSON_BACK) {
         Perspective perspective2 = Perspective.THIRD_PERSON_BACK;
         client.options.setPerspective(perspective2);
      }
   }

   @EventListener
   public void onSetPerspective(SetPerspectiveEvent setPerspectiveEvent) {
      if (client.options.getPerspective() != setPerspectiveEvent.getPerspective() && setPerspectiveEvent.getPerspective() != Perspective.FIRST_PERSON) {
         this.module101 = client.player.getYaw();
         this.module102 = client.player.getPitch();
      }
   }

   @EventListener
   public void onUpdateRotation(UpdateRotationEvent updateRotationEvent) {
      if (client.options.getPerspective() != Perspective.FIRST_PERSON) {
         updateRotationEvent.getEvent10(this.module101);
         updateRotationEvent.getValue10(this.module102);
      }
   }

   @EventListener
   public void onUpdate(UpdateEvent updateEvent) {
      if (client.options.getPerspective() != Perspective.FIRST_PERSON) {
         updateEvent.cancel();
         this.computeEvent8(updateEvent.getEvent61(), updateEvent.getEvent62());
      }
   }

   private void computeEvent8(double event1368, double event1369) {
      float event1370 = (float)event1369 * 0.15F;
      float event1371 = (float)event1368 * 0.15F;
      this.module102 += event1370;
      this.module101 += event1371;
      this.module102 = MathHelper.clamp(this.module102, -90.0F, 90.0F);
   }
}
